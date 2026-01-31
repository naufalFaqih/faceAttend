package com.example.smartabsensi.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.smartabsensi.R
import com.example.smartabsensi.databinding.FragmentHomeBinding

/**
 * Home Screen Fragment
 * - Menampilkan judul aplikasi
 * - 2 button utama: Enroll Face & Start Attendance
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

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

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Navigate to Enrollment Screen
        binding.btnEnrollFace.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_enrollment)
        }

        // Navigate to Attendance Screen
        binding.btnStartAttendance.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_attendance)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
