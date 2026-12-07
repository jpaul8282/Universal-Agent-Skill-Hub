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

    private val _marketState = MutableStateFlow<MarketFeedState>(MarketFeedState.Loading)
    val marketState: StateFlow<MarketFeedState> = _marketState.asStateFlow()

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
            val result = marketRepo.fetchLiveTickers()
            result.onSuccess { tickers ->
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
                    "${side.name} ${ticker.symbol} $${String.format("%,.2f", notionalUsd)} filled at $${formatPrice(ticker.priceUsd)}"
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

    private fun formatPrice(price: Double): String =
        if (price >= 100.0) String.format("%,.2f", price) else String.format("%.4f", price)
}
