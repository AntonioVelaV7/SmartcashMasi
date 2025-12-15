package com.example.smartcash.ui.custom

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.smartcash.R

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectF = RectF()
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private var datos: List<PieSlice> = emptyList()
    
    data class PieSlice(
        val valor: Double,
        val color: Int,
        val etiqueta: String
    )
    
    init {
        textPaint.color = ContextCompat.getColor(context, R.color.white)
        textPaint.textSize = 36f
        textPaint.textAlign = Paint.Align.CENTER
    }
    
    fun setDatos(datos: List<PieSlice>) {
        this.datos = datos
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (datos.isEmpty()) {
            // Dibujar círculo vacío
            paint.color = ContextCompat.getColor(context, R.color.medium_gray)
            val centerX = width / 2f
            val centerY = height / 2f
            val radius = minOf(width, height) / 2f - 20f
            canvas.drawCircle(centerX, centerY, radius, paint)
            return
        }
        
        val total = datos.sumOf { it.valor }
        if (total <= 0) return
        
        val padding = 20f
        val size = minOf(width, height) - padding * 2
        val left = (width - size) / 2
        val top = (height - size) / 2
        rectF.set(left, top, left + size, top + size)
        
        var startAngle = -90f
        
        for (slice in datos) {
            val sweepAngle = (slice.valor / total * 360).toFloat()
            
            paint.color = slice.color
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)
            
            // Dibujar porcentaje
            if (sweepAngle > 20) {
                val porcentaje = (slice.valor / total * 100).toInt()
                val angleRad = Math.toRadians((startAngle + sweepAngle / 2).toDouble())
                val textRadius = size / 3
                val textX = (width / 2 + textRadius * Math.cos(angleRad)).toFloat()
                val textY = (height / 2 + textRadius * Math.sin(angleRad)).toFloat()
                canvas.drawText("$porcentaje%", textX, textY + 12, textPaint)
            }
            
            startAngle += sweepAngle
        }
    }
}






