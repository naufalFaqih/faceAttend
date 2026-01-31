package com.example.smartabsensi.ml

import android.graphics.PointF
import android.graphics.RectF
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import com.example.smartabsensi.data.model.DetectedFace
import com.example.smartabsensi.utils.Constants
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.example.smartabsensi.data.model.PointF as ModelPointF

/**
 * Wrapper class untuk ML Kit Face Detection
 * Mendeteksi wajah dan mengekstrak landmarks
 */
class FaceDetectorProcessor {
    
    private val detector: FaceDetector
    
    init {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
            .setMinFaceSize(Constants.MIN_FACE_SIZE)
            .enableTracking()
            .build()
        
        detector = FaceDetection.getClient(options)
    }
    
    /**
     * Detect faces dalam gambar (suspend function untuk coroutines)
     */
    suspend fun detectFaces(inputImage: InputImage): List<DetectedFace> {
        return suspendCancellableCoroutine { continuation ->
            detector.process(inputImage)
                .addOnSuccessListener { faces ->
                    val detectedFaces = faces.map { face ->
                        mapToDetectedFace(face)
                    }
                    continuation.resume(detectedFaces)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
        }
    }
    
    /**
     * Detect faces dengan callback (untuk non-coroutine usage)
     */
    fun detectFaces(
        inputImage: InputImage,
        onSuccess: (List<DetectedFace>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        detector.process(inputImage)
            .addOnSuccessListener { faces ->
                val detectedFaces = faces.map { face ->
                    mapToDetectedFace(face)
                }
                onSuccess(detectedFaces)
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
    
    /**
     * Map ML Kit Face ke DetectedFace model
     */
    private fun mapToDetectedFace(face: Face): DetectedFace {
        return DetectedFace(
            boundingBox = RectF(face.boundingBox),
            leftEyePosition = face.getLandmark(FaceLandmark.LEFT_EYE)?.position?.toModelPointF(),
            rightEyePosition = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position?.toModelPointF(),
            nosePosition = face.getLandmark(FaceLandmark.NOSE_BASE)?.position?.toModelPointF(),
            mouthLeftPosition = face.getLandmark(FaceLandmark.MOUTH_LEFT)?.position?.toModelPointF(),
            mouthRightPosition = face.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position?.toModelPointF(),
            headEulerAngleX = face.headEulerAngleX,
            headEulerAngleY = face.headEulerAngleY,
            headEulerAngleZ = face.headEulerAngleZ,
            leftEyeOpenProbability = face.leftEyeOpenProbability,
            rightEyeOpenProbability = face.rightEyeOpenProbability,
            smilingProbability = face.smilingProbability,
            trackingId = face.trackingId
        )
    }
    
    /**
     * Extension function untuk konversi PointF
     */
    private fun PointF.toModelPointF(): ModelPointF {
        return ModelPointF(this.x, this.y)
    }
    
    /**
     * Close detector dan release resources
     */
    fun close() {
        detector.close()
    }
}
