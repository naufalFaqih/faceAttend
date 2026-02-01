package com.example.smartabsensi.data.repository

import com.example.smartabsensi.data.local.FaceEmbeddingDao
import com.example.smartabsensi.data.local.FaceEmbeddingEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository untuk mengelola face embedding data
 * Menyediakan abstraksi antara data source dan UI
 */
class FaceRepository(private val dao: FaceEmbeddingDao) {
    
    /**
     * Get semua embeddings sebagai Flow
     */
    val allEmbeddings: Flow<List<FaceEmbeddingEntity>> = dao.getAllEmbeddingsFlow()
    
    /**
     * Enroll wajah baru
     * @param userName Nama pengguna
     * @param embedding Face embedding array
     * @param sampleCount Jumlah sample yang diambil
     * @return ID dari record yang dibuat
     */
    suspend fun enrollFace(
        userName: String,
        embedding: FloatArray,
        sampleCount: Int = 1
    ): Long {
        val entity = FaceEmbeddingEntity.fromEmbedding(
            userName = userName,
            embeddingArray = embedding,
            sampleCount = sampleCount
        )
        return dao.insert(entity)
    }
    
    /**
     * Get semua embeddings untuk recognition
     */
    suspend fun getAllEmbeddings(): List<FaceEmbeddingEntity> {
        return dao.getAllEmbeddings()
    }
    
    /**
     * Check apakah user sudah terdaftar
     */
    suspend fun isUserExists(userName: String): Boolean {
        return dao.isUserExists(userName)
    }
    
    /**
     * Get jumlah user yang sudah enroll
     */
    suspend fun getEnrolledCount(): Int {
        return dao.getEnrolledCount()
    }
    
    /**
     * Hapus user berdasarkan nama
     */
    suspend fun deleteUser(userName: String) {
        dao.deleteByName(userName)
    }
    
    /**
     * Hapus user berdasarkan ID
     */
    suspend fun deleteUserById(id: Int) {
        dao.deleteById(id)
    }
    
    /**
     * Update nama user
     */
    suspend fun updateUserName(id: Int, newName: String) {
        dao.updateUserName(id, newName)
    }
    
    /**
     * Search users by name
     */
    suspend fun searchUsers(query: String): List<FaceEmbeddingEntity> {
        return dao.searchByName(query)
    }
    
    /**
     * Search users by name as Flow
     */
    fun searchUsersFlow(query: String): Flow<List<FaceEmbeddingEntity>> {
        return dao.searchByNameFlow(query)
    }
    
    /**
     * Hapus semua data
     */
    suspend fun deleteAll() {
        dao.deleteAll()
    }
}
