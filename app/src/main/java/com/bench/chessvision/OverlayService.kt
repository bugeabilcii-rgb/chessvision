package com.bench.chessvision

import android.app.*
import android.content.Intent
import android.graphics.*
import android.os.IBinder
import android.view.*
import android.widget.FrameLayout
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayRoot: FrameLayout
    private lateinit var arrowView: ChessMoveArrow
    private lateinit var stockfish: StockfishWrapper
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val boardRect = RectF(100f, 200f, 1100f, 1200f)

    private val channelId = "chessvision_channel"
    private var isAnalysing = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(1, buildNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        setupOverlay()
        stockfish = StockfishWrapper(this)
        serviceScope.launch(Dispatchers.IO) { stockfish.start() }
    }

    private fun setupOverlay() {
        overlayRoot = FrameLayout(this)
        arrowView = ChessMoveArrow(this)
        overlayRoot.addView(arrowView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        windowManager.addView(overlayRoot, params)
    }

    fun startAnalysis(fen: String) {
        if (isAnalysing) return
        isAnalysing = true
        serviceScope.launch {
            val delay = (800L..2500L).random()
            delay(delay)
            val bestMove = stockfish.getBestMove(fen, depthMs = 1500)
            if (bestMove.length >= 4) {
                val from = bestMove.substring(0, 2)
                val to = bestMove.substring(2, 4)
                arrowView.setMove(ChessMoveArrow.Move(from, to), boardRect)
            }
            isAnalysing = false
        }
    }

    fun clearArrow() { arrowView.clearMove() }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        stockfish.stop()
        windowManager.removeView(overlayRoot)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(channelId, "ChessVision", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("ChessVision aktif")
            .setContentText("Overlay çalışıyor")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
    }
}
