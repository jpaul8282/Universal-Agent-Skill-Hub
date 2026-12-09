#!/usr/bin/env bash
set -euo pipefail

# Supersonic Bot — Instant Cloudflare Workers Compile & Deploy Script
# Built with cloudflare/skills edge-routing patterns.
# Usage:
#   ./deploy.sh              # Typecheck, compile dry-run bundle, and deploy live
#   ./deploy.sh --dry-run    # Typecheck and compile Worker bundle only (no upload)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

MODE="${1:-live}"

echo "=================================================="
echo " Supersonic Bot -> Cloudflare Workers Edge Deploy "
echo "=================================================="

if ! command -v node >/dev/null 2>&1; then
  echo "Error: Node.js (>= 20) is required to run Wrangler." >&2
  exit 1
fi

if ! command -v npx >/dev/null 2>&1; then
  echo "Error: npx is required." >&2
  exit 1
fi

if [[ ! -d "node_modules" ]]; then
  echo "[1/4] Installing Cloudflare Wrangler & Workers dependencies..."
  npm install --no-audit --no-fund
else
  echo "[1/4] Dependencies present."
fi

echo "[2/4] Type-checking TypeScript Worker (src/index.ts)..."
npx tsc --noEmit

echo "[3/4] Compiling Cloudflare Workers bundle (dry-run verification)..."
npx wrangler deploy --dry-run --outdir dist

if [[ "$MODE" == "--dry-run" ]]; then
  echo "[4/4] Dry-run compile succeeded. Output bundle written to $SCRIPT_DIR/dist"
  exit 0
fi

if [[ -z "${CLOUDFLARE_API_TOKEN:-}" ]]; then
  echo "[auth] CLOUDFLARE_API_TOKEN not set; checking interactive Wrangler session..."
  if ! npx wrangler whoami >/dev/null 2>&1; then
    echo "No active Cloudflare session found. Opening Wrangler OAuth login..."
    npx wrangler login
  fi
fi

echo "[4/4] Deploying high-frequency trading worker to Cloudflare Global Edge..."
npx wrangler deploy

echo ""
echo "Deploy complete. Verify edge health:"
echo "  GET  https://supersonic-trading-bot-worker.<subdomain>.workers.dev/health"
echo "  GET  https://supersonic-trading-bot-worker.<subdomain>.workers.dev/agents.md"
echo "  POST https://supersonic-trading-bot-worker.<subdomain>.workers.dev/api/consensus-dispatch"
