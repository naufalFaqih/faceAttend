package com.example.smartabsensi.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.smartabsensi.data.model.DetectedFace
import com.example.smartabsensi.ml.FaceDetectorProcessor
import com.example.smartabsensi.utils.BitmapUtils
import com.example.smartabsensi.utils.Constants
import com.google.mlkit.vision.common.InputImage

/**
 * Image Analyzer untuk CameraX yang mendeteksi wajah
 * Menggunakan throttling untuk mengontrol frame rate
 */
class FaceAnalyzer(
    private val faceDetector: FaceDetectorProcessor,
    private val isFrontCamera: Boolean = true,
    private val onFacesDetected: (List<DetectedFace>, Bitmap?) -> Unit,
    private val onError: (Exception) -> Unit
) : ImageAnalysis.Analyzer {
    
    private var lastAnalyzedTimestamp = 0L
    private var isProcessing = false
    
    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val currentTimestamp = System.currentTimeMillis()
        
        // Throttle frame rate
        if (currentTimestamp - lastAnalyzedTimestamp < Constants.CAMERA_ANALYSIS_INTERVAL_MS) {
            imageProxy.close()
            return
        }
        
        // Skip jika masih processing frame sebelumnya
        if (isProcessing) {
            imageProxy.close()
            return
        }
        
        lastAnalyzedTimestamp = currentTimestamp
        isProcessing = true
        
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            isProcessing = false
            return
        }
        
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)
        
        // Convert to bitmap untuk diproses nanti
        val bitmap = try {
            BitmapUtils.imageProxyToBitmap(imageProxy)?.let { original ->
                if (isFrontCamera) {
                    BitmapUtils.mirrorBitmap(original)
                } else {
                    original
                }
            }
        } catch (e: Exception) {
            null
        }
        
        faceDetector.detectFaces(
            inputImage = inputImage,
            onSuccess = { faces ->
                // Adjust bounding boxes jika front camera (mirrored)
                val adjustedFaces = if (isFrontCamera && bitmap != null) {
                    faces.map { face ->
                        face.copy(
                            boundingBox = mirrorBoundingBox(
                                face.boundingBox,
                                bitmap.width.toFloat()
                            )
                        )
                    }
                } else {
                    faces
                }
                
                onFacesDetected(adjustedFaces, bitmap)
                imageProxy.close()
                isProcessing = false
            },
            onFailure = { exception ->
                onError(exception)
                imageProxy.close()
                isProcessing = false
            }
        )
    }
    
    /**
     * Mirror bounding box untuk front camera
     */
    private fun mirrorBoundingBox(
        boundingBox: android.graphics.RectF,
        imageWidth: Float
    ): android.graphics.RectF {
        return android.graphics.RectF(
            imageWidth - boundingBox.right,
            boundingBox.top,
            imageWidth - boundingBox.left,
            boundingBox.bottom
        )
    }
}
