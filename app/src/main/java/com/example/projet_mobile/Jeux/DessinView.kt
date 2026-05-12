package com.example.projet_mobile

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DessinView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val paintJoueur = Paint().apply {
        color = Color.WHITE
        strokeWidth = 8f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }

    private val paintCible = Paint().apply {
        color = Color.CYAN
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
        alpha = 180
    }

    private val paintFond = Paint().apply {
        color = Color.parseColor("#1a1a2e")
        style = Paint.Style.FILL
    }

    private val cheminJoueur = Path()
    var cheminCible = Path()
    private var afficherCible = true

    private var xActuel = 0f
    private var yActuel = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paintFond)

        if (afficherCible) {
            canvas.drawPath(cheminCible, paintCible)
        }

        canvas.drawPath(cheminJoueur, paintJoueur)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (afficherCible) return false

        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                cheminJoueur.moveTo(x, y)
                xActuel = x
                yActuel = y
            }

            MotionEvent.ACTION_MOVE -> {
                cheminJoueur.quadTo(xActuel, yActuel, (x + xActuel) / 2, (y + yActuel) / 2)
                xActuel = x
                yActuel = y
            }

            MotionEvent.ACTION_UP -> {
                cheminJoueur.lineTo(x, y)
            }
        }

        invalidate()
        return true
    }

    fun effacer() {
        cheminJoueur.reset()
        invalidate()
    }

    fun cacherCible() {
        afficherCible = false
        invalidate()
    }

    fun montrerCible() {
        afficherCible = true
        invalidate()
    }

    fun calculerScore(): Int {
        if (width == 0 || height == 0) return 0

        val bmpJoueur = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
        val bmpCible = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)

        val canvasJoueur = Canvas(bmpJoueur)
        val canvasCible = Canvas(bmpCible)

        val paintComparaison = Paint().apply {
            color = Color.WHITE
            strokeWidth = 20f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }

        canvasJoueur.drawPath(cheminJoueur, paintComparaison)
        canvasCible.drawPath(cheminCible, paintComparaison)

        var pixelsCible = 0
        var pixelsCommuns = 0

        for (x in 0 until width) {
            for (y in 0 until height) {
                val cible = bmpCible.getPixel(x, y)
                val joueur = bmpJoueur.getPixel(x, y)

                if (cible != Color.TRANSPARENT && cible != Color.BLACK) {
                    pixelsCible++
                    if (joueur != Color.TRANSPARENT && joueur != Color.BLACK) {
                        pixelsCommuns++
                    }
                }
            }
        }

        bmpJoueur.recycle()
        bmpCible.recycle()

        return if (pixelsCible == 0) 0 else (pixelsCommuns * 100 / pixelsCible)
    }
}