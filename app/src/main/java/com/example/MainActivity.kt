package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CandlestickChart
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.core.configureAppCheck
import com.example.data.ai.AiOrchestratorRepository
import com.example.data.firestore.TradingRepository
import com.example.data.model.RiskProfile
import com.example.data.model.TradingAccount
import com.example.data.model.WorkflowSyncStatus
import com.example.data.network.MarketRepository
import com.example.data.security.AegisSecurityGrid
import com.example.data.skills.AgentSkillCatalog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BossOrchestratorScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.screens.SkillBrowseMode
import com.example.ui.screens.SkillMixerScreen
import com.example.ui.screens.TerminalScreen
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SupersonicBotTheme
import com.example.ui.theme.SupersonicMint
import com.example.ui.viewmodel.StreamUiState
import com.example.ui.viewmodel.TradingViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before rendering UI or creating ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            SupersonicBotTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

private enum class BotTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TERMINAL(
        route = "terminal",
        labelRes = R.string.nav_terminal,
        selectedIcon = Icons.Rounded.CandlestickChart,
        unselectedIcon = Icons.Outlined.CandlestickChart
    ),
    SKILLS(
        route = "skills",
        labelRes = R.string.nav_skills,
        selectedIcon = Icons.Rounded.Hub,
        unselectedIcon = Icons.Outlined.Hub
    ),
    ORCHESTRATOR(
        route = "boss_ai",
        labelRes = R.string.nav_orchestrator,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    PORTFOLIO(
        route = "portfolio",
        labelRes = R.string.nav_ledger,
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    )
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        key(uid) {
            SupersonicBotShell(
                currentUserId = uid,
                displayName = user.displayName ?: user.email?.substringBefore("@"),
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun SupersonicBotShell(
    currentUserId: String,
    displayName: String?,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val tradingViewModel: TradingViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TradingViewModel(
                    tradingRepo = TradingRepository(db),
                    marketRepo = MarketRepository(),
                    aiRepo = AiOrchestratorRepository(),
                    currentUserId = currentUserId,
                    displayName = displayName
                )
            }
        }
    )

    val accountState by tradingViewModel.accountState.collectAsStateWithLifecycle()
    val marketState by tradingViewModel.marketState.collectAsStateWithLifecycle()
    val selectedSymbol by tradingViewModel.selectedSymbol.collectAsStateWithLifecycle()
    val aiState by tradingViewModel.aiState.collectAsStateWithLifecycle()
    val consensusResult by tradingViewModel.consensusResult.collectAsStateWithLifecycle()
    val strategiesState by tradingViewModel.strategiesState.collectAsStateWithLifecycle()
    val tradesState by tradingViewModel.tradesState.collectAsStateWithLifecycle()
    val payoutsState by tradingViewModel.payoutsState.collectAsStateWithLifecycle()
    val aegisStrictMode by tradingViewModel.aegisStrictMode.collectAsStateWithLifecycle()
    val aegisAuditEvents by tradingViewModel.aegisAuditEvents.collectAsStateWithLifecycle()
    val workflowSyncStatus by tradingViewModel.workflowSyncStatus.collectAsStateWithLifecycle()
    val bannerMessage by tradingViewModel.userBannerMessage.collectAsStateWithLifecycle()
    val isMutating by tradingViewModel.isMutating.collectAsStateWithLifecycle()
    val pendingBossDirective by tradingViewModel.pendingBossDirective.collectAsStateWithLifecycle()
    val wikiRawSources by tradingViewModel.wikiRawSources.collectAsStateWithLifecycle()
    val wikiPages by tradingViewModel.wikiPages.collectAsStateWithLifecycle()
    val wikiLogs by tradingViewModel.wikiLogs.collectAsStateWithLifecycle()
    val wikiQueryResult by tradingViewModel.wikiQueryResult.collectAsStateWithLifecycle()
    val wikiLintIssues by tradingViewModel.wikiLintIssues.collectAsStateWithLifecycle()
    val isWikiIngesting by tradingViewModel.isWikiIngesting.collectAsStateWithLifecycle()
    val connectorStatuses by tradingViewModel.connectorStatuses.collectAsStateWithLifecycle()
    val polymarketContracts by tradingViewModel.polymarketContracts.collectAsStateWithLifecycle()
    val hyperliquidPerps by tradingViewModel.hyperliquidPerps.collectAsStateWithLifecycle()
    val evtScans by tradingViewModel.evtScansState.collectAsStateWithLifecycle()
    val repoDetailsMap by tradingViewModel.repoDetailsMap.collectAsStateWithLifecycle()
    val isFetchingRepoDetails by tradingViewModel.isFetchingRepoDetails.collectAsStateWithLifecycle()
    val blockworksAssets by tradingViewModel.blockworksAssets.collectAsStateWithLifecycle()
    val blockworksBriefs by tradingViewModel.blockworksBriefs.collectAsStateWithLifecycle()
    val isFetchingBlockworks by tradingViewModel.isFetchingBlockworks.collectAsStateWithLifecycle()

    var currentTabName by rememberSaveable { mutableStateOf(BotTab.TERMINAL.name) }
    var pendingSkillsBrowseMode by remember { mutableStateOf(SkillBrowseMode.SKILLS) }
    val currentTab = remember(currentTabName) {
        BotTab.entries.firstOrNull { it.name == currentTabName } ?: BotTab.TERMINAL
    }

    if (currentTab != BotTab.TERMINAL) {
        BackHandler {
            currentTabName = BotTab.TERMINAL.name
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            tradingViewModel.clearBannerMessage()
        }
    }

    val fallbackAccount = remember(currentUserId, displayName) {
        TradingAccount(
            userId = currentUserId,
            displayName = displayName ?: "Quant Trader"
        )
    }

    val hasPendingSync = workflowSyncStatus is WorkflowSyncStatus.PendingChanges

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianVoid,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Surface(
                    color = SlateSurface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                        Surface(
                            color = DeepCyanContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "PAPER LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = SupersonicMint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SlateSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        BotTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTabName = tab.name },
                                icon = {
                                    if (tab == BotTab.SKILLS && hasPendingSync) {
                                        BadgedBox(
                                            badge = { Badge(containerColor = SolarAmber) }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = DeepCyanContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SlateSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        BotTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTabName = tab.name },
                                icon = {
                                    if (tab == BotTab.SKILLS && hasPendingSync) {
                                        BadgedBox(
                                            badge = { Badge(containerColor = SolarAmber) }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = DeepCyanContainer
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 860.dp).fillMaxSize()) {
                        when (val accState = accountState) {
                            StreamUiState.Loading -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(color = ElectricCyan)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Syncing cloud trading profile...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            is StreamUiState.Error -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Cloud Sync Error",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = accState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            signOut(credentialManager, scope)
                                        }
                                    ) {
                                        Text("Sign Out & Retry")
                                    }
                                }
                            }

                            is StreamUiState.Success -> {
                                val account = accState.data ?: fallbackAccount
                                val trades = (tradesState as? StreamUiState.Success)?.data.orEmpty()

                                when (currentTab) {
                                    BotTab.TERMINAL -> TerminalScreen(
                                        account = account,
                                        marketState = marketState,
                                        selectedSymbol = selectedSymbol,
                                        openTrades = trades,
                                        workflowSyncStatus = workflowSyncStatus,
                                        isMutating = isMutating,
                                        onSelectTicker = tradingViewModel::selectTicker,
                                        onRefreshMarkets = tradingViewModel::refreshMarkets,
                                        onSetRiskProfile = tradingViewModel::setRiskProfile,
                                        onExecuteOrder = { ticker, side, notional ->
                                            tradingViewModel.executeTrade(
                                                account = account,
                                                ticker = ticker,
                                                side = side,
                                                notionalUsd = notional,
                                                strategyName = account.activeBotName
                                            )
                                        },
                                        onSyncPendingWorkflow = { tradingViewModel.syncWorkflowToDashboard() },
                                        onOpenBossAi = { currentTabName = BotTab.ORCHESTRATOR.name },
                                        onOpenSkillMixer = { currentTabName = BotTab.SKILLS.name },
                                        onOpenBlockworks = {
                                            pendingSkillsBrowseMode = SkillBrowseMode.BLOCKWORKS
                                            currentTabName = BotTab.SKILLS.name
                                        },
                                        onSendEvtToBoss = { directive ->
                                            tradingViewModel.stageBossDirective(directive)
                                            currentTabName = BotTab.ORCHESTRATOR.name
                                        },
                                        connectorStatuses = connectorStatuses,
                                        polymarketContracts = polymarketContracts,
                                        hyperliquidPerps = hyperliquidPerps,
                                        blockworksAssets = blockworksAssets,
                                        blockworksBriefs = blockworksBriefs,
                                        evtScans = evtScans,
                                        onSaveEvtScan = tradingViewModel::saveEvtEdgeScan
                                    )

                                    BotTab.SKILLS -> SkillMixerScreen(
                                        syncedSkillIds = account.activeSkillIds,
                                        activeBotName = account.activeBotName,
                                        workflowSyncStatus = workflowSyncStatus,
                                        onToggleSkill = { skillId ->
                                            tradingViewModel.toggleStagedSkill(skillId, account.activeSkillIds)
                                        },
                                        onToggleRepoBundle = { repoId ->
                                            tradingViewModel.stageRepoBundle(repoId, account.activeSkillIds)
                                        },
                                        onApplyPreset = tradingViewModel::applySkillPreset,
                                        onSyncWorkflow = { tradingViewModel.syncWorkflowToDashboard() },
                                        onDiscardChanges = tradingViewModel::discardStagedChanges,
                                        repoDetailsMap = repoDetailsMap,
                                        isFetchingRepoDetails = isFetchingRepoDetails,
                                        onRefreshRepoDetails = { tradingViewModel.refreshSkillRepositories(force = true) },
                                        onFetchSkillRepoManifest = tradingViewModel::fetchSkillRepoManifest,
                                        blockworksAssets = blockworksAssets,
                                        blockworksBriefs = blockworksBriefs,
                                        isFetchingBlockworks = isFetchingBlockworks,
                                        onRefreshBlockworks = { tradingViewModel.refreshBlockworksAssets(force = true) },
                                        onSendDirectiveToBoss = { directive ->
                                            tradingViewModel.stageBossDirective(directive)
                                            currentTabName = BotTab.ORCHESTRATOR.name
                                        },
                                        initialBrowseMode = pendingSkillsBrowseMode,
                                        onBrowseModeConsumed = { pendingSkillsBrowseMode = SkillBrowseMode.SKILLS },
                                        wikiRawSources = wikiRawSources,
                                        wikiPages = wikiPages,
                                        wikiLogs = wikiLogs,
                                        wikiQueryResult = wikiQueryResult,
                                        wikiLintIssues = wikiLintIssues,
                                        isWikiIngesting = isWikiIngesting,
                                        onIngestWikiNote = tradingViewModel::ingestNoteToWiki,
                                        onRunWikiQuery = tradingViewModel::runWikiQuery,
                                        onPromoteWikiQuery = tradingViewModel::promoteWikiAnswer,
                                        onRunWikiLint = tradingViewModel::runWikiLint,
                                        onShowMessage = tradingViewModel::showBannerMessage
                                    )

                                    BotTab.ORCHESTRATOR -> BossOrchestratorScreen(
                                        account = account,
                                        marketState = marketState,
                                        selectedSymbol = selectedSymbol,
                                        aiState = aiState,
                                        strategiesState = strategiesState,
                                        isMutating = isMutating,
                                        onSelectTicker = tradingViewModel::selectTicker,
                                        onRunOrchestrator = { ticker, directive ->
                                            val skills = AgentSkillCatalog.skillsByIds(account.activeSkillIds)
                                            tradingViewModel.runBossOrchestrator(
                                                ticker = ticker,
                                                activeSkills = skills,
                                                riskProfile = RiskProfile.fromRaw(account.riskProfile),
                                                directive = directive
                                            )
                                        },
                                        onExecuteSynthesis = { syn, ticker ->
                                            tradingViewModel.executeFromSynthesis(syn, ticker, account)
                                        },
                                        onSaveSynthesis = tradingViewModel::saveSynthesizedStrategy,
                                        onUpdateStrategyStatus = tradingViewModel::updateStrategyStatus,
                                        onOpenSkillMixer = { currentTabName = BotTab.SKILLS.name },
                                        consensusResult = consensusResult,
                                        aegisStrictMode = aegisStrictMode,
                                        aegisAuditEvents = aegisAuditEvents,
                                        onShowMessage = tradingViewModel::showBannerMessage,
                                        pendingDirective = pendingBossDirective,
                                        onConsumePendingDirective = tradingViewModel::clearPendingBossDirective
                                    )

                                    BotTab.PORTFOLIO -> PortfolioScreen(
                                        account = account,
                                        userEmail = userEmail,
                                        marketState = marketState,
                                        tradesState = tradesState,
                                        payoutsState = payoutsState,
                                        aegisStrictMode = aegisStrictMode,
                                        aegisAuditEvents = aegisAuditEvents,
                                        aegisRepoDetails = repoDetailsMap[AegisSecurityGrid.AEGIS_REPO_PATH],
                                        isMutating = isMutating,
                                        onCloseTrade = { trade, markPrice ->
                                            tradingViewModel.closeTrade(trade, markPrice, account)
                                        },
                                        onSubmitCoinbasePayout = { walletAddress, network, amountUsd ->
                                            tradingViewModel.submitCoinbasePayout(
                                                walletAddress = walletAddress,
                                                network = network,
                                                amountUsd = amountUsd,
                                                account = account
                                            )
                                        },
                                        onUpdateAccountProfile = tradingViewModel::updateAccountProfile,
                                        onToggleAegisStrictMode = tradingViewModel::toggleAegisStrictMode,
                                        onRunAegisAudit = { tradingViewModel.runAegisSecurityAudit(account) },
                                        onShowMessage = tradingViewModel::showBannerMessage,
                                        onResetBalance = tradingViewModel::resetBalance,
                                        onSignOut = {
                                            signOut(credentialManager, scope)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
