package com.example.teleprompter

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.*
import android.text.Spannable
import android.text.SpannableString
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.view.*
import android.view.WindowManager.LayoutParams.*
import android.widget.*
import androidx.core.app.NotificationCompat

class TeleprompterService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: View
    private lateinit var tvTeleprompter: TextView
    private lateinit var tvCountdown: TextView
    private lateinit var tvEstimate: TextView

    private lateinit var btnSpeedUp: Button
    private lateinit var btnSpeedDown: Button
    private lateinit var scrollView: ScrollView
    private lateinit var overlayContainer: LinearLayout
    private lateinit var dragHandle: View
    private lateinit var controlBar: LinearLayout
    private lateinit var btnFontUp: Button
    private lateinit var btnFontDown: Button
    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnReset: ImageButton
    private lateinit var btnStop: ImageButton
    private lateinit var btnMirror: ImageButton

    private var textColor: Int = android.graphics.Color.WHITE

    private val scrollHandler = Handler(Looper.getMainLooper())
    private var scrollRunnable: Runnable? = null
    private var countdownRunnable: Runnable? = null

    private var isPlaying = false
    private var isMirrored = false
    private var scrollSpeed = 3
    private var fontSize = 20
    private var bgAlpha = 180
    private var fullScript = ""
    private var countdownDuration = 3
    private val screenHeight = Resources.getSystem().displayMetrics.heightPixels
    private var overlayHeight = screenHeight / 4
    private val minHeight = 100
    private val maxHeight = screenHeight / 2

    private var initialTouchY = 0f
    private var initialHeight = 0
    private var isHighlightEnabled = true
    private lateinit var wakeLock: PowerManager.WakeLock

    private val CHANNEL_ID = "teleprompter_channel"
    private val NOTIF_ID = 1

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        textColor = try {
            android.graphics.Color.parseColor(intent?.getStringExtra("textColor") ?: "#FFFFFF")
        } catch (e: Exception) {
            android.graphics.Color.WHITE
        }

        if (intent?.action == "STOP") {
            stopSelf()
            return START_NOT_STICKY
        }

        isHighlightEnabled = intent?.getBooleanExtra("highlight", true) ?: true

        fullScript = intent?.getStringExtra("script") ?: ""
        scrollSpeed = intent?.getIntExtra("speed", 3) ?: 3
        fontSize = intent?.getIntExtra("fontSize", 20) ?: 20
        bgAlpha = intent?.getIntExtra("alpha", 180) ?: 180
        countdownDuration = intent?.getIntExtra("countdown", 3) ?: 3

        startForeground(NOTIF_ID, buildNotification())
        showOverlay()

        return START_NOT_STICKY
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ON_AFTER_RELEASE,
            "Teleprompter::WakeLock"
        )
        wakeLock.acquire(60 * 60 * 1000L) // max 1 jam
    }

    private fun showOverlay() {
        val inflater = LayoutInflater.from(this)
        overlayView = inflater.inflate(R.layout.overlay_teleprompter, null)

        btnFontUp = overlayView.findViewById(R.id.btnFontUp)
        btnFontDown = overlayView.findViewById(R.id.btnFontDown)
        tvTeleprompter = overlayView.findViewById(R.id.tvTeleprompter)
        tvCountdown = overlayView.findViewById(R.id.tvCountdown)
        tvEstimate = overlayView.findViewById(R.id.tvEstimate)
        btnPlayPause = overlayView.findViewById(R.id.btnPlayPause)
        btnStop = overlayView.findViewById(R.id.btnStop)
        btnSpeedUp = overlayView.findViewById(R.id.btnSpeedUp)
        btnSpeedDown = overlayView.findViewById(R.id.btnSpeedDown)
        btnReset = overlayView.findViewById(R.id.btnReset)
        btnMirror = overlayView.findViewById(R.id.btnMirror)
        scrollView = overlayView.findViewById(R.id.scrollView)
        overlayContainer = overlayView.findViewById(R.id.overlayContainer)
        dragHandle = overlayView.findViewById(R.id.dragHandle)
        controlBar = overlayView.findViewById(R.id.controlBar)

        // Apply settings
        tvTeleprompter.text = fullScript
        tvTeleprompter.setTextColor(textColor)
        tvTeleprompter.textSize = fontSize.toFloat()
        overlayContainer.setBackgroundColor(Color.argb(bgAlpha, 0, 0, 0))
        controlBar.setBackgroundColor(Color.argb(220, 0, 0, 0))

        // Set initial scroll height
        scrollView.layoutParams.height = overlayHeight
        scrollView.requestLayout()

        updateEstimate()

        val params = WindowManager.LayoutParams(
            MATCH_PARENT,
            WRAP_CONTENT,
            TYPE_APPLICATION_OVERLAY,
            FLAG_NOT_FOCUSABLE or FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP
            x = 0
            y = 0
        }

        windowManager.addView(overlayView, params)
        setupControls()
        startCountdown()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupControls() {
        btnFontUp.setOnClickListener {
            if (fontSize < 40) {
                fontSize++
                tvTeleprompter.textSize = fontSize.toFloat()
            }
        }

        btnFontDown.setOnClickListener {
            if (fontSize > 10) {
                fontSize--
                tvTeleprompter.textSize = fontSize.toFloat()
            }
        }

        btnPlayPause.setOnClickListener {
            if (isPlaying) pauseScroll() else startScroll()
        }

        btnStop.setOnClickListener { stopSelf() }

        btnReset.setOnClickListener {
            pauseScroll()
            scrollView.scrollTo(0, 0)
            countdownRunnable?.let { scrollHandler.removeCallbacks(it) }
            // Reset teks ke warna normal kalau highlight off
            if (!isHighlightEnabled) {
                tvTeleprompter.setTextColor(textColor)
            }
            startCountdown()
        }

        btnSpeedUp.setOnClickListener {
            if (scrollSpeed < 20) {
                scrollSpeed++
                updateSpeedLabel()
            }
        }

        btnSpeedDown.setOnClickListener {
            if (scrollSpeed > 1) {
                scrollSpeed--
                updateSpeedLabel()
            }
        }

        btnMirror.setOnClickListener {
            isMirrored = !isMirrored
            if (isMirrored) {
                tvTeleprompter.scaleX = -1f
                btnMirror.setBackgroundResource(R.drawable.bg_btn_cyan_overlay)
            } else {
                tvTeleprompter.scaleX = 1f
                btnMirror.setBackgroundResource(R.drawable.bg_btn_dark_overlay)
            }
        }

        // Drag handle resize
        dragHandle.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialTouchY = event.rawY
                    initialHeight = overlayHeight
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val delta = (event.rawY - initialTouchY).toInt()
                    overlayHeight = (initialHeight + delta).coerceIn(minHeight, maxHeight)
                    scrollView.layoutParams.height = overlayHeight
                    scrollView.requestLayout()
                    true
                }
                else -> false
            }
        }
    }

    private fun updateSpeedLabel() {
        val toast = Toast.makeText(this, "Kecepatan: $scrollSpeed", Toast.LENGTH_SHORT)
        toast.show()
        updateEstimate()
    }

    private fun updateEstimate() {
        // Estimasi kasar: makin cepat makin pendek durasinya
        val wordCount = fullScript.trim().split("\\s+".toRegex()).size
        val wordsPerMinute = scrollSpeed * 8
        val minutes = wordCount / wordsPerMinute
        val seconds = ((wordCount % wordsPerMinute) / wordsPerMinute.toFloat() * 60).toInt()
        tvEstimate.text = "~${minutes}m ${seconds}s"
    }

    private fun startCountdown() {
        if (countdownDuration == 0) {
            // Skip countdown langsung scroll
            tvCountdown.visibility = View.GONE
            btnPlayPause.isEnabled = true
            startScroll()
            return
        }

        tvCountdown.visibility = View.VISIBLE
        btnPlayPause.isEnabled = false
        var count = countdownDuration

        countdownRunnable = object : Runnable {
            override fun run() {
                if (count > 0) {
                    tvCountdown.text = count.toString()
                    count--
                    scrollHandler.postDelayed(this, 1000)
                } else {
                    tvCountdown.visibility = View.GONE
                    btnPlayPause.isEnabled = true
                    startScroll()
                }
            }
        }
        scrollHandler.post(countdownRunnable!!)
    }

    private fun startScroll() {
        isPlaying = true
        btnPlayPause.setImageResource(R.drawable.ic_pause)

        scrollRunnable = object : Runnable {
            override fun run() {
                val maxScroll = scrollView.getChildAt(0).height - scrollView.height
                if (scrollView.scrollY < maxScroll) {
                    scrollView.scrollBy(0, scrollSpeed)
                    if (isHighlightEnabled) highlightCurrentLine()
                    scrollHandler.postDelayed(this, 50)
                } else {
                    isPlaying = false
                    btnPlayPause.setImageResource(R.drawable.ic_play)
                }
            }
        }
        scrollHandler.post(scrollRunnable!!)
    }

    private fun pauseScroll() {
        isPlaying = false
        btnPlayPause.setImageResource(R.drawable.ic_play)
        scrollRunnable?.let { scrollHandler.removeCallbacks(it) }
    }

    private fun highlightCurrentLine() {
        val text = fullScript
        val scrollY = scrollView.scrollY
        val layout = tvTeleprompter.layout ?: return
        val targetY = scrollY + overlayHeight / 2
        val line = layout.getLineForVertical(targetY).coerceIn(0, layout.lineCount - 1)
        val lineStart = layout.getLineStart(line)
        val lineEnd = layout.getLineEnd(line)

        val spannable = SpannableString(text)

        // Semua teks pakai textColor
        spannable.setSpan(
            ForegroundColorSpan(textColor),
            0, text.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        // Baris aktif pakai highlight background + warna lebih terang
        spannable.setSpan(
            BackgroundColorSpan(Color.argb(120, 0, 229, 255)),
            lineStart, lineEnd,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(
            ForegroundColorSpan(Color.WHITE),
            lineStart, lineEnd,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        tvTeleprompter.text = spannable
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, TeleprompterService::class.java).apply { action = "STOP" }
        val stopPending = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Teleprompter aktif")
            .setContentText("Overlay sedang berjalan")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .addAction(android.R.drawable.ic_delete, "Stop", stopPending)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Teleprompter Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Notifikasi saat teleprompter aktif" }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    override fun onDestroy() {
        super.onDestroy()
        pauseScroll()
        countdownRunnable?.let { scrollHandler.removeCallbacks(it) }
        if (::overlayView.isInitialized) windowManager.removeView(overlayView)
        if (::wakeLock.isInitialized && wakeLock.isHeld) wakeLock.release()
    }
}