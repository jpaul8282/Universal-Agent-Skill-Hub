package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiOrchestratorRepository
import com.example.data.firestore.TradingRepository
import com.example.data.model.AgentSkill
import com.example.data.model.BotSignalSynthesis
import com.example.data.model.MarketTicker
import com.example.data.model.PaperTrade
import com.example.data.model.RiskProfile
import com.example.data.model.SignalAction
import com.example.data.model.StrategyStatus
import com.example.data.model.TradeSide
import com.example.data.model.TradingAccount
import com.example.data.model.WorkflowSyncStatus
import com.example.data.network.MarketRepository
import com.example.data.skills.AgentSkillCatalog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.data.model.BackendConnectorStatus
import com.example.data.model.ConnectorHealth
import com.example.data.model.EvtEdgeScan
import com.example.data.model.HyperliquidPerpMetric
import com.example.data.model.PolymarketContract
import com.example.data.quant.EvtContractEvaluation
import com.example.data.wiki.KarpathyWikiEngine
import com.example.data.wiki.WikiLintIssue
import com.example.data.wiki.WikiLogEntry
import com.example.data.wiki.WikiPage
import com.example.data.wiki.WikiQueryResult
import com.example.data.wiki.WikiRawSource
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Locale

private const val TAG = "TradingViewModel"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface StreamUiState<out T> {
    data object Loading : StreamUiState<Nothing>
    data class Success<T>(val data: T) : StreamUiState<T>
    data class Error(val message: String) : StreamUiState<Nothing>
}

sealed interface MarketFeedState {
    data object Loading : MarketFeedState
    data class Ready(val tickers: List<MarketTicker>, val sourceLabel: String) : MarketFeedState
    data class Error(val message: String) : MarketFeedState
}

sealed interface AiOrchestrationState {
    data object Idle : AiOrchestrationState
    data class Streaming(val charsReceived: Int, val stageLabel: String) : AiOrchestrationState
    data class Ready(val synthesis: BotSignalSynthesis) : AiOrchestrationState
    data class Error(val message: String) : AiOrchestrationState
}

