package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomerRecordEntity::class,
        ServiceTicketEntity::class,
        ApiEndpointEntity::class,
        ValidationScenarioEntity::class,
        SyncLogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class MobileConnectDatabase : RoomDatabase() {
    abstract fun customerRecordDao(): CustomerRecordDao
    abstract fun serviceTicketDao(): ServiceTicketDao
    abstract fun apiEndpointDao(): ApiEndpointDao
    abstract fun validationScenarioDao(): ValidationScenarioDao
    abstract fun syncLogDao(): SyncLogDao

    companion object {
        @Volatile
        private var INSTANCE: MobileConnectDatabase? = null

        fun getInstance(context: Context): MobileConnectDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MobileConnectDatabase::class.java,
                    "mobile_connect_ops.db",
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
