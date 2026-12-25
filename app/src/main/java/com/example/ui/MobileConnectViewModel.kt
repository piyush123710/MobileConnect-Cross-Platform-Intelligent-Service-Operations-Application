package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ApiEndpointEntity
import com.example.data.CategoryPassStat
import com.example.data.CustomerRecordEntity
import com.example.data.MobileConnectDatabase
import com.example.data.OperationsRepository
import com.example.data.PlatformCount
import com.example.data.ServiceTicketEntity
import com.example.data.SyncLogEntity
import com.example.data.ValidationScenarioEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String, val route: String) {
    OVERVIEW("Overview", "overview"),
    RECORDS("Records", "records"),
    APIS("APIs", "apis"),
    QA("QA Suite", "qa_suite"),
}

enum class RecordSubTab(val label: String) {
    CUSTOMERS("Customers"),
    TICKETS("Service Tickets"),
}

data class SeedingState(
    val isSeeding: Boolean = true,
    val progress: Float = 0.05f,
    val message: String = "Preparing MobileConnect operations vault...",
)

data class BatchRunState(
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val message: String = "",
)

data class OverviewSnapshot(
    val totalCustomers: Int = 0,
    val activeCustomers: Int = 0,
    val escalatedCustomers: Int = 0,
    val openTickets: Int = 0,
    val criticalTickets: Int = 0,
    val totalEndpoints: Int = 0,
    val healthyEndpoints: Int = 0,
    val avgLatencyMs: Int = 0,
    val totalScenarios: Int = 0,
    val passedScenarios: Int = 0,
    val warningScenarios: Int = 0,
    val failedScenarios: Int = 0,
)