class TradingViewModel(
    private val tradingRepo: TradingRepository,
    private val marketRepo: MarketRepository,
    private val aiRepo: AiOrchestratorRepository,
    private val currentUserId: String,
    private val displayName: String?
) : ViewModel() {

    val accountState: StateFlow<StreamUiState<TradingAccount?>> =
        tradingRepo.observeAccount(currentUserId)
            .map<TradingAccount?, StreamUiState<TradingAccount?>> { StreamUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing trading account", root)
                emit(StreamUiState.Error(root.message ?: "Failed to load trading account"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = StreamUiState.Loading
            )

    val strategiesState: StateFlow<StreamUiState<List<com.example.data.model.BotStrategy>>> =
        tradingRepo.observeStrategies(currentUserId)
            .map<List<com.example.data.model.BotStrategy>, StreamUiState<List<com.example.data.model.BotStrategy>>> {
                StreamUiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing strategies", root)
                emit(StreamUiState.Error(root.message ?: "Failed to load saved strategies"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = StreamUiState.Loading
            )

    val tradesState: StateFlow<StreamUiState<List<PaperTrade>>> =
        tradingRepo.observeTrades(currentUserId)
            .map<List<PaperTrade>, StreamUiState<List<PaperTrade>>> { StreamUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing paper trades", root)
                emit(StreamUiState.Error(root.message ?: "Failed to load paper trade ledger"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = StreamUiState.Loading
            )

    val evtScansState: StateFlow<List<EvtEdgeScan>> =
        tradingRepo.observeEvtScans(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing EVT scans", error)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    private val _marketState = MutableStateFlow<MarketFeedState>(MarketFeedState.Loading)
    val marketState: StateFlow<MarketFeedState> = _marketState.asStateFlow()

    private val _polymarketContracts = MutableStateFlow<List<PolymarketContract>>(emptyList())
    val polymarketContracts: StateFlow<List<PolymarketContract>> = _polymarketContracts.asStateFlow()

    private val _hyperliquidPerps = MutableStateFlow<Map<String, HyperliquidPerpMetric>>(emptyMap())
    val hyperliquidPerps: StateFlow<Map<String, HyperliquidPerpMetric>> = _hyperliquidPerps.asStateFlow()

    private val _connectorStatuses = MutableStateFlow(
        listOf(
            BackendConnectorStatus("coingecko_spot", "Spot Feed", "api.coingecko.com", ConnectorHealth.CONNECTING, "Connecting..."),
            BackendConnectorStatus("polymarket_gamma", "Polymarket Gamma", "gamma-api.polymarket.com", ConnectorHealth.CONNECTING, "Connecting..."),
            BackendConnectorStatus("hyperliquid_perps", "Hyperliquid Perps", "api.hyperliquid.xyz/info", ConnectorHealth.CONNECTING, "Connecting..."),
            BackendConnectorStatus("cloud_firestore", "Cloud Firestore", "users/$currentUserId", ConnectorHealth.CONNECTED, "Trades, strategies, wiki & EVT"),
            BackendConnectorStatus("firebase_ai_logic", "Gemini Boss AI", "Firebase.ai", ConnectorHealth.CONNECTED, "App Check attested")
        )
    )
    val connectorStatuses: StateFlow<List<BackendConnectorStatus>> = _connectorStatuses.asStateFlow()

    private val _selectedSymbol = MutableStateFlow("BTC")
    val selectedSymbol: StateFlow<String> = _selectedSymbol.asStateFlow()

    private val _aiState = MutableStateFlow<AiOrchestrationState>(AiOrchestrationState.Idle)
    val aiState: StateFlow<AiOrchestrationState> = _aiState.asStateFlow()

    private val _workflowSyncStatus = MutableStateFlow<WorkflowSyncStatus>(WorkflowSyncStatus.Synced)
    val workflowSyncStatus: StateFlow<WorkflowSyncStatus> = _workflowSyncStatus.asStateFlow()

    private val _userBannerMessage = MutableStateFlow<String?>(null)
    val userBannerMessage: StateFlow<String?> = _userBannerMessage.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _pendingBossDirective = MutableStateFlow<String?>(null)
    val pendingBossDirective: StateFlow<String?> = _pendingBossDirective.asStateFlow()

    private val _wikiRawSources = MutableStateFlow(KarpathyWikiEngine.seedRawSources)
    val wikiRawSources: StateFlow<List<WikiRawSource>> = _wikiRawSources.asStateFlow()

    private val _localWikiPages = MutableStateFlow(KarpathyWikiEngine.seedWikiPages)
    val wikiPages: StateFlow<List<WikiPage>> = combine(
        _localWikiPages,
        tradingRepo.observeWikiPages(currentUserId).catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Cloud wikiPages unavailable, using local index", error)
            emit(emptyList())
        }
    ) { localPages, cloudPages ->
        if (cloudPages.isEmpty()) {
            localPages
        } else {
            val mappedCloud = cloudPages.map { cp ->
                WikiPage(
                    slug = cp.slug,
                    title = cp.title,
                    oneLineSummary = cp.oneLineSummary,
                    bodyMarkdown = cp.bodyMarkdown,
                    citedRawFiles = cp.citedRawFiles,
                    linkedSlugs = cp.linkedSlugs
                )
            }
            val cloudSlugs = mappedCloud.map { it.slug }.toSet()
            mappedCloud + localPages.filterNot { it.slug in cloudSlugs }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = KarpathyWikiEngine.seedWikiPages
    )

    private val _localWikiLogs = MutableStateFlow(KarpathyWikiEngine.seedLogs)
    val wikiLogs: StateFlow<List<WikiLogEntry>> = combine(
        _localWikiLogs,
        tradingRepo.observeWikiLogs(currentUserId).catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Cloud wikiLogs unavailable, using local log", error)
            emit(emptyList())
        }
    ) { localLogs, cloudLogs ->
        if (cloudLogs.isEmpty()) {
            localLogs
        } else {
            val mappedCloud = cloudLogs.map { cl ->
                WikiLogEntry(
                    timestamp = cl.createdAt?.toDate()?.let {
                        SimpleDateFormat("HH:mm:ss", Locale.US).format(it)
                    } ?: "cloud",
                    action = cl.action,
                    target = cl.target,
                    detail = cl.detail
                )
            }
            mappedCloud + localLogs
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = KarpathyWikiEngine.seedLogs
    )

    private val _wikiQueryResult = MutableStateFlow<WikiQueryResult?>(null)
    val wikiQueryResult: StateFlow<WikiQueryResult?> = _wikiQueryResult.asStateFlow()

    private val _wikiLintIssues = MutableStateFlow<List<WikiLintIssue>>(emptyList())
    val wikiLintIssues: StateFlow<List<WikiLintIssue>> = _wikiLintIssues.asStateFlow()

    private val _isWikiIngesting = MutableStateFlow(false)
    val isWikiIngesting: StateFlow<Boolean> = _isWikiIngesting.asStateFlow()

    init {
        viewModelScope.launch {
            val initResult = tradingRepo.ensureAccountExists(currentUserId, displayName)
            initResult.onFailure { e ->
                _userBannerMessage.value = e.localizedMessage ?: "Failed to initialize cloud profile"
            }
        }
        refreshMarkets()
    }

    fun refreshMarkets() {
        viewModelScope.launch {
            val hadData = _marketState.value is MarketFeedState.Ready
            if (!hadData) {
                _marketState.value = MarketFeedState.Loading
            }
            coroutineScope {
                val spotDeferred = async { marketRepo.fetchLiveTickers() }
                val polyDeferred = async { marketRepo.fetchPolymarketContracts() }
                val hlDeferred = async { marketRepo.fetchHyperliquidPerps() }

                val spotResult = spotDeferred.await()
                val polyResult = polyDeferred.await()
                val hlResult = hlDeferred.await()

                if (polyResult.isSuccess) {
                    _polymarketContracts.value = polyResult.getOrNull().orEmpty()
                }
                if (hlResult.isSuccess) {
                    _hyperliquidPerps.value = hlResult.getOrNull().orEmpty()
                }

                spotResult.onSuccess { tickers ->
                    _marketState.value = MarketFeedState.Ready(
                        tickers = tickers,
                        sourceLabel = tickers.firstOrNull()?.sourceLabel ?: "Live Feed"
                    )
                    if (tickers.none { it.symbol == _selectedSymbol.value } && tickers.isNotEmpty()) {
                        _selectedSymbol.value = tickers.first().symbol
                    }
                }.onFailure { e ->
                    if (!hadData) {
                        _marketState.value = MarketFeedState.Error(
                            e.localizedMessage ?: "Unable to reach live market feed."
                        )
                    } else {
                        _userBannerMessage.value = "Market refresh failed: ${e.localizedMessage ?: "network error"}"
                    }
                }

                val spotSource = spotResult.getOrNull()?.firstOrNull()?.sourceLabel
                val apiConnectors = marketRepo.buildConnectorTelemetry(
                    spotSourceLabel = spotSource,
                    spotOk = spotResult.isSuccess,
                    polyCount = _polymarketContracts.value.size,
                    polyOk = polyResult.isSuccess,
                    hlCount = _hyperliquidPerps.value.size,
                    hlOk = hlResult.isSuccess
                )
                _connectorStatuses.value = apiConnectors + listOf(
                    BackendConnectorStatus(
                        id = "cloud_firestore",
                        name = "Cloud Firestore",
                        endpoint = "users/$currentUserId",
                        health = ConnectorHealth.CONNECTED,
                        detail = "Trades, strategies, wiki & EVT"
                    ),
                    BackendConnectorStatus(
                        id = "firebase_ai_logic",
                        name = "Gemini Boss AI",
                        endpoint = "Firebase.ai",
                        health = ConnectorHealth.CONNECTED,
                        detail = "App Check attested"
                    )
                )
            }
        }
    }

    fun selectTicker(symbol: String) {
        _selectedSymbol.value = symbol
    }

    fun clearBannerMessage() {
        _userBannerMessage.value = null
    }

    fun toggleStagedSkill(skillId: String, syncedSkillIds: List<String>) {
        val currentDraft = when (val status = _workflowSyncStatus.value) {
            is WorkflowSyncStatus.PendingChanges -> status.stagedIds
            else -> syncedSkillIds
        }
        val updated = if (skillId in currentDraft) {
            if (currentDraft.size <= 1) {
                _userBannerMessage.value = "Keep at least 1 active skill in the trading workflow."
                return
            }
            currentDraft - skillId
        } else {
            if (currentDraft.size >= 12) {
                _userBannerMessage.value = "Maximum of 12 skills can be integrated simultaneously."
                return
            }
            currentDraft + skillId
        }
        _workflowSyncStatus.value = if (updated.toSet() == syncedSkillIds.toSet()) {
            WorkflowSyncStatus.Synced
        } else {
            WorkflowSyncStatus.PendingChanges(updated)
        }
    }

    fun stageRepoBundle(repoId: String, syncedSkillIds: List<String>) {
        val currentDraft = when (val status = _workflowSyncStatus.value) {
            is WorkflowSyncStatus.PendingChanges -> status.stagedIds
            else -> syncedSkillIds
        }
        val repoSkillIds = AgentSkillCatalog.skillsForRepo(repoId).map { it.id }
        if (repoSkillIds.isEmpty()) return

        val allSelected = repoSkillIds.all { it in currentDraft }
        val updated = if (allSelected) {
            val remaining = currentDraft - repoSkillIds.toSet()
            if (remaining.isEmpty()) {
                _userBannerMessage.value = "Keep at least 1 active skill in the workflow."
                return
            }
            remaining
        } else {
            val merged = (currentDraft + repoSkillIds).distinct()
            if (merged.size > 12) {
                _userBannerMessage.value = "Adding all skills from this repo exceeds the 12-skill cap."
                return
            }
            merged
        }
        _workflowSyncStatus.value = if (updated.toSet() == syncedSkillIds.toSet()) {
            WorkflowSyncStatus.Synced
        } else {
            WorkflowSyncStatus.PendingChanges(updated)
        }
    }

    fun discardStagedChanges() {
        _workflowSyncStatus.value = WorkflowSyncStatus.Synced
    }

    fun syncWorkflowToDashboard(botName: String? = null) {
        val stagedIds = (_workflowSyncStatus.value as? WorkflowSyncStatus.PendingChanges)?.stagedIds
            ?: return
        viewModelScope.launch {
            _workflowSyncStatus.value = WorkflowSyncStatus.Syncing
            tradingRepo.updateActiveSkills(currentUserId, stagedIds, botName)
                .onSuccess {
                    _workflowSyncStatus.value = WorkflowSyncStatus.Synced
                    _userBannerMessage.value =
                        "Dashboard workflow synced (${stagedIds.size} skills active)"
                }
                .onFailure { e ->
                    _workflowSyncStatus.value = WorkflowSyncStatus.PendingChanges(stagedIds)
                    _userBannerMessage.value = e.localizedMessage ?: "Failed to sync workflow"
                }
        }
    }

    fun applySkillPreset(presetName: String, skillIds: List<String>) {
        viewModelScope.launch {
            _workflowSyncStatus.value = WorkflowSyncStatus.Syncing
            tradingRepo.updateActiveSkills(currentUserId, skillIds, presetName)
                .onSuccess {
                    _workflowSyncStatus.value = WorkflowSyncStatus.Synced
                    _userBannerMessage.value = "Synced '$presetName' (${skillIds.size} skills) to dashboard"
                }
                .onFailure { e ->
                    _workflowSyncStatus.value = WorkflowSyncStatus.Synced
                    _userBannerMessage.value = e.localizedMessage ?: "Failed to apply preset"
                }
        }
    }

    fun setRiskProfile(profile: RiskProfile) {
        viewModelScope.launch {
            tradingRepo.updateRiskProfile(currentUserId, profile).onFailure { e ->
                _userBannerMessage.value = e.localizedMessage ?: "Failed to update risk profile"
            }
        }
    }

    fun runBossOrchestrator(
        ticker: MarketTicker,
        activeSkills: List<AgentSkill>,
        riskProfile: RiskProfile,
        directive: String
    ) {
        if (activeSkills.isEmpty()) {
            _aiState.value = AiOrchestrationState.Error("Select at least one SKILL.md module first.")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiOrchestrationState.Streaming(0, "Dispatching ${activeSkills.size} synced skills via Boss Orchestrator...")
            try {
                val synthesis = aiRepo.synthesizeTradingSignal(
                    ticker = ticker,
                    skills = activeSkills,
                    riskProfile = riskProfile,
                    userDirective = directive,
                    onStreamProgress = { chars ->
                        _aiState.value = AiOrchestrationState.Streaming(
                            charsReceived = chars,
                            stageLabel = "Synthesizing ${ticker.symbol} signal & AGENTS.md..."
                        )
                    }
                )
                _aiState.value = AiOrchestrationState.Ready(synthesis)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI orchestration timed out", e)
                _aiState.value = AiOrchestrationState.Error("Orchestration timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI orchestration failed", e)
                _aiState.value = AiOrchestrationState.Error(
                    e.localizedMessage ?: "Failed to synthesize trading signal."
                )
            }
        }
    }

    fun saveSynthesizedStrategy(synthesis: BotSignalSynthesis) {
        viewModelScope.launch {
            _isMutating.value = true
            tradingRepo.saveStrategy(currentUserId, synthesis)
                .onSuccess {
                    _userBannerMessage.value = "Saved '${synthesis.strategyName}' to cloud strategies."
                }
                .onFailure { e ->
                    _userBannerMessage.value = e.localizedMessage ?: "Failed to save strategy"
                }
            _isMutating.value = false
        }
    }

    fun executeFromSynthesis(
        synthesis: BotSignalSynthesis,
        ticker: MarketTicker,
        account: TradingAccount
    ) {
        val side = when (synthesis.signalAction) {
            SignalAction.SELL -> TradeSide.SELL
            else -> TradeSide.BUY
        }
        val notional = (account.cashBalanceUsd * (synthesis.positionSizePct / 100.0))
            .coerceIn(50.0, account.cashBalanceUsd)
        executeTrade(
            account = account,
            ticker = ticker,
            side = side,
            notionalUsd = notional,
            strategyName = synthesis.strategyName,
            skillIds = synthesis.skillIds
        )
    }

    fun executeTrade(
        account: TradingAccount,
        ticker: MarketTicker,
        side: TradeSide,
        notionalUsd: Double,
        strategyName: String,
        skillIds: List<String> = account.activeSkillIds
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            tradingRepo.executePaperTrade(
                userId = currentUserId,
                currentCashBalance = account.cashBalanceUsd,
                symbol = ticker.symbol,
                assetName = ticker.name,
                side = side,
                notionalUsd = notionalUsd,
                priceUsd = ticker.priceUsd,
                strategyName = strategyName,
                skillIds = skillIds.ifEmpty { AgentSkillCatalog.allSkills.take(3).map { it.id } }
            ).onSuccess {
                _userBannerMessage.value =
                    "${side.name} ${ticker.symbol} $${String.format(Locale.US, "%,.2f", notionalUsd)} filled at $${formatPrice(ticker.priceUsd)}"
            }.onFailure { e ->
                _userBannerMessage.value = e.localizedMessage ?: "Order execution failed"
            }
            _isMutating.value = false
        }
    }

    fun closeTrade(trade: PaperTrade, currentPriceUsd: Double, account: TradingAccount) {
        viewModelScope.launch {
            _isMutating.value = true
            tradingRepo.closePaperTrade(
                userId = currentUserId,
                trade = trade,
                currentPriceUsd = currentPriceUsd,
                currentCashBalance = account.cashBalanceUsd
            ).onSuccess {
                _userBannerMessage.value = "Closed ${trade.symbol} position at market."
            }.onFailure { e ->
                _userBannerMessage.value = e.localizedMessage ?: "Failed to close trade"
            }
            _isMutating.value = false
        }
    }

    fun updateStrategyStatus(strategyId: String, status: StrategyStatus) {
        viewModelScope.launch {
            tradingRepo.updateStrategyStatus(currentUserId, strategyId, status)
                .onFailure { e ->
                    _userBannerMessage.value = e.localizedMessage ?: "Failed to update strategy"
                }
        }
    }

    fun resetBalance() {
        viewModelScope.launch {
            tradingRepo.resetPaperBalance(currentUserId)
                .onSuccess {
                    _userBannerMessage.value = "Paper cash balance reset to $100,000.00"
                }
                .onFailure { e ->
                    _userBannerMessage.value = e.localizedMessage ?: "Failed to reset balance"
                }
        }
    }

    fun showBannerMessage(message: String) {
        _userBannerMessage.value = message
    }

    fun stageBossDirective(directive: String) {
        _pendingBossDirective.value = directive
    }

    fun clearPendingBossDirective() {
        _pendingBossDirective.value = null
    }

    fun saveEvtEdgeScan(evaluation: EvtContractEvaluation, sourceContract: String) {
        viewModelScope.launch {
            _isMutating.value = true
            tradingRepo.saveEvtScan(currentUserId, evaluation, sourceContract)
                .onSuccess {
                    _userBannerMessage.value = "Saved ${evaluation.symbol} EVT scan to Cloud Firestore"
                }
                .onFailure { e ->
                    _userBannerMessage.value = e.localizedMessage ?: "Failed to save EVT scan"
                }
            _isMutating.value = false
        }
    }

    fun runWikiQuery(query: String) {
        val currentPages = wikiPages.value
        val result = KarpathyWikiEngine.queryWiki(query, currentPages)
        _wikiQueryResult.value = result
        val detail = if (result.usedPages.isEmpty()) "No match (honest miss)" else "Used ${result.usedPages.size} page(s)"
        _localWikiLogs.value = listOf(
            WikiLogEntry("now", "QUERY", query.take(28), detail)
        ) + _localWikiLogs.value
        viewModelScope.launch {
            tradingRepo.appendWikiLog(currentUserId, "QUERY", query.take(40), detail)
        }
    }

    fun promoteWikiAnswer(result: WikiQueryResult) {
        if (!result.canPromoteToPage) return
        val slug = result.suggestedSlug
        val existing = wikiPages.value.any { it.slug == slug }
        if (existing) {
            _userBannerMessage.value = "Page [[$slug]] already exists in wiki/index.md"
            return
        }
        val citedRaw = result.usedPages.flatMap { it.citedRawFiles }.distinct().ifEmpty { listOf("raw/agent-skill-ecosystems.md") }
        val title = slug.replace('-', ' ').replaceFirstChar { it.uppercase() }
        val summary = "Promoted wiki synthesis citing ${result.usedPages.joinToString { "[[${it.slug}]]" }}"
        val linked = result.usedPages.map { it.slug }
        val newPage = WikiPage(
            slug = slug,
            title = title,
            oneLineSummary = summary,
            bodyMarkdown = result.answer,
            citedRawFiles = citedRaw,
            linkedSlugs = linked
        )
        _localWikiPages.value = listOf(newPage) + _localWikiPages.value
        _localWikiLogs.value = listOf(
            WikiLogEntry("now", "PROMOTE", "wiki/$slug.md", "Promoted query answer")
        ) + _localWikiLogs.value
        viewModelScope.launch {
            tradingRepo.upsertWikiPage(
                userId = currentUserId,
                slug = slug,
                title = title,
                oneLineSummary = summary,
                bodyMarkdown = result.answer,
                citedRawFiles = citedRaw,
                linkedSlugs = linked
            )
            tradingRepo.appendWikiLog(currentUserId, "PROMOTE", "wiki/$slug.md", "Promoted query answer")
        }
        _userBannerMessage.value = "Promoted [[$slug]] to wiki/index.md"
    }

    fun runWikiLint() {
        val currentPages = wikiPages.value
        val issues = KarpathyWikiEngine.lintWiki(currentPages)
        _wikiLintIssues.value = issues.ifEmpty {
            listOf(
                WikiLintIssue(
                    severity = "PASS",
                    pageSlug = "index",
                    description = "All ${currentPages.size} wiki pages cited raw/ sources with zero broken links or orphans."
                )
            )
        }
        val detail = "Report-only scan: ${issues.size} finding(s)"
        _localWikiLogs.value = listOf(
            WikiLogEntry("now", "LINT", "wiki/", detail)
        ) + _localWikiLogs.value
        viewModelScope.launch {
            tradingRepo.appendWikiLog(currentUserId, "LINT", "wiki/", detail)
        }
    }

    fun ingestNoteToWiki(rawFilename: String, rawBody: String) {
        val safeName = rawFilename.trim().let { if (it.startsWith("raw/")) it else "raw/$it" }
        viewModelScope.launch {
            _isWikiIngesting.value = true
            _wikiRawSources.value = listOf(
                WikiRawSource(
                    filename = safeName,
                    title = safeName.removePrefix("raw/"),
                    content = rawBody
                )
            ) + _wikiRawSources.value

            val currentPages = wikiPages.value
            try {
                val slugs = currentPages.map { it.slug }
                val (slug, titleAndSummary, markdownList) = aiRepo.ingestRawNoteToWiki(
                    rawFilename = safeName,
                    rawContent = rawBody,
                    existingSlugs = slugs
                )
                val parts = titleAndSummary.split("||", limit = 2)
                val title = parts.getOrNull(0).orEmpty().ifBlank { slug }
                val summary = parts.getOrNull(1).orEmpty().ifBlank { "Ingested from $safeName" }
                val body = markdownList.firstOrNull().orEmpty()
                val linked = slugs.take(2)
                val newPage = WikiPage(
                    slug = slug,
                    title = title,
                    oneLineSummary = summary,
                    bodyMarkdown = body,
                    citedRawFiles = listOf(safeName),
                    linkedSlugs = linked
                )
                _localWikiPages.value = listOf(newPage) + _localWikiPages.value.filterNot { it.slug == slug }
                _localWikiLogs.value = listOf(
                    WikiLogEntry("now", "INGEST", safeName, "Updated [[$slug]] & wiki/index.md")
                ) + _localWikiLogs.value
                tradingRepo.upsertWikiPage(
                    userId = currentUserId,
                    slug = slug,
                    title = title,
                    oneLineSummary = summary,
                    bodyMarkdown = body,
                    citedRawFiles = listOf(safeName),
                    linkedSlugs = linked
                )
                tradingRepo.appendWikiLog(currentUserId, "INGEST", safeName, "Updated [[$slug]] & wiki/index.md")
                _userBannerMessage.value = "Ingested $safeName -> [[$slug]]"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallbackSlug = safeName.removePrefix("raw/").substringBeforeLast(".")
                    .lowercase(Locale.US).replace(Regex("[^a-z0-9\\-]+"), "-").ifBlank { "raw-note" }
                val title = fallbackSlug.replace('-', ' ').replaceFirstChar { it.uppercase() }
                val summary = "Direct raw ingest from $safeName (${rawBody.take(72)}...)"
                val body = "# $fallbackSlug\n\n$rawBody\n\n**Source:** `$safeName`"
                val newPage = WikiPage(
                    slug = fallbackSlug,
                    title = title,
                    oneLineSummary = summary,
                    bodyMarkdown = body,
                    citedRawFiles = listOf(safeName),
                    linkedSlugs = emptyList()
                )
                _localWikiPages.value = listOf(newPage) + _localWikiPages.value.filterNot { it.slug == fallbackSlug }
                _localWikiLogs.value = listOf(
                    WikiLogEntry("now", "INGEST", safeName, "Indexed [[$fallbackSlug]] locally")
                ) + _localWikiLogs.value
                tradingRepo.upsertWikiPage(
                    userId = currentUserId,
                    slug = fallbackSlug,
                    title = title,
                    oneLineSummary = summary,
                    bodyMarkdown = body,
                    citedRawFiles = listOf(safeName),
                    linkedSlugs = emptyList()
                )
                tradingRepo.appendWikiLog(currentUserId, "INGEST", safeName, "Indexed [[$fallbackSlug]]")
                _userBannerMessage.value = "Saved $safeName -> [[$fallbackSlug]] (synced)"
            } finally {
                _isWikiIngesting.value = false
            }
        }
    }

    private fun formatPrice(price: Double): String =
        if (price >= 100.0) String.format(Locale.US, "%,.2f", price) else String.format(Locale.US, "%.4f", price)
}
