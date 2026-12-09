import { DurableObject } from "cloudflare:workers";

export interface Env {
  ORDER_GUARD: DurableObjectNamespace<EdgeOrderGuardDO>;
  BOT_ENV: string;
  MAX_SPREAD_BPS: string;
  MAX_TELEMETRY_AGE_MS: string;
  MIN_CONSENSUS_PCT: string;
  THREE_STRIKE_LIMIT: string;
  EDGE_SHARED_SECRET?: string;
}

export interface ConsensusDispatchPayload {
  idempotencyKey: string;
  symbol: string;
  signalAction: "BUY" | "SELL" | "HOLD";
  consensusPct: number;
  entryPrice: number;
  targetPrice: number;
  stopLoss: number;
  positionSizePct: number;
  spreadBps?: number;
  telemetryTimestampMs?: number;
  workersUsed?: string[];
  agentsMd?: string;
}

interface GuardState {
  consecutiveLosses: number;
  seenKeys: Record<string, number>;
  lastSignalAction?: string;
}

/**
 * Durable Object implementing Cloudflare Skills invariants:
 * 1. Atomic idempotency key deduplication per trade window
 * 2. Fail-closed NOFX 3-strike consecutive loss kill switch
 */
export class EdgeOrderGuardDO extends DurableObject<Env> {
  async checkAndRecordTicket(
    payload: ConsensusDispatchPayload,
    strikeLimit: number
  ): Promise<{ allowed: boolean; reason: string; strikes: number }> {
    const state =
      (await this.ctx.storage.get<GuardState>("guard_state")) ?? {
        consecutiveLosses: 0,
        seenKeys: {},
      };

    if (state.consecutiveLosses >= strikeLimit) {
      return {
        allowed: false,
        reason: `3-strike kill switch engaged (${state.consecutiveLosses}/${strikeLimit} consecutive losses)`,
        strikes: state.consecutiveLosses,
      };
    }

    if (state.seenKeys[payload.idempotencyKey]) {
      return {
        allowed: false,
        reason: `Duplicate idempotencyKey rejected: ${payload.idempotencyKey}`,
        strikes: state.consecutiveLosses,
      };
    }

    const now = Date.now();
    // Retain recent keys from last 10 minutes
    const pruned: Record<string, number> = {};
    for (const [k, ts] of Object.entries(state.seenKeys)) {
      if (now - ts < 600_000) {
        pruned[k] = ts;
      }
    }
    pruned[payload.idempotencyKey] = now;

    await this.ctx.storage.put("guard_state", {
      consecutiveLosses: state.consecutiveLosses,
      seenKeys: pruned,
      lastSignalAction: payload.signalAction,
    });

    return {
      allowed: true,
      reason: "Edge ticket cleared by Durable Object guard",
      strikes: state.consecutiveLosses,
    };
  }

  async recordOutcome(realizedPnlUsd: number): Promise<number> {
    const state =
      (await this.ctx.storage.get<GuardState>("guard_state")) ?? {
        consecutiveLosses: 0,
        seenKeys: {},
      };
    const nextLosses = realizedPnlUsd < 0 ? state.consecutiveLosses + 1 : 0;
    await this.ctx.storage.put("guard_state", {
      ...state,
      consecutiveLosses: nextLosses,
    });
    return nextLosses;
  }

  async resetStrikes(): Promise<void> {
    const state =
      (await this.ctx.storage.get<GuardState>("guard_state")) ?? {
        consecutiveLosses: 0,
        seenKeys: {},
      };
    await this.ctx.storage.put("guard_state", {
      ...state,
      consecutiveLosses: 0,
    });
  }
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const startMs = Date.now();
    const url = new URL(request.url);

    if (request.method === "GET" && url.pathname === "/health") {
      return jsonResponse({
        status: "ok",
        runtime: "cloudflare-workers",
        placement: "smart",
        env: env.BOT_ENV,
        minConsensusPct: Number(env.MIN_CONSENSUS_PCT || 65),
        maxSpreadBps: Number(env.MAX_SPREAD_BPS || 15),
        latencyMs: Date.now() - startMs,
      });
    }

    if (request.method === "GET" && url.pathname === "/agents.md") {
      const manifest = [
        "# Supersonic Bot — Cloudflare Workers Edge Manifest",
        "role: sub-20ms-edge-order-router",
        `min_consensus_pct: ${env.MIN_CONSENSUS_PCT || "65"}`,
        `max_spread_bps: ${env.MAX_SPREAD_BPS || "15"}`,
        `max_telemetry_age_ms: ${env.MAX_TELEMETRY_AGE_MS || "60000"}`,
        "invariants:",
        "  - Fail closed on stale telemetry > 60s",
        "  - Reject BUY/SELL if spread > max_spread_bps",
        "  - Enforce Durable Object idempotency + 3-strike kill switch",
      ].join("\n");
      return new Response(manifest, {
        status: 200,
        headers: { "content-type": "text/markdown; charset=utf-8" },
      });
    }

