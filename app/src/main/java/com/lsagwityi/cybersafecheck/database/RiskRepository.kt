package com.lsagwityi.cybersafecheck.database

import com.lsagwityi.cybersafecheck.RiskLab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class RiskRepository(
    private val riskDao: RiskDao,
    private val assessmentDao: AssessmentDao,
    private val reportDao: ReportDao? = null
) {
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (riskDao.count() == 0) {
         val riskAnswers = RiskLab.riskItems.map { riskItem ->
          RiskAnswerEntity(
           itemId = UUID.randomUUID().toString(),
           question = riskItem.questions,
           category = riskItem.category.name,
           isFlagged = riskItem.isRisk
          )
         }
            riskDao.insertAll(riskAnswers)
        }
    }
    suspend fun setFlagged(itemId: String, flagged: Boolean
    ) = withContext(Dispatchers.IO) {
        riskDao.updateFlagged(itemId, flagged)
    }
    suspend fun resetChecklist() =
        withContext(Dispatchers.IO) {
            riskDao.resetAll()
        }
    suspend fun getAll(): List<RiskAnswerEntity> =
        withContext(Dispatchers.IO) {
            riskDao.getAll()
        }
    suspend fun getFlaggedCount(): Int =
        withContext(Dispatchers.IO) {
            riskDao.getAll().count { it.isFlagged }
        }
    suspend fun getCategoryBreakdown(): Map<String, Pair<Int, Int>> =
        withContext(Dispatchers.IO) {
          val answers = riskDao.getAll()
            answers.groupBy { it.category }.mapValues { (_, categoryAnswers) ->
          val flagged = categoryAnswers.count { it.isFlagged }
          val total = categoryAnswers.size
               flagged to total
            }
        }
    suspend fun saveAssessment(flaggedCount: Int, totalCount: Int
    ) = withContext(Dispatchers.IO) {
        val assessment = AssessmentEntity(
                timestamp = System.currentTimeMillis(),
                flaggedCount = flaggedCount,
                totalCount = totalCount
            )
        assessmentDao.insert(assessment)
    }
    suspend fun getAssessment(): List<AssessmentEntity> =
        withContext(Dispatchers.IO) {
            assessmentDao.getAll()
        }
    suspend fun saveReport(description: String, photoUri: String?
    ) = withContext(Dispatchers.IO) {
        val dao = checkNotNull(reportDao) {"ReportDao is required for report operations" }
        val report = ReportEntity(timestamp = System.currentTimeMillis(), description = description,
                photoUri = photoUri)
        dao.insert(report)
    }
    suspend fun getReports(): List<ReportEntity> = withContext(Dispatchers.IO) {
         val dao =checkNotNull(reportDao) { "ReportDao is required for report operations" }
            dao.getAll()
        }
}