package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.Random

object DatabaseSeeder {

    const val TARGET_CUSTOMER_COUNT = 15_000

    private val firstNames = arrayOf(
        "Aarav", "Priya", "Marcus", "Elena", "Rohan", "Sofia", "David", "Ananya",
        "Lucas", "Meera", "Ethan", "Zara", "Liam", "Kavya", "Noah", "Nisha",
        "Daniel", "Ishaan", "Maya", "Owen", "Chloe", "Vikram", "Amara", "Mateo",
        "Hannah", "Arjun", "Grace", "Kabir", "Naomi", "Sebastian", "Riya", "Caleb",
        "Aisha", "Benjamin", "Sanya", "Julian", "Tara", "Nathan", "Dev", "Freya"
    )

    private val lastNames = arrayOf(
        "Patel", "Nair", "Chen", "Rodriguez", "Sharma", "Kim", "O'Connor", "Verma",
        "Bennett", "Iyer", "Foster", "Alvarez", "Gupta", "Brooks", "Reddy", "Hayes",
        "Singh", "Kowalski", "Menon", "Carter", "Desai", "Rivera", "Bhat", "Mitchell",
        "Joshi", "Park", "Mehta", "Sullivan", "Kapoor", "Nguyen", "Malhotra", "Ward"
    )

    private val organizations = arrayOf(
        "Apex Telecom", "Vertex Logistics", "CloudScale Systems", "Nova Health",
        "Meridian Financial", "Pulse Retail", "Orbit Energy", "BridgePoint Freight",
        "Vector Mobility", "Stratos Aviation", "Quantum Utilities", "CoreWave Networks",
        "HarborTech Media", "Atlas Manufacturing", "Cobalt Insurance", "Solstice Solar",
        "Helix Biotech", "Vanguard Transit", "Summit Broadband", "Kestrel Security"
    )

    private val regions = arrayOf("North America", "EMEA", "APAC", "LATAM")
    private val tiers = arrayOf("Enterprise", "Mid-Market", "Growth")
    private val platforms = arrayOf("Android", "iOS", "React Native", "Flutter")
    private val customerStatuses = arrayOf("Active", "Active", "Active", "Active", "Active", "Pending", "Syncing", "Escalated")

    private val ticketCategories = arrayOf("Sync Latency", "API Timeout", "Auth Token", "Field Dispatch", "SLA Breach", "Crash Report")
    private val ticketPriorities = arrayOf("Critical", "High", "Medium", "Low")
    private val ticketStatuses = arrayOf("Open", "In Progress", "Escalated", "Resolved")
    private val assignees = arrayOf("Piyush N.", "Riya K.", "Marcus T.", "Elena V.", "Rohan S.", "Sofia M.")

