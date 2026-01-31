package com.example.smartabsensi.camera

import android.content.Context
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.smartabsensi.utils.Constants
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Manager untuk mengatur CameraX lifecycle dan configuration
 */
class CameraManager(private val context: Context) {
    
    private var cameraProvider: ProcessCameraProvider? = null
    private var preview: Preview? = null
    private var imageAnalysis: ImageAnalysis? = null
    private var cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    
    private var currentCameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
    
    /**
     * Start camera dengan preview dan analysis
     * @param lifecycleOwner Lifecycle owner (Activity/Fragment)
     * @param previewView PreviewView untuk menampilkan preview
     * @param analyzer ImageAnalysis.Analyzer untuk proses frame
     * @param useFrontCamera Gunakan kamera depan (default: true)
     */
    fun startCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        analyzer: ImageAnalysis.Analyzer,
        useFrontCamera: Boolean = true
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            
            // Setup camera selector
            currentCameraSelector = if (useFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            
            // Setup preview
            preview = Preview.Builder()
                .setTargetResolution(Size(
                    Constants.CAMERA_TARGET_RESOLUTION_WIDTH,
                    Constants.CAMERA_TARGET_RESOLUTION_HEIGHT
                ))
                .build()
                .also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
            
            // Setup image analysis
            imageAnalysis = ImageAnalysis.Builder()
                .setTargetResolution(Size(
                    Constants.CAMERA_TARGET_RESOLUTION_WIDTH,
                    Constants.CAMERA_TARGET_RESOLUTION_HEIGHT
                ))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, analyzer)
                }
            
            // Bind use cases
            try {
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(
                    lifecycleOwner,
                    currentCameraSelector,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
        }, ContextCompat.getMainExecutor(context))
    }
    
    /**
     * Switch antara kamera depan dan belakang
     */
    fun switchCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        analyzer: ImageAnalysis.Analyzer
    ) {
        val useFrontCamera = currentCameraSelector != CameraSelector.DEFAULT_FRONT_CAMERA
        startCamera(lifecycleOwner, previewView, analyzer, useFrontCamera)
    }
    
    /**
     * Check apakah sedang menggunakan kamera depan
     */
    fun isUsingFrontCamera(): Boolean {
        return currentCameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA
    }
    
    /**
     * Stop camera dan release resources
     */
    fun stopCamera() {
        cameraProvider?.unbindAll()
    }
    
    /**
     * Shutdown executor
     */
    fun shutdown() {
        stopCamera()
        cameraExecutor.shutdown()
    }
}
