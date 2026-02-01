package com.example.smartabsensi.data.model

/**
 * Hasil recognition wajah
 */
data class RecognitionResult(
    val isRecognized: Boolean,
    val userName: String?,
    val userId: Int?,
    val similarity: Float,
    val status: AttendanceStatus,
    val confidence: String
) {
    companion object {
        fun recognized(userName: String, userId: Int, similarity: Float): RecognitionResult {
            val confidence = when {
                similarity >= 0.7f -> "Tinggi"
                similarity >= 0.55f -> "Sedang"
                else -> "Rendah"
            }
            return RecognitionResult(
                isRecognized = true,
                userName = userName,
                userId = userId,
                similarity = similarity,
                status = AttendanceStatus.HADIR,
                confidence = confidence
            )
        }
        
        fun unknown(similarity: Float = 0f): RecognitionResult {
            return RecognitionResult(
                isRecognized = false,
                userName = null,
                userId = null,
                similarity = similarity,
                status = AttendanceStatus.TIDAK_DIKENAL,
                confidence = "-"
            )
        }
        
        fun failed(message: String = "Gagal memproses"): RecognitionResult {
            return RecognitionResult(
                isRecognized = false,
                userName = message,
                userId = null,
                similarity = 0f,
                status = AttendanceStatus.GAGAL,
                confidence = "-"
            )
        }
    }
}

/**
 * Status absensi
 */
enum class AttendanceStatus {
    HADIR,
    TIDAK_DIKENAL,
    GAGAL
}
