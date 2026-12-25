package com.arvinovincent.dynamicisland

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class IslandService : Service() {
    private lateinit var windowManager: WindowManager
    private var islandView: TextView? = null
    private var expanded = false
    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) { updateOverlay() }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        ContextCompat.registerReceiver(
            this, updateReceiver, IntentFilter(ACTION_UPDATE), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        createOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (islandView == null) createOverlay()
        return START_STICKY
    }

    private fun createOverlay() {
        if (!android.provider.Settings.canDrawOverlays(this)) { stopSelf(); return }
        val prefs = getSharedPreferences("island_settings", MODE_PRIVATE)
        val density = resources.displayMetrics.density
        val width = (prefs.getInt("width", 190) * density).toInt()
        val height = (prefs.getInt("height", 48) * density).toInt()
        val x = (prefs.getInt("x", 0) * density).toInt()
        val y = (prefs.getInt("y", 24) * density).toInt()

        val view = TextView(this).apply {
            text = "●     Dynamic Island"
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setPadding(18, 0, 18, 0)
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 1000f
                setStroke((1 * density).toInt(), Color.rgb(38, 38, 42))
            }
            elevation = 12f
            setOnClickListener {
                expanded = !expanded
                text = if (expanded) "Dynamic Island  •  Active" else "●     Dynamic Island"
            }
        }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            width, height, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
        try {
            windowManager.addView(view, params)
            islandView = view
        } catch (_: Exception) { stopSelf() }
    }

    private fun updateOverlay() {
        val old = islandView ?: return
        try { windowManager.removeView(old) } catch (_: Exception) {}
        islandView = null
        createOverlay()
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Dynamic Island service", NotificationManager.IMPORTANCE_LOW))
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Dynamic Island aktif")
            .setContentText("Layanan overlay sedang berjalan")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    override fun onDestroy() {
        isRunning = false
        try { unregisterReceiver(updateReceiver) } catch (_: Exception) {}
        islandView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        islandView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_UPDATE = "com.arvinovincent.dynamicisland.UPDATE"
        private const val CHANNEL_ID = "dynamic_island_service"
        private const val NOTIFICATION_ID = 4101
        @Volatile var isRunning = false
    }
}
