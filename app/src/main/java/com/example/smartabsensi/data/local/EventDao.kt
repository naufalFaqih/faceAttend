package com.example.smartabsensi.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi database Event
 */
@Dao
interface EventDao {
    
    /**
     * Insert event baru
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: EventEntity): Long
    
    /**
     * Update event
     */
    @Update
    suspend fun update(event: EventEntity)
    
    /**
     * Delete event
     */
    @Delete
    suspend fun delete(event: EventEntity)
    
    /**
     * Delete event by ID
     */
    @Query("DELETE FROM events WHERE id = :eventId")
    suspend fun deleteById(eventId: Int)
    
    /**
     * Get event by ID
     */
    @Query("SELECT * FROM events WHERE id = :eventId")
    suspend fun getEventById(eventId: Int): EventEntity?
    
    /**
     * Get all events (ordered by date descending)
     */
    @Query("SELECT * FROM events ORDER BY event_date DESC, start_time DESC")
    suspend fun getAllEvents(): List<EventEntity>
    
    /**
     * Get all events as Flow
     */
    @Query("SELECT * FROM events ORDER BY event_date DESC, start_time DESC")
    fun getAllEventsFlow(): Flow<List<EventEntity>>
    
    /**
     * Get active events only
     */
    @Query("SELECT * FROM events WHERE is_active = 1 ORDER BY event_date DESC, start_time DESC")
    suspend fun getActiveEvents(): List<EventEntity>
    
    /**
     * Get active events as Flow
     */
    @Query("SELECT * FROM events WHERE is_active = 1 ORDER BY event_date DESC, start_time DESC")
    fun getActiveEventsFlow(): Flow<List<EventEntity>>
    
    /**
     * Get events by date
     */
    @Query("SELECT * FROM events WHERE event_date = :date AND is_active = 1 ORDER BY start_time ASC")
    suspend fun getEventsByDate(date: Long): List<EventEntity>
    
    /**
     * Get today's events
     */
    @Query("""
        SELECT * FROM events 
        WHERE event_date >= :startOfDay AND event_date < :endOfDay AND is_active = 1 
        ORDER BY start_time ASC
    """)
    suspend fun getTodayEvents(startOfDay: Long, endOfDay: Long): List<EventEntity>
    
    /**
     * Get today's events as Flow
     */
    @Query("""
        SELECT * FROM events 
        WHERE event_date >= :startOfDay AND event_date < :endOfDay AND is_active = 1 
        ORDER BY start_time ASC
    """)
    fun getTodayEventsFlow(startOfDay: Long, endOfDay: Long): Flow<List<EventEntity>>
    
    /**
     * Search events by title
     */
    @Query("SELECT * FROM events WHERE title LIKE '%' || :query || '%' ORDER BY event_date DESC")
    suspend fun searchEvents(query: String): List<EventEntity>
    
    /**
     * Get event count
     */
    @Query("SELECT COUNT(*) FROM events")
    suspend fun getEventCount(): Int
    
    /**
     * Toggle event active status
     */
    @Query("UPDATE events SET is_active = :isActive, updated_at = :updatedAt WHERE id = :eventId")
    suspend fun setEventActive(eventId: Int, isActive: Boolean, updatedAt: Long = System.currentTimeMillis())
}
