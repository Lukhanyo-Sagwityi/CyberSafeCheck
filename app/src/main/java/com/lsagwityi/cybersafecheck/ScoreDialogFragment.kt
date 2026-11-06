package com.lsagwityi.cybersafecheck

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.lsagwityi.cybersafecheck.database.CyberSafeDabase
import com.lsagwityi.cybersafecheck.database.RiskRepository
import kotlinx.coroutines.launch

class ScoreDialogFragment : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val flagged = requireArguments().getInt(ARG_FLAGGED)
        val total = requireArguments().getInt(ARG_TOTAL)
        val breakdown = requireArguments().getString(ARG_BREAKDOWN).orEmpty()
        val message = buildString { append("Flagged: $flagged / $total")
            if (breakdown.isNotBlank()) {
                append("\n\n")
                append(breakdown)
            }
        }
        return AlertDialog.Builder(requireContext()).setTitle("Your Risk Score")
            .setMessage(message).setPositiveButton("Save to History") { _, _ ->
                saveAssessment(
                    flagged = flagged,
                    total = total
                )
            }
            .setNeutralButton("Share") { _, _ ->
                shareScore(flagged = flagged,
                    total = total)
            }
            .setNegativeButton("Close", null).create()
    }
    private fun saveAssessment(flagged: Int, total: Int) {
        val database = CyberSafeDabase.getInstance(requireContext())
        val repository = RiskRepository(riskDao = database.riskDao(), assessmentDao = database.assessmentDao())

        lifecycleScope.launch {
            repository.saveAssessment(
                flaggedCount = flagged,
                totalCount = total)
        }
    }
    private fun shareScore(flagged: Int, total: Int) {
        val scoreSummary = "CyberSafeCheck Risk Score: $flagged out of $total items flagged."
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT,scoreSummary)
            putExtra(Intent.EXTRA_SUBJECT,"CyberSafeCheck Risk Score") }

        val chooserIntent = Intent.createChooser(shareIntent,"Share your score")
        startActivity(chooserIntent)
    }
    companion object {
        private const val ARG_FLAGGED = "flagged"
        private const val ARG_TOTAL = "total"
        private const val ARG_BREAKDOWN = "breakdown"

        fun newInstance(flagged: Int, total: Int, breakdown: String): ScoreDialogFragment {
            return ScoreDialogFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_FLAGGED, flagged)
                    putInt(ARG_TOTAL, total)
                    putString(ARG_BREAKDOWN, breakdown)
                }
            }
        }
    }
}