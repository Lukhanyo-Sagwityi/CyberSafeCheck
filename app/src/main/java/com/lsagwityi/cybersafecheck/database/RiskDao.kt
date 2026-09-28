package com.lsagwityi.cybersafecheck.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RiskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(riskAnswerEntity: List<RiskAnswerEntity>)

    @Query("SELECT*FROM risk_answers")
    suspend fun getAll(): List<RiskAnswerEntity>

    @Query("""
        UPDATE risk_answers
        SET isFlagged = :flagged
        WHERE itemId = :itemId
    """)
    suspend fun updateFlagged(
        itemId: String,
        flagged: Boolean
    )
    @Query("SELECT COUNT(*) FROM risk_answers")
    suspend fun count(): Int
    @Query("UPDATE risk_answers SET isFlagged = 0")
    suspend fun resetAll()
}