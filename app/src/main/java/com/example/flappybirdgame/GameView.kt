package com.example.flappybirdgame

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    private val thread: GameThread
    private var birdY = 100f
    private var birdVelocity = 0f
    private val gravity = 2f
    private val lift = -30f
    private val birdRadius = 50f
    private var score = 0

    private val paint = Paint().apply {
        color = Color.YELLOW
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private var pipeX = 1000f
    private val pipeWidth = 200f
    private val gapHeight = 400f
    private var pipeGapY = 500f

    private var gameOver = false

    init {
        holder.addCallback(this)
        thread = GameThread(holder, this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        thread.setRunning(true)
        thread.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        var retry = true
        thread.setRunning(false)
        while (retry) {
            try {
                thread.join()
                retry = false
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN && !gameOver) {
            birdVelocity = lift
        } else if (gameOver && event.action == MotionEvent.ACTION_DOWN) {
            resetGame()
        }
        return true
    }

    fun update() {
        if (!gameOver) {
            birdVelocity += gravity
            birdY += birdVelocity

            pipeX -= 10f
            if (pipeX + pipeWidth < 0) {
                pipeX = width.toFloat()
                pipeGapY = (300..(height - 300)).random().toFloat()
                score++
            }

            if (birdY - birdRadius < 0 || birdY + birdRadius > height ||
                (pipeX < 200f + birdRadius && pipeX + pipeWidth > 200f - birdRadius &&
                        (birdY < pipeGapY - gapHeight / 2 || birdY > pipeGapY + gapHeight / 2))
            ) {
                gameOver = true
            }
        }
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)

        canvas.drawColor(Color.CYAN)

        // Bird
        canvas.drawCircle(200f, birdY, birdRadius, paint)

        // Pipes
        val pipePaint = Paint().apply { color = Color.GREEN }
        canvas.drawRect(pipeX, 0f, pipeX + pipeWidth, pipeGapY - gapHeight / 2, pipePaint)
        canvas.drawRect(pipeX, pipeGapY + gapHeight / 2, pipeX + pipeWidth, height.toFloat(), pipePaint)

        // Score
        val scorePaint = Paint().apply {
            color = Color.BLACK
            textSize = 100f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText("Score: $score", 50f, 100f, scorePaint)

        // Game Over
        if (gameOver) {
            val overPaint = Paint().apply {
                color = Color.RED
                textSize = 120f
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Game Over", width / 2f, height / 2f, overPaint)
            canvas.drawText("Tap to Restart", width / 2f, height / 2f + 150f, overPaint)
        }
    }

    private fun resetGame() {
        birdY = 100f
        birdVelocity = 0f
        pipeX = width.toFloat()
        score = 0
        gameOver = false
    }
}