    val prototypeScreens = listOf(
        PrototypeScreenSpec("UI-01", "Ops Command Overview", "Dashboard", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-02", "Executive KPI Bento Grid", "Dashboard", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-03", "Real-Time Throughput Sparkline", "Analytics", "Canvas • Skia", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-04", "Platform Distribution Matrix", "Analytics", "Compose • Flutter", "Tablet & Phone", "Verified"),
        PrototypeScreenSpec("UI-05", "15K+ Customer Directory", "Records", "Room SQLite • RN FlashList", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-06", "Advanced Record Filter Drawer", "Records", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-07", "Customer Profile Inspector", "Records", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-08", "New Customer Onboarding Form", "Records", "Compose • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-09", "Inline Customer Tier Editor", "Records", "Compose • RN", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-10", "Service Ticket Queue", "Service Ops", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-11", "Ticket Triage Detail Sheet", "Service Ops", "Compose • RN", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-12", "SLA Breach Alert Banner", "Service Ops", "Compose • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-13", "Create Service Ticket Modal", "Service Ops", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-14", "Assignee Dispatch Switcher", "Service Ops", "RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-15", "REST API Registry (24 Endpoints)", "Integrations", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-16", "HTTP Method & Status Filter", "Integrations", "Compose • RN", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-17", "Endpoint JSON Payload Inspector", "Integrations", "Compose • Flutter", "Tablet & Phone", "Verified"),
        PrototypeScreenSpec("UI-18", "Java Workflow Execution Console", "Integrations", "Java • Compose", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-19", "Batch Sync Progress HUD", "Integrations", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-20", "Sync Audit Log Timeline", "Integrations", "Compose • RN", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-21", "QA Validation Suite Overview", "Quality", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-22", "Pass-Rate Radial Ring Chart", "Quality", "Canvas • Skia", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-23", "Cross-Platform Scenario Runner", "Quality", "Compose • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-24", "Scenario Assertion Diagnostics", "Quality", "Compose • RN", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-25", "Adaptive Tablet Navigation Rail", "Shell", "Compose • Flutter", "Foldable & Tablet", "Verified"),
        PrototypeScreenSpec("UI-26", "Compact Bottom Navigation Shell", "Shell", "Compose • RN • Flutter", "Phone", "Verified"),
        PrototypeScreenSpec("UI-27", "Dark / Light Theme Switcher", "Settings", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-28", "Local SQLite Vault Control", "Settings", "Room • SQLite", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-29", "Operator Profile & Telemetry", "Settings", "Compose • RN", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-30", "Offline Queue Retry Banner", "Reliability", "RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-31", "Error Recovery Empty State", "Reliability", "Compose • RN • Flutter", "Android & iOS", "Verified"),
        PrototypeScreenSpec("UI-32", "Screen Coverage Inventory", "Quality", "Compose • RN • Flutter", "Tablet & Phone", "Verified"),
    )

    suspend fun ensureSeeded(
        database: MobileConnectDatabase,
        forceReseed: Boolean = false,
        onProgress: (Float, String) -> Unit = { _, _ -> },
    ) = withContext(Dispatchers.IO) {
        val currentCount = database.customerRecordDao().getTotalCount()
        if (!forceReseed && currentCount >= TARGET_CUSTOMER_COUNT) {
            return@withContext
        }

        val now = System.currentTimeMillis()
        val random = Random(202611L)

        database.withTransaction {
            if (forceReseed || currentCount > 0) {
                database.customerRecordDao().clearAll()
                database.serviceTicketDao().clearAll()
                database.apiEndpointDao().clearAll()
                database.validationScenarioDao().clearAll()
                database.syncLogDao().clearAll()
            }

            onProgress(0.08f, "Seeding 24 Java REST API workflows...")
            val endpoints = buildApiEndpoints(now, random)
            database.apiEndpointDao().insertAll(endpoints)

            onProgress(0.18f, "Seeding 88 cross-platform validation scenarios...")
            val scenarios = buildValidationScenarios(now, random)
            database.validationScenarioDao().insertAll(scenarios)

            onProgress(0.28f, "Seeding 48 active service tickets...")
            val tickets = buildServiceTickets(now, random, endpoints)
            database.serviceTicketDao().insertAll(tickets)

            onProgress(0.36f, "Seeding sync audit history...")
            database.syncLogDao().insertAll(buildInitialSyncLogs(now, endpoints))

            val batchSize = 1000
            val totalBatches = TARGET_CUSTOMER_COUNT / batchSize
            for (batchIndex in 0 until totalBatches) {
                val startIdx = batchIndex * batchSize
                val batch = ArrayList<CustomerRecordEntity>(batchSize)
                for (i in 0 until batchSize) {
                    val globalIndex = startIdx + i
                    val fName = firstNames[random.nextInt(firstNames.size)]
                    val lName = lastNames[random.nextInt(lastNames.size)]
                    val org = organizations[random.nextInt(organizations.size)]
                    val slug = "${fName.lowercase(Locale.US)}.${lName.lowercase(Locale.US).replace("'", "")}"
                    val domain = org.lowercase(Locale.US).replace(" ", "")
                    val code = String.format(Locale.US, "MC-%05d", 10001 + globalIndex)
                    val tier = tiers[random.nextInt(tiers.size)]
                    val status = customerStatuses[random.nextInt(customerStatuses.size)]
                    val activeServices = when (tier) {
                        "Enterprise" -> 6 + random.nextInt(14)
                        "Mid-Market" -> 3 + random.nextInt(6)
                        else -> 1 + random.nextInt(4)
                    }
                    val slaBase = when (status) {
                        "Escalated" -> 86.4 + random.nextDouble() * 8.0
                        "Pending" -> 93.0 + random.nextDouble() * 5.0
                        else -> 97.2 + random.nextDouble() * 2.7
                    }
                    val ageOffsetMs = random.nextInt(72 * 60) * 60_000L
                    batch.add(
                        CustomerRecordEntity(
                            recordCode = code,
                            fullName = "$fName $lName",
                            organization = org,
                            email = "$slug@${domain}.io",
                            phone = String.format(
                                Locale.US,
                                "+1 (%03d) 555-%04d",
                                200 + random.nextInt(700),
                                random.nextInt(9999)
                            ),
                            region = regions[random.nextInt(regions.size)],
                            tier = tier,
                            platform = platforms[random.nextInt(platforms.size)],
                            status = status,
                            activeServices = activeServices,
                            slaScore = Math.round(slaBase * 10.0) / 10.0,
                            lastSyncedAt = now - ageOffsetMs,
                            updatedAt = now - (ageOffsetMs / 2),
                        )
                    )
                }
                database.customerRecordDao().insertAll(batch)
                val progress = 0.36f + ((batchIndex + 1).toFloat() / totalBatches) * 0.64f
                onProgress(progress, "Indexed ${(batchIndex + 1) * batchSize} / $TARGET_CUSTOMER_COUNT customer records...")
            }
        }
        onProgress(1f, "Vault ready")
    }

    private fun buildApiEndpoints(now: Long, random: Random): List<ApiEndpointEntity> {
        data class Spec(val name: String, val method: String, val path: String, val group: String, val workflow: String, val status: String, val baseMs: Int)
        val specs = listOf(
            Spec("Bulk Customer Fetch", "GET", "/api/v2/customers", "Customer Sync", "CustomerQueryService.java", "Healthy", 48),
            Spec("Customer Record Upsert", "POST", "/api/v2/customers/upsert", "Customer Sync", "CustomerSyncWorkflow.java", "Healthy", 64),
            Spec("Delta Sync Cursor", "GET", "/api/v2/customers/delta", "Customer Sync", "DeltaCursorHandler.java", "Healthy", 39),
            Spec("Customer Tier Update", "PATCH", "/api/v2/customers/{id}/tier", "Customer Sync", "TierPolicyService.java", "Healthy", 55),
            Spec("Service Account Purge", "DELETE", "/api/v2/customers/{id}", "Customer Sync", "RetentionPurgeJob.java", "Healthy", 92),
            Spec("Ticket Queue Listing", "GET", "/api/v2/tickets", "Ticket Ops", "TicketDispatchService.java", "Healthy", 42),
            Spec("Create Service Ticket", "POST", "/api/v2/tickets", "Ticket Ops", "TicketIntakeWorkflow.java", "Healthy", 58),
            Spec("Ticket Status Transition", "PUT", "/api/v2/tickets/{id}/status", "Ticket Ops", "TicketStateMachine.java", "Healthy", 47),
            Spec("Escalate Priority Ticket", "POST", "/api/v2/tickets/{id}/escalate", "Ticket Ops", "EscalationRouter.java", "Degraded", 184),
            Spec("Bulk Ticket Assign", "PATCH", "/api/v2/tickets/assign-batch", "Ticket Ops", "DispatchBalancer.java", "Healthy", 76),
            Spec("Live Device Telemetry", "POST", "/api/v2/telemetry/heartbeat", "Telemetry", "TelemetryIngestor.java", "Healthy", 29),
            Spec("Crash Stack Collector", "POST", "/api/v2/telemetry/crashes", "Telemetry", "CrashPipelineService.java", "Healthy", 67),
            Spec("FPS & Jitter Metrics", "POST", "/api/v2/telemetry/frames", "Telemetry", "FrameStatsAggregator.java", "Healthy", 35),
            Spec("Latency Percentile Feed", "GET", "/api/v2/telemetry/latency", "Telemetry", "LatencyWindowService.java", "Healthy", 44),
            Spec("JWT Token Refresh", "POST", "/api/v2/auth/refresh", "Auth & RBAC", "JwtTokenIssuer.java", "Healthy", 31),
            Spec("RBAC Scope Verify", "GET", "/api/v2/auth/scopes", "Auth & RBAC", "RolePolicyEvaluator.java", "Healthy", 24),
            Spec("Device Session Revoke", "DELETE", "/api/v2/auth/sessions/{id}", "Auth & RBAC", "SessionRevoker.java", "Healthy", 51),
            Spec("SLA Compliance Calc", "GET", "/api/v2/sla/compliance", "SLA Engine", "SlaCalculatorService.java", "Healthy", 83),
            Spec("SLA Breach Forecast", "POST", "/api/v2/sla/forecast", "SLA Engine", "BreachPredictorJob.java", "Degraded", 212),
            Spec("SLA Credit Policy", "PUT", "/api/v2/sla/policies/{id}", "SLA Engine", "CreditRuleEngine.java", "Healthy", 61),
            Spec("Audit Event Stream", "GET", "/api/v2/audit/events", "Audit", "AuditStreamController.java", "Healthy", 46),
            Spec("Compliance CSV Export", "POST", "/api/v2/audit/export", "Audit", "AuditExporterJob.java", "Healthy", 128),
            Spec("Sync Replay Trigger", "POST", "/api/v2/sync/replay", "Audit", "DeadLetterReplayer.java", "Healthy", 96),
            Spec("Platform Health Probe", "GET", "/api/v2/system/health", "Audit", "HealthProbeEndpoint.java", "Healthy", 18),
        )
        return specs.mapIndexed { index, s ->
            val latency = (s.baseMs + random.nextInt(18) - 6).coerceAtLeast(12)
            val rate = if (s.status == "Degraded") 96.4 + random.nextDouble() * 2.1 else 99.2 + random.nextDouble() * 0.79
            ApiEndpointEntity(
                endpointCode = String.format(Locale.US, "API-%02d", index + 1),
                name = s.name,
                method = s.method,
                path = s.path,
                serviceGroup = s.group,
                javaWorkflow = s.workflow,
                status = s.status,
                latencyMs = latency,
                successRate = Math.round(rate * 100.0) / 100.0,
                requests24h = 1800 + random.nextInt(24500),
                payloadPreview = """{"workflow":"${s.workflow}","batchSize":250,"client":"MobileConnect/2.6","platform":"cross-platform"}""",
                responsePreview = """{"status":${if (s.status == "Degraded") 206 else 200},"recordsProcessed":250,"latencyMs":$latency,"region":"global"}""",
                lastCalledAt = now - random.nextInt(90) * 60_000L,
            )
        }
    }

    private fun buildValidationScenarios(now: Long, random: Random): List<ValidationScenarioEntity> {
        val categories = listOf(
            "Performance" to listOf(
                "Cold launch under 850ms", "Scroll 15K list at 60fps", "SQLite indexed search < 25ms",
                "Memory ceiling under 180MB", "Batch insert 1,000 rows < 120ms", "Image cache hit latency",
                "Frame jitter under 2%", "Canvas chart redraw efficiency", "Search debounce responsiveness",
                "Pagination cursor prefetch", "Background sync CPU budget", "Low-memory process trim",
                "Compose recomposition count check", "Filter chip transition smoothness", "Large JSON parse throughput",
                "Battery drain idle check", "Startup thread pool contention", "Modal sheet spring timing"
            ),
            "API Integration" to listOf(
                "GET /customers pagination contract", "POST /customers upsert idempotency", "Delta sync token handshake",
                "Tier PATCH validation errors", "Ticket creation 201 schema", "Escalation workflow webhook",
                "Heartbeat payload compression", "Crash stack multipart upload", "JWT refresh race guard",
                "RBAC forbidden 403 fallback", "SLA forecast timeout retry", "Audit stream cursor resume",
                "CSV export async polling", "Dead-letter replay recovery", "Rate-limit 429 exponential backoff",
                "TLS pinning handshake", "Malformed JSON graceful guard", "Health probe circuit breaker"
            ),
            "Reliability" to listOf(
                "Airplane mode queue persistence", "Mid-sync process kill recovery", "Duplicate ticket prevention",
                "Clock skew timestamp normalization", "DB WAL lock contention test", "Corrupted cache rebuild",
                "Network switch WiFi to 5G", "Long-running workflow cancel", "Empty state recovery UI",
                "Boundary string length input", "Concurrent status updates", "Zero-record filter handling",
                "Repeated rapid tab switch", "Deep-link backstack safety", "Session expiry re-prompt",
                "Offline edit conflict merge", "Low storage write guard", "Locale formatting consistency"
            ),
            "UI Responsiveness" to listOf(
                "Compact 360dp phone layout", "Foldable dual-pane resize", "Expanded tablet NavigationRail",
                "System font scale 1.5x check", "Dark mode contrast ratio AA", "Light mode hairline legibility",
                "Edge-to-edge notch clearance", "Gesture navigation bar insets", "48dp minimum touch target audit",
                "TalkBack content description pass", "Landscape rotation state retain", "Keyboard IME form scroll",
                "Chip row horizontal overflow", "Long org name ellipsis guard", "Badge alignment precision",
                "Snackbar inset positioning", "Bottom sheet drag dismiss", "Avatar aspect ratio crop"
            ),
            "Data Sync" to listOf(
                "Initial 15K seed integrity", "Customer edit propagates to KPI", "Ticket resolve updates count",
                "API test logs audit entry", "Sync-all clears pending flags", "Reset vault restores baseline",
                "Cross-tab live Flow refresh", "Delete customer updates directory", "Filter count matches SQL rows",
                "Platform split sums to total", "SLA score rounding accuracy", "Created ticket persists restart",
                "Scenario run updates pass ring", "Search case-insensitive matching", "Region filter multi-row check",
                "Timestamp relative formatting"
            )
        )
        val platforms = arrayOf("Android", "iOS", "React Native", "Flutter")
        val priorities = arrayOf("P0", "P1", "P2")
        val list = ArrayList<ValidationScenarioEntity>(88)
        var counter = 1
        for ((category, titles) in categories) {
            for (title in titles) {
                val roll = random.nextInt(100)
                val status = when {
                    roll < 86 -> "Passed"
                    roll < 95 -> "Warning"
                    else -> "Failed"
                }
                val assertionsTotal = 4 + random.nextInt(8)
                val assertionsPassed = when (status) {
                    "Passed" -> assertionsTotal
                    "Warning" -> (assertionsTotal - 1).coerceAtLeast(1)
                    else -> (assertionsTotal - 2).coerceAtLeast(1)
                }
                val duration = 120 + random.nextInt(1480)
                val note = when (status) {
                    "Passed" -> "All $assertionsTotal assertions satisfied within SLA thresholds."
                    "Warning" -> "Passed core assertions; p95 latency hovered near threshold (${duration}ms)."
                    else -> "Transient mismatch detected during stress retry window; re-run recommended."
                }
                list.add(
                    ValidationScenarioEntity(
                        scenarioCode = String.format(Locale.US, "QA-%03d", counter),
                        title = title,
                        category = category,
                        targetPlatform = platforms[(counter - 1) % platforms.size],
                        priority = priorities[counter % priorities.size],
                        status = status,
                        durationMs = duration,
                        assertionsPassed = assertionsPassed,
                        assertionsTotal = assertionsTotal,
                        lastRunAt = now - random.nextInt(180) * 60_000L,
                        diagnosticNote = note,
                    )
                )
                counter++
            }
        }
        return list
    }

    private fun buildServiceTickets(
        now: Long,
        random: Random,
        endpoints: List<ApiEndpointEntity>,
    ): List<ServiceTicketEntity> {
        val titles = arrayOf(
            "Regional delta sync delayed over 15m",
            "Retry burst on mobile token refresh",
            "Customer tier mismatch after bulk import",
            "Telemetry heartbeat drop on Android 14",
            "SLA breach warning for enterprise account",
            "Crash spike during large directory scroll",
            "Escalation webhook returning HTTP 206",
            "Offline ticket queue flush stalled",
            "Audit CSV export exceeded timeout",
            "Flutter list pagination duplicate cursor",
            "React Native keyboard overlap on intake",
            "Duplicate service code on concurrent save"
        )
        return (1..48).map { idx ->
            val fName = firstNames[random.nextInt(firstNames.size)]
            val lName = lastNames[random.nextInt(lastNames.size)]
            val status = ticketStatuses[random.nextInt(ticketStatuses.size)]
            val priority = if (status == "Escalated") "Critical" else ticketPriorities[random.nextInt(ticketPriorities.size)]
            val ep = endpoints[random.nextInt(endpoints.size)]
            ServiceTicketEntity(
                ticketCode = String.format(Locale.US, "SRV-%04d", 4100 + idx),
                customerCode = String.format(Locale.US, "MC-%05d", 10001 + random.nextInt(TARGET_CUSTOMER_COUNT)),
                customerName = "$fName $lName",
                title = titles[(idx - 1) % titles.size],
                category = ticketCategories[random.nextInt(ticketCategories.size)],
                priority = priority,
                status = status,
                assignee = assignees[random.nextInt(assignees.size)],
                endpointRef = ep.path,
                slaHoursRemaining = when (priority) {
                    "Critical" -> 1 + random.nextInt(4)
                    "High" -> 4 + random.nextInt(8)
                    else -> 12 + random.nextInt(36)
                },
                notes = "Tracked across Java workflow ${ep.javaWorkflow}. Verified reproduction steps on staging cluster.",
                createdAt = now - (idx * 95L + random.nextInt(60)) * 60_000L,
                updatedAt = now - random.nextInt(120) * 60_000L,
            )
        }
    }

    private fun buildInitialSyncLogs(now: Long, endpoints: List<ApiEndpointEntity>): List<SyncLogEntity> {
        return endpoints.take(10).mapIndexed { index, ep ->
            SyncLogEntity(
                timestamp = now - (index * 11L + 2) * 60_000L,
                endpointPath = ep.path,
                method = ep.method,
                statusCode = if (ep.status == "Degraded") 206 else 200,
                latencyMs = ep.latencyMs,
                recordsSynced = 120 + index * 48,
                summary = "${ep.javaWorkflow} synchronized cleanly",
            )
        }
    }
}
