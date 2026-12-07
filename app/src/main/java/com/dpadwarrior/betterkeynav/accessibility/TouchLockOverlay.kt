package com.dpadwarrior.betterkeynav.accessibility

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

/**
 * Fallback touch blocker for Touch Lock, used below API 34 or while touch exploration (TalkBack)
 * is on - otherwise the service claims touchscreen events at the input filter instead. Because
 * this window is what receives the blocked touches, the display enters touch mode and the
 * foreground app drops its D-pad focus highlight; the input-filter path avoids that.
 *
 * Full-screen transparent window that swallows every touch while Touch Lock is on, so only the
 * hardware keys (D-pad, keyboard) can drive the device. Unlike the other overlays it is NOT
 * FLAG_NOT_TOUCHABLE - eating touches is its whole job - but it stays FLAG_NOT_FOCUSABLE so key
 * events still reach the foreground app (and the service's onKeyEvent filter runs regardless).
 *
 * TYPE_ACCESSIBILITY_OVERLAY windows are exempt from Android 12's untrusted-touch blocking, so
 * the lock holds there too. Draws nothing itself.
 */
class TouchLockOverlay(context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val overlayView = TouchLockOverlayView(context)
    private var isAttached = false

    val isShowing: Boolean
        get() = isAttached

    fun show() {
        if (isAttached) return
        try {
            windowManager.addView(overlayView, buildLayoutParams())
            isAttached = true
        } catch (e: WindowManager.BadTokenException) {
            Log.w("BetterKeyNav", "Failed to show touch lock overlay", e)
            isAttached = false
        }
    }

    fun hide() {
        if (!isAttached) return
        try {
            windowManager.removeView(overlayView)
        } catch (e: IllegalArgumentException) {
            Log.w("BetterKeyNav", "Failed to hide touch lock overlay", e)
        } finally {
            isAttached = false
        }
    }

    private fun buildLayoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        // Cover the status bar / cutout area too, so the notification shade can't be pulled.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            setFitInsetsTypes(0)
        }
    }
}

private class TouchLockOverlayView(context: Context) : View(context) {

    // Consume everything: this view exists to stop touches reaching the app underneath.
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            Log.d("BetterKeyNav", "Touch blocked by touch lock")
        }
        return true
    }
}
