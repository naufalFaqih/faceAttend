package com.example.smartabsensi.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.smartabsensi.R
import com.example.smartabsensi.databinding.FragmentResultBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Result Screen Fragment
 * - Menampilkan hasil absensi
 * - Icon status (✓ atau ✗)
 * - Info: nama, status, timestamp
 * - Button: Kembali ke Home & Coba Lagi
 */
class ResultFragment : Fragment() {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get arguments
        val userName = arguments?.getString("userName") ?: "Unknown"
        val status = arguments?.getString("status") ?: "TIDAK DIKENAL"

        displayResult(userName, status)
        setupClickListeners()
    }

    private fun displayResult(userName: String, status: String) {
        // Set user name
        binding.tvUserName.text = userName

        // Set status and styling based on result
        when (status) {
            "HADIR" -> {
                binding.ivStatusIcon.setImageResource(R.drawable.ic_check_circle)
                binding.tvStatusResult.text = getString(R.string.status_present)
                binding.tvStatusResult.setTextColor(resources.getColor(R.color.success, null))
                binding.tvStatus.text = getString(R.string.status_present)
                binding.tvStatus.setTextColor(resources.getColor(R.color.success, null))
            }
            "GAGAL" -> {
                binding.ivStatusIcon.setImageResource(R.drawable.ic_error_circle)
                binding.tvStatusResult.text = getString(R.string.status_failed)
                binding.tvStatusResult.setTextColor(resources.getColor(R.color.error, null))
                binding.tvStatus.text = getString(R.string.status_failed)
                binding.tvStatus.setTextColor(resources.getColor(R.color.error, null))
            }
            "TIDAK DIKENAL" -> {
                binding.ivStatusIcon.setImageResource(R.drawable.ic_unknown)
                binding.tvStatusResult.text = getString(R.string.status_unknown)
                binding.tvStatusResult.setTextColor(resources.getColor(R.color.warning, null))
                binding.tvStatus.text = getString(R.string.status_unknown)
                binding.tvStatus.setTextColor(resources.getColor(R.color.warning, null))
            }
        }

        // Set current timestamp
        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        binding.tvTimestamp.text = dateFormat.format(Date())
    }

    private fun setupClickListeners() {
        // Back to Home Button
        binding.btnBackHome.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_home)
        }

        // Try Again Button - kembali ke Attendance
        binding.btnTryAgain.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_attendance)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
