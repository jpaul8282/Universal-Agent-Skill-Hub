package com.example.data.firestore

import android.content.Context
import com.example.R
import com.example.data.model.BotSignalSynthesis
import com.example.data.model.BotStrategy
import com.example.data.model.PaperTrade
import com.example.data.model.PayoutNetwork
import com.example.data.model.PayoutStatus
import com.example.data.model.RiskProfile
import com.example.data.model.StrategyStatus
import com.example.data.model.TradeSide
import com.example.data.model.TradeStatus
import com.example.data.model.TradingAccount
import com.example.data.model.WalletPayout
import com.example.data.payout.CoinbasePayoutValidator
import com.example.data.payout.PayoutValidationResult
import com.example.data.skills.AgentSkillCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class TradingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        }
        return uid
    }

    fun observeAccount(userId: String): Flow<TradingAccount?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            TradingAccount::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureAccountExists(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.orEmpty().trim().ifEmpty { "Quant Trader" }.take(80)
                val defaults = TradingAccount()
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "cashBalanceUsd" to 100000.0,
                    "riskProfile" to RiskProfile.SUPERSONIC.name,
                    "activeBotName" to defaults.activeBotName.take(60),
                    "activeSkillIds" to defaults.activeSkillIds,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateActiveSkills(
        userId: String,
        skillIds: List<String>,
        botName: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val boundedSkills = skillIds.distinct().take(12)
            require(boundedSkills.isNotEmpty()) { "Select at least 1 agent skill." }
            val updates = mutableMapOf<String, Any>(
                "activeSkillIds" to boundedSkills,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!botName.isNullOrBlank()) {
                updates["activeBotName"] = botName.trim().take(60)
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRiskProfile(userId: String, profile: RiskProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "riskProfile" to profile.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAccountProfile(
        userId: String,
        displayName: String,
        activeBotName: String,
        riskProfile: RiskProfile
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeDisplayName = displayName.trim().ifBlank { "Quant Trader" }.take(80)
            val safeBotName = activeBotName.trim().ifBlank { "Mach-3 Alpha Stack" }.take(60)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to safeDisplayName,
                    "activeBotName" to safeBotName,
                    "riskProfile" to riskProfile.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetPaperBalance(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "cashBalanceUsd" to 100000.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeStrategies(userId: String): Flow<List<BotStrategy>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/strategies"
        emitAll(
            db.collection("users").document(uid).collection("strategies")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BotStrategy::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStrategy(userId: String, synthesis: BotSignalSynthesis): Result<Unit> {
        var docPath = "users/$userId/strategies"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("strategies").document()
            docPath = docRef.path
            val safeSkills = synthesis.skillIds.ifEmpty { listOf("aws_boss_orch") }.take(12)
            val safeEntry = synthesis.entryPrice.coerceIn(0.0001, 100_000_000.0)
            val safeTarget = synthesis.targetPrice.coerceIn(0.0001, 100_000_000.0)
            val safeStop = synthesis.stopLoss.coerceIn(0.0001, 100_000_000.0)
            val payload = mapOf(
                "userId" to uid,
                "name" to synthesis.strategyName.trim().ifEmpty { "Supersonic Strategy" }.take(60),
                "symbol" to synthesis.symbol.trim().uppercase().ifEmpty { "BTC" }.take(16),
                "signalAction" to synthesis.signalAction.name,
                "confidence" to synthesis.confidence.coerceIn(0, 100).toLong(),
                "entryPrice" to safeEntry,
                "targetPrice" to safeTarget,
                "stopLoss" to safeStop,
                "rationale" to synthesis.rationale.trim().ifEmpty { "AI-synthesized signal." }.take(1200),
                "agentsMd" to synthesis.agentsMd.trim().ifEmpty { "# AGENTS.md" }.take(2500),
                "skillIds" to safeSkills,
                "status" to StrategyStatus.ACTIVE.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStrategyStatus(
        userId: String,
        strategyId: String,
        newStatus: StrategyStatus
    ): Result<Unit> {
        val docPath = "users/$userId/strategies/$strategyId"
        return try {
            val uid = requireUserId(userId)
            require(strategyId.isNotBlank()) { "Strategy ID must not be blank" }
            db.collection("users").document(uid)
                .collection("strategies").document(strategyId)
                .update(
                    mapOf(
                        "status" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeTrades(userId: String): Flow<List<PaperTrade>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/trades"
        emitAll(
            db.collection("users").document(uid).collection("trades")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PaperTrade::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun executePaperTrade(
        userId: String,
        currentCashBalance: Double,
        symbol: String,
        assetName: String,
        side: TradeSide,
        notionalUsd: Double,
        priceUsd: Double,
        strategyName: String,
        skillIds: List<String>
    ): Result<Unit> {
        var docPath = "users/$userId/trades"
        return try {
            val uid = requireUserId(userId)
            require(priceUsd > 0.0 && notionalUsd > 0.0) { "Order amount and price must be positive." }
            require(notionalUsd <= currentCashBalance) {
                "Insufficient paper cash balance ($${String.format(java.util.Locale.US, "%.2f", currentCashBalance)} available)."
            }
            val newBalance = (currentCashBalance - notionalUsd).coerceAtLeast(0.0)
            val quantity = (notionalUsd / priceUsd).coerceIn(0.000001, 100_000_000.0)
            val tradeRef = db.collection("users").document(uid).collection("trades").document()
            docPath = tradeRef.path
            val userRef = db.collection("users").document(uid)

            val tradePayload = mapOf(
                "userId" to uid,
                "symbol" to symbol.trim().uppercase().take(16),
                "assetName" to assetName.trim().ifEmpty { symbol }.take(60),
                "side" to side.name,
                "quantity" to quantity,
                "priceUsd" to priceUsd.coerceIn(0.0001, 100_000_000.0),
                "totalUsd" to notionalUsd.coerceIn(0.01, 1_000_000_000.0),
                "strategyName" to strategyName.trim().ifEmpty { "Manual Supersonic" }.take(80),
                "skillComboSummary" to AgentSkillCatalog.buildComboSummary(skillIds),
                "executionLatencyMs" to Random.nextLong(6L, 24L),
                "realizedPnlUsd" to 0.0,
                "status" to TradeStatus.FILLED.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(tradeRef, tradePayload)
            batch.update(
                userRef,
                mapOf(
                    "cashBalanceUsd" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun closePaperTrade(
        userId: String,
        trade: PaperTrade,
        currentPriceUsd: Double,
        currentCashBalance: Double
    ): Result<Unit> {
        val docPath = "users/$userId/trades/${trade.id}"
        return try {
            val uid = requireUserId(userId)
            require(trade.id.isNotBlank()) { "Trade ID must not be blank" }
            require(TradeStatus.fromRaw(trade.status) != TradeStatus.CLOSED) { "Trade is already closed" }
            require(currentPriceUsd > 0.0) { "Invalid current market price" }

            val side = TradeSide.fromRaw(trade.side)
            val pnl = when (side) {
                TradeSide.BUY -> (currentPriceUsd - trade.priceUsd) * trade.quantity
                TradeSide.SELL -> (trade.priceUsd - currentPriceUsd) * trade.quantity
            }.coerceIn(-100_000_000.0, 100_000_000.0)

            val returnedCapital = (trade.totalUsd + pnl).coerceAtLeast(0.0)
            val updatedCash = (currentCashBalance + returnedCapital).coerceIn(0.0, 1_000_000_000.0)

            val tradeRef = db.collection("users").document(uid).collection("trades").document(trade.id)
            val userRef = db.collection("users").document(uid)

            val batch = db.batch()
            batch.update(
                tradeRef,
                mapOf(
                    "status" to TradeStatus.CLOSED.name,
                    "realizedPnlUsd" to pnl,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "cashBalanceUsd" to updatedCash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeWikiPages(userId: String): Flow<List<com.example.data.model.CloudWikiPage>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/wikiPages"
        emitAll(
            db.collection("users").document(uid).collection("wikiPages")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        com.example.data.model.CloudWikiPage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertWikiPage(
        userId: String,
        slug: String,
        title: String,
        oneLineSummary: String,
        bodyMarkdown: String,
        citedRawFiles: List<String>,
        linkedSlugs: List<String>
    ): Result<Unit> {
        val safeSlug = slug.lowercase(java.util.Locale.US)
            .replace(Regex("[^a-z0-9\\-]+"), "-")
            .trim('-')
            .take(80)
            .ifBlank { "wiki-note" }
        val docPath = "users/$userId/wikiPages/$safeSlug"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("wikiPages").document(safeSlug)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "slug" to safeSlug,
                    "title" to title.trim().ifBlank { safeSlug }.take(120),
                    "oneLineSummary" to oneLineSummary.trim().ifBlank { "Wiki page $safeSlug" }.take(320),
                    "bodyMarkdown" to bodyMarkdown.trim().ifBlank { "# $safeSlug" }.take(6000),
                    "citedRawFiles" to citedRawFiles.ifEmpty { listOf("raw/note.md") }.take(12),
                    "linkedSlugs" to linkedSlugs.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title.trim().ifBlank { safeSlug }.take(120),
                        "oneLineSummary" to oneLineSummary.trim().ifBlank { "Wiki page $safeSlug" }.take(320),
                        "bodyMarkdown" to bodyMarkdown.trim().ifBlank { "# $safeSlug" }.take(6000),
                        "citedRawFiles" to citedRawFiles.ifEmpty { listOf("raw/note.md") }.take(12),
                        "linkedSlugs" to linkedSlugs.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeWikiLogs(userId: String): Flow<List<com.example.data.model.CloudWikiLog>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/wikiLogs"
        emitAll(
            db.collection("users").document(uid).collection("wikiLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        com.example.data.model.CloudWikiLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun appendWikiLog(
        userId: String,
        action: String,
        target: String,
        detail: String
    ): Result<Unit> {
        var docPath = "users/$userId/wikiLogs"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("wikiLogs").document()
            docPath = docRef.path
            val safeAction = action.trim().uppercase(java.util.Locale.US)
                .takeIf { it in setOf("INGEST", "QUERY", "PROMOTE", "LINT") } ?: "INGEST"
            val payload = mapOf(
                "userId" to uid,
                "action" to safeAction,
                "target" to target.trim().ifBlank { "wiki/" }.take(120),
                "detail" to detail.trim().ifBlank { "Updated" }.take(240),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeEvtScans(userId: String): Flow<List<com.example.data.model.EvtEdgeScan>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/evtScans"
        emitAll(
            db.collection("users").document(uid).collection("evtScans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        com.example.data.model.EvtEdgeScan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveEvtScan(
        userId: String,
        eval: com.example.data.quant.EvtContractEvaluation,
        sourceContract: String
    ): Result<Unit> {
        var docPath = "users/$userId/evtScans"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("evtScans").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "symbol" to eval.symbol.trim().uppercase(java.util.Locale.US).ifBlank { "BTC" }.take(16),
                "currentPrice" to eval.currentPrice.coerceIn(0.0001, 100_000_000.0),
                "targetPrice" to eval.targetPrice.coerceIn(0.0001, 100_000_000.0),
                "requiredMovePct" to eval.requiredMovePct.coerceIn(-99.9, 10000.0),
                "modelTailProbPct" to eval.modelTailProbabilityPct.coerceIn(0.0, 100.0),
                "marketImpliedProbPct" to eval.marketImpliedProbabilityPct.coerceIn(0.0, 100.0),
                "netEdgePct" to eval.feeAdjustedEdgePct.coerceIn(-100.0, 100.0),
                "verdict" to eval.verdict.name,
                "sourceContract" to sourceContract.trim().ifBlank { "Custom Target" }.take(160),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observePayouts(userId: String): Flow<List<WalletPayout>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/payouts"
        emitAll(
            db.collection("users").document(uid).collection("payouts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WalletPayout::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitCoinbasePayout(
        userId: String,
        currentCashBalance: Double,
        walletAddress: String,
        network: PayoutNetwork,
        amountUsd: Double
    ): Result<WalletPayout> {
        var docPath = "users/$userId/payouts"
        return try {
            val uid = requireUserId(userId)
            val validation = CoinbasePayoutValidator.validatePayoutRequest(
                amountUsd = amountUsd,
                availableCashUsd = currentCashBalance,
                address = walletAddress,
                network = network
            )
            val valid = when (validation) {
                is PayoutValidationResult.Valid -> validation
                is PayoutValidationResult.Invalid -> throw IllegalArgumentException(validation.reason)
            }

            val newBalance = (currentCashBalance - valid.amountUsd).coerceAtLeast(0.0)
            val txRef = CoinbasePayoutValidator.generateTxReference(network)
            val payoutRef = db.collection("users").document(uid).collection("payouts").document()
            docPath = payoutRef.path
            val userRef = db.collection("users").document(uid)

            val payload = mapOf(
                "userId" to uid,
                "walletAddress" to valid.normalizedAddress,
                "network" to network.name,
                "tokenSymbol" to network.tokenSymbol,
                "amountUsd" to valid.amountUsd,
                "feeUsd" to valid.feeUsd,
                "netPayoutUsd" to valid.netPayoutUsd,
                "txReference" to txRef,
                "status" to PayoutStatus.SETTLED.name,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(payoutRef, payload)
            batch.update(
                userRef,
                mapOf(
                    "cashBalanceUsd" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(
                WalletPayout(
                    id = payoutRef.id,
                    userId = uid,
                    walletAddress = valid.normalizedAddress,
                    network = network.name,
                    tokenSymbol = network.tokenSymbol,
                    amountUsd = valid.amountUsd,
                    feeUsd = valid.feeUsd,
                    netPayoutUsd = valid.netPayoutUsd,
                    txReference = txRef,
                    status = PayoutStatus.SETTLED.name
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
