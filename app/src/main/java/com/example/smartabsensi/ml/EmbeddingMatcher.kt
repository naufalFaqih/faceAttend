package com.example.smartabsensi.ml

import com.example.smartabsensi.data.local.FaceEmbeddingEntity
import com.example.smartabsensi.data.model.RecognitionResult
import com.example.smartabsensi.utils.Constants
import kotlin.math.sqrt

/**
 * Class untuk matching embedding wajah dengan database
 * Menggunakan cosine similarity atau euclidean distance
 */
class EmbeddingMatcher {
    
    /**
     * Cari kecocokan dari list embeddings yang tersimpan
     * @param queryEmbedding Embedding wajah yang akan dicari
     * @param storedEmbeddings List embedding yang tersimpan di database
     * @param threshold Minimum similarity untuk dianggap match
     * @return RecognitionResult dengan info kecocokan
     */
    fun findMatch(
        queryEmbedding: FloatArray,
        storedEmbeddings: List<FaceEmbeddingEntity>,
        threshold: Float = Constants.SIMILARITY_THRESHOLD
    ): RecognitionResult {
        if (storedEmbeddings.isEmpty()) {
            return RecognitionResult.unknown(0f)
        }
        
        var bestMatch: FaceEmbeddingEntity? = null
        var bestSimilarity = -1f
        
        for (stored in storedEmbeddings) {
            val storedEmbedding = stored.getEmbeddingArray()
            val similarity = cosineSimilarity(queryEmbedding, storedEmbedding)
            
            if (similarity > bestSimilarity) {
                bestSimilarity = similarity
                bestMatch = stored
            }
        }
        
        return when {
            bestSimilarity >= threshold && bestMatch != null -> {
                RecognitionResult.recognized(bestMatch.userName, bestMatch.id, bestSimilarity)
            }
            else -> {
                RecognitionResult.unknown(bestSimilarity)
            }
        }
    }
    
    /**
     * Hitung cosine similarity antara dua embedding
     * Range: -1 to 1 (1 = identical, 0 = orthogonal, -1 = opposite)
     * Untuk normalized embeddings, ini equivalen dengan dot product
     */
    fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return 0f
        
        var dotProduct = 0f
        var normA = 0f
        var normB = 0f
        
        for (i in a.indices) {
            dotProduct += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        
        val denominator = sqrt(normA) * sqrt(normB)
        if (denominator == 0f) return 0f
        
        return dotProduct / denominator
    }
    
    /**
     * Hitung euclidean distance antara dua embedding
     * Range: 0 to infinity (0 = identical)
     */
    fun euclideanDistance(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return Float.MAX_VALUE
        
        var sumSquare = 0f
        for (i in a.indices) {
            val diff = a[i] - b[i]
            sumSquare += diff * diff
        }
        
        return sqrt(sumSquare)
    }
    
    /**
     * Convert euclidean distance ke similarity score
     * Semakin dekat distance, semakin tinggi similarity
     */
    fun distanceToSimilarity(distance: Float): Float {
        return 1f / (1f + distance)
    }
    
    /**
     * Get semua similarities dengan stored embeddings
     * Berguna untuk debugging atau menampilkan top-N matches
     */
    fun getAllSimilarities(
        queryEmbedding: FloatArray,
        storedEmbeddings: List<FaceEmbeddingEntity>
    ): List<Pair<FaceEmbeddingEntity, Float>> {
        return storedEmbeddings.map { stored ->
            val similarity = cosineSimilarity(queryEmbedding, stored.getEmbeddingArray())
            Pair(stored, similarity)
        }.sortedByDescending { it.second }
    }
    
    /**
     * Average multiple embeddings (untuk enrollment dengan multiple samples)
     * @param embeddings List of embedding arrays
     * @return Averaged and L2-normalized embedding
     */
    fun averageEmbeddings(embeddings: List<FloatArray>): FloatArray {
        if (embeddings.isEmpty()) return FloatArray(0)
        if (embeddings.size == 1) return embeddings[0]
        
        val size = embeddings[0].size
        val averaged = FloatArray(size)
        
        // Sum all embeddings
        for (embedding in embeddings) {
            for (i in embedding.indices) {
                averaged[i] += embedding[i]
            }
        }
        
        // Divide by count
        val count = embeddings.size.toFloat()
        for (i in averaged.indices) {
            averaged[i] = averaged[i] / count
        }
        
        // L2 normalize
        return normalizeL2(averaged)
    }
    
    /**
     * L2 Normalize embedding
     */
    private fun normalizeL2(embedding: FloatArray): FloatArray {
        var sumSquare = 0f
        for (value in embedding) {
            sumSquare += value * value
        }
        
        val norm = sqrt(sumSquare)
        if (norm == 0f) return embedding
        
        return FloatArray(embedding.size) { i ->
            embedding[i] / norm
        }
    }
}
