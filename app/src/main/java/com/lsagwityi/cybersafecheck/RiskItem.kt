package com.lsagwityi.cybersafecheck

data class RiskItem (
 val questions: String,
 val category: RiskCategory,
 val explanations: String,
 var isRisk: Boolean = false
)