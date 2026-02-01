package com.example.smartabsensi.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi database Attendance Record
 */
@Dao
interface AttendanceRecordDao {
    
    /**
     * Insert attendance record
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AttendanceRecordEntity): Long
    
    /**
     * Update attendance record
     */
    @Update
    suspend fun update(record: AttendanceRecordEntity)
    
    /**
     * Delete attendance record
     */
    @Delete
    suspend fun delete(record: AttendanceRecordEntity)
    
    /**
     * Delete by ID
     */
    @Query("DELETE FROM attendance_records WHERE id = :recordId")
    suspend fun deleteById(recordId: Int)
    
    /**
     * Get all attendance records
     */
    @Query("SELECT * FROM attendance_records ORDER BY check_in_time DESC")
    suspend fun getAllRecords(): List<AttendanceRecordEntity>
    
    /**
     * Get all attendance records as Flow
     */
    @Query("SELECT * FROM attendance_records ORDER BY check_in_time DESC")
    fun getAllRecordsFlow(): Flow<List<AttendanceRecordEntity>>
    
    /**
     * Get attendance records by event ID
     */
    @Query("SELECT * FROM attendance_records WHERE event_id = :eventId ORDER BY check_in_time DESC")
    suspend fun getRecordsByEvent(eventId: Int): List<AttendanceRecordEntity>
    
    /**
     * Get attendance records by event ID as Flow
     */
    @Query("SELECT * FROM attendance_records WHERE event_id = :eventId ORDER BY check_in_time DESC")
    fun getRecordsByEventFlow(eventId: Int): Flow<List<AttendanceRecordEntity>>
    
    /**
     * Get attendance records by user ID
     */
    @Query("SELECT * FROM attendance_records WHERE user_id = :userId ORDER BY check_in_time DESC")
    suspend fun getRecordsByUser(userId: Int): List<AttendanceRecordEntity>
    
    /**
     * Get attendance records by user ID as Flow
     */
    @Query("SELECT * FROM attendance_records WHERE user_id = :userId ORDER BY check_in_time DESC")
    fun getRecordsByUserFlow(userId: Int): Flow<List<AttendanceRecordEntity>>
    
    /**
     * Check if user already checked in for event
     */
    @Query("SELECT EXISTS(SELECT 1 FROM attendance_records WHERE user_id = :userId AND event_id = :eventId)")
    suspend fun hasUserCheckedIn(userId: Int, eventId: Int): Boolean
    
    /**
     * Get attendance record for user and event
     */
    @Query("SELECT * FROM attendance_records WHERE user_id = :userId AND event_id = :eventId LIMIT 1")
    suspend fun getRecord(userId: Int, eventId: Int): AttendanceRecordEntity?
    
    /**
     * Get attendance count for event
     */
    @Query("SELECT COUNT(*) FROM attendance_records WHERE event_id = :eventId")
    suspend fun getAttendanceCountForEvent(eventId: Int): Int
    
    /**
     * Get attendance count by status for event
     */
    @Query("SELECT COUNT(*) FROM attendance_records WHERE event_id = :eventId AND status = :status")
    suspend fun getAttendanceCountByStatus(eventId: Int, status: String): Int
    
    /**
     * Get total attendance count
     */
    @Query("SELECT COUNT(*) FROM attendance_records")
    suspend fun getTotalAttendanceCount(): Int
    
    /**
     * Get attendance with event details
     */
    @Query("""
        SELECT ar.id, ar.user_id as userId, ar.user_name as userName, 
               ar.event_id as eventId, ar.event_title as eventTitle,
               e.event_date as eventDate, e.start_time as startTime,
               ar.check_in_time as checkInTime, ar.status, ar.similarity_score as similarityScore
        FROM attendance_records ar
        INNER JOIN events e ON ar.event_id = e.id
        ORDER BY ar.check_in_time DESC
    """)
    suspend fun getAttendanceWithDetails(): List<AttendanceWithDetails>
    
    /**
     * Get attendance with event details as Flow
     */
    @Query("""
        SELECT ar.id, ar.user_id as userId, ar.user_name as userName, 
               ar.event_id as eventId, ar.event_title as eventTitle,
               e.event_date as eventDate, e.start_time as startTime,
               ar.check_in_time as checkInTime, ar.status, ar.similarity_score as similarityScore
        FROM attendance_records ar
        INNER JOIN events e ON ar.event_id = e.id
        ORDER BY ar.check_in_time DESC
    """)
    fun getAttendanceWithDetailsFlow(): Flow<List<AttendanceWithDetails>>
    
    /**
     * Get attendance by user with details
     */
    @Query("""
        SELECT ar.id, ar.user_id as userId, ar.user_name as userName, 
               ar.event_id as eventId, ar.event_title as eventTitle,
               e.event_date as eventDate, e.start_time as startTime,
               ar.check_in_time as checkInTime, ar.status, ar.similarity_score as similarityScore
        FROM attendance_records ar
        INNER JOIN events e ON ar.event_id = e.id
        WHERE ar.user_id = :userId
        ORDER BY ar.check_in_time DESC
    """)
    fun getAttendanceByUserWithDetailsFlow(userId: Int): Flow<List<AttendanceWithDetails>>
    
    /**
     * Delete all records for an event
     */
    @Query("DELETE FROM attendance_records WHERE event_id = :eventId")
    suspend fun deleteByEvent(eventId: Int)
    
    /**
     * Delete all records for a user
     */
    @Query("DELETE FROM attendance_records WHERE user_id = :userId")
    suspend fun deleteByUser(userId: Int)
    
    /**
     * Get today's attendance records
     */
    @Query("""
        SELECT * FROM attendance_records 
        WHERE check_in_time >= :startOfDay AND check_in_time < :endOfDay
        ORDER BY check_in_time DESC
    """)
    fun getTodayRecordsFlow(startOfDay: Long, endOfDay: Long): Flow<List<AttendanceRecordEntity>>
    
    /**
     * Get records by status
     */
    @Query("SELECT * FROM attendance_records WHERE status = :status ORDER BY check_in_time DESC")
    fun getRecordsByStatusFlow(status: String): Flow<List<AttendanceRecordEntity>>
    
    /**
     * Get count by status (for all records)
     */
    @Query("SELECT COUNT(*) FROM attendance_records WHERE status = :status")
    suspend fun getTotalCountByStatus(status: String): Int
}
