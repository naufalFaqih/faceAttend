package com.example.smartabsensi.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.media.Image
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.min

/**
 * Utility functions untuk manipulasi Bitmap dan Image
 */
object BitmapUtils {
    
    /**
     * Convert ImageProxy (CameraX) ke Bitmap
     */
    fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap? {
        val image = imageProxy.image ?: return null
        return imageToBitmap(image, imageProxy.imageInfo.rotationDegrees)
    }
    
    /**
     * Convert Media Image ke Bitmap
     */
    private fun imageToBitmap(image: Image, rotationDegrees: Int): Bitmap? {
        val yBuffer = image.planes[0].buffer
        val uBuffer = image.planes[1].buffer
        val vBuffer = image.planes[2].buffer
        
        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()
        
        val nv21 = ByteArray(ySize + uSize + vSize)
        
        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)
        
        val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)
        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(Rect(0, 0, image.width, image.height), 100, out)
        val imageBytes = out.toByteArray()
        
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        
        return rotateBitmap(bitmap, rotationDegrees)
    }
    
    /**
     * Rotate bitmap sesuai orientasi
     */
    fun rotateBitmap(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        if (rotationDegrees == 0) return bitmap
        
        val matrix = Matrix().apply {
            postRotate(rotationDegrees.toFloat())
        }
        
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
    
    /**
     * Mirror bitmap horizontally (untuk kamera depan)
     */
    fun mirrorBitmap(bitmap: Bitmap): Bitmap {
        val matrix = Matrix().apply {
            preScale(-1f, 1f)
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
    
    /**
     * Crop bitmap berdasarkan bounding box dengan padding
     */
    fun cropFace(
        bitmap: Bitmap,
        boundingBox: Rect,
        paddingPercent: Float = 0.2f
    ): Bitmap {
        val width = boundingBox.width()
        val height = boundingBox.height()
        
        // Add padding
        val paddingX = (width * paddingPercent).toInt()
        val paddingY = (height * paddingPercent).toInt()
        
        // Calculate crop coordinates with boundary checks
        val left = max(0, boundingBox.left - paddingX)
        val top = max(0, boundingBox.top - paddingY)
        val right = min(bitmap.width, boundingBox.right + paddingX)
        val bottom = min(bitmap.height, boundingBox.bottom + paddingY)
        
        val cropWidth = right - left
        val cropHeight = bottom - top
        
        if (cropWidth <= 0 || cropHeight <= 0) {
            return bitmap
        }
        
        return Bitmap.createBitmap(bitmap, left, top, cropWidth, cropHeight)
    }
    
    /**
     * Resize bitmap ke ukuran target (square)
     */
    fun resizeBitmap(bitmap: Bitmap, targetSize: Int): Bitmap {
        return Bitmap.createScaledBitmap(bitmap, targetSize, targetSize, true)
    }
    
    /**
     * Convert bitmap ke normalized ByteBuffer untuk TFLite input
     * Normalisasi: (pixel - 127.5) / 128.0 → range [-1, 1]
     */
    fun bitmapToByteBuffer(
        bitmap: Bitmap,
        inputSize: Int = Constants.MODEL_INPUT_SIZE
    ): ByteBuffer {
        val resizedBitmap = if (bitmap.width != inputSize || bitmap.height != inputSize) {
            resizeBitmap(bitmap, inputSize)
        } else {
            bitmap
        }
        
        val byteBuffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4)
        byteBuffer.order(java.nio.ByteOrder.nativeOrder())
        
        val pixels = IntArray(inputSize * inputSize)
        resizedBitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        
        for (pixel in pixels) {
            // Extract RGB values
            val r = (pixel shr 16 and 0xFF)
            val g = (pixel shr 8 and 0xFF)
            val b = (pixel and 0xFF)
            
            // Normalize to [-1, 1]
            byteBuffer.putFloat((r - Constants.NORMALIZE_MEAN) / Constants.NORMALIZE_STD)
            byteBuffer.putFloat((g - Constants.NORMALIZE_MEAN) / Constants.NORMALIZE_STD)
            byteBuffer.putFloat((b - Constants.NORMALIZE_MEAN) / Constants.NORMALIZE_STD)
        }
        
        // Reset buffer position to start for TFLite to read
        byteBuffer.rewind()
        
        return byteBuffer
    }
    
    /**
     * Get bitmap dari satu warna (untuk placeholder)
     */
    fun createColorBitmap(width: Int, height: Int, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(color)
        return bitmap
    }
}
