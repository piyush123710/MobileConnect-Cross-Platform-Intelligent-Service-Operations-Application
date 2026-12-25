package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerRecordDao {
    @Query("SELECT COUNT(*) FROM customer_records")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM customer_records")
    suspend fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM customer_records WHERE status = 'Active'")
    fun observeActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM customer_records WHERE status = 'Escalated'")
    fun observeEscalatedCount(): Flow<Int>

    @Query("SELECT platform, COUNT(*) as count FROM customer_records GROUP BY platform ORDER BY count DESC")
    fun observePlatformBreakdown(): Flow<List<PlatformCount>>

    @Query(
        """
        SELECT * FROM customer_records
        WHERE (:query = '' OR fullName LIKE '%' || :query || '%'
            OR organization LIKE '%' || :query || '%'
            OR recordCode LIKE '%' || :query || '%'
            OR region LIKE '%' || :query || '%')
          AND (:statusFilter = 'All' OR status = :statusFilter)
          AND (:platformFilter = 'All' OR platform = :platformFilter)
        ORDER BY updatedAt DESC, id DESC
        LIMIT :limit
        """
    )
    fun observeFiltered(
        query: String,
        statusFilter: String,
        platformFilter: String,
        limit: Int,
    ): Flow<List<CustomerRecordEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM customer_records
        WHERE (:query = '' OR fullName LIKE '%' || :query || '%'
            OR organization LIKE '%' || :query || '%'
            OR recordCode LIKE '%' || :query || '%'
            OR region LIKE '%' || :query || '%')
          AND (:statusFilter = 'All' OR status = :statusFilter)
          AND (:platformFilter = 'All' OR platform = :platformFilter)
        """
    )
    fun observeFilteredCount(
        query: String,
        statusFilter: String,
        platformFilter: String,
    ): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<CustomerRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CustomerRecordEntity): Long

    @Update
    suspend fun update(record: CustomerRecordEntity)

    @Query("DELETE FROM customer_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE customer_records SET status = 'Active', lastSyncedAt = :timestamp WHERE status = 'Syncing'")
    suspend fun markSyncingComplete(timestamp: Long): Int

    @Query("DELETE FROM customer_records")
    suspend fun clearAll()
}

@Dao
interface ServiceTicketDao {
    @Query("SELECT COUNT(*) FROM service_tickets")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM service_tickets WHERE status IN ('Open', 'In Progress', 'Escalated')")
    fun observeOpenCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM service_tickets WHERE priority = 'Critical' AND status != 'Resolved'")
    fun observeCriticalCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM service_tickets
        WHERE (:query = '' OR title LIKE '%' || :query || '%'
            OR ticketCode LIKE '%' || :query || '%'
            OR customerName LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%')
          AND (:statusFilter = 'All' OR status = :statusFilter)
        ORDER BY
            CASE priority
                WHEN 'Critical' THEN 0
                WHEN 'High' THEN 1
                WHEN 'Medium' THEN 2
                ELSE 3
            END,
            updatedAt DESC
        """
    )
    fun observeFiltered(query: String, statusFilter: String): Flow<List<ServiceTicketEntity>>

    @Query("SELECT * FROM service_tickets ORDER BY updatedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ServiceTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tickets: List<ServiceTicketEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ticket: ServiceTicketEntity): Long

    @Update
    suspend fun update(ticket: ServiceTicketEntity)

    @Query("DELETE FROM service_tickets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM service_tickets")
    suspend fun clearAll()
}

@Dao
interface ApiEndpointDao {
    @Query("SELECT * FROM api_endpoints ORDER BY endpointCode ASC")
    fun observeAll(): Flow<List<ApiEndpointEntity>>

    @Query("SELECT * FROM api_endpoints ORDER BY endpointCode ASC")
    suspend fun getAll(): List<ApiEndpointEntity>

    @Query("SELECT COUNT(*) FROM api_endpoints")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM api_endpoints WHERE status = 'Healthy'")
    fun observeHealthyCount(): Flow<Int>

    @Query("SELECT AVG(latencyMs) FROM api_endpoints")
    fun observeAverageLatency(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(endpoints: List<ApiEndpointEntity>)

    @Update
    suspend fun update(endpoint: ApiEndpointEntity)

    @Query("DELETE FROM api_endpoints")
    suspend fun clearAll()
}

@Dao
interface ValidationScenarioDao {
    @Query("SELECT * FROM validation_scenarios ORDER BY scenarioCode ASC")
    fun observeAll(): Flow<List<ValidationScenarioEntity>>

    @Query("SELECT * FROM validation_scenarios ORDER BY scenarioCode ASC")
    suspend fun getAll(): List<ValidationScenarioEntity>

    @Query("SELECT COUNT(*) FROM validation_scenarios")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM validation_scenarios WHERE status = 'Passed'")
    fun observePassedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM validation_scenarios WHERE status = 'Warning'")
    fun observeWarningCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM validation_scenarios WHERE status = 'Failed'")
    fun observeFailedCount(): Flow<Int>

    @Query(
        """
        SELECT category,
               SUM(CASE WHEN status = 'Passed' THEN 1 ELSE 0 END) as passed,
               COUNT(*) as total
        FROM validation_scenarios
        GROUP BY category
        ORDER BY category ASC
        """
    )
    fun observeCategoryStats(): Flow<List<CategoryPassStat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(scenarios: List<ValidationScenarioEntity>)

    @Update
    suspend fun update(scenario: ValidationScenarioEntity)

    @Query("DELETE FROM validation_scenarios")
    suspend fun clearAll()
}

@Dao
interface SyncLogDao {
    @Query("SELECT * FROM sync_logs ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<SyncLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SyncLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SyncLogEntity>)

    @Query("DELETE FROM sync_logs")
    suspend fun clearAll()
}
