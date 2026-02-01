package com.example.smartabsensi.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.smartabsensi.FaceAttendApplication
import com.example.smartabsensi.R
import com.example.smartabsensi.data.repository.AttendanceRepository
import com.example.smartabsensi.data.repository.EventRepository
import com.example.smartabsensi.data.repository.FaceRepository
import com.example.smartabsensi.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

/**
 * Home Screen Fragment
 * - Menampilkan judul aplikasi
 * - Menu navigasi ke fitur-fitur utama
 * - Statistik ringkas
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var faceRepository: FaceRepository
    private lateinit var eventRepository: EventRepository
    private lateinit var attendanceRepository: AttendanceRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize repositories
        val database = FaceAttendApplication.instance.database
        faceRepository = FaceRepository(database.faceEmbeddingDao())
        eventRepository = EventRepository(database.eventDao())
        attendanceRepository = AttendanceRepository(database.attendanceRecordDao())

        setupClickListeners()
        loadStats()
    }

    private fun setupClickListeners() {
        // Main action cards
        binding.cardEnroll.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_enrollment)
        }

        binding.cardAttendance.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_attendance)
        }
        
        // Management cards
        binding.cardUsers.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_userList)
        }
        
        binding.cardEvents.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_eventList)
        }
        
        binding.cardHistory.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_attendanceHistory)
        }

        // Legacy buttons (hidden but kept for backward compatibility)
        binding.btnEnrollFace.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_enrollment)
        }

        binding.btnStartAttendance.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_attendance)
        }
    }
    
    private fun loadStats() {
        lifecycleScope.launch {
            try {
                // Load enrolled users count
                val enrolledCount = faceRepository.getEnrolledCount()
                binding.tvEnrolledCount.text = enrolledCount.toString()
                
                // Load active events count
                val activeEvents = eventRepository.getActiveEvents()
                binding.tvActiveEvents.text = activeEvents.size.toString()
                
                // Load today's attendance count
                // Using overall stats for now as proxy
                val stats = attendanceRepository.getOverallStats()
                binding.tvTodayAttendance.text = stats.total.toString()
            } catch (e: Exception) {
                // Silently handle errors
                binding.tvEnrolledCount.text = "0"
                binding.tvActiveEvents.text = "0"
                binding.tvTodayAttendance.text = "0"
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh stats when returning to home
        loadStats()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
