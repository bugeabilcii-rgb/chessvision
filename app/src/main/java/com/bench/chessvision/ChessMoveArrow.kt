package com.bench.chessvision

import android.content.Context
import android.graphics.*
import android.view.View

class ChessMoveArrow(context: Context) : View(context) {

    data class Move(val from: String, val to: String)

    private var currentMove: Move? = null
    private var boardRect: RectF = RectF()

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(200, 0, 180, 80)
        strokeWidth = 18f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(220, 0, 200, 90)
        style = Paint.Style.FILL
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 36f
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    fun setMove(move: Move, boardArea: RectF) {
        currentMove = move
        boardRect = boardArea
        invalidate()
    }

    fun clearMove() {
        currentMove = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val move = currentMove ?: return
        val fromCenter = squareCenter(move.from)
        val toCenter = squareCenter(move.to)
        canvas.drawLine(fromCenter.x, fromCenter.y, toCenter.x, toCenter.y, arrowPaint)
        canvas.drawCircle(toCenter.x, toCenter.y, 28f, circlePaint)
        canvas.drawText("${move.from}→${move.to}", toCenter.x, toCenter.y - 50f, labelPaint)
    }

    private fun squareCenter(square: String): PointF {
        if (square.length < 2) return PointF(0f, 0f)
        val file = square[0] - 'a'
        val rank = 8 - (square[1] - '0')
        val cellW = boardRect.width() / 8f
        val cellH = boardRect.height() / 8f
        return PointF(
            boardRect.left + file * cellW + cellW / 2f,
            boardRect.top + rank * cellH + cellH / 2f
        )
    }
}
