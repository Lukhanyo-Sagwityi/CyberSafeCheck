package com.lsagwityi.cybersafecheck.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities=[RiskAnswerEntity::class, AssessmentEntity::class],
    version=1, exportSchema=false)
abstract class CyberSafeDabase : RoomDatabase() {
    abstract fun riskDao(): RiskDao
    abstract fun assessmentDao(): AssessmentDao

    companion object{
        @Volatile
        private var INSTANCE: CyberSafeDabase? = null

        fun getInstance(context: Context): CyberSafeDabase{
            return INSTANCE?:synchronized(this){
                INSTANCE?: Room.databaseBuilder(context.applicationContext,
                    CyberSafeDabase::class.java, "cybersafe_database").build().
                        also { INSTANCE=it }
            }
        }
    }
}