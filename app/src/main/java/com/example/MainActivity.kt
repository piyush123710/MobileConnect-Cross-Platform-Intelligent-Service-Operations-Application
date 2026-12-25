package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Api
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ApiEndpointEntity
import com.example.data.CustomerRecordEntity
import com.example.data.ServiceTicketEntity
import com.example.data.ValidationScenarioEntity
import com.example.ui.AppTab
import com.example.ui.MobileConnectViewModel
import com.example.ui.SeedingState
import com.example.ui.screens.ApisScreen
import com.example.ui.screens.CreateCustomerDialog
import com.example.ui.screens.CreateTicketDialog
import com.example.ui.screens.CustomerDetailSheet
import com.example.ui.screens.EndpointInspectorSheet
import com.example.ui.screens.OperatorProfileSheet
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.QaSuiteScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.screens.ScenarioDetailSheet
import com.example.ui.screens.ScreenCatalogSheet
import com.example.ui.screens.TicketDetailSheet
import com.example.ui.theme.MobileConnectTheme
import com.example.ui.theme.MonoMetricStyle

class MainActivity : ComponentActivity() {

    private val viewModel: MobileConnectViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkOverride by viewModel.darkThemeOverride.collectAsStateWithLifecycle()
            val isDark = darkOverride ?: isSystemInDarkTheme()
            MobileConnectTheme(darkTheme = isDark) {
                MobileConnectApp(
                    viewModel = viewModel,
                    isDarkTheme = isDark,
                )
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navItems = listOf(
    NavItemSpec(AppTab.OVERVIEW, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavItemSpec(AppTab.RECORDS, Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy),
    NavItemSpec(AppTab.APIS, Icons.Filled.Api, Icons.Outlined.Api),
    NavItemSpec(AppTab.QA, Icons.Filled.VerifiedUser, Icons.Outlined.VerifiedUser),
)

@Composable
private fun MobileConnectApp(
    viewModel: MobileConnectViewModel,
    isDarkTheme: Boolean,
) {
    val seedingState by viewModel.seedingState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val recordSubTab by viewModel.recordSubTab.collectAsStateWithLifecycle()
    val overview by viewModel.overview.collectAsStateWithLifecycle()
    val platformBreakdown by viewModel.platformBreakdown.collectAsStateWithLifecycle()
    val recentTickets by viewModel.recentTickets.collectAsStateWithLifecycle()
    val recentSyncLogs by viewModel.recentSyncLogs.collectAsStateWithLifecycle()
    val throughputSeries by viewModel.throughputSeries.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val matchedCustomerCount by viewModel.matchedCustomerCount.collectAsStateWithLifecycle()
    val customerFilter by viewModel.customerFilter.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val ticketQuery by viewModel.ticketQuery.collectAsStateWithLifecycle()
    val ticketStatusFilter by viewModel.ticketStatusFilter.collectAsStateWithLifecycle()
    val filteredEndpoints by viewModel.filteredEndpoints.collectAsStateWithLifecycle()
    val apiQuery by viewModel.apiQuery.collectAsStateWithLifecycle()
    val apiGroupFilter by viewModel.apiGroupFilter.collectAsStateWithLifecycle()
    val apiSyncState by viewModel.apiSyncState.collectAsStateWithLifecycle()
    val runningEndpointId by viewModel.runningEndpointId.collectAsStateWithLifecycle()
    val filteredScenarios by viewModel.filteredScenarios.collectAsStateWithLifecycle()
    val categoryStats by viewModel.scenarioCategoryStats.collectAsStateWithLifecycle()
    val qaQuery by viewModel.qaQuery.collectAsStateWithLifecycle()
    val qaCategoryFilter by viewModel.qaCategoryFilter.collectAsStateWithLifecycle()
    val qaPlatformFilter by viewModel.qaPlatformFilter.collectAsStateWithLifecycle()
    val qaRunState by viewModel.qaRunState.collectAsStateWithLifecycle()
    val runningScenarioId by viewModel.runningScenarioId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back from secondary tabs returns to Overview
    BackHandler(enabled = selectedTab != AppTab.OVERVIEW) {
        viewModel.selectTab(AppTab.OVERVIEW)
    }

    // Modal sheets & dialogs state
    var selectedCustomer by remember { mutableStateOf<CustomerRecordEntity?>(null) }
    var selectedTicket by remember { mutableStateOf<ServiceTicketEntity?>(null) }
    var selectedEndpoint by remember { mutableStateOf<ApiEndpointEntity?>(null) }
    var selectedScenario by remember { mutableStateOf<ValidationScenarioEntity?>(null) }
    var showCreateCustomer by remember { mutableStateOf(false) }
    var showCreateTicket by remember { mutableStateOf(false) }
    var prefillTicketCustomer by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showScreenCatalog by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }

    if (seedingState.isSeeding) {
        SeedingOverlay(seedingState = seedingState)
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label,
                                    )
                                },
                                label = { Text(item.tab.label) },
                                modifier = Modifier.testTag("nav_${item.tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label,
                                    )
                                },
                                label = { Text(item.tab.label) },
                                modifier = Modifier.testTag("rail_${item.tab.route}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 920.dp),
                    ) {
                        when (selectedTab) {
                            AppTab.OVERVIEW -> OverviewScreen(
                                overview = overview,
                                platformBreakdown = platformBreakdown,
                                recentTickets = recentTickets,
                                recentSyncLogs = recentSyncLogs,
                                throughputSeries = throughputSeries,
                                apiSyncState = apiSyncState,
                                onNavigateTab = { viewModel.selectTab(it) },
                                onSyncAllApis = { viewModel.syncAllApis() },
                                onOpenScreenCatalog = { showScreenCatalog = true },
                                onOpenProfileSheet = { showProfileSheet = true },
                                onTicketClick = { selectedTicket = it },
                            )

                            AppTab.RECORDS -> RecordsScreen(
                                subTab = recordSubTab,
                                customers = customers,
                                matchedCustomerCount = matchedCustomerCount,
                                customerFilter = customerFilter,
                                tickets = tickets,
                                ticketQuery = ticketQuery,
                                ticketStatusFilter = ticketStatusFilter,
                                onSelectSubTab = { viewModel.selectRecordSubTab(it) },
                                onCustomerQueryChange = { viewModel.setCustomerQuery(it) },
                                onCustomerStatusChange = { viewModel.setCustomerStatus(it) },
                                onCustomerPlatformChange = { viewModel.setCustomerPlatform(it) },
                                onLoadMoreCustomers = { viewModel.loadMoreCustomers() },
                                onTicketQueryChange = { viewModel.setTicketQuery(it) },
                                onTicketStatusChange = { viewModel.setTicketStatus(it) },
                                onCustomerClick = { selectedCustomer = it },
                                onTicketClick = { selectedTicket = it },
                                onCreateCustomer = { showCreateCustomer = true },
                                onCreateTicket = {
                                    prefillTicketCustomer = null
                                    showCreateTicket = true
                                },
                            )

                            AppTab.APIS -> ApisScreen(
                                overview = overview,
                                endpoints = filteredEndpoints,
                                apiQuery = apiQuery,
                                apiGroupFilter = apiGroupFilter,
                                apiSyncState = apiSyncState,
                                runningEndpointId = runningEndpointId,
                                onQueryChange = { viewModel.setApiQuery(it) },
                                onGroupChange = { viewModel.setApiGroup(it) },
                                onSyncAll = { viewModel.syncAllApis() },
                                onEndpointClick = { selectedEndpoint = it },
                                onQuickTestEndpoint = { ep -> viewModel.runEndpointTest(ep) },
                            )

                            AppTab.QA -> QaSuiteScreen(
                                overview = overview,
                                scenarios = filteredScenarios,
                                categoryStats = categoryStats,
                                qaQuery = qaQuery,
                                qaCategoryFilter = qaCategoryFilter,
                                qaPlatformFilter = qaPlatformFilter,
                                qaRunState = qaRunState,
                                runningScenarioId = runningScenarioId,
                                onQueryChange = { viewModel.setQaQuery(it) },
                                onCategoryChange = { viewModel.setQaCategory(it) },
                                onPlatformChange = { viewModel.setQaPlatform(it) },
                                onRunFullSuite = { viewModel.runFullQaSuite() },
                                onScenarioClick = { selectedScenario = it },
                                onRunSingleScenario = { sc -> viewModel.runSingleScenario(sc) },
                            )
                        }
                    }
                }
            }
        }
    }

    // Active Sheets & Dialogs
    selectedCustomer?.let { customer ->
        CustomerDetailSheet(
            customer = customer,
            onDismiss = { selectedCustomer = null },
            onSave = { viewModel.updateCustomer(it) },
            onDelete = { viewModel.deleteCustomer(it) },
            onOpenTicketForCustomer = { c ->
                selectedCustomer = null
                prefillTicketCustomer = c.recordCode to c.fullName
                showCreateTicket = true
            },
        )
    }

    selectedTicket?.let { ticket ->
        TicketDetailSheet(
            ticket = ticket,
            onDismiss = { selectedTicket = null },
            onUpdateStatus = { t, st -> viewModel.updateTicketStatus(t, st) },
            onDelete = { viewModel.deleteTicket(it) },
        )
    }

    selectedEndpoint?.let { ep ->
        EndpointInspectorSheet(
            endpoint = ep,
            isRunning = runningEndpointId == ep.id,
            onDismiss = { selectedEndpoint = null },
            onRunTest = { target ->
                viewModel.runEndpointTest(target) { updated ->
                    selectedEndpoint = updated
                }
            },
        )
    }

    selectedScenario?.let { sc ->
        ScenarioDetailSheet(
            scenario = sc,
            isRunning = runningScenarioId == sc.id,
            onDismiss = { selectedScenario = null },
            onRunScenario = { target ->
                viewModel.runSingleScenario(target) { updated ->
                    selectedScenario = updated
                }
            },
        )
    }

    if (showScreenCatalog) {
        ScreenCatalogSheet(onDismiss = { showScreenCatalog = false })
    }

    if (showProfileSheet) {
        OperatorProfileSheet(
            overview = overview,
            isDarkTheme = isDarkTheme,
            onToggleTheme = { viewModel.setDarkThemeOverride(it) },
            onResetVault = { viewModel.initializeVault(forceReseed = true) },
            onOpenCatalog = { showScreenCatalog = true },
            onDismiss = { showProfileSheet = false },
        )
    }

    if (showCreateCustomer) {
        CreateCustomerDialog(
            onDismiss = { showCreateCustomer = false },
            onCreate = { n, o, e, p, r, t, pl ->
                viewModel.createCustomer(n, o, e, p, r, t, pl)
            },
        )
    }

    if (showCreateTicket) {
        CreateTicketDialog(
            initialCustomerCode = prefillTicketCustomer?.first ?: "",
            initialCustomerName = prefillTicketCustomer?.second ?: "",
            onDismiss = { showCreateTicket = false },
            onCreate = { code, name, title, cat, pri, assignee, notes ->
                viewModel.createTicket(code, name, title, cat, pri, assignee, notes)
            },
        )
    }
}

@Composable
private fun SeedingOverlay(seedingState: SeedingState) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Api,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.seeding_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.seeding_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            LinearProgressIndicator(
                progress = { seedingState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = seedingState.message,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${(seedingState.progress * 100).toInt()}%",
                    style = MonoMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
