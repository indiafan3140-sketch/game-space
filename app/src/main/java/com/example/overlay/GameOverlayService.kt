package com.example.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.GameProfile
import com.example.data.GameSpaceDatabase
import com.example.data.PerformanceMode
import com.example.system.DeviceTelemetryManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

class GameOverlayService : Service() {

    companion object {
        private const val CHANNEL_ID = "game_space_hud_channel"
        private const val NOTIFICATION_ID = 4091
        const val ACTION_START = "com.example.overlay.START"
        const val ACTION_STOP = "com.example.overlay.STOP"
        const val ACTION_REFRESH = "com.example.overlay.REFRESH"
        const val EXTRA_PACKAGE_NAME = "extra_package_name"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context, packageName: String) {
            val intent = Intent(context, GameOverlayService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_PACKAGE_NAME, packageName)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun refresh(context: Context, packageName: String) {
            if (!_isRunning.value) return
            val intent = Intent(context, GameOverlayService::class.java).apply {
                action = ACTION_REFRESH
                putExtra(EXTRA_PACKAGE_NAME, packageName)
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, GameOverlayService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var telemetryJob: Job? = null
    private var windowManager: WindowManager? = null
    private var telemetryManager: DeviceTelemetryManager? = null

    private var pillView: View? = null
    private var pillParams: WindowManager.LayoutParams? = null
    private var panelView: View? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var crosshairView: CrosshairCanvasView? = null

    private var activePackage: String = "com.dts.freefireth"
    private var currentProfile: GameProfile = GameProfile(packageName = activePackage, displayName = "Free Fire")
    private var isPanelExpanded = false

    private var hudStatsText: TextView? = null
    private var modeChipText: TextView? = null
    private var swipeValueText: TextView? = null
    private var tapValueText: TextView? = null
    private var crosshairToggleText: TextView? = null
    private var boostStatusText: TextView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        telemetryManager = DeviceTelemetryManager(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopOverlayAndSelf()
                return START_NOT_STICKY
            }
            ACTION_START, ACTION_REFRESH, null -> {
                val pkg = intent?.getStringExtra(EXTRA_PACKAGE_NAME)
                if (!pkg.isNullOrBlank()) {
                    activePackage = pkg
                }
                startForegroundCompat()
                if (!Settings.canDrawOverlays(this)) {
                    stopOverlayAndSelf()
                    return START_NOT_STICKY
                }
                _isRunning.value = true
                loadProfileAndRender()
            }
        }
        return START_STICKY
    }

    private fun startForegroundCompat() {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, GameOverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Hide HUD", stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.overlay_channel_desc)
            }
            nm?.createNotificationChannel(channel)
        }
    }

    private fun loadProfileAndRender() {
        serviceScope.launch {
            val dao = GameSpaceDatabase.getInstance(applicationContext).gameSpaceDao()
            val loaded = dao.getProfileOnce(activePackage)
            if (loaded != null) {
                currentProfile = loaded
            }
            if (pillView == null) {
                createFloatingPill()
            }
            updateCrosshairOverlay()
            refreshPanelTexts()
            startTelemetryLoop()
        }
    }

    private fun overlayWindowType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    private fun createFloatingPill() {
        val wm = windowManager ?: return
        val container = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor("#E60D1422"))
                setStroke(dp(2), Color.parseColor("#00E5FF"))
            }
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }

        val label = TextView(this).apply {
            text = "GS"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 13f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        container.addView(label)

        val params = WindowManager.LayoutParams(
            dp(48),
            dp(48),
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(12)
            y = dp(180)
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 8 || abs(dy) > 8) moved = true
                    params.x = initialX + dx
                    params.y = initialY + dy
                    try {
                        wm.updateViewLayout(container, params)
                    } catch (_: Exception) {
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        togglePanel()
                    }
                    true
                }
                else -> false
            }
        }

        pillView = container
        pillParams = params
        try {
            wm.addView(container, params)
        } catch (_: Exception) {
        }
    }

    private fun togglePanel() {
        if (isPanelExpanded) {
            removePanel()
        } else {
            showPanel()
        }
    }

    private fun showPanel() {
        val wm = windowManager ?: return
        if (panelView != null) return

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor("#F20D1422"))
                setStroke(dp(1), Color.parseColor("#283754"))
            }
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "GAME SPACE // ${currentProfile.displayName.uppercase()}"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 13f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val closeBtn = TextView(this).apply {
            text = "✕"
            setTextColor(Color.parseColor("#9FB0CE"))
            textSize = 16f
            setPadding(dp(10), dp(4), dp(10), dp(4))
            setOnClickListener { removePanel() }
        }
        header.addView(title)
        header.addView(closeBtn)
        root.addView(header)

        // Live telemetry readout
        val stats = TextView(this).apply {
            setTextColor(Color.parseColor("#F2F6FF"))
            textSize = 12f
            setPadding(0, dp(6), 0, dp(10))
        }
        hudStatsText = stats
        root.addView(stats)

        // Performance Mode selector chip
        val modeBtn = makeActionChip("Mode: ${PerformanceMode.fromId(currentProfile.performanceMode).label}", "#182236", "#00E5FF") {
            val modes = PerformanceMode.entries
            val nextIdx = (modes.indexOfFirst { it.id == currentProfile.performanceMode } + 1) % modes.size
            saveProfileUpdate(currentProfile.copy(performanceMode = modes[nextIdx].id))
        }
        modeChipText = modeBtn
        root.addView(modeBtn)

        // Swipe Sensitivity +/- row
        val swipeRow = makeStepperRow(
            label = "Swipe Sency",
            onMinus = {
                val next = (currentProfile.swipeSensitivity - 0.10f).coerceIn(0.50f, 2.50f)
                saveProfileUpdate(currentProfile.copy(swipeSensitivity = next))
            },
            onPlus = {
                val next = (currentProfile.swipeSensitivity + 0.10f).coerceIn(0.50f, 2.50f)
                saveProfileUpdate(currentProfile.copy(swipeSensitivity = next))
            }
        ) { valueView -> swipeValueText = valueView }
        root.addView(swipeRow)

        // Tap Sensitivity +/- row
        val tapRow = makeStepperRow(
            label = "Tap Sency",
            onMinus = {
                val next = (currentProfile.tapSensitivity - 0.10f).coerceIn(0.50f, 2.50f)
                saveProfileUpdate(currentProfile.copy(tapSensitivity = next))
            },
            onPlus = {
                val next = (currentProfile.tapSensitivity + 0.10f).coerceIn(0.50f, 2.50f)
                saveProfileUpdate(currentProfile.copy(tapSensitivity = next))
            }
        ) { valueView -> tapValueText = valueView }
        root.addView(tapRow)

        // Tactical Crosshair Toggle
        val crosshairBtn = makeActionChip("Crosshair: OFF", "#182236", "#FF5A1F") {
            saveProfileUpdate(currentProfile.copy(showCrosshair = !currentProfile.showCrosshair))
            updateCrosshairOverlay()
        }
        crosshairToggleText = crosshairBtn
        root.addView(crosshairBtn)

        // Turbo Boost RAM button
        val boostBtn = makeActionChip("⚡ Boost Memory & Stabilize", "#003B47", "#00E676") {
            serviceScope.launch {
                val res = telemetryManager?.boostDeviceMemory()
                boostStatusText?.text = if (res != null) {
                    "⚡ Boosted (+${res.freedMb} MB • RAM ${res.afterPercent}%)"
                } else {
                    "⚡ Boosted!"
                }
            }
        }
        boostStatusText = boostBtn
        root.addView(boostBtn)

        // Hide Floating HUD completely
        val hideAllBtn = makeActionChip("Disable Floating Sidebar", "#2A1219", "#FF3D57") {
            stopOverlayAndSelf()
        }
        root.addView(hideAllBtn)

        val params = WindowManager.LayoutParams(
            dp(260),
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (pillParams?.x ?: dp(12)) + dp(56)
            y = (pillParams?.y ?: dp(120)).coerceAtLeast(dp(48))
        }

        panelView = root
        panelParams = params
        isPanelExpanded = true
        try {
            wm.addView(root, params)
            refreshPanelTexts()
        } catch (_: Exception) {
        }
    }

    private fun makeActionChip(
        initialText: String,
        bgHex: String,
        strokeHex: String,
        onClick: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = initialText
            setTextColor(Color.parseColor("#F2F6FF"))
            textSize = 12f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor(bgHex))
                setStroke(dp(1), Color.parseColor(strokeHex))
            }
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(8)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun makeStepperRow(
        label: String,
        onMinus: () -> Unit,
        onPlus: () -> Unit,
        bindValue: (TextView) -> Unit
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(8)
            }
        }
        val title = TextView(this).apply {
            text = label
            setTextColor(Color.parseColor("#9FB0CE"))
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val minus = TextView(this).apply {
            text = "−"
            setTextColor(Color.WHITE)
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor("#1A263D"))
            }
            setOnClickListener { onMinus() }
        }
        val value = TextView(this).apply {
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 12f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(8), 0)
        }
        bindValue(value)
        val plus = TextView(this).apply {
            text = "+"
            setTextColor(Color.WHITE)
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor("#1A263D"))
            }
            setOnClickListener { onPlus() }
        }
        row.addView(title)
        row.addView(minus)
        row.addView(value)
        row.addView(plus)
        return row
    }

    private fun saveProfileUpdate(updated: GameProfile) {
        currentProfile = updated
        refreshPanelTexts()
        serviceScope.launch(Dispatchers.IO) {
            GameSpaceDatabase.getInstance(applicationContext).gameSpaceDao().upsertProfile(updated)
        }
    }

    private fun refreshPanelTexts() {
        modeChipText?.text = "Mode: ${PerformanceMode.fromId(currentProfile.performanceMode).label}"
        swipeValueText?.text = String.format(Locale.US, "%.2fx", currentProfile.swipeSensitivity)
        tapValueText?.text = String.format(Locale.US, "%.2fx", currentProfile.tapSensitivity)
        crosshairToggleText?.text = if (currentProfile.showCrosshair) {
            "Crosshair: ON (Style ${currentProfile.crosshairStyle + 1})"
        } else {
            "Crosshair: OFF"
        }
    }

    private fun updateCrosshairOverlay() {
        val wm = windowManager ?: return
        if (currentProfile.showCrosshair) {
            if (crosshairView == null) {
                val view = CrosshairCanvasView(this)
                val sizePx = dp(currentProfile.crosshairSizeDp + 16)
                val params = WindowManager.LayoutParams(
                    sizePx,
                    sizePx,
                    overlayWindowType(),
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.CENTER
                }
                crosshairView = view
                try {
                    wm.addView(view, params)
                } catch (_: Exception) {
                }
            }
            crosshairView?.updateConfig(
                style = currentProfile.crosshairStyle,
                colorInt = currentProfile.crosshairColorHex.toInt(),
                sizeDp = currentProfile.crosshairSizeDp
            )
        } else {
            crosshairView?.let { view ->
                try {
                    wm.removeViewImmediate(view)
                } catch (_: Exception) {
                }
            }
            crosshairView = null
        }
    }

    private fun startTelemetryLoop() {
        telemetryJob?.cancel()
        telemetryJob = serviceScope.launch {
            while (isActive) {
                val snap = telemetryManager?.readSnapshot()
                val ping = telemetryManager?.measureLivePingMs()
                if (snap != null) {
                    val pingStr = ping?.let { "${it}ms" } ?: "--"
                    val tempStr = String.format(Locale.US, "%.1f°C", snap.batteryTempCelsius)
                    hudStatsText?.text = "RAM ${snap.usedRamPercent}%  •  $tempStr  •  Ping $pingStr  •  ${snap.currentRefreshRate}Hz"
                }
                delay(2500L)
            }
        }
    }

    private fun removePanel() {
        panelView?.let { view ->
            try {
                windowManager?.removeViewImmediate(view)
            } catch (_: Exception) {
            }
        }
        panelView = null
        panelParams = null
        isPanelExpanded = false
    }

    private fun stopOverlayAndSelf() {
        _isRunning.value = false
        telemetryJob?.cancel()
        removePanel()
        pillView?.let { view ->
            try {
                windowManager?.removeViewImmediate(view)
            } catch (_: Exception) {
            }
        }
        pillView = null
        crosshairView?.let { view ->
            try {
                windowManager?.removeViewImmediate(view)
            } catch (_: Exception) {
            }
        }
        crosshairView = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        _isRunning.value = false
        telemetryJob?.cancel()
        removePanel()
        pillView?.let { view ->
            try {
                windowManager?.removeViewImmediate(view)
            } catch (_: Exception) {
            }
        }
        crosshairView?.let { view ->
            try {
                windowManager?.removeViewImmediate(view)
            } catch (_: Exception) {
            }
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    private class CrosshairCanvasView(context: Context) : View(context) {
        private var style = 0
        private var sizeDp = 22
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E5FF")
            strokeWidth = 4f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E5FF")
            style = Paint.Style.FILL
        }

        fun updateConfig(style: Int, colorInt: Int, sizeDp: Int) {
            this.style = style
            this.sizeDp = sizeDp
            paint.color = colorInt
            fillPaint.color = colorInt
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val r = (width.coerceAtMost(height) * 0.36f)
            val gap = r * 0.32f

            when (style % 4) {
                0 -> {
                    // Classic tactical cross + center dot
                    canvas.drawCircle(cx, cy, 3.5f, fillPaint)
                    canvas.drawLine(cx - r, cy, cx - gap, cy, paint)
                    canvas.drawLine(cx + gap, cy, cx + r, cy, paint)
                    canvas.drawLine(cx, cy - r, cx, cy - gap, paint)
                    canvas.drawLine(cx, cy + gap, cx, cy + r, paint)
                }
                1 -> {
                    // Precision sniper dot + outer ring
                    canvas.drawCircle(cx, cy, 4.5f, fillPaint)
                    canvas.drawCircle(cx, cy, r * 0.85f, paint)
                }
                2 -> {
                    // Diamond AWM reticle
                    canvas.drawCircle(cx, cy, 3f, fillPaint)
                    canvas.drawLine(cx, cy - r, cx + r, cy, paint)
                    canvas.drawLine(cx + r, cy, cx, cy + r, paint)
                    canvas.drawLine(cx, cy + r, cx - r, cy, paint)
                    canvas.drawLine(cx - r, cy, cx, cy - r, paint)
                }
                else -> {
                    // Minimalist red-dot
                    canvas.drawCircle(cx, cy, 6f, fillPaint)
                }
            }
        }
    }
}
