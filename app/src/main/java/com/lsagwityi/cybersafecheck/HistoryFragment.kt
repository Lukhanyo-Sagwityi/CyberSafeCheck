package com.lsagwityi.cybersafecheck

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lsagwityi.cybersafecheck.database.AssessmentEntity
import com.lsagwityi.cybersafecheck.database.CyberSafeDabase
import com.lsagwityi.cybersafecheck.database.RiskRepository
import com.lsagwityi.cybersafecheck.databinding.FragmentHistoryBinding
import com.lsagwityi.cybersafecheck.databinding.ListItemAssessmentBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryFragment : Fragment() {
    private var binding: FragmentHistoryBinding? = null
    private val bind get() = checkNotNull(binding)
    private lateinit var repository: RiskRepository
    private val assessments = mutableListOf<AssessmentEntity>()
    private val allAssessments = mutableListOf<AssessmentEntity>()
    private lateinit var settingsDataStore: SettingsDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

      val database =CyberSafeDabase.getInstance(requireContext())
      repository =RiskRepository(riskDao = database.riskDao(),assessmentDao = database.assessmentDao())
      settingsDataStore = SettingsDataStore(requireContext())
    }
    override fun onCreateView(inflater:LayoutInflater,container:ViewGroup?,savedInstanceState:Bundle?): View {
        binding =FragmentHistoryBinding.inflate(inflater,container,false)
        return bind.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind.historyRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        bind.historyRecyclerView.adapter = HistoryAdapter(assessments)
        bind.historySearchView.setOnQueryTextListener(
            object : android.widget.SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    filterAssessments(query.orEmpty())
                    return true
                }
                override fun onQueryTextChange(newText: String?): Boolean {
                    filterAssessments(newText.orEmpty())
                    if (bind.rememberSearchSwitch.isChecked) {
                        viewLifecycleOwner.lifecycleScope.launch {
                            settingsDataStore.saveLastSearch(newText.orEmpty())
                        }
                    }
                    return true
                }
            }
        )
        viewLifecycleOwner.lifecycleScope.launch {
            val remember = settingsDataStore.rememberSearch.first()
            val savedSearch = settingsDataStore.lastSearch.first()
            bind.rememberSearchSwitch.isChecked = remember
            if (remember && savedSearch.isNotBlank()) {
                bind.historySearchView.setQuery(savedSearch, false)
                filterAssessments(savedSearch)
            }
        }
        bind.rememberSearchSwitch.setOnCheckedChangeListener { _, isChecked ->
                viewLifecycleOwner.lifecycleScope.launch {
                    settingsDataStore.setRememberSearch(isChecked)
                    if (!isChecked) {
                        settingsDataStore.saveLastSearch("")
                    }
                }
            }
        loadAssessments()
    }
    private fun filterAssessments(query: String) {
        val searchText = query.trim().lowercase()
        val filtered =
            if (searchText.isBlank()) {
                allAssessments
            } else {
            allAssessments.filter { assessment ->
            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val dateText =formatter.format(Date(assessment.timestamp)).lowercase()
            val scoreText = "${assessment.flaggedCount} / ${assessment.totalCount}".lowercase()
                dateText.contains(searchText) || scoreText.contains(searchText)
                }
            }
        assessments.clear()
        assessments.addAll(filtered)
        bind.historyRecyclerView.adapter?.notifyDataSetChanged()
    }
    private fun loadAssessments() {
        viewLifecycleOwner.lifecycleScope.launch {
            val savedAssessments = repository.getAssessment()
            allAssessments.clear()
            allAssessments.addAll(savedAssessments)
            assessments.clear()
            assessments.addAll(savedAssessments)
            bind.historyRecyclerView.adapter?.notifyDataSetChanged()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
    private class HistoryHolder(private val binding: ListItemAssessmentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(assessment: AssessmentEntity) {
            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val formattedDate = formatter.format(Date(assessment.timestamp))

            binding.assessmentDate.text =formattedDate
            binding.assessmentScore.text = "Score: ${assessment.flaggedCount} / ${assessment.totalCount}"
        }
    }

    private class HistoryAdapter(private val assessments: List<AssessmentEntity>) :
        RecyclerView.Adapter<HistoryHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryHolder {
            val inflater = LayoutInflater.from(parent.context)
            val binding = ListItemAssessmentBinding.inflate(inflater, parent,false)

            return HistoryHolder(binding)
        }
        override fun onBindViewHolder(holder: HistoryHolder, position: Int) {
            holder.bind(assessments[position])
        }
        override fun getItemCount(): Int {
            return assessments.size
        }
    }

}