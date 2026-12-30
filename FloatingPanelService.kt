package com.tokyo.panel

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class FloatingPanelService : Service() {
    private lateinit var wm: WindowManager
    private var icon: TextView? = null
    private var panel: LinearLayout? = null
    private val enabled = mutableMapOf(
        "Headshot" to false, "Touch" to false, "Movement" to false, "Aim" to false
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showIcon()
    }

    private fun params(width: Int, height: Int): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        return WindowManager.LayoutParams(
            width, height, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 18; y = 180 }
    }

    private fun showIcon() {
        val v = TextView(this).apply {
            text = "TOKYO"
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(0, 125, 190))
            setOnClickListener { if (panel == null) showPanel() else hidePanel() }
        }
        icon = v
        wm.addView(v, params(-2, -2))
    }

    private fun showPanel() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.rgb(15, 20, 32))
        }
        val title = TextView(this).apply {
            text = "TOKYO PANEL • PRACTICE"
            textSize = 14f
            setTextColor(Color.CYAN)
            setPadding(4, 4, 4, 10)
        }
        box.addView(title)
        enabled.keys.forEach { name ->
            val b = Button(this)
            fun refresh() { b.text = "$name enhancement: " + if (enabled[name] == true) "ON" else "OFF" }
            refresh()
            b.setOnClickListener {
                enabled[name] = enabled[name] != true
                refresh()
            }
            box.addView(b)
        }
        val note = TextView(this).apply {
            text = "Practice-mode switches only; no effect on Free Fire."
            textSize = 10f
            setTextColor(Color.LTGRAY)
            setPadding(4, 6, 4, 6)
        }
        box.addView(note)
        box.addView(Button(this).apply {
            text = "CLOSE"
            setOnClickListener { hidePanel() }
        })
        panel = box
        wm.addView(box, params(dp(220), -2).apply { y = 240 })
    }

    private fun hidePanel() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        hidePanel()
        icon?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        icon = null
        super.onDestroy()
    }
}
