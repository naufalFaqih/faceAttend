package com.example.smartabsensi.ml

import com.example.smartabsensi.data.model.DetectedFace
import com.example.smartabsensi.data.model.FaceQualityResult
import com.example.smartabsensi.data.model.QualityIssue
import com.example.smartabsensi.utils.Constants
import kotlin.math.abs

/**
 * Class untuk validasi kualitas wajah sebelum enrollment atau recognition
 */
class FaceQualityChecker {
    
    /**
     * Check kualitas wajah untuk enrollment
     * @param face DetectedFace yang akan di-check
     * @param imageWidth Lebar gambar asli
     * @param imageHeight Tinggi gambar asli
     * @return FaceQualityResult dengan status dan pesan
     */
    fun checkQuality(
        face: DetectedFace,
        imageWidth: Int,
        imageHeight: Int
    ): FaceQualityResult {
        val issues = mutableListOf<QualityIssue>()
        
        // Check face size
        val faceArea = face.boundingBox.width() * face.boundingBox.height()
        val imageArea = imageWidth * imageHeight
        val faceRatio = faceArea / imageArea
        
        when {
            faceRatio < Constants.MIN_FACE_AREA_RATIO -> {
                issues.add(QualityIssue.FACE_TOO_SMALL)
            }
            faceRatio > Constants.MAX_FACE_AREA_RATIO -> {
                issues.add(QualityIssue.FACE_TOO_LARGE)
            }
        }
        
        // Check face angle (yaw - left/right)
        if (abs(face.headEulerAngleY) > Constants.MAX_FACE_ANGLE_Y) {
            issues.add(QualityIssue.FACE_LOOKING_AWAY)
        }
        
        // Check face angle (pitch - up/down)
        if (abs(face.headEulerAngleX) > Constants.MAX_FACE_ANGLE_X) {
            issues.add(QualityIssue.FACE_TILTED)
        }
        
        // Check face angle (roll - tilt)
        if (abs(face.headEulerAngleZ) > Constants.MAX_FACE_ANGLE_Z) {
            issues.add(QualityIssue.FACE_TILTED)
        }
        
        // Check eyes open
        val leftEyeOpen = face.leftEyeOpenProbability ?: 1f
        val rightEyeOpen = face.rightEyeOpenProbability ?: 1f
        
        if (leftEyeOpen < Constants.MIN_EYE_OPEN_PROBABILITY || 
            rightEyeOpen < Constants.MIN_EYE_OPEN_PROBABILITY) {
            issues.add(QualityIssue.EYES_CLOSED)
        }
        
        // Check if face is centered (within middle 60% of frame)
        val centerX = face.boundingBox.centerX()
        val centerY = face.boundingBox.centerY()
        val marginX = imageWidth * 0.2f
        val marginY = imageHeight * 0.2f
        
        if (centerX < marginX || centerX > imageWidth - marginX ||
            centerY < marginY || centerY > imageHeight - marginY) {
            issues.add(QualityIssue.FACE_NOT_CENTERED)
        }
        
        // Generate result
        return if (issues.isEmpty()) {
            FaceQualityResult(
                isAcceptable = true,
                message = "Kualitas wajah baik",
                issues = emptyList()
            )
        } else {
            FaceQualityResult(
                isAcceptable = false,
                message = getMessageForIssues(issues),
                issues = issues
            )
        }
    }
    
    /**
     * Quick check untuk detection saja (tanpa full quality check)
     */
    fun quickCheck(faces: List<DetectedFace>): FaceQualityResult {
        return when {
            faces.isEmpty() -> FaceQualityResult(
                isAcceptable = false,
                message = "Tidak ada wajah terdeteksi",
                issues = listOf(QualityIssue.NO_FACE_DETECTED)
            )
            faces.size > 1 -> FaceQualityResult(
                isAcceptable = false,
                message = "Terdeteksi ${faces.size} wajah. Pastikan hanya satu wajah.",
                issues = listOf(QualityIssue.MULTIPLE_FACES)
            )
            else -> FaceQualityResult(
                isAcceptable = true,
                message = "Wajah terdeteksi",
                issues = emptyList()
            )
        }
    }
    
    /**
     * Get best face dari multiple detections (yang terbesar)
     */
    fun getBestFace(faces: List<DetectedFace>): DetectedFace? {
        return faces.maxByOrNull { 
            it.boundingBox.width() * it.boundingBox.height() 
        }
    }
    
    /**
     * Generate user-friendly message dari quality issues
     */
    private fun getMessageForIssues(issues: List<QualityIssue>): String {
        // Prioritize most important issue
        return when {
            QualityIssue.NO_FACE_DETECTED in issues -> "Tidak ada wajah terdeteksi"
            QualityIssue.MULTIPLE_FACES in issues -> "Pastikan hanya ada satu wajah"
            QualityIssue.FACE_TOO_SMALL in issues -> "Dekatkan wajah ke kamera"
            QualityIssue.FACE_TOO_LARGE in issues -> "Jauhkan wajah dari kamera"
            QualityIssue.FACE_LOOKING_AWAY in issues -> "Hadapkan wajah ke kamera"
            QualityIssue.FACE_TILTED in issues -> "Luruskan posisi kepala"
            QualityIssue.EYES_CLOSED in issues -> "Buka mata Anda"
            QualityIssue.FACE_NOT_CENTERED in issues -> "Posisikan wajah di tengah"
            QualityIssue.LOW_LIGHT in issues -> "Perbaiki pencahayaan"
            QualityIssue.BLURRY in issues -> "Jangan bergerak, gambar blur"
            else -> "Perbaiki posisi wajah"
        }
    }
}
