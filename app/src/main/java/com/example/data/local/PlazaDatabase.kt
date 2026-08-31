package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.FastTrackPass
import com.example.data.model.GateScanLog
import com.example.data.model.LoyaltyLedger
import com.example.data.model.LoyaltyMember

@Database(
    entities = [
        LoyaltyMember::class,
        LoyaltyLedger::class,
        FastTrackPass::class,
        GateScanLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PlazaDatabase : RoomDatabase() {
    abstract fun plazaDao(): PlazaDao

    companion object {
        @Volatile
        private var INSTANCE: PlazaDatabase? = null

        fun getDatabase(context: Context): PlazaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlazaDatabase::class.java,
                    "plazaflow_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
