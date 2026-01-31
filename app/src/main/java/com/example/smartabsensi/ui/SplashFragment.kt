package com.example.smartabsensi.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.smartabsensi.R
import com.example.smartabsensi.databinding.FragmentSplashBinding

/**
 * Splash Screen Fragment
 * - Menampilkan logo dan nama aplikasi
 * - Auto-navigate ke Home Screen setelah 2 detik
 */
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private val splashDelay = 2000L // 2 detik

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Auto navigate ke Home setelah delay
        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                findNavController().navigate(R.id.action_splash_to_home)
            }
        }, splashDelay)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
