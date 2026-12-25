package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "customer_records",
    indices = [
        Index(value = ["recordCode"], unique = true),
        Index(value = ["status"]),
        Index(value = ["platform"]),
        Index(value = ["tier"]),
        Index(value = ["region"]),
        Index(value = ["fullName"]),
        Index(value = ["organization"]),
    ]
)
data class CustomerRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordCode: String,
    val fullName: String,
    val organization: String,
    val email: String,
    val phone: String,
    val region: String,
    val tier: String,
    val platform: String,
    val status: String,
    val activeServices: Int,
    val slaScore: Double,
    val lastSyncedAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "service_tickets",
    indices = [
        Index(value = ["ticketCode"], unique = true),
        Index(value = ["status"]),
        Index(value = ["priority"]),
        Index(value = ["customerCode"]),
    ]
)
data class ServiceTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticketCode: String,
    val customerCode: String,
    val customerName: String,
    val title: String,
    val category: String,
    val priority: String,
    val status: String,
    val assignee: String,
    val endpointRef: String,
    val slaHoursRemaining: Int,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "api_endpoints",
    indices = [
        Index(value = ["endpointCode"], unique = true),
        Index(value = ["serviceGroup"]),
        Index(value = ["status"]),
    ]
)
data class ApiEndpointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val endpointCode: String,
    val name: String,
    val method: String,
    val path: String,
    val serviceGroup: String,
    val javaWorkflow: String,
    val status: String,
    val latencyMs: Int,
    val successRate: Double,
    val requests24h: Int,
    val payloadPreview: String,
    val responsePreview: String,
    val lastCalledAt: Long,
)

@Entity(
    tableName = "validation_scenarios",
    indices = [
        Index(value = ["scenarioCode"], unique = true),
        Index(value = ["category"]),
        Index(value = ["targetPlatform"]),
        Index(value = ["status"]),
    ]
)
data class ValidationScenarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scenarioCode: String,
    val title: String,
    val category: String,
    val targetPlatform: String,
    val priority: String,
    val status: String,
    val durationMs: Int,
    val assertionsPassed: Int,
    val assertionsTotal: Int,
    val lastRunAt: Long,
    val diagnosticNote: String,
)

@Entity(
    tableName = "sync_logs",
    indices = [Index(value = ["timestamp"])]
)
data class SyncLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val endpointPath: String,
    val method: String,
    val statusCode: Int,
    val latencyMs: Int,
    val recordsSynced: Int,
    val summary: String,
)

data class PrototypeScreenSpec(
    val code: String,
    val title: String,
    val module: String,
    val frameworks: String,
    val targets: String,
    val status: String,
)

data class PlatformCount(
    val platform: String,
    val count: Int,
)

data class CategoryPassStat(
    val category: String,
    val passed: Int,
    val total: Int,
)
