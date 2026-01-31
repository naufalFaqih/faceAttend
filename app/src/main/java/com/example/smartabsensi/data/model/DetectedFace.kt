package com.example.smartabsensi.data.model

import android.graphics.Bitmap
import android.graphics.RectF

/**
 * Data class untuk menyimpan hasil deteksi wajah
 */
data class DetectedFace(
    val boundingBox: RectF,
    val leftEyePosition: PointF?,
    val rightEyePosition: PointF?,
    val nosePosition: PointF?,
    val mouthLeftPosition: PointF?,
    val mouthRightPosition: PointF?,
    val headEulerAngleX: Float,  // Pitch (up/down)
    val headEulerAngleY: Float,  // Yaw (left/right)
    val headEulerAngleZ: Float,  // Roll (tilt)
    val leftEyeOpenProbability: Float?,
    val rightEyeOpenProbability: Float?,
    val smilingProbability: Float?,
    val trackingId: Int?
)

/**
 * Simple point class
 */
data class PointF(
    val x: Float,
    val y: Float
)

/**
 * Data class untuk face dengan bitmap yang sudah di-crop
 */
data class ProcessedFace(
    val detectedFace: DetectedFace,
    val croppedBitmap: Bitmap,
    val alignedBitmap: Bitmap
)
