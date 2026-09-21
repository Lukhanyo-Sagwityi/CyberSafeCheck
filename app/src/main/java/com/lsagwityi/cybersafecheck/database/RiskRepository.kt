package com.lsagwityi.cybersafecheck.database

import com.lsagwityi.cybersafecheck.RiskLab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class RiskRepository(private val riskDao: RiskDao,
    private val assessmentDao: AssessmentDao) {

    suspend fun seedIfEmpty()= withContext(Dispatchers.IO){
        if (riskDao.count()==0){
            val riskAnswers= RiskLab.riskItems.map { riskItem -> RiskAnswerEntity(
                itemId = UUID.randomUUID().toString(),
                question = riskItem.questions,
                category = riskItem.category.name,
                isFlagged = riskItem.isRisk
            ) }
            riskDao.insertAll(riskAnswers)
        }
    }

    suspend fun setFlagged(
        itemId: String,
        flagged: Boolean
    )= withContext(Dispatchers.IO){
        riskDao.updateFlagged(itemId, flagged)
    }
    suspend fun getAll(): List<RiskAnswerEntity> =
        withContext(Dispatchers.IO) {
            riskDao.getAll()
        }

    suspend fun saveAssessment(
        flaggedCount: Int,
        totalCount: Int,
    )= withContext(Dispatchers.IO){
        val assessment= AssessmentEntity(
            timestamp = System.currentTimeMillis(),
            flaggedCount = flaggedCount,
            totalCount = totalCount
        )
        assessmentDao.insert(assessment)
    }
    suspend fun getAssessment(): List<AssessmentEntity> = withContext(Dispatchers.IO)
    {
        assessmentDao.getAll()
    }
}