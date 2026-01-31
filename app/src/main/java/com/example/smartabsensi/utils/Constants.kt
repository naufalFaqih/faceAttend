package com.example.smartabsensi.utils

/**
 * Constants untuk aplikasi FaceAttend
 */
object Constants {
    
    // ==================== MODEL CONFIG ====================
    const val MODEL_FILE_NAME = "mobile_face_net.tflite"
    const val MODEL_INPUT_SIZE = 112  // 112x112 pixels
    const val EMBEDDING_SIZE = 192    // Output embedding size
    
    // ==================== RECOGNITION THRESHOLDS ====================
    const val SIMILARITY_THRESHOLD = 0.55f      // Minimum similarity untuk match
    const val HIGH_CONFIDENCE_THRESHOLD = 0.7f  // High confidence match
    const val VERY_HIGH_CONFIDENCE = 0.8f       // Very high confidence
    
    // ==================== FACE DETECTION CONFIG ====================
    const val MIN_FACE_SIZE = 0.15f      // Minimum face size (% of frame)
    const val MAX_FACE_ANGLE_Y = 30f     // Maximum yaw angle (left/right)
    const val MAX_FACE_ANGLE_X = 20f     // Maximum pitch angle (up/down)
    const val MAX_FACE_ANGLE_Z = 15f     // Maximum roll angle (tilt)
    const val MIN_EYE_OPEN_PROBABILITY = 0.5f
    
    // ==================== FACE QUALITY THRESHOLDS ====================
    const val MIN_FACE_AREA_RATIO = 0.04f   // Min face area / image area
    const val MAX_FACE_AREA_RATIO = 0.9f    // Max face area / image area
    const val IDEAL_FACE_AREA_RATIO = 0.25f // Ideal face area ratio
    
    // ==================== ENROLLMENT CONFIG ====================
    const val MIN_ENROLLMENT_SAMPLES = 1     // Minimum samples for enrollment
    const val RECOMMENDED_SAMPLES = 3        // Recommended samples
    const val MAX_ENROLLMENT_SAMPLES = 5     // Maximum samples
    
    // ==================== CAMERA CONFIG ====================
    const val CAMERA_ANALYSIS_INTERVAL_MS = 200L  // Frame analysis interval
    const val CAMERA_TARGET_RESOLUTION_WIDTH = 640
    const val CAMERA_TARGET_RESOLUTION_HEIGHT = 480
    
    // ==================== UI CONFIG ====================
    const val SPLASH_DELAY_MS = 2000L
    const val PROCESSING_SIMULATION_DELAY_MS = 1500L
    
    // ==================== NORMALIZATION ====================
    const val NORMALIZE_MEAN = 127.5f
    const val NORMALIZE_STD = 128.0f
}
