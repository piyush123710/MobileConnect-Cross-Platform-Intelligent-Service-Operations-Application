package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.Locale
import kotlin.random.Random

class OperationsRepository(private val database: MobileConnectDatabase) {

    private val customerDao = database.customerRecordDao()
    private val ticketDao = database.serviceTicketDao()
    private val apiDao = database.apiEndpointDao()
    private val scenarioDao = database.validationScenarioDao()
    private val syncLogDao = database.syncLogDao()

    val totalCustomerCount: Flow<Int> = customerDao.observeTotalCount()
    val activeCustomerCount: Flow<Int> = customerDao.observeActiveCount()
    val escalatedCustomerCount: Flow<Int> = customerDao.observeEscalatedCount()
    val platformBreakdown: Flow<List<PlatformCount>> = customerDao.observePlatformBreakdown()

    val totalTicketCount: Flow<Int> = ticketDao.observeTotalCount()
    val openTicketCount: Flow<Int> = ticketDao.observeOpenCount()
    val criticalTicketCount: Flow<Int> = ticketDao.observeCriticalCount()
    val recentTickets: Flow<List<ServiceTicketEntity>> = ticketDao.observeRecent(limit = 5)

    val allEndpoints: Flow<List<ApiEndpointEntity>> = apiDao.observeAll()
    val totalEndpointCount: Flow<Int> = apiDao.observeTotalCount()
    val healthyEndpointCount: Flow<Int> = apiDao.observeHealthyCount()
    val averageApiLatency: Flow<Double?> = apiDao.observeAverageLatency()

    val allScenarios: Flow<List<ValidationScenarioEntity>> = scenarioDao.observeAll()
    val totalScenarioCount: Flow<Int> = scenarioDao.observeTotalCount()
    val passedScenarioCount: Flow<Int> = scenarioDao.observePassedCount()
    val warningScenarioCount: Flow<Int> = scenarioDao.observeWarningCount()
    val failedScenarioCount: Flow<Int> = scenarioDao.observeFailedCount()
    val scenarioCategoryStats: Flow<List<CategoryPassStat>> = scenarioDao.observeCategoryStats()

    val recentSyncLogs: Flow<List<SyncLogEntity>> = syncLogDao.observeRecent(limit = 16)

    fun observeCustomers(
        query: String,
        statusFilter: String,
        platformFilter: String,
        limit: Int,
    ): Flow<List<CustomerRecordEntity>> = customerDao.observeFiltered(query, statusFilter, platformFilter, limit)

    fun observeFilteredCustomerCount(
        query: String,
        statusFilter: String,
        platformFilter: String,
    ): Flow<Int> = customerDao.observeFilteredCount(query, statusFilter, platformFilter)

    fun observeTickets(query: String, statusFilter: String): Flow<List<ServiceTicketEntity>> =
        ticketDao.observeFiltered(query, statusFilter)

    suspend fun ensureSeeded(
        forceReseed: Boolean = false,
        onProgress: (Float, String) -> Unit = { _, _ -> },
    ) {
        DatabaseSeeder.ensureSeeded(database, forceReseed, onProgress)
    }

