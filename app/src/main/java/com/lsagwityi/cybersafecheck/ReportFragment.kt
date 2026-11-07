package com.lsagwityi.cybersafecheck

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lsagwityi.cybersafecheck.database.CyberSafeDabase
import com.lsagwityi.cybersafecheck.database.ReportEntity
import com.lsagwityi.cybersafecheck.database.RiskRepository
import com.lsagwityi.cybersafecheck.databinding.FragmentReportBinding
import com.lsagwityi.cybersafecheck.databinding.ListItemReportBinding
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportFragment : Fragment() {

    private var binding: FragmentReportBinding? = null
    private val bind get() =checkNotNull(binding)
    private lateinit var repository: RiskRepository
    private val reports =mutableListOf<ReportEntity>()
    private var currentPhotoUri: Uri? = null
    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture())
    { success ->
        if (success) {
            currentPhotoUri?.let { uri ->
                binding?.reportPhotoPreview?.setImageURI(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = CyberSafeDabase.getInstance(requireContext())
        repository = RiskRepository(riskDao = database.riskDao(), assessmentDao = database.assessmentDao(),
                reportDao = database.reportDao())
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentReportBinding.inflate(inflater, container, false)
        return bind.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind.reportRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        bind.reportRecyclerView.adapter = ReportAdapter(reports)
        bind.takePhotoButton.setOnClickListener {
            takePhoto()
        }
        bind.saveReportButton.setOnClickListener {
            saveReport()
        }
        loadReports()
    }
    private fun saveReport() {
        val description = bind.reportDescription.text.toString().trim()
        if (description.isBlank()) {
            bind.reportDescription.error = "Please enter a description"
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            repository.saveReport(description = description, photoUri = currentPhotoUri.toString())
            bind.reportDescription.text?.clear()
            currentPhotoUri = null
            bind.reportPhotoPreview.setImageDrawable(null)
            loadReports()
        }
    }
    private fun loadReports() {
        viewLifecycleOwner.lifecycleScope.launch {
            val savedReports = repository.getReports()
            reports.clear()
            reports.addAll(savedReports)
            bind.reportRecyclerView.adapter?.notifyDataSetChanged()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
    private class ReportHolder(private val binding: ListItemReportBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(report: ReportEntity) {
            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            binding.reportItemDate.text = formatter.format(Date(report.timestamp))
            binding.reportItemDescription.text = report.description
            if (report.photoUri.isNullOrBlank()) {
                binding.reportItemImage.setImageDrawable(null)
            } else {
                val uri = Uri.parse(report.photoUri)
                binding.reportItemImage.setImageURI(uri)
            }
        }
    }
    private class ReportAdapter(private val reports: List<ReportEntity>):
        RecyclerView.Adapter<ReportHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportHolder {
           val inflater = LayoutInflater.from(parent.context)
           val binding = ListItemReportBinding.inflate(inflater, parent, false)
            return ReportHolder(binding)
        }
        override fun onBindViewHolder(holder: ReportHolder, position: Int) {
            holder.bind(reports[position])
        }
        override fun getItemCount(): Int {
            return reports.size
        }
    }

    private fun takePhoto() {
        val photoDirectory = File(requireContext().filesDir, "report_photos")
        if (!photoDirectory.exists()) {
            photoDirectory.mkdirs()
        }
        val photoFile =File(photoDirectory, "report_${System.currentTimeMillis()}.jpg")
        val uri =FileProvider.getUriForFile(requireContext(), "${requireContext()
            .packageName}.fileprovider", photoFile)
        currentPhotoUri = uri
        takePhoto.launch(uri)
    }
}