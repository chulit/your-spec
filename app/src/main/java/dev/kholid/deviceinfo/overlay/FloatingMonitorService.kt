package dev.kholid.deviceinfo.overlay

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import dev.kholid.deviceinfo.DeviceInfoApp
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.OverlayMetric
import dev.kholid.deviceinfo.domain.model.formatOverlaySummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FloatingMonitorService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var windowManager: WindowManager? = null
    private var overlayView: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var sampleJob: Job? = null
    private var selectedMetrics: Set<OverlayMetric> = setOf(
        OverlayMetric.CPU,
        OverlayMetric.RAM,
        OverlayMetric.TEMP,
    )

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> stopSampling()
                Intent.ACTION_SCREEN_ON -> startSampling()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        createNotificationChannel()
        val notification = android.app.Notification.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.overlay_notification_text))
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        windowManager = getSystemService(WindowManager::class.java)
        val app = application as DeviceInfoApp
        serviceScope.launch {
            val prefs = app.container.preferencesStore.settings.first()
            selectedMetrics = prefs.overlayMetrics
            attachOverlay(prefs.overlayX, prefs.overlayY)
            startSampling()
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenReceiver, filter)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOverlay(initialX: Int, initialY: Int) {
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
        }
        val tv = TextView(this).apply {
            text = "DeviceInfo"
            setTextColor(Color.WHITE)
            setBackgroundColor(0xCC1C1B1F.toInt())
            setPadding(24, 14, 24, 14)
            textSize = 12f
        }
        var downX = 0
        var downY = 0
        var touchX = 0f
        var touchY = 0f
        tv.setOnTouchListener { _: View, event: MotionEvent ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = lp.x
                    downY = lp.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = downX + (event.rawX - touchX).toInt()
                    lp.y = downY + (event.rawY - touchY).toInt()
                    windowManager?.updateViewLayout(tv, lp)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val app = application as DeviceInfoApp
                    serviceScope.launch {
                        app.container.preferencesStore.update {
                            it.copy(overlayX = lp.x, overlayY = lp.y)
                        }
                    }
                    true
                }
                else -> false
            }
        }
        layoutParams = lp
        overlayView = tv
        windowManager?.addView(tv, lp)
    }

    private fun startSampling() {
        if (sampleJob != null) return
        val app = application as DeviceInfoApp
        sampleJob = serviceScope.launch {
            app.container.deviceRepository.liveMetrics().collect { live ->
                overlayView?.text = formatOverlaySummary(selectedMetrics, live)
            }
        }
    }

    private fun stopSampling() {
        sampleJob?.cancel()
        sampleJob = null
    }

    override fun onDestroy() {
        stopSampling()
        runCatching { unregisterReceiver(screenReceiver) }
        overlayView?.let { view -> runCatching { windowManager?.removeView(view) } }
        overlayView = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.overlay_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        )
        nm.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "floating_monitor"
        private const val NOTIFICATION_ID = 2001
    }
}
