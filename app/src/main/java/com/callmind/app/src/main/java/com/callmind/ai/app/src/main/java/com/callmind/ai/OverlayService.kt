
package com.callmind.ai

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var manager: WindowManager
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        if (Settings.canDrawOverlays(this) && panel == null) {
            showPanel()
        }
        return START_NOT_STICKY
    }

    private fun showPanel() {
        manager = getSystemService(WINDOW_SERVICE)
                as WindowManager

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(35, 30, 35, 30)
            background = GradientDrawable().apply {
                setColor(Color.rgb(15, 27, 48))
                cornerRadius = 30f
                setStroke(3, Color.rgb(22, 184, 176))
            }
        }

        fun addLine(value: String, size: Float, color: Int) {
            layout.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                setPadding(0, 8, 0, 8)
            })
        }

        addLine("CallMind AI", 23f, Color.WHITE)
        addLine("مساعدك الذكي للمكالمات", 16f,
            Color.rgb(22, 184, 176))
        addLine("بانتظار معلومات المتصل...", 14f,
            Color.WHITE)

        val close = TextView(this).apply {
            text = "إغلاق"
            textSize = 15f
            setTextColor(Color.YELLOW)
            setPadding(0, 15, 0, 5)
            setOnClickListener { stopSelf() }
        }

        layout.addView(close)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        params.y = 100

        manager.addView(layout, params)
        panel = layout
    }

    override fun onDestroy() {
        panel?.let {
            manager.removeView(it)
        }
        panel = null
        super.onDestroy()
    }
}
