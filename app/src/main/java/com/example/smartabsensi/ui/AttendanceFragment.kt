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
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.smartabsensi.FaceAttendApplication
import com.example.smartabsensi.R
import com.example.smartabsensi.camera.CameraManager
import com.example.smartabsensi.camera.FaceAnalyzer
import com.example.smartabsensi.data.local.FaceEmbeddingEntity
import com.example.smartabsensi.data.model.AttendanceStatus
import com.example.smartabsensi.data.model.DetectedFace
import com.example.smartabsensi.data.model.RecognitionResult
import com.example.smartabsensi.data.repository.FaceRepository
import com.example.smartabsensi.databinding.FragmentAttendanceBinding
import com.example.smartabsensi.ml.EmbeddingMatcher
import com.example.smartabsensi.ml.FaceDetectorProcessor
import com.example.smartabsensi.ml.FaceQualityChecker
import com.example.smartabsensi.ml.FaceRecognizer
import com.example.smartabsensi.utils.BitmapUtils
import com.example.smartabsensi.utils.Constants
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Attendance Screen Fragment
 * - CameraX preview dengan real-time face detection
 * - Automatic face recognition
 * - Navigate ke Result saat wajah dikenali
 */
class AttendanceFragment : Fragment() {

    private var _binding: FragmentAttendanceBinding? = null
    private val binding get() = _binding!!

    // Camera & ML components
    private lateinit var cameraManager: CameraManager
    private lateinit var faceDetector: FaceDetectorProcessor
    private lateinit var faceRecognizer: FaceRecognizer
    private lateinit var qualityChecker: FaceQualityChecker
    private lateinit var embeddingMatcher: EmbeddingMatcher
    private lateinit var repository: FaceRepository

    // State
    private var storedEmbeddings: List<FaceEmbeddingEntity> = emptyList()
    private var isProcessing = false
    private var isRecognized = false

    // Permission launcher
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            showMessage("Izin kamera diperlukan untuk absensi")
            binding.placeholderContainer.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAttendanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeComponents()
        setupToolbar()
        setupClickListeners()
        loadStoredEmbeddings()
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

        if (!faceRecognizer.isModelLoaded()) {
            showMessage("Model tidak tersedia")
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupClickListeners() {
        binding.btnStop.setOnClickListener {
            findNavController().navigate(R.id.action_attendance_to_home)
        }
    }

    private fun loadStoredEmbeddings() {
        lifecycleScope.launch {
            storedEmbeddings = repository.getAllEmbeddings()
            val count = storedEmbeddings.size
            withContext(Dispatchers.Main) {
                binding.tvEnrolledCount.text = "$count wajah terdaftar"

                if (count == 0) {
                    updateStatus("Belum ada wajah terdaftar. Silakan enroll terlebih dahulu.")
                }
            }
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
            // Skip jika sudah dikenali atau sedang proses
            if (isRecognized || isProcessing) return@runOnUiThread

            if (faces.isEmpty()) {
                binding.faceOverlayView.clear()
                updateStatus("Arahkan wajah ke kamera")
                showLoading(false)
                return@runOnUiThread
            }

            // Update overlay
            bitmap?.let { bmp ->
                binding.faceOverlayView.setFaces(
                    faces = faces,
                    imageWidth = bmp.width,
                    imageHeight = bmp.height,
                    isFrontCamera = true
                )
            }

            // Get best face
            val bestFace = qualityChecker.getBestFace(faces) ?: return@runOnUiThread

            // Check quality
            if (bitmap != null) {
                val quality = qualityChecker.checkQuality(bestFace, bitmap.width, bitmap.height)

                if (!quality.isAcceptable) {
                    updateStatus(quality.message)
                    return@runOnUiThread
                }
            }

            // Check if we have enrolled faces
            if (storedEmbeddings.isEmpty()) {
                updateStatus("Tidak ada wajah terdaftar")
                return@runOnUiThread
            }

            // Process recognition
            if (bitmap != null && !isProcessing) {
                processRecognition(bestFace, bitmap)
            }
        }
    }

    private fun processRecognition(face: DetectedFace, bitmap: Bitmap) {
        isProcessing = true
        showLoading(true)
        updateStatus("Mengenali wajah...")

        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.Default) {
                    // Extract embedding from detected face
                    val faceRect = Rect(
                        face.boundingBox.left.toInt(),
                        face.boundingBox.top.toInt(),
                        face.boundingBox.right.toInt(),
                        face.boundingBox.bottom.toInt()
                    )
                    val croppedFace = BitmapUtils.cropFace(bitmap, faceRect, 0.2f)
                    val embedding = faceRecognizer.extractEmbedding(croppedFace)

                    if (embedding == null) {
                        RecognitionResult.failed("Gagal mengekstrak fitur")
                    } else {
                        embeddingMatcher.findMatch(
                            queryEmbedding = embedding,
                            storedEmbeddings = storedEmbeddings,
                            threshold = Constants.SIMILARITY_THRESHOLD
                        )
                    }
                }

                withContext(Dispatchers.Main) {
                    showLoading(false)

                    when (result.status) {
                        AttendanceStatus.HADIR -> {
                            isRecognized = true
                            binding.faceOverlayView.setMatchStatus(true, result.userName)
                            updateStatus("✓ ${result.userName} dikenali!")

                            // Navigate to result after short delay
                            binding.root.postDelayed({
                                if (isAdded && !isDetached) {
                                    navigateToResult(result)
                                }
                            }, 1000)
                        }
                        AttendanceStatus.TIDAK_DIKENAL -> {
                            updateStatus("Wajah tidak dikenali (${String.format("%.0f", result.similarity * 100)}%)")
                            isProcessing = false
                        }
                        AttendanceStatus.GAGAL -> {
                            updateStatus("Gagal memproses")
                            isProcessing = false
                        }
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    isProcessing = false
                    updateStatus("Error: ${e.message}")
                }
            }
        }
    }

    private fun navigateToResult(result: RecognitionResult) {
        val bundle = bundleOf(
            "userName" to (result.userName ?: "Unknown"),
            "status" to result.status.name
        )
        findNavController().navigate(R.id.action_attendance_to_result, bundle)
    }

    private fun updateStatus(message: String) {
        binding.tvStatus.text = message
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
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
