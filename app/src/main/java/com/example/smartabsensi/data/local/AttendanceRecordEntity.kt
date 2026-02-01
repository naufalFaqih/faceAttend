package com.example.smartabsensi.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan riwayat attendance
 */
@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = FaceEmbeddingEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["event_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["event_id"]),
        Index(value = ["check_in_time"])
    ]
)
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    @ColumnInfo(name = "user_id")
    val userId: Int,
    
    @ColumnInfo(name = "event_id")
    val eventId: Int,
    
    @ColumnInfo(name = "user_name")
    val userName: String,  // Denormalized for quick access
    
    @ColumnInfo(name = "event_title")
    val eventTitle: String,  // Denormalized for quick access
    
    @ColumnInfo(name = "check_in_time")
    val checkInTime: Long,
    
    @ColumnInfo(name = "status")
    val status: String = AttendanceRecordStatus.PRESENT.name,  // PRESENT, LATE, ABSENT
    
    @ColumnInfo(name = "similarity_score")
    val similarityScore: Float,  // Recognition confidence
    
    @ColumnInfo(name = "notes")
    val notes: String? = null,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Enum untuk status attendance
 */
enum class AttendanceRecordStatus {
    PRESENT,    // Hadir tepat waktu
    LATE,       // Hadir terlambat
    ABSENT      // Tidak hadir (untuk marking manual)
}

/**
 * Data class untuk menampilkan attendance dengan info lengkap
 */
data class AttendanceWithDetails(
    val id: Int,
    val userId: Int,
    val userName: String,
    val eventId: Int,
    val eventTitle: String,
    val eventDate: Long,
    val startTime: String,
    val checkInTime: Long,
    val status: String,
    val similarityScore: Float
)
