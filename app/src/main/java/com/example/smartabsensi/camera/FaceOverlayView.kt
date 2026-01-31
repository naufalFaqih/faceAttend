package com.example.smartabsensi.camera

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.smartabsensi.data.model.DetectedFace

/**
 * Custom View untuk menggambar overlay bounding box dan landmarks di atas camera preview
 */
class FaceOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private var faces: List<DetectedFace> = emptyList()
    private var imageWidth: Int = 1
    private var imageHeight: Int = 1
    private var isFrontCamera: Boolean = true
    
    // Paint untuk bounding box
    private val boxPaint = Paint().apply {
        color = Color.parseColor("#00BCD4")  // Teal
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    
    // Paint untuk bounding box sukses (match found)
    private val successBoxPaint = Paint().apply {
        color = Color.parseColor("#4CAF50")  // Green
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }
    
    // Paint untuk landmarks
    private val landmarkPaint = Paint().apply {
        color = Color.parseColor("#FFEB3B")  // Yellow
        style = Paint.Style.FILL
    }
    
    // Paint untuk text
    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 40f
        style = Paint.Style.FILL
        setShadowLayer(2f, 1f, 1f, Color.BLACK)
    }
    
    // Status untuk menunjukkan match
    private var isMatched = false
    private var matchedName: String? = null
    
    /**
     * Set faces yang akan digambar
     */
    fun setFaces(
        faces: List<DetectedFace>,
        imageWidth: Int,
        imageHeight: Int,
        isFrontCamera: Boolean = true
    ) {
        this.faces = faces
        this.imageWidth = imageWidth
        this.imageHeight = imageHeight
        this.isFrontCamera = isFrontCamera
        invalidate()  // Trigger redraw
    }
    
    /**
     * Set status match untuk mengubah warna box
     */
    fun setMatchStatus(isMatched: Boolean, name: String? = null) {
        this.isMatched = isMatched
        this.matchedName = name
        invalidate()
    }
    
    /**
     * Clear semua overlay
     */
    fun clear() {
        faces = emptyList()
        isMatched = false
        matchedName = null
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (faces.isEmpty()) return
        
        // Calculate scale factors
        val scaleX = width.toFloat() / imageWidth
        val scaleY = height.toFloat() / imageHeight
        
        for (face in faces) {
            // Scale bounding box
            val scaledBox = RectF(
                face.boundingBox.left * scaleX,
                face.boundingBox.top * scaleY,
                face.boundingBox.right * scaleX,
                face.boundingBox.bottom * scaleY
            )
            
            // Draw bounding box
            val paint = if (isMatched) successBoxPaint else boxPaint
            canvas.drawRoundRect(scaledBox, 16f, 16f, paint)
            
            // Draw landmarks
            drawLandmarks(canvas, face, scaleX, scaleY)
            
            // Draw name if matched
            if (isMatched && matchedName != null) {
                canvas.drawText(
                    matchedName!!,
                    scaledBox.left,
                    scaledBox.top - 10f,
                    textPaint
                )
            }
        }
    }
    
    private fun drawLandmarks(
        canvas: Canvas,
        face: DetectedFace,
        scaleX: Float,
        scaleY: Float
    ) {
        val landmarkRadius = 6f
        
        face.leftEyePosition?.let { pos ->
            canvas.drawCircle(pos.x * scaleX, pos.y * scaleY, landmarkRadius, landmarkPaint)
        }
        
        face.rightEyePosition?.let { pos ->
            canvas.drawCircle(pos.x * scaleX, pos.y * scaleY, landmarkRadius, landmarkPaint)
        }
        
        face.nosePosition?.let { pos ->
            canvas.drawCircle(pos.x * scaleX, pos.y * scaleY, landmarkRadius, landmarkPaint)
        }
        
        face.mouthLeftPosition?.let { pos ->
            canvas.drawCircle(pos.x * scaleX, pos.y * scaleY, landmarkRadius, landmarkPaint)
        }
        
        face.mouthRightPosition?.let { pos ->
            canvas.drawCircle(pos.x * scaleX, pos.y * scaleY, landmarkRadius, landmarkPaint)
        }
    }
}
