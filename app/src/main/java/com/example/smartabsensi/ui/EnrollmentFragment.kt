package com.example.smartabsensi.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.smartabsensi.FaceAttendApplication
import com.example.smartabsensi.R
import com.example.smartabsensi.camera.CameraManager
import com.example.smartabsensi.camera.FaceAnalyzer
import com.example.smartabsensi.data.model.DetectedFace
import com.example.smartabsensi.data.repository.FaceRepository
import com.example.smartabsensi.databinding.FragmentEnrollmentBinding
import com.example.smartabsensi.ml.EmbeddingMatcher
import com.example.smartabsensi.ml.FaceDetectorProcessor
import com.example.smartabsensi.ml.FaceQualityChecker
import com.example.smartabsensi.ml.FaceRecognizer
import com.example.smartabsensi.utils.BitmapUtils
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Enrollment Screen Fragment
 * - CameraX preview dengan face detection
 * - Input nama pengguna
 * - Capture dan simpan face embedding
 */
class EnrollmentFragment : Fragment() {

    private var _binding: FragmentEnrollmentBinding? = null
    private val binding get() = _binding!!

    // Camera & ML components
    private lateinit var cameraManager: CameraManager
    private lateinit var faceDetector: FaceDetectorProcessor
    private lateinit var faceRecognizer: FaceRecognizer
    private lateinit var qualityChecker: FaceQualityChecker
    private lateinit var embeddingMatcher: EmbeddingMatcher
    private lateinit var repository: FaceRepository

    // State
    private var currentFace: DetectedFace? = null
    private var currentBitmap: Bitmap? = null
    private var capturedEmbeddings = mutableListOf<FloatArray>()
    private var isCapturing = false

    // Permission launcher
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            showMessage("Izin kamera diperlukan untuk enrollment")
            binding.placeholderContainer.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEnrollmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeComponents()
        setupToolbar()
        setupClickListeners()
        checkCameraPermission()
    }

    private fun initializeComponents() {
        cameraManager = CameraManager(requireContext())
        faceDetector = FaceDetectorProcessor()
        faceRecognizer = FaceRecognizer(requireContext())
        qualityChecker = FaceQualityChecker()
        embeddingMatcher = EmbeddingMatcher()

        val database = (requireActivity().application as FaceAttendApplication).database
        repository = FaceRepository(database.faceEmbeddingDao())

        // Check if model loaded with detailed error
        if (!faceRecognizer.isModelLoaded()) {
            val error = faceRecognizer.getLoadError() ?: "File model tidak ditemukan"
            showMessage("Model error: $error")
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupClickListeners() {
        binding.btnStartEnrollment.setOnClickListener {
            val userName = binding.etUserName.text.toString().trim()

            if (userName.isEmpty()) {
                binding.tilUserName.error = getString(R.string.error_name_empty)
                return@setOnClickListener
            }
            binding.tilUserName.error = null

            captureAndEnroll(userName)
        }

        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                startCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun startCamera() {
        binding.placeholderContainer.visibility = View.GONE

        val faceAnalyzer = FaceAnalyzer(
            faceDetector = faceDetector,
            isFrontCamera = true,
            onFacesDetected = { faces, bitmap ->
                handleFaceDetection(faces, bitmap)
            },
            onError = { exception ->
                activity?.runOnUiThread {
                    updateStatus("Error: ${exception.message}")
                }
            }
        )

        cameraManager.startCamera(
            lifecycleOwner = viewLifecycleOwner,
            previewView = binding.previewView,
            analyzer = faceAnalyzer,
            useFrontCamera = true
        )
    }

    private fun handleFaceDetection(faces: List<DetectedFace>, bitmap: Bitmap?) {
        activity?.runOnUiThread {
            if (isCapturing) return@runOnUiThread

            currentBitmap = bitmap

            if (faces.isEmpty()) {
                currentFace = null
                binding.faceOverlayView.clear()
                updateStatus("Posisikan wajah di frame")
                return@runOnUiThread
            }

            // Get best face (largest)
            val bestFace = qualityChecker.getBestFace(faces)
            currentFace = bestFace

            // Update overlay
            bitmap?.let { bmp ->
                binding.faceOverlayView.setFaces(
                    faces = faces,
                    imageWidth = bmp.width,
                    imageHeight = bmp.height,
                    isFrontCamera = true
                )
            }

            // Check quality
            if (bestFace != null && bitmap != null) {
                val quality = qualityChecker.checkQuality(
                    bestFace,
                    bitmap.width,
                    bitmap.height
                )

                if (quality.isAcceptable) {
                    updateStatus("✓ Wajah terdeteksi - Siap capture")
                } else {
                    updateStatus(quality.message)
                }
            }
        }
    }

    private fun captureAndEnroll(userName: String) {
        val face = currentFace
        val bitmap = currentBitmap

        if (face == null || bitmap == null) {
            showMessage("Tidak ada wajah terdeteksi")
            return
        }

        // Check quality
        val quality = qualityChecker.checkQuality(face, bitmap.width, bitmap.height)
        if (!quality.isAcceptable) {
            showMessage(quality.message)
            return
        }

        isCapturing = true
        showLoading(true)
        updateStatus("Memproses wajah...")

        lifecycleScope.launch {
            try {
                // Check if user already exists
                if (repository.isUserExists(userName)) {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        isCapturing = false
                        showMessage("Nama '$userName' sudah terdaftar")
                    }
                    return@launch
                }

                // Extract embedding
                val embedding = withContext(Dispatchers.Default) {
                    val faceRect = Rect(
                        face.boundingBox.left.toInt(),
                        face.boundingBox.top.toInt(),
                        face.boundingBox.right.toInt(),
                        face.boundingBox.bottom.toInt()
                    )
                    val croppedFace = BitmapUtils.cropFace(bitmap, faceRect, 0.2f)
                    faceRecognizer.extractEmbedding(croppedFace)
                }

                if (embedding == null) {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        isCapturing = false
                        val errorMsg = faceRecognizer.getLoadError() 
                            ?: "Gagal mengekstrak fitur wajah. Cek Logcat dengan tag 'FaceRecognizer'"
                        showMessage(errorMsg)
                    }
                    return@launch
                }

                // Save to database
                val id = repository.enrollFace(userName, embedding, 1)

                withContext(Dispatchers.Main) {
                    showLoading(false)
                    isCapturing = false

                    if (id > 0) {
                        Snackbar.make(
                            binding.root,
                            "Berhasil mendaftarkan $userName!",
                            Snackbar.LENGTH_LONG
                        ).show()

                        // Navigate back after delay
                        binding.root.postDelayed({
                            if (isAdded) {
                                findNavController().navigate(R.id.action_enrollment_to_home)
                            }
                        }, 1500)
                    } else {
                        showMessage("Gagal menyimpan data")
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    isCapturing = false
                    showMessage("Error: ${e.message}")
                }
            }
        }
    }

    private fun updateStatus(message: String) {
        binding.tvInstruction.text = message
    }

    private fun showLoading(show: Boolean) {
        binding.progressContainer.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnStartEnrollment.isEnabled = !show
        binding.btnCancel.isEnabled = !show
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cameraManager.shutdown()
        faceDetector.close()
        faceRecognizer.close()
        _binding = null
    }
}
