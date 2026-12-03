package com.example.skytracker

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom View for rendering the 2D Sky Radar/Map.
 */
class SkyRadarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val starPaint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val linePaint = Paint().apply {
        color = 0x3300B0FF.toInt()
        strokeWidth = 2f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    private val textPaint = Paint().apply {
        color = Color.GRAY
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }

    private val moonPaint = Paint().apply {
        color = Color.parseColor("#FFF59D") // Pale Moon Yellow
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val targetPaint = Paint().apply {
        color = Color.parseColor("#00B0FF") // Cyan
        style = Paint.Style.STROKE
        strokeWidth = 3f
        isAntiAlias = true
    }

    private var currentHeading = 0f
    private var currentPitch = 0f
    private var moonAz = 0.0
    private var moonAlt = 0.0
    private var targetAz = 0.0
    private var targetAlt = 0.0
    private var isLocked = false
    private var stars: List<Pair<String, Pair<Double, Double>>> = emptyList()

    fun updateOrientation(heading: Float, pitch: Float) {
        currentHeading = heading
        currentPitch = pitch
        invalidate()
    }

    fun updateMoon(az: Double, alt: Double) {
        moonAz = az
        moonAlt = alt
        invalidate()
    }

    fun updateStars(newStars: List<Pair<String, Pair<Double, Double>>>) {
        stars = newStars
        invalidate()
    }

    fun updateTarget(az: Double, alt: Double, locked: Boolean) {
        targetAz = az
        targetAlt = alt
        isLocked = locked
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val cx = width / 2f
        val cy = height / 2f
        
        // Apply rotation based on heading
        canvas.save()
        canvas.rotate(-currentHeading, cx, cy)

        // Draw compass rings
        canvas.drawCircle(cx, cy, width * 0.4f, linePaint)
        
        // Draw Dynamic Horizon (Circle shift based on tilt)
        val horizonShift = (currentPitch / 90f) * (width * 0.4f)
        canvas.drawCircle(cx, cy + horizonShift, width * 0.4f, linePaint)
        
        // Cardinal directions
        drawCardinal(canvas, cx, cy, 0f, "N")
        drawCardinal(canvas, cx, cy, 90f, "E")
        drawCardinal(canvas, cx, cy, 180f, "S")
        drawCardinal(canvas, cx, cy, 270f, "W")

        // Draw Moon if visible
        if (moonAlt > -0.833) {
            drawObject(canvas, cx, cy, moonAz, moonAlt, 12f, moonPaint)
        }

        // Draw Target Marker or Arrow
        drawTarget(canvas, cx, cy)

        // Draw Real Stars from Catalog
        drawRealStars(canvas, cx, cy)
        
        canvas.restore()
    }

    private fun drawRealStars(canvas: Canvas, cx: Float, cy: Float) {
        for (star in stars) {
            val name = star.first
            val alt = star.second.first
            val az = star.second.second
            
            val r = (1.0 - (alt / 90.0)) * (width * 0.4)
            val x = cx + (r * sin(Math.toRadians(az))).toFloat()
            val y = cy - (r * cos(Math.toRadians(az))).toFloat()
            
            canvas.drawCircle(x, y, 5f, starPaint)
            // canvas.drawText(name, x, y + 20f, textPaint) // Optional labels
        }
    }

    private fun drawTarget(canvas: Canvas, cx: Float, cy: Float) {
        val r = (1.0 - (targetAlt / 90.0)) * (width * 0.4)
        val tx = cx + (r * sin(Math.toRadians(targetAz))).toFloat()
        val ty = cy - (r * cos(Math.toRadians(targetAz))).toFloat()

        if (isLocked) {
            canvas.drawCircle(tx, ty, 20f, targetPaint)
            canvas.drawCircle(tx, ty, 25f, targetPaint)
        } else {
            // Draw guiding arrow if not in view
        }
    }

    private fun drawObject(canvas: Canvas, cx: Float, cy: Float, az: Double, alt: Double, radius: Float, paint: Paint) {
        val r = (1.0 - (alt / 90.0)) * (width * 0.4)
        val x = cx + (r * sin(Math.toRadians(az))).toFloat()
        val y = cy - (r * cos(Math.toRadians(az))).toFloat()
        canvas.drawCircle(x, y, radius, paint)
    }

    private fun drawCardinal(canvas: Canvas, cx: Float, cy: Float, angle: Float, text: String) {
        val r = width * 0.45f
        val angleRad = Math.toRadians(angle.toDouble())
        val x = cx + (r * sin(angleRad)).toFloat()
        val y = cy - (r * cos(angleRad)).toFloat()
        
        canvas.save()
        canvas.rotate(currentHeading, x, y)
        canvas.drawText(text, x, y, textPaint)
        canvas.restore()
    }

    private fun drawDummyConstellation(canvas: Canvas, cx: Float, cy: Float) {
        val stars = listOf(
            Pair(-100f, -200f), Pair(50f, -150f), Pair(150f, -50f),
            Pair(100f, 100f), Pair(-50f, 150f)
        )
        
        // Draw lines
        for (i in 0 until stars.size - 1) {
            canvas.drawLine(
                cx + stars[i].first, cy + stars[i].second,
                cx + stars[i+1].first, cy + stars[i+1].second,
                linePaint
            )
        }
        
        // Draw stars
        for (star in stars) {
            canvas.drawCircle(cx + star.first, cy + star.second, 6f, starPaint)
        }
        
        canvas.drawText("ORION (FIELD REF)", cx, cy - 250f, textPaint)
    }
}
