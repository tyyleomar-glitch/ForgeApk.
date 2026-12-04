package com.gameopt.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout

/** Ventana flotante nativa de Control Desk. Requiere permiso explícito de superposición. */
class FloatingPanelService : Service() {
    private var windowManager: WindowManager? = null
    private var root: FrameLayout? = null
    private var webView: WebView? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        startForeground(NOTIFICATION_ID, notification())
        if (root == null) attachOverlay()
        return START_STICKY
    }

    private fun attachOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val frame = FrameLayout(this).apply { setBackgroundColor(android.graphics.Color.TRANSPARENT) }
        val web = WebView(this).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            webChromeClient = WebChromeClient()
            addJavascriptInterface(OverlayBridge(this@FloatingPanelService), "GameOptOverlay")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) { super.onPageFinished(view, url) }
            }
        }
        frame.addView(web, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        val dm = resources.displayMetrics
        val params = WindowManager.LayoutParams(
            (dm.widthPixels * 0.94f).toInt(),
            (dm.heightPixels * 0.62f).toInt(),
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = (dm.heightPixels * 0.12f).toInt() }
        try { windowManager?.addView(frame, params); root = frame; webView = web; web.loadUrl("file:///android_asset/overlay.html") }
        catch (_: Exception) { stopSelf() }
    }

    @Suppress("DEPRECATION")
    private fun overlayWindowType(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    } else {
        WindowManager.LayoutParams.TYPE_PHONE
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Panel flotante GameOpt", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    @Suppress("DEPRECATION")
    private fun notification(): Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val b = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return b.setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("GameOpt Control Desk")
            .setContentText("Panel flotante activo · toca para volver a GameOpt").setContentIntent(open)
            .setOngoing(true).setCategory(Notification.CATEGORY_SERVICE).build()
    }

    @Suppress("DEPRECATION")
    override fun onDestroy() {
        try { root?.let { windowManager?.removeView(it) } } catch (_: Exception) {}
        webView?.destroy(); root = null; webView = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(STOP_FOREGROUND_REMOVE) else stopForeground(true)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    class OverlayBridge(private val service: FloatingPanelService) {
        @JavascriptInterface fun close() { service.stopSelf() }
    }

    companion object { private const val CHANNEL_ID = "gameopt_floating_panel"; private const val NOTIFICATION_ID = 4104 }
}
