package com.lsagwityi.cybersafecheck.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.sql.Timestamp
import java.util.UUID

@Entity(tableName = "assessment")
data class AssessmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long=0,
    val timestamp: Long,
    val flaggedCount: Int,
    val totalCount: Int
)
