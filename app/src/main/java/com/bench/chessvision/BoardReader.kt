package com.bench.chessvision

import android.graphics.Bitmap
import android.graphics.Color

class BoardReader {

    fun bitmapToFen(board: Bitmap, whiteBottom: Boolean = true): String {
        val size = board.width
        val cellSize = size / 8

        val pieceRows = Array(8) { row ->
            Array(8) { col ->
                val cellBitmap = Bitmap.createBitmap(
                    board,
                    col * cellSize,
                    row * cellSize,
                    cellSize,
                    cellSize
                )
                classifyCell(cellBitmap)
            }
        }

        val ranks = if (whiteBottom) pieceRows.reversed() else pieceRows.toList()

        val fenRows = ranks.map { row ->
            var empty = 0
            val sb = StringBuilder()
            for (piece in row) {
                if (piece == '.') {
                    empty++
                } else {
                    if (empty > 0) { sb.append(empty); empty = 0 }
                    sb.append(piece)
                }
            }
            if (empty > 0) sb.append(empty)
            sb.toString()
        }

        return "${fenRows.joinToString("/")} w KQkq - 0 1"
    }

    private fun classifyCell(cell: Bitmap): Char {
        val centerX = cell.width / 2
        val centerY = cell.height / 2
        val radius = cell.width / 3

        var darkCount = 0
        var lightCount = 0
        var totalSampled = 0

        for (dy in -radius..radius step 4) {
            for (dx in -radius..radius step 4) {
                if (dx * dx + dy * dy > radius * radius) continue
                val px = cell.getPixel(centerX + dx, centerY + dy)
                val brightness = (Color.red(px) * 0.299 +
                        Color.green(px) * 0.587 +
                        Color.blue(px) * 0.114).toInt()
                if (brightness < 100) darkCount++
                else if (brightness > 155) lightCount++
                totalSampled++
            }
        }

        if (totalSampled == 0) return '.'

        val darkRatio = darkCount.toFloat() / totalSampled
        val lightRatio = lightCount.toFloat() / totalSampled

        return when {
            darkRatio > 0.35f -> 'p'
            lightRatio > 0.35f -> 'P'
            else -> '.'
        }
    }
}
