package com.example.smartabsensi.data.model

/**
 * Quality check result untuk face enrollment
 */
data class FaceQualityResult(
    val isAcceptable: Boolean,
    val message: String,
    val issues: List<QualityIssue> = emptyList()
)

/**
 * Jenis masalah kualitas wajah
 */
enum class QualityIssue {
    FACE_TOO_SMALL,
    FACE_TOO_LARGE,
    FACE_NOT_CENTERED,
    FACE_TILTED,
    FACE_LOOKING_AWAY,
    EYES_CLOSED,
    MULTIPLE_FACES,
    NO_FACE_DETECTED,
    LOW_LIGHT,
    BLURRY
}
