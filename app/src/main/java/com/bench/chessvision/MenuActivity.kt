package com.bench.chessvision

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MenuActivity : AppCompatActivity() {

    private var serviceRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(0xFF1A1A2E.toInt())
        }

        val title = TextView(this).apply {
            text = "♟ ChessVision"
            textSize = 28f
            setTextColor(0xFF00C853.toInt())
            setPadding(0, 0, 0, 32)
        }

        val statusLabel = TextView(this).apply {
            text = "Durum: Kapalı"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 0, 0, 24)
        }

        val toggleBtn = Button(this).apply {
            text = "Overlay Başlat"
            setBackgroundColor(0xFF00C853.toInt())
            setTextColor(0xFF000000.toInt())
            textSize = 18f
        }

        val permBtn = Button(this).apply {
            text = "Overlay İzni Ver"
            setBackgroundColor(0xFFFF6F00.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
        }

        toggleBtn.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Önce overlay izni ver", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!serviceRunning) {
                val intent = Intent(this, OverlayService::class.java)
                ContextCompat.startForegroundService(this, intent)
                serviceRunning = true
                statusLabel.text = "Durum: Aktif ✓"
                toggleBtn.text = "Overlay Durdur"
                toggleBtn.setBackgroundColor(0xFFB71C1C.toInt())
            } else {
                stopService(Intent(this, OverlayService::class.java))
                serviceRunning = false
                statusLabel.text = "Durum: Kapalı"
                toggleBtn.text = "Overlay Başlat"
                toggleBtn.setBackgroundColor(0xFF00C853.toInt())
            }
        }

        permBtn.setOnClickListener {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        root.addView(title)
        root.addView(statusLabel)
        root.addView(permBtn)
        root.addView(toggleBtn)
        setContentView(root)
    }
}