    if (request.method === "POST" && url.pathname === "/api/consensus-dispatch") {
      if (env.EDGE_SHARED_SECRET) {
        const supplied = request.headers.get("x-supersonic-secret");
        if (supplied !== env.EDGE_SHARED_SECRET) {
          return jsonResponse({ error: "Unauthorized edge dispatch" }, 401);
        }
      }

      let body: ConsensusDispatchPayload;
      try {
        body = (await request.json()) as ConsensusDispatchPayload;
      } catch {
        return jsonResponse({ error: "Invalid JSON payload" }, 400);
      }

      const validationError = validateSignalInvariants(body, env);
      if (validationError) {
        return jsonResponse(
          {
            accepted: false,
            reason: validationError,
            latencyMs: Date.now() - startMs,
          },
          422
        );
      }

      if (body.signalAction === "HOLD") {
        return jsonResponse({
          accepted: true,
          dispatched: false,
          action: "HOLD",
          reason: "Supervisor consensus emitted HOLD; no order routed",
          latencyMs: Date.now() - startMs,
        });
      }

      const guardId = env.ORDER_GUARD.idFromName(`guard:${body.symbol.toUpperCase()}`);
      const guardStub = env.ORDER_GUARD.get(guardId);
      const strikeLimit = Number(env.THREE_STRIKE_LIMIT || 3);
      const guardResult = await guardStub.checkAndRecordTicket(body, strikeLimit);

      if (!guardResult.allowed) {
        return jsonResponse(
          {
            accepted: false,
            reason: guardResult.reason,
            strikes: guardResult.strikes,
            latencyMs: Date.now() - startMs,
          },
          409
        );
      }

      return jsonResponse({
        accepted: true,
        dispatched: true,
        ticketId: `cf_${body.symbol.toUpperCase()}_${crypto.randomUUID().slice(0, 8)}`,
        symbol: body.symbol.toUpperCase(),
        action: body.signalAction,
        consensusPct: body.consensusPct,
        entryPrice: body.entryPrice,
        targetPrice: body.targetPrice,
        stopLoss: body.stopLoss,
        positionSizePct: body.positionSizePct,
        strikes: guardResult.strikes,
        latencyMs: Date.now() - startMs,
      });
    }

    return jsonResponse({ error: "Not found" }, 404);
  },
};

function validateSignalInvariants(payload: ConsensusDispatchPayload, env: Env): string | null {
  if (!payload.idempotencyKey || !payload.symbol) {
    return "Missing idempotencyKey or symbol";
  }
  if (!Number.isFinite(payload.entryPrice) || payload.entryPrice <= 0) {
    return "entryPrice must be strictly positive";
  }
  if (!Number.isFinite(payload.targetPrice) || !Number.isFinite(payload.stopLoss)) {
    return "targetPrice and stopLoss must be finite";
  }
  const minConsensus = Number(env.MIN_CONSENSUS_PCT || 65);
  if (payload.signalAction !== "HOLD" && payload.consensusPct < minConsensus) {
    return `Consensus ${payload.consensusPct}% below supervisor floor (${minConsensus}%)`;
  }
  if (payload.signalAction === "BUY" && !(payload.targetPrice > payload.entryPrice && payload.entryPrice > payload.stopLoss)) {
    return "BUY invariants violated: require targetPrice > entryPrice > stopLoss";
  }
  if (payload.signalAction === "SELL" && !(payload.targetPrice < payload.entryPrice && payload.entryPrice < payload.stopLoss)) {
    return "SELL invariants violated: require targetPrice < entryPrice < stopLoss";
  }
  const maxSpread = Number(env.MAX_SPREAD_BPS || 15);
  if (payload.spreadBps !== undefined && payload.spreadBps > maxSpread) {
    return `Spread ${payload.spreadBps} bps exceeds ceiling (${maxSpread} bps)`;
  }
  const maxAgeMs = Number(env.MAX_TELEMETRY_AGE_MS || 60_000);
  if (payload.telemetryTimestampMs !== undefined && Date.now() - payload.telemetryTimestampMs > maxAgeMs) {
    return "Fail-closed: stale telemetry (> 60s)";
  }
  return null;
}

function jsonResponse(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data, null, 2), {
    status,
    headers: {
      "content-type": "application/json; charset=utf-8",
      "cache-control": "no-store",
    },
  });
}
