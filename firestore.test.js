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