    suspend fun addCustomer(
        fullName: String,
        organization: String,
        email: String,
        phone: String,
        region: String,
        tier: String,
        platform: String,
    ): CustomerRecordEntity {
        val now = System.currentTimeMillis()
        val count = customerDao.getTotalCount()
        val code = String.format(Locale.US, "MC-%05d", 10001 + count + Random.nextInt(1, 50))
        val entity = CustomerRecordEntity(
            recordCode = code,
            fullName = fullName.trim(),
            organization = organization.trim(),
            email = email.trim(),
            phone = phone.trim().ifBlank { "+1 (415) 555-0192" },
            region = region,
            tier = tier,
            platform = platform,
            status = "Active",
            activeServices = if (tier == "Enterprise") 8 else 3,
            slaScore = 99.6,
            lastSyncedAt = now,
            updatedAt = now,
        )
        val newId = customerDao.insert(entity)
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = now,
                endpointPath = "/api/v2/customers/upsert",
                method = "POST",
                statusCode = 201,
                latencyMs = 44 + Random.nextInt(28),
                recordsSynced = 1,
                summary = "Created customer $code (${entity.fullName})",
            )
        )
        return entity.copy(id = newId)
    }

    suspend fun updateCustomer(record: CustomerRecordEntity) {
        val now = System.currentTimeMillis()
        customerDao.update(record.copy(updatedAt = now, lastSyncedAt = now))
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = now,
                endpointPath = "/api/v2/customers/${record.recordCode}/tier",
                method = "PATCH",
                statusCode = 200,
                latencyMs = 38 + Random.nextInt(24),
                recordsSynced = 1,
                summary = "Updated ${record.recordCode} → ${record.status}, ${record.tier}",
            )
        )
    }

    suspend fun deleteCustomer(record: CustomerRecordEntity) {
        val now = System.currentTimeMillis()
        customerDao.deleteById(record.id)
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = now,
                endpointPath = "/api/v2/customers/${record.recordCode}",
                method = "DELETE",
                statusCode = 204,
                latencyMs = 52 + Random.nextInt(22),
                recordsSynced = 1,
                summary = "Archived record ${record.recordCode}",
            )
        )
    }

    suspend fun addTicket(
        customerCode: String,
        customerName: String,
        title: String,
        category: String,
        priority: String,
        assignee: String,
        notes: String,
    ) {
        val now = System.currentTimeMillis()
        val code = String.format(Locale.US, "SRV-%04d", 4200 + Random.nextInt(1, 5799))
        ticketDao.insert(
            ServiceTicketEntity(
                ticketCode = code,
                customerCode = customerCode.ifBlank { "MC-10001" },
                customerName = customerName.ifBlank { "Operations Queue" },
                title = title.trim(),
                category = category,
                priority = priority,
                status = "Open",
                assignee = assignee,
                endpointRef = "/api/v2/tickets",
                slaHoursRemaining = when (priority) {
                    "Critical" -> 2
                    "High" -> 6
                    "Medium" -> 24
                    else -> 48
                },
                notes = notes.trim().ifBlank { "Logged via MobileConnect Ops console." },
                createdAt = now,
                updatedAt = now,
            )
        )
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = now,
                endpointPath = "/api/v2/tickets",
                method = "POST",
                statusCode = 201,
                latencyMs = 49 + Random.nextInt(25),
                recordsSynced = 1,
                summary = "Opened $code ($priority)",
            )
        )
    }

    suspend fun updateTicketStatus(ticket: ServiceTicketEntity, newStatus: String) {
        val now = System.currentTimeMillis()
        ticketDao.update(ticket.copy(status = newStatus, updatedAt = now))
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = now,
                endpointPath = "/api/v2/tickets/${ticket.ticketCode}/status",
                method = "PUT",
                statusCode = 200,
                latencyMs = 36 + Random.nextInt(19),
                recordsSynced = 1,
                summary = "${ticket.ticketCode} moved to $newStatus",
            )
        )
    }

    suspend fun deleteTicket(ticket: ServiceTicketEntity) {
        ticketDao.deleteById(ticket.id)
    }

    suspend fun executeEndpointTest(endpoint: ApiEndpointEntity): ApiEndpointEntity {
        val simulatedDelay = (140L + Random.nextInt(220)).coerceAtMost(380L)
        delay(simulatedDelay)
        val now = System.currentTimeMillis()
        val newLatency = (endpoint.latencyMs + Random.nextInt(-18, 22)).coerceIn(14, 165)
        val updated = endpoint.copy(
            status = "Healthy",
            latencyMs = newLatency,
            successRate = Math.round(((endpoint.successRate * 0.65) + (99.8 * 0.35)) * 100.0) / 100.0,
            requests24h = endpoint.requests24h + 1,
            lastCalledAt = now,
            responsePreview = """{"status":200,"recordsProcessed":250,"latencyMs":$newLatency,"workflow":"${endpoint.javaWorkflow}"}""",
        )
        apiDao.update(updated)
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = now,
                endpointPath = endpoint.path,
                method = endpoint.method,
                statusCode = 200,
                latencyMs = newLatency,
                recordsSynced = 250,
                summary = "${endpoint.endpointCode} verified (${newLatency}ms)",
            )
        )
        return updated
    }

    suspend fun syncAllEndpoints(onProgress: (Float, String) -> Unit): Int {
        val endpoints = apiDao.getAll()
        var totalSynced = 0
        endpoints.forEachIndexed { index, endpoint ->
            delay(55L)
            val now = System.currentTimeMillis()
            val newLatency = (endpoint.latencyMs + Random.nextInt(-14, 14)).coerceIn(14, 140)
            val updated = endpoint.copy(
                status = "Healthy",
                latencyMs = newLatency,
                successRate = Math.round((99.5 + Random.nextDouble() * 0.45) * 100.0) / 100.0,
                requests24h = endpoint.requests24h + 1,
                lastCalledAt = now,
            )
            apiDao.update(updated)
            totalSynced += 42
            onProgress((index + 1).toFloat() / endpoints.size, "Syncing ${endpoint.endpointCode} • ${endpoint.serviceGroup}")
        }
        val clearedSyncing = customerDao.markSyncingComplete(System.currentTimeMillis())
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = System.currentTimeMillis(),
                endpointPath = "/api/v2/sync/batch-all",
                method = "POST",
                statusCode = 200,
                latencyMs = 112,
                recordsSynced = totalSynced + clearedSyncing,
                summary = "All ${endpoints.size} REST workflows synced cleanly",
            )
        )
        return endpoints.size
    }

    suspend fun runScenario(scenario: ValidationScenarioEntity): ValidationScenarioEntity {
        delay(220L)
        val now = System.currentTimeMillis()
        val duration = (scenario.durationMs + Random.nextInt(-90, 60)).coerceIn(75, 1650)
        val passed = Random.nextInt(100) < 95
        val status = if (passed) "Passed" else "Warning"
        val updated = scenario.copy(
            status = status,
            durationMs = duration,
            assertionsPassed = if (passed) scenario.assertionsTotal else (scenario.assertionsTotal - 1).coerceAtLeast(1),
            lastRunAt = now,
            diagnosticNote = if (passed) {
                "All ${scenario.assertionsTotal} assertions passed on ${scenario.targetPlatform} (${duration}ms)."
            } else {
                "Functional checks passed; latency variance near SLA ceiling (${duration}ms)."
            }
        )
        scenarioDao.update(updated)
        return updated
    }

    suspend fun runFullValidationSuite(onProgress: (Float, String) -> Unit): Pair<Int, Int> {
        val scenarios = scenarioDao.getAll()
        var passedCount = 0
        scenarios.forEachIndexed { index, scenario ->
            delay(22L)
            val now = System.currentTimeMillis()
            val duration = (scenario.durationMs + Random.nextInt(-80, 50)).coerceIn(68, 1520)
            val isPass = Random.nextInt(100) < 94
            if (isPass) passedCount++
            scenarioDao.update(
                scenario.copy(
                    status = if (isPass) "Passed" else "Warning",
                    durationMs = duration,
                    assertionsPassed = if (isPass) scenario.assertionsTotal else (scenario.assertionsTotal - 1).coerceAtLeast(1),
                    lastRunAt = now,
                    diagnosticNote = if (isPass) {
                        "Verified cleanly across ${scenario.targetPlatform} runtime (${duration}ms)."
                    } else {
                        "Minor jitter observed near p95 target (${duration}ms). Safe to retry."
                    },
                )
            )
            onProgress((index + 1).toFloat() / scenarios.size, "Validating ${scenario.scenarioCode} • ${scenario.category}")
        }
        syncLogDao.insert(
            SyncLogEntity(
                timestamp = System.currentTimeMillis(),
                endpointPath = "/api/v2/system/qa-suite",
                method = "POST",
                statusCode = 200,
                latencyMs = 94,
                recordsSynced = scenarios.size,
                summary = "QA Suite finished: $passedCount/${scenarios.size} passed",
            )
        )
        return passedCount to scenarios.size
    }
}
