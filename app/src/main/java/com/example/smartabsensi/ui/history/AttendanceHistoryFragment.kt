package com.example.smartabsensi.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartabsensi.FaceAttendApplication
import com.example.smartabsensi.R
import com.example.smartabsensi.data.local.AttendanceRecordEntity
import com.example.smartabsensi.data.local.AttendanceRecordStatus
import com.example.smartabsensi.data.repository.AttendanceRepository
import com.example.smartabsensi.databinding.FragmentAttendanceHistoryBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendanceHistoryFragment : Fragment() {

    private var _binding: FragmentAttendanceHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var historyAdapter: AttendanceHistoryAdapter
    private lateinit var repository: AttendanceRepository

    private enum class FilterMode { ALL, TODAY, PRESENT, LATE }
    private var currentFilter = FilterMode.ALL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAttendanceHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize repository
        val database = FaceAttendApplication.instance.database
        repository = AttendanceRepository(database.attendanceRecordDao())

        setupToolbar()
        setupRecyclerView()
        setupFilterChips()
        loadStats()
        observeRecords()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = AttendanceHistoryAdapter { record ->
            showRecordDetails(record)
        }

        binding.rvAttendance.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            when {
                checkedIds.contains(R.id.chipAll) -> {
                    currentFilter = FilterMode.ALL
                    observeRecords()
                }
                checkedIds.contains(R.id.chipToday) -> {
                    currentFilter = FilterMode.TODAY
                    observeTodayRecords()
                }
                checkedIds.contains(R.id.chipPresent) -> {
                    currentFilter = FilterMode.PRESENT
                    observeByStatus(AttendanceRecordStatus.PRESENT)
                }
                checkedIds.contains(R.id.chipLate) -> {
                    currentFilter = FilterMode.LATE
                    observeByStatus(AttendanceRecordStatus.LATE)
                }
            }
        }
    }

    private fun loadStats() {
        lifecycleScope.launch {
            try {
                val stats = repository.getOverallStats()
                binding.apply {
                    tvTotalCount.text = stats.total.toString()
                    tvPresentCount.text = stats.present.toString()
                    tvLateCount.text = stats.late.toString()
                }
            } catch (e: Exception) {
                // Handle error silently
            }
        }
    }

    private fun observeRecords() {
        lifecycleScope.launch {
            repository.getAllRecordsFlow().collectLatest { records ->
                updateUI(records)
            }
        }
    }

    private fun observeTodayRecords() {
        lifecycleScope.launch {
            repository.getTodayRecordsFlow().collectLatest { records ->
                updateUI(records)
            }
        }
    }

    private fun observeByStatus(status: AttendanceRecordStatus) {
        lifecycleScope.launch {
            repository.getRecordsByStatusFlow(status).collectLatest { records ->
                updateUI(records)
            }
        }
    }

    private fun updateUI(records: List<AttendanceRecordEntity>) {
        historyAdapter.submitList(records)

        if (records.isEmpty()) {
            binding.rvAttendance.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvAttendance.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
        }
    }

    private fun showRecordDetails(record: AttendanceRecordEntity) {
        val dateTimeFormat = SimpleDateFormat("EEEE, dd MMMM yyyy HH:mm", Locale("id", "ID"))
        
        val statusText = when (record.status) {
            AttendanceRecordStatus.PRESENT.name -> "Hadir"
            AttendanceRecordStatus.LATE.name -> "Terlambat"
            else -> "Tidak Hadir"
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(record.userName)
            .setMessage(
                "Event: ${record.eventTitle}\n\n" +
                "Waktu Check-in:\n${dateTimeFormat.format(Date(record.checkInTime))}\n\n" +
                "Status: $statusText\n" +
                "Kecocokan Wajah: ${String.format("%.1f%%", record.similarityScore * 100)}" +
                (if (!record.notes.isNullOrEmpty()) "\n\nCatatan: ${record.notes}" else "")
            )
            .setPositiveButton("Tutup", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Refresh stats when returning to this screen
        loadStats()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
