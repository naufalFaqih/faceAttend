package com.example.smartabsensi.data.repository

import com.example.smartabsensi.data.local.EventDao
import com.example.smartabsensi.data.local.EventEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/**
 * Repository untuk operasi Event
 */
class EventRepository(private val eventDao: EventDao) {
    
    /**
     * Create new event
     */
    suspend fun createEvent(event: EventEntity): Long {
        return eventDao.insert(event)
    }
    
    /**
     * Update event
     */
    suspend fun updateEvent(event: EventEntity) {
        eventDao.update(event.copy(updatedAt = System.currentTimeMillis()))
    }
    
    /**
     * Delete event
     */
    suspend fun deleteEvent(event: EventEntity) {
        eventDao.delete(event)
    }
    
    /**
     * Delete event by ID
     */
    suspend fun deleteEventById(eventId: Int) {
        eventDao.deleteById(eventId)
    }
    
    /**
     * Get event by ID
     */
    suspend fun getEventById(eventId: Int): EventEntity? {
        return eventDao.getEventById(eventId)
    }
    
    /**
     * Get all events
     */
    suspend fun getAllEvents(): List<EventEntity> {
        return eventDao.getAllEvents()
    }
    
    /**
     * Get all events as Flow
     */
    fun getAllEventsFlow(): Flow<List<EventEntity>> {
        return eventDao.getAllEventsFlow()
    }
    
    /**
     * Get active events only
     */
    suspend fun getActiveEvents(): List<EventEntity> {
        return eventDao.getActiveEvents()
    }
    
    /**
     * Get active events as Flow
     */
    fun getActiveEventsFlow(): Flow<List<EventEntity>> {
        return eventDao.getActiveEventsFlow()
    }
    
    /**
     * Get today's events
     */
    suspend fun getTodayEvents(): List<EventEntity> {
        val (startOfDay, endOfDay) = getTodayRange()
        return eventDao.getTodayEvents(startOfDay, endOfDay)
    }
    
    /**
     * Get today's events as Flow
     */
    fun getTodayEventsFlow(): Flow<List<EventEntity>> {
        val (startOfDay, endOfDay) = getTodayRange()
        return eventDao.getTodayEventsFlow(startOfDay, endOfDay)
    }
    
    /**
     * Get events by specific date
     */
    suspend fun getEventsByDate(date: Long): List<EventEntity> {
        return eventDao.getEventsByDate(date)
    }
    
    /**
     * Search events by title
     */
    suspend fun searchEvents(query: String): List<EventEntity> {
        return eventDao.searchEvents(query)
    }
    
    /**
     * Get event count
     */
    suspend fun getEventCount(): Int {
        return eventDao.getEventCount()
    }
    
    /**
     * Toggle event active status
     */
    suspend fun setEventActive(eventId: Int, isActive: Boolean) {
        eventDao.setEventActive(eventId, isActive)
    }
    
    /**
     * Helper function to get start and end of today
     */
    private fun getTodayRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis
        
        return Pair(startOfDay, endOfDay)
    }
}
