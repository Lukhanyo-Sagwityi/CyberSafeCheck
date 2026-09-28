package com.lsagwityi.cybersafecheck

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lsagwityi.cybersafecheck.database.CyberSafeDabase
import com.lsagwityi.cybersafecheck.database.RiskAnswerEntity
import com.lsagwityi.cybersafecheck.database.RiskRepository
import com.lsagwityi.cybersafecheck.databinding.FragmentChecklistBinding
import com.lsagwityi.cybersafecheck.databinding.ListItemRiskBinding
import kotlinx.coroutines.launch

class ChecklistFragment : Fragment() {

    private var binding: FragmentChecklistBinding? = null

    private val bind
        get() = checkNotNull(binding)

    private lateinit var repository: RiskRepository

    private val riskAnswers = mutableListOf<RiskAnswerEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = CyberSafeDabase.getInstance(requireContext())

        repository = RiskRepository(
            riskDao = database.riskDao(),
            assessmentDao = database.assessmentDao()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentChecklistBinding.inflate(
            inflater,
            container,
            false
        )

        return bind.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        bind.riskRecycleView.layoutManager =
            LinearLayoutManager(requireContext())

        bind.riskRecycleView.adapter = RiskAdapter(
            riskAnswers = riskAnswers,

            onQuestionClick = { itemId ->

                val bundle = Bundle().apply {
                    putString("item_id", itemId)
                }

                findNavController().navigate(
                    R.id.action_checklistFragment_to_riskDetailFragment,
                    bundle
                )
            },

            onFlagChanged = { itemId, isFlagged ->

                viewLifecycleOwner.lifecycleScope.launch {

                    repository.setFlagged(
                        itemId = itemId,
                        flagged = isFlagged
                    )
                }
            }
        )
        bind.calculateScoreButton.setOnClickListener {
            showScoreDialog()
        }
        bind.resetChecklistButton.setOnClickListener {
            showResetConfirmation()
        }
        bind.viewHistoryButton.setOnClickListener {

            findNavController().navigate(
                R.id.action_checklistFragment_to_historyFragment
            )
        }
        loadRiskAnswers()
    }
    private fun showScoreDialog() {

        viewLifecycleOwner.lifecycleScope.launch {

            val answers = repository.getAll()

            val total = answers.size

            val flagged =
                repository.getFlaggedCount()

            val breakdownMap =
                repository.getCategoryBreakdown()

            val breakdown =
                breakdownMap.entries
                    .joinToString("\n") { (category, score) ->

                        val flaggedInCategory = score.first
                        val totalInCategory = score.second

                        "$category: $flaggedInCategory/$totalInCategory flagged"
                    }

            ScoreDialogFragment.newInstance(
                flagged = flagged,
                total = total,
                breakdown = breakdown
            ).show(
                parentFragmentManager,
                "ScoreDialog"
            )
        }
    }
    private fun showResetConfirmation() {

        AlertDialog.Builder(requireContext())
            .setTitle("Reset Checklist")
            .setMessage(
                "Are you sure you want to clear all checklist answers?"
            )
            .setPositiveButton("Reset") { _, _ ->

                resetChecklist()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    private fun resetChecklist() {

        viewLifecycleOwner.lifecycleScope.launch {

            repository.resetChecklist()

            val answers = repository.getAll()

            riskAnswers.clear()
            riskAnswers.addAll(answers)

            bind.riskRecycleView.adapter?.notifyDataSetChanged()
        }
    }
    private fun loadRiskAnswers() {

        viewLifecycleOwner.lifecycleScope.launch {

            repository.seedIfEmpty()

            val answers = repository.getAll()

            riskAnswers.clear()
            riskAnswers.addAll(answers)

            bind.riskRecycleView.adapter?.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    private class RiskHolder(
        private val binding: ListItemRiskBinding,
        private val onQuestionClick: (String) -> Unit,
        private val onFlagChanged: (String, Boolean) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(riskAnswer: RiskAnswerEntity) {

            binding.riskQuestion.text =
                riskAnswer.question

            binding.riskSwitch.setOnCheckedChangeListener(null)

            binding.riskSwitch.isChecked =
                riskAnswer.isFlagged

            binding.riskSwitch.text =
                if (riskAnswer.isFlagged) {
                    "Yes"
                } else {
                    "No"
                }

            binding.riskSwitch.setOnCheckedChangeListener {
                    _, isChecked ->

                binding.riskSwitch.text =
                    if (isChecked) {
                        "Yes"
                    } else {
                        "No"
                    }

                onFlagChanged(
                    riskAnswer.itemId,
                    isChecked
                )
            }

            binding.riskQuestion.setOnClickListener {

                onQuestionClick(
                    riskAnswer.itemId
                )
            }
        }
    }

    private class RiskAdapter(
        private val riskAnswers: List<RiskAnswerEntity>,
        private val onQuestionClick: (String) -> Unit,
        private val onFlagChanged: (String, Boolean) -> Unit
    ) : RecyclerView.Adapter<RiskHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): RiskHolder {

            val inflater =
                LayoutInflater.from(parent.context)

            val binding =
                ListItemRiskBinding.inflate(
                    inflater,
                    parent,
                    false
                )

            return RiskHolder(
                binding = binding,
                onQuestionClick = onQuestionClick,
                onFlagChanged = onFlagChanged
            )
        }

        override fun onBindViewHolder(
            holder: RiskHolder,
            position: Int
        ) {

            holder.bind(
                riskAnswers[position]
            )
        }

        override fun getItemCount(): Int {
            return riskAnswers.size
        }
    }
}