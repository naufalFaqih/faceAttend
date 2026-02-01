package com.example.smartabsensi.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan data Event/Jadwal
 */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    @ColumnInfo(name = "title")
    val title: String,
    
    @ColumnInfo(name = "description")
    val description: String? = null,
    
    @ColumnInfo(name = "event_date")
    val eventDate: Long,  // Date in millis (date only, no time)
    
    @ColumnInfo(name = "start_time")
    val startTime: String,  // Format: "HH:mm"
    
    @ColumnInfo(name = "end_time")
    val endTime: String,  // Format: "HH:mm"
    
    @ColumnInfo(name = "late_threshold_minutes")
    val lateThresholdMinutes: Int = 15,  // Minutes after start time = late
    
    @ColumnInfo(name = "location")
    val location: String? = null,
    
    @ColumnInfo(name = "event_type")
    val eventType: String = EventType.CLASS.name,  // CLASS, MEETING, EXAM, OTHER
    
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Enum untuk tipe event
 */
enum class EventType {
    CLASS,      // Kelas/Perkuliahan
    MEETING,    // Rapat
    EXAM,       // Ujian
    TRAINING,   // Pelatihan
    OTHER       // Lainnya
}
