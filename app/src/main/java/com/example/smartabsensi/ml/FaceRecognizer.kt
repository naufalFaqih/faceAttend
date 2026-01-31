package com.example.smartabsensi.ml

import android.content.Context
import android.graphics.Bitmap
import com.example.smartabsensi.utils.BitmapUtils
import com.example.smartabsensi.utils.Constants
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.sqrt

/**
 * Face Recognizer menggunakan MobileFaceNet TFLite
 * Mengekstrak embedding vector dari gambar wajah
 */
class FaceRecognizer(context: Context) {
    
    private var interpreter: Interpreter? = null
    private val embeddingSize = Constants.EMBEDDING_SIZE
    private val inputSize = Constants.MODEL_INPUT_SIZE
    
    init {
        try {
            val model = loadModelFile(context, Constants.MODEL_FILE_NAME)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(model, options)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Check apakah model berhasil di-load
     */
    fun isModelLoaded(): Boolean = interpreter != null
    
    /**
     * Extract face embedding dari bitmap
     * @param faceBitmap Bitmap wajah yang sudah di-crop dan di-align
     * @return FloatArray embedding vector yang sudah dinormalisasi L2
     */
    fun extractEmbedding(faceBitmap: Bitmap): FloatArray? {
        val interpreter = this.interpreter ?: return null
        
        try {
            // Resize bitmap ke input size
            val resizedBitmap = BitmapUtils.resizeBitmap(faceBitmap, inputSize)
            
            // Convert ke ByteBuffer dengan normalisasi
            val inputBuffer = BitmapUtils.bitmapToByteBuffer(resizedBitmap, inputSize)
            
            // Prepare output buffer
            val outputArray = Array(1) { FloatArray(embeddingSize) }
            
            // Run inference
            interpreter.run(inputBuffer, outputArray)
            
            // L2 normalize the embedding
            return normalizeL2(outputArray[0])
            
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
    
    /**
     * Extract embedding dengan preprocessing otomatis
     */
    fun extractEmbeddingWithPreprocess(
        originalBitmap: Bitmap,
        faceRect: android.graphics.Rect
    ): FloatArray? {
        // Crop face dengan padding
        val croppedFace = BitmapUtils.cropFace(originalBitmap, faceRect, 0.2f)
        
        // Extract embedding
        return extractEmbedding(croppedFace)
    }
    
    /**
     * Load TFLite model dari assets
     */
    private fun loadModelFile(context: Context, modelFileName: String): MappedByteBuffer {
        val assetFileDescriptor = context.assets.openFd(modelFileName)
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }
    
    /**
     * L2 Normalize embedding vector
     * Setelah normalisasi, panjang vector = 1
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
    
    /**
     * Close interpreter dan release resources
     */
    fun close() {
        interpreter?.close()
        interpreter = null
    }
}
