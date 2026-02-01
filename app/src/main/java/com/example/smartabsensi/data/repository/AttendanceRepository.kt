package com.example.smartabsensi.data.repository

import com.example.smartabsensi.data.local.AttendanceRecordDao
import com.example.smartabsensi.data.local.AttendanceRecordEntity
import com.example.smartabsensi.data.local.AttendanceRecordStatus
import com.example.smartabsensi.data.local.AttendanceWithDetails
import com.example.smartabsensi.data.local.EventEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Repository untuk operasi Attendance Record
 */
class AttendanceRepository(private val attendanceDao: AttendanceRecordDao) {
    
    /**
     * Record attendance (check-in)
     * @return ID of the created record, or -1 if user already checked in
     */
    suspend fun recordAttendance(
        userId: Int,
        userName: String,
        event: EventEntity,
        similarityScore: Float,
        notes: String? = null
    ): Long {
        // Check if already checked in
        if (attendanceDao.hasUserCheckedIn(userId, event.id)) {
            return -1
        }
        
        val checkInTime = System.currentTimeMillis()
        val status = determineStatus(event, checkInTime)
        
        val record = AttendanceRecordEntity(
            userId = userId,
            eventId = event.id,
            userName = userName,
            eventTitle = event.title,
            checkInTime = checkInTime,
            status = status.name,
            similarityScore = similarityScore,
            notes = notes
        )
        
        return attendanceDao.insert(record)
    }
    
    /**
     * Determine attendance status based on event start time and late threshold
     */
    private fun determineStatus(event: EventEntity, checkInTime: Long): AttendanceRecordStatus {
        val eventStartMillis = getEventStartTimeMillis(event)
        val lateThresholdMillis = event.lateThresholdMinutes * 60 * 1000L
        
        return when {
            checkInTime <= eventStartMillis + lateThresholdMillis -> AttendanceRecordStatus.PRESENT
            else -> AttendanceRecordStatus.LATE
        }
    }
    
    /**
     * Convert event date and start time to millis
     */
    private fun getEventStartTimeMillis(event: EventEntity): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = event.eventDate
        
        // Parse start time (HH:mm)
        val timeParts = event.startTime.split(":")
        if (timeParts.size == 2) {
            calendar.set(Calendar.HOUR_OF_DAY, timeParts[0].toIntOrNull() ?: 0)
            calendar.set(Calendar.MINUTE, timeParts[1].toIntOrNull() ?: 0)
        }
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        return calendar.timeInMillis
    }
    
    /**
     * Check if user has already checked in for event
     */
    suspend fun hasUserCheckedIn(userId: Int, eventId: Int): Boolean {
        return attendanceDao.hasUserCheckedIn(userId, eventId)
    }
    
    /**
     * Get attendance record for user and event
     */
    suspend fun getRecord(userId: Int, eventId: Int): AttendanceRecordEntity? {
        return attendanceDao.getRecord(userId, eventId)
    }
    
    /**
     * Get all attendance records
     */
    suspend fun getAllRecords(): List<AttendanceRecordEntity> {
        return attendanceDao.getAllRecords()
    }
    
    /**
     * Get all attendance records as Flow
     */
    fun getAllRecordsFlow(): Flow<List<AttendanceRecordEntity>> {
        return attendanceDao.getAllRecordsFlow()
    }
    
    /**
     * Get attendance records by event
     */
    suspend fun getRecordsByEvent(eventId: Int): List<AttendanceRecordEntity> {
        return attendanceDao.getRecordsByEvent(eventId)
    }
    
    /**
     * Get attendance records by event as Flow
     */
    fun getRecordsByEventFlow(eventId: Int): Flow<List<AttendanceRecordEntity>> {
        return attendanceDao.getRecordsByEventFlow(eventId)
    }
    
    /**
     * Get attendance records by user
     */
    suspend fun getRecordsByUser(userId: Int): List<AttendanceRecordEntity> {
        return attendanceDao.getRecordsByUser(userId)
    }
    
    /**
     * Get attendance records by user as Flow
     */
    fun getRecordsByUserFlow(userId: Int): Flow<List<AttendanceRecordEntity>> {
        return attendanceDao.getRecordsByUserFlow(userId)
    }
    
    /**
     * Get attendance with full details
     */
    suspend fun getAttendanceWithDetails(): List<AttendanceWithDetails> {
        return attendanceDao.getAttendanceWithDetails()
    }
    
    /**
     * Get attendance with full details as Flow
     */
    fun getAttendanceWithDetailsFlow(): Flow<List<AttendanceWithDetails>> {
        return attendanceDao.getAttendanceWithDetailsFlow()
    }
    
    /**
     * Get attendance by user with details
     */
    fun getAttendanceByUserWithDetailsFlow(userId: Int): Flow<List<AttendanceWithDetails>> {
        return attendanceDao.getAttendanceByUserWithDetailsFlow(userId)
    }
    
    /**
     * Get attendance count for event
     */
    suspend fun getAttendanceCountForEvent(eventId: Int): Int {
        return attendanceDao.getAttendanceCountForEvent(eventId)
    }
    
    /**
     * Get attendance statistics for event
     */
    suspend fun getAttendanceStats(eventId: Int): AttendanceStats {
        val present = attendanceDao.getAttendanceCountByStatus(eventId, AttendanceRecordStatus.PRESENT.name)
        val late = attendanceDao.getAttendanceCountByStatus(eventId, AttendanceRecordStatus.LATE.name)
        val total = present + late
        return AttendanceStats(present, late, total)
    }
    
    /**
     * Delete attendance record
     */
    suspend fun deleteRecord(recordId: Int) {
        attendanceDao.deleteById(recordId)
    }
    
    /**
     * Delete all records for event
     */
    suspend fun deleteByEvent(eventId: Int) {
        attendanceDao.deleteByEvent(eventId)
    }
    
    /**
     * Delete all records for user
     */
    suspend fun deleteByUser(userId: Int) {
        attendanceDao.deleteByUser(userId)
    }
    
    /**
     * Get today's attendance records
     */
    fun getTodayRecordsFlow(): Flow<List<AttendanceRecordEntity>> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis
        
        return attendanceDao.getTodayRecordsFlow(startOfDay, endOfDay)
    }
    
    /**
     * Get records by status as Flow
     */
    fun getRecordsByStatusFlow(status: AttendanceRecordStatus): Flow<List<AttendanceRecordEntity>> {
        return attendanceDao.getRecordsByStatusFlow(status.name)
    }
    
    /**
     * Get overall statistics
     */
    suspend fun getOverallStats(): AttendanceStats {
        val present = attendanceDao.getTotalCountByStatus(AttendanceRecordStatus.PRESENT.name)
        val late = attendanceDao.getTotalCountByStatus(AttendanceRecordStatus.LATE.name)
        val total = present + late
        return AttendanceStats(present, late, total)
    }
}

/**
 * Data class untuk statistik attendance
 */
data class AttendanceStats(
    val present: Int,
    val late: Int,
    val total: Int
)
