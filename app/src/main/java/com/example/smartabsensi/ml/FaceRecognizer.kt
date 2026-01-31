package com.example.smartabsensi.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.smartabsensi.utils.BitmapUtils
import com.example.smartabsensi.utils.Constants
import org.tensorflow.lite.DataType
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
class FaceRecognizer(private val context: Context) {
    
    companion object {
        private const val TAG = "FaceRecognizer"
    }
    
    private var interpreter: Interpreter? = null
    private var inputSize = Constants.MODEL_INPUT_SIZE
    private var embeddingSize = Constants.EMBEDDING_SIZE
    private var loadError: String? = null
    private var inputDataType: DataType = DataType.FLOAT32
    
    init {
        loadModel()
    }
    
    private fun loadModel() {
        try {
            Log.d(TAG, "Loading model: ${Constants.MODEL_FILE_NAME}")
            
            val model = loadModelFile(context, Constants.MODEL_FILE_NAME)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(model, options)
            
            // Auto-detect input/output shapes from model
            interpreter?.let { interp ->
                val inputTensor = interp.getInputTensor(0)
                val outputTensor = interp.getOutputTensor(0)
                
                val inputShape = inputTensor.shape()
                val outputShape = outputTensor.shape()
                
                // Get input data type
                inputDataType = inputTensor.dataType()
                
                Log.d(TAG, "Model loaded successfully!")
                Log.d(TAG, "Input shape: ${inputShape.contentToString()}")
                Log.d(TAG, "Output shape: ${outputShape.contentToString()}")
                Log.d(TAG, "Input type: $inputDataType")
                Log.d(TAG, "Output type: ${outputTensor.dataType()}")
                
                // Update sizes from actual model
                if (inputShape.size >= 3) {
                    inputSize = inputShape[1]
                    Log.d(TAG, "Auto-detected input size: $inputSize")
                }
                if (outputShape.size >= 2) {
                    embeddingSize = outputShape[1]
                    Log.d(TAG, "Auto-detected embedding size: $embeddingSize")
                }
            }
            
        } catch (e: Exception) {
            loadError = e.message
            Log.e(TAG, "Failed to load model: ${e.message}", e)
            interpreter = null
        }
    }
    
    /**
     * Check apakah model berhasil di-load
     */
    fun isModelLoaded(): Boolean = interpreter != null
    
    /**
     * Get load error message
     */
    fun getLoadError(): String? = loadError

    /**
     * Extract face embedding dari bitmap
     * @param faceBitmap Bitmap wajah yang sudah di-crop dan di-align
     * @return FloatArray embedding vector yang sudah dinormalisasi L2
     */
    fun extractEmbedding(faceBitmap: Bitmap): FloatArray? {
        val interp = interpreter
        if (interp == null) {
            Log.e(TAG, "Interpreter is null, model not loaded. Error: $loadError")
            return null
        }
        
        try {
            Log.d(TAG, "Extracting embedding from bitmap ${faceBitmap.width}x${faceBitmap.height}")
            
            // Resize bitmap ke input size
            val resizedBitmap = Bitmap.createScaledBitmap(faceBitmap, inputSize, inputSize, true)
            Log.d(TAG, "Resized to ${resizedBitmap.width}x${resizedBitmap.height}")
            
            // Convert ke ByteBuffer berdasarkan tipe data model
            val inputBuffer = when (inputDataType) {
                DataType.UINT8 -> preprocessBitmapUint8(resizedBitmap)
                DataType.FLOAT32 -> preprocessBitmapFloat32(resizedBitmap)
                else -> {
                    Log.e(TAG, "Unsupported input data type: $inputDataType")
                    return null
                }
            }
            Log.d(TAG, "Input buffer created, capacity: ${inputBuffer.capacity()}, type: $inputDataType")
            
            // Prepare output buffer
            val outputArray = Array(1) { FloatArray(embeddingSize) }
            
            // Run inference
            Log.d(TAG, "Running inference...")
            interp.run(inputBuffer, outputArray)
            Log.d(TAG, "Inference completed")
            
            // Check if output is valid
            val output = outputArray[0]
            val hasValidValues = output.any { it != 0f && !it.isNaN() && !it.isInfinite() }
            
            if (!hasValidValues) {
                Log.e(TAG, "Output contains only zeros or invalid values")
                Log.d(TAG, "First 10 values: ${output.take(10)}")
                return null
            }
            
            Log.d(TAG, "Raw output sample: ${output.take(5).joinToString()}")
            
            // L2 normalize the embedding
            val normalized = normalizeL2(output)
            Log.d(TAG, "Normalized output sample: ${normalized.take(5).joinToString()}")
            
            return normalized
            
        } catch (e: Exception) {
            Log.e(TAG, "Error extracting embedding: ${e.message}", e)
            return null
        }
    }
    
    /**
     * Preprocess bitmap to ByteBuffer for UINT8 input
     * No normalization, raw pixel values 0-255
     */
    private fun preprocessBitmapUint8(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        
        for (pixel in pixels) {
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            
            // Raw pixel values as bytes
            byteBuffer.put(r.toByte())
            byteBuffer.put(g.toByte())
            byteBuffer.put(b.toByte())
        }
        
        byteBuffer.rewind()
        return byteBuffer
    }
    
    /**
     * Preprocess bitmap to ByteBuffer for FLOAT32 input
     * Normalization: (pixel - 127.5) / 128.0 -> range [-1, 1]
     */
    private fun preprocessBitmapFloat32(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        
        for (pixel in pixels) {
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            
            // Normalize to [-1, 1]
            byteBuffer.putFloat((r - 127.5f) / 128.0f)
            byteBuffer.putFloat((g - 127.5f) / 128.0f)
            byteBuffer.putFloat((b - 127.5f) / 128.0f)
        }
        
        byteBuffer.rewind()
        return byteBuffer
    }
    
    /**
     * Extract embedding dengan preprocessing otomatis
     */
    fun extractEmbeddingWithPreprocess(
        originalBitmap: Bitmap,
        faceRect: android.graphics.Rect
    ): FloatArray? {
        val croppedFace = BitmapUtils.cropFace(originalBitmap, faceRect, 0.2f)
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
