package com.example.smartabsensi.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi database face embedding
 */
@Dao
interface FaceEmbeddingDao {
    
    /**
     * Insert face embedding baru
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(embedding: FaceEmbeddingEntity): Long
    
    /**
     * Get semua face embeddings
     */
    @Query("SELECT * FROM face_embeddings ORDER BY created_at DESC")
    suspend fun getAllEmbeddings(): List<FaceEmbeddingEntity>
    
    /**
     * Get semua face embeddings sebagai Flow (reactive)
     */
    @Query("SELECT * FROM face_embeddings ORDER BY created_at DESC")
    fun getAllEmbeddingsFlow(): Flow<List<FaceEmbeddingEntity>>
    
    /**
     * Get face embedding by user name
     */
    @Query("SELECT * FROM face_embeddings WHERE user_name = :userName LIMIT 1")
    suspend fun getEmbeddingByName(userName: String): FaceEmbeddingEntity?
    
    /**
     * Get face embedding by ID
     */
    @Query("SELECT * FROM face_embeddings WHERE id = :id")
    suspend fun getEmbeddingById(id: Int): FaceEmbeddingEntity?
    
    /**
     * Check if user name already exists
     */
    @Query("SELECT EXISTS(SELECT 1 FROM face_embeddings WHERE user_name = :userName)")
    suspend fun isUserExists(userName: String): Boolean
    
    /**
     * Get total count of enrolled users
     */
    @Query("SELECT COUNT(*) FROM face_embeddings")
    suspend fun getEnrolledCount(): Int
    
    /**
     * Delete face embedding by ID
     */
    @Query("DELETE FROM face_embeddings WHERE id = :id")
    suspend fun deleteById(id: Int)
    
    /**
     * Delete face embedding by user name
     */
    @Query("DELETE FROM face_embeddings WHERE user_name = :userName")
    suspend fun deleteByName(userName: String)
    
    /**
     * Delete specific entity
     */
    @Delete
    suspend fun delete(embedding: FaceEmbeddingEntity)
    
    /**
     * Delete all embeddings
     */
    @Query("DELETE FROM face_embeddings")
    suspend fun deleteAll()
    
    /**
     * Update user name
     */
    @Query("UPDATE face_embeddings SET user_name = :newName WHERE id = :id")
    suspend fun updateUserName(id: Int, newName: String)
    
    /**
     * Search users by name
     */
    @Query("SELECT * FROM face_embeddings WHERE user_name LIKE '%' || :query || '%' ORDER BY created_at DESC")
    suspend fun searchByName(query: String): List<FaceEmbeddingEntity>
    
    /**
     * Search users by name as Flow
     */
    @Query("SELECT * FROM face_embeddings WHERE user_name LIKE '%' || :query || '%' ORDER BY created_at DESC")
    fun searchByNameFlow(query: String): Flow<List<FaceEmbeddingEntity>>
}