data class CustomerFilterState(
    val query: String = "",
    val status: String = "All",
    val platform: String = "All",
    val limit: Int = 40,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MobileConnectViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MobileConnectDatabase.getInstance(application)
    private val repository = OperationsRepository(database)

    private val _selectedTab = MutableStateFlow(AppTab.OVERVIEW)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _recordSubTab = MutableStateFlow(RecordSubTab.CUSTOMERS)
    val recordSubTab: StateFlow<RecordSubTab> = _recordSubTab.asStateFlow()

    private val _darkThemeOverride = MutableStateFlow<Boolean?>(null)
    val darkThemeOverride: StateFlow<Boolean?> = _darkThemeOverride.asStateFlow()

    private val _seedingState = MutableStateFlow(SeedingState())
    val seedingState: StateFlow<SeedingState> = _seedingState.asStateFlow()

    private val _apiSyncState = MutableStateFlow(BatchRunState())
    val apiSyncState: StateFlow<BatchRunState> = _apiSyncState.asStateFlow()

    private val _qaRunState = MutableStateFlow(BatchRunState())
    val qaRunState: StateFlow<BatchRunState> = _qaRunState.asStateFlow()

    private val _runningEndpointId = MutableStateFlow<Long?>(null)
    val runningEndpointId: StateFlow<Long?> = _runningEndpointId.asStateFlow()

    private val _runningScenarioId = MutableStateFlow<Long?>(null)
    val runningScenarioId: StateFlow<Long?> = _runningScenarioId.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Filters
    private val _customerFilter = MutableStateFlow(CustomerFilterState())
    val customerFilter: StateFlow<CustomerFilterState> = _customerFilter.asStateFlow()

    private val _ticketQuery = MutableStateFlow("")
    val ticketQuery: StateFlow<String> = _ticketQuery.asStateFlow()

    private val _ticketStatusFilter = MutableStateFlow("All")
    val ticketStatusFilter: StateFlow<String> = _ticketStatusFilter.asStateFlow()

    private val _apiQuery = MutableStateFlow("")
    val apiQuery: StateFlow<String> = _apiQuery.asStateFlow()

    private val _apiGroupFilter = MutableStateFlow("All")
    val apiGroupFilter: StateFlow<String> = _apiGroupFilter.asStateFlow()

    private val _qaQuery = MutableStateFlow("")
    val qaQuery: StateFlow<String> = _qaQuery.asStateFlow()

    private val _qaCategoryFilter = MutableStateFlow("All")
    val qaCategoryFilter: StateFlow<String> = _qaCategoryFilter.asStateFlow()

    private val _qaPlatformFilter = MutableStateFlow("All")
    val qaPlatformFilter: StateFlow<String> = _qaPlatformFilter.asStateFlow()

    // Observed flows
    val overview: StateFlow<OverviewSnapshot> = combine(
        combine(
            repository.totalCustomerCount,
            repository.activeCustomerCount,
            repository.escalatedCustomerCount,
            repository.openTicketCount,
            repository.criticalTicketCount,
        ) { totalCust, activeCust, escalatedCust, openTix, critTix ->
            listOf(totalCust, activeCust, escalatedCust, openTix, critTix)
        },
        combine(
            repository.totalEndpointCount,
            repository.healthyEndpointCount,
            repository.averageApiLatency,
        ) { totalEp, healthyEp, avgLat ->
            Triple(totalEp, healthyEp, (avgLat ?: 0.0).toInt())
        },
        combine(
            repository.totalScenarioCount,
            repository.passedScenarioCount,
            repository.warningScenarioCount,
            repository.failedScenarioCount,
        ) { totalSc, passSc, warnSc, failSc ->
            listOf(totalSc, passSc, warnSc, failSc)
        },
    ) { cust, ep, qa ->
        OverviewSnapshot(
            totalCustomers = cust[0],
            activeCustomers = cust[1],
            escalatedCustomers = cust[2],
            openTickets = cust[3],
            criticalTickets = cust[4],
            totalEndpoints = ep.first,
            healthyEndpoints = ep.second,
            avgLatencyMs = ep.third,
            totalScenarios = qa[0],
            passedScenarios = qa[1],
            warningScenarios = qa[2],
            failedScenarios = qa[3],
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OverviewSnapshot())

    val platformBreakdown: StateFlow<List<PlatformCount>> = repository.platformBreakdown
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTickets: StateFlow<List<ServiceTicketEntity>> = repository.recentTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSyncLogs: StateFlow<List<SyncLogEntity>> = repository.recentSyncLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<CustomerRecordEntity>> = _customerFilter
        .flatMapLatest { f -> repository.observeCustomers(f.query, f.status, f.platform, f.limit) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchedCustomerCount: StateFlow<Int> = _customerFilter
        .flatMapLatest { f -> repository.observeFilteredCustomerCount(f.query, f.status, f.platform) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val tickets: StateFlow<List<ServiceTicketEntity>> = combine(_ticketQuery, _ticketStatusFilter) { q, s -> q to s }
        .flatMapLatest { (q, s) -> repository.observeTickets(q, s) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val endpoints: StateFlow<List<ApiEndpointEntity>> = repository.allEndpoints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredEndpoints: StateFlow<List<ApiEndpointEntity>> = combine(
        endpoints,
        _apiQuery,
        _apiGroupFilter,
    ) { list, query, group ->
        val q = query.trim().lowercase()
        list.filter { ep ->
            val matchesGroup = group == "All" || ep.serviceGroup == group || ep.method.equals(group, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                ep.name.lowercase().contains(q) ||
                ep.path.lowercase().contains(q) ||
                ep.javaWorkflow.lowercase().contains(q) ||
                ep.endpointCode.lowercase().contains(q)
            matchesGroup && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scenarios: StateFlow<List<ValidationScenarioEntity>> = repository.allScenarios
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scenarioCategoryStats: StateFlow<List<CategoryPassStat>> = repository.scenarioCategoryStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredScenarios: StateFlow<List<ValidationScenarioEntity>> = combine(
        scenarios,
        _qaQuery,
        _qaCategoryFilter,
        _qaPlatformFilter,
    ) { list, query, category, platform ->
        val q = query.trim().lowercase()
        list.filter { sc ->
            val matchesCat = category == "All" || sc.category == category
            val matchesPlat = platform == "All" || sc.targetPlatform == platform
            val matchesQuery = q.isEmpty() ||
                sc.title.lowercase().contains(q) ||
                sc.scenarioCode.lowercase().contains(q) ||
                sc.category.lowercase().contains(q) ||
                sc.targetPlatform.lowercase().contains(q)
            matchesCat && matchesPlat && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val throughputSeries: StateFlow<List<Float>> = combine(
        recentSyncLogs,
        overview,
    ) { logs, snap ->
        val base = listOf(1820f, 2140f, 1980f, 2390f, 2610f, 2480f, 2890f, 2720f, 3040f, 3260f)
        val liveBump = (logs.size * 18f) + (snap.healthyEndpoints * 12f)
        base.mapIndexed { idx, v -> v + (if (idx > 6) liveBump else liveBump * 0.25f) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(1820f, 2140f, 2390f, 2610f, 2890f, 3120f))

    init {
        initializeVault(forceReseed = false)
    }

    fun initializeVault(forceReseed: Boolean) {
        viewModelScope.launch {
            _seedingState.value = SeedingState(
                isSeeding = true,
                progress = 0.04f,
                message = if (forceReseed) "Re-indexing 15,000+ operations records..." else "Checking local SQLite vault...",
            )
            repository.ensureSeeded(forceReseed = forceReseed) { progress, message ->
                _seedingState.value = SeedingState(isSeeding = true, progress = progress, message = message)
            }
            _seedingState.value = SeedingState(isSeeding = false, progress = 1f, message = "Ready")
            if (forceReseed) {
                _messages.tryEmit("Vault reset: 15,000+ records, 24 APIs & 88 QA scenarios ready.")
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectRecordSubTab(subTab: RecordSubTab) {
        _recordSubTab.value = subTab
    }

    fun setDarkThemeOverride(dark: Boolean?) {
        _darkThemeOverride.value = dark
    }

    // Customer filters
    fun setCustomerQuery(query: String) {
        _customerFilter.value = _customerFilter.value.copy(query = query, limit = 40)
    }

    fun setCustomerStatus(status: String) {
        _customerFilter.value = _customerFilter.value.copy(status = status, limit = 40)
    }

    fun setCustomerPlatform(platform: String) {
        _customerFilter.value = _customerFilter.value.copy(platform = platform, limit = 40)
    }

    fun loadMoreCustomers() {
        _customerFilter.value = _customerFilter.value.copy(limit = _customerFilter.value.limit + 40)
    }

    // Ticket filters
    fun setTicketQuery(query: String) {
        _ticketQuery.value = query
    }

    fun setTicketStatus(status: String) {
        _ticketStatusFilter.value = status
    }

    // API filters
    fun setApiQuery(query: String) {
        _apiQuery.value = query
    }

    fun setApiGroup(group: String) {
        _apiGroupFilter.value = group
    }

    // QA filters
    fun setQaQuery(query: String) {
        _qaQuery.value = query
    }

    fun setQaCategory(category: String) {
        _qaCategoryFilter.value = category
    }

    fun setQaPlatform(platform: String) {
        _qaPlatformFilter.value = platform
    }

    // CRUD
    fun createCustomer(
        fullName: String,
        organization: String,
        email: String,
        phone: String,
        region: String,
        tier: String,
        platform: String,
    ) {
        viewModelScope.launch {
            val created = repository.addCustomer(fullName, organization, email, phone, region, tier, platform)
            _messages.tryEmit("Added customer ${created.recordCode}")
        }
    }

    fun updateCustomer(record: CustomerRecordEntity) {
        viewModelScope.launch {
            repository.updateCustomer(record)
            _messages.tryEmit("Saved changes to ${record.recordCode}")
        }
    }

    fun deleteCustomer(record: CustomerRecordEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(record)
            _messages.tryEmit("Archived ${record.recordCode}")
        }
    }

    fun createTicket(
        customerCode: String,
        customerName: String,
        title: String,
        category: String,
        priority: String,
        assignee: String,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.addTicket(customerCode, customerName, title, category, priority, assignee, notes)
            _messages.tryEmit("Created service ticket for $customerName")
        }
    }

    fun updateTicketStatus(ticket: ServiceTicketEntity, status: String) {
        viewModelScope.launch {
            repository.updateTicketStatus(ticket, status)
            _messages.tryEmit("${ticket.ticketCode} → $status")
        }
    }

    fun deleteTicket(ticket: ServiceTicketEntity) {
        viewModelScope.launch {
            repository.deleteTicket(ticket)
            _messages.tryEmit("Deleted ${ticket.ticketCode}")
        }
    }

    // API Execution
    fun runEndpointTest(endpoint: ApiEndpointEntity, onComplete: (ApiEndpointEntity) -> Unit = {}) {
        if (_runningEndpointId.value != null) return
        viewModelScope.launch {
            _runningEndpointId.value = endpoint.id
            val updated = repository.executeEndpointTest(endpoint)
            _runningEndpointId.value = null
            onComplete(updated)
            _messages.tryEmit("200 OK • ${updated.endpointCode} (${updated.latencyMs}ms)")
        }
    }

    fun syncAllApis() {
        if (_apiSyncState.value.isRunning) return
        viewModelScope.launch {
            _apiSyncState.value = BatchRunState(isRunning = true, progress = 0.02f, message = "Starting Java REST sync...")
            val count = repository.syncAllEndpoints { progress, msg ->
                _apiSyncState.value = BatchRunState(isRunning = true, progress = progress, message = msg)
            }
            _apiSyncState.value = BatchRunState(isRunning = false, progress = 1f, message = "")
            _messages.tryEmit("All $count REST workflows synced cleanly")
        }
    }

    // QA Execution
    fun runSingleScenario(scenario: ValidationScenarioEntity, onComplete: (ValidationScenarioEntity) -> Unit = {}) {
        if (_runningScenarioId.value != null) return
        viewModelScope.launch {
            _runningScenarioId.value = scenario.id
            val updated = repository.runScenario(scenario)
            _runningScenarioId.value = null
            onComplete(updated)
            _messages.tryEmit("${updated.scenarioCode}: ${updated.status} (${updated.durationMs}ms)")
        }
    }

    fun runFullQaSuite() {
        if (_qaRunState.value.isRunning) return
        viewModelScope.launch {
            _qaRunState.value = BatchRunState(isRunning = true, progress = 0.02f, message = "Bootstrapping 88 validation scenarios...")
            val (passed, total) = repository.runFullValidationSuite { progress, msg ->
                _qaRunState.value = BatchRunState(isRunning = true, progress = progress, message = msg)
            }
            _qaRunState.value = BatchRunState(isRunning = false, progress = 1f, message = "")
            _messages.tryEmit("Suite complete: $passed / $total passed")
        }
    }
}
