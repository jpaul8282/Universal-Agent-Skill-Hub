const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_trader_123";
const BOB_UID = "bob_trader_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated context: cannot read or write any trading data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("strategies").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("trades").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rogue",
      cashBalanceUsd: 100000.0,
      riskProfile: "SUPERSONIC",
      activeBotName: "Supersonic Alpha",
      activeSkillIds: ["anthropic_finance"],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner: trading account create, partial update, and ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Quant",
      cashBalanceUsd: 100000.0,
      riskProfile: "SUPERSONIC",
      activeBotName: "Supersonic Alpha",
      activeSkillIds: ["anthropic_finance", "hf_finbert"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cashBalanceUsd: 95250.5,
      activeSkillIds: ["anthropic_finance", "nvidia_cuda_quant", "cloudflare_edge"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cashBalanceUsd: 50000.0,
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Owner: strategy create, status update, terminal lock, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const stratPayload = {
    userId: ALICE_UID,
    name: "Momentum Mach-3",
    symbol: "BTC",
    signalAction: "BUY",
    confidence: 88,
    entryPrice: 97500.0,
    targetPrice: 105000.0,
    stopLoss: 94200.0,
    rationale: "FinBERT sentiment + CUDA momentum breakout aligned.",
    agentsMd: "# AGENTS.md\nBoss: AWS CLI Orchestrator",
    skillIds: ["aws_boss_orch", "hf_finbert"],
    status: "ACTIVE",
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("strategies")
      .doc("strat_1")
      .set(stratPayload)
  );

  // List own strategies succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("strategies").get()
  );

  // Cross-user read & write denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("strategies").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("strategies")
      .doc("strat_1")
      .update({ status: "PAUSED", updatedAt: new Date(Date.now() - 1000) })
  );

  // Reject @DocumentId "id" key on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("strategies")
      .doc("strat_2")
      .set({ ...stratPayload, id: "strat_2" })
  );

  // Transition ACTIVE -> ARCHIVED succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("strategies")
      .doc("strat_1")
      .update({
        status: "ARCHIVED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal state lock: cannot update once ARCHIVED
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("strategies")
      .doc("strat_1")
      .update({
        status: "ACTIVE",
        updatedAt: new Date(Date.now() - 500),
      })
  );
});

test("Owner: paper trade create, close transition, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("trades")
      .doc("trade_1")
      .set({
        userId: ALICE_UID,
        symbol: "SOL",
        assetName: "Solana",
        side: "BUY",
        quantity: 12.5,
        priceUsd: 210.0,
        totalUsd: 2625.0,
        strategyName: "Mach-3 Edge",
        skillComboSummary: "Anthropic Finance + Cloudflare Edge",
        executionLatencyMs: 14,
        realizedPnlUsd: 0.0,
        status: "FILLED",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Close position with realized PnL
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("trades")
      .doc("trade_1")
      .update({
        status: "CLOSED",
        realizedPnlUsd: 312.5,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal state lock: cannot modify CLOSED trade
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("trades")
      .doc("trade_1")
      .update({
        realizedPnlUsd: 9999.0,
        updatedAt: new Date(Date.now() - 500),
      })
  );
});

test("Owner: wikiPages, wikiLogs, and evtScans create, update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("wikiPages")
      .doc("macro-liquidity")
      .set({
        userId: ALICE_UID,
        slug: "macro-liquidity",
        title: "Macro Liquidity",
        oneLineSummary: "Tracks ETF inflows alongside [[evt-gpd-tail-risk]].",
        bodyMarkdown: "# Macro Liquidity\nCites raw/macro.md",
        citedRawFiles: ["raw/macro.md"],
        linkedSlugs: ["evt-gpd-tail-risk"],
        createdAt: now,
        updatedAt: now,
      })
  );

  // Update existing wikiPage succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("wikiPages")
      .doc("macro-liquidity")
      .update({
        title: "Macro Liquidity Updated",
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Cross-user read & write denied on wikiPages
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wikiPages").get()
  );

  // Append-only wikiLogs
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("wikiLogs")
      .doc("log_1")
      .set({
        userId: ALICE_UID,
        action: "INGEST",
        target: "raw/macro.md",
        detail: "Compiled [[macro-liquidity]]",
        createdAt: now,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("wikiLogs")
      .doc("log_1")
      .update({ detail: "tampered" })
  );

  // Saved EVT / GPD scan
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("evtScans")
      .doc("scan_1")
      .set({
        userId: ALICE_UID,
        symbol: "BTC",
        currentPrice: 94000.0,
        targetPrice: 98000.0,
        requiredMovePct: 4.25,
        modelTailProbPct: 31.4,
        marketImpliedProbPct: 22.0,
        netEdgePct: 7.4,
        verdict: "POSITIVE_EDGE",
        sourceContract: "Polymarket BTC > $98K",
        createdAt: now,
      })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("evtScans").get()
  );
});

test("Owner: Coinbase Wallet payouts create, immutable ledger lock, bounds checks, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  const validPayout = {
    userId: ALICE_UID,
    walletAddress: "0x742d35Cc6634C0532925a3b844Bc454e4438f44e",
    network: "BASE_USDC",
    tokenSymbol: "USDC",
    amountUsd: 500.0,
    feeUsd: 0.02,
    netPayoutUsd: 499.98,
    txReference: "CB-BAS-9F2A11C0",
    status: "SETTLED",
    createdAt: now,
  };

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("payouts")
      .doc("payout_1")
      .set(validPayout)
  );

  // Owner can list own payouts
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payouts").get()
  );

  // Unauthenticated & cross-user read/write denied
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("payouts").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("payouts").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("payouts")
      .doc("payout_bob")
      .set({ ...validPayout, userId: BOB_UID })
  );

  // Immutable ledger: reject updates
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("payouts")
      .doc("payout_1")
      .update({ amountUsd: 999999.0 })
  );

  // Reject negative/zero payout or net > amount
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("payouts")
      .doc("payout_bad_amt")
      .set({ ...validPayout, amountUsd: -10.0 })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("payouts")
      .doc("payout_bad_net")
      .set({ ...validPayout, netPayoutUsd: 600.0 })
  );
});

