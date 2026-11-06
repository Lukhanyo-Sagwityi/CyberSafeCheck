package com.lsagwityi.cybersafecheck.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities=[RiskAnswerEntity::class, AssessmentEntity::class, ReportEntity::class],
    version=2, exportSchema=false)
abstract class CyberSafeDabase : RoomDatabase() {
    abstract fun riskDao(): RiskDao
    abstract fun assessmentDao(): AssessmentDao
    abstract fun reportDao(): ReportDao

    companion object{
        @Volatile
        private var INSTANCE: CyberSafeDabase? = null
        private val MIGRATION_1_2 = object: Migration(1,2){
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                        CREATE TABLE IF NOT EXISTS reports (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            timestamp INTEGER NOT NULL,
                            description TEXT NOT NULL,
                            photoUri TEXT
                        )
                        """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CyberSafeDabase{
            return INSTANCE?:synchronized(this){
                INSTANCE?: Room.databaseBuilder(context.applicationContext,
                    CyberSafeDabase::class.java, "cybersafe_database") .addMigrations(MIGRATION_1_2)
                    .build().also { INSTANCE = it }
            }
        }
    }
}