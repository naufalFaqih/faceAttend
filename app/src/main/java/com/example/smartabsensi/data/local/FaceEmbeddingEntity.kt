package com.example.smartabsensi.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan face embedding di Room Database
 * 
 * @property id Auto-generated primary key
 * @property userName Nama pengguna yang di-enroll
 * @property embedding Face embedding vector sebagai String (comma-separated)
 * @property embeddingSize Ukuran embedding vector (128/192/512)
 * @property sampleCount Jumlah sample wajah yang diambil saat enrollment
 * @property createdAt Timestamp pembuatan
 */
@Entity(tableName = "face_embeddings")
data class FaceEmbeddingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    @ColumnInfo(name = "user_name")
    val userName: String,
    
    @ColumnInfo(name = "embedding")
    val embedding: String,  // Stored as comma-separated floats
    
    @ColumnInfo(name = "embedding_size")
    val embeddingSize: Int = 192,
    
    @ColumnInfo(name = "sample_count")
    val sampleCount: Int = 1,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Convert embedding string ke FloatArray
     */
    fun getEmbeddingArray(): FloatArray {
        return embedding.split(",")
            .map { it.trim().toFloat() }
            .toFloatArray()
    }
    
    companion object {
        /**
         * Create entity dari FloatArray embedding
         */
        fun fromEmbedding(
            userName: String,
            embeddingArray: FloatArray,
            sampleCount: Int = 1
        ): FaceEmbeddingEntity {
            return FaceEmbeddingEntity(
                userName = userName,
                embedding = embeddingArray.joinToString(","),
                embeddingSize = embeddingArray.size,
                sampleCount = sampleCount
            )
        }
    }
}
