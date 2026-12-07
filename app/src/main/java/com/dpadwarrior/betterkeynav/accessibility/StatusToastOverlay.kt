package com.dpadwarrior.betterkeynav.accessibility

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * A short status message styled like the system toast (rounded pill near the bottom of the
 * screen, app icon + text on Android 12+), drawn in our own accessibility overlay window.
 *
 * Why not a real [android.widget.Toast]: BetterKeyNav doesn't hold POST_NOTIFICATIONS, and
 * NotificationService suppresses toasts from apps with notifications off unless they're in the
 * foreground - which the accessibility service never is - so system toasts silently vanish.
 */
class StatusToastOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val density = context.resources.displayMetrics.density
    private var isAttached = false

    private val textView = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        maxLines = 2
    }

    private val container = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16), dp(12), dp(16), dp(12))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            addView(
                ImageView(context).apply {
                    setImageDrawable(context.applicationInfo.loadIcon(context.packageManager))
                },
                LinearLayout.LayoutParams(dp(24), dp(24)).apply { marginEnd = dp(10) }
            )
        }
        addView(textView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private val hideRunnable = Runnable { fadeOutAndRemove() }

    fun show(message: String) {
        applyColors()
        textView.text = message
        container.removeCallbacks(hideRunnable)
        container.animate().cancel()
        try {
            if (!isAttached) {
                container.alpha = 0f
                windowManager.addView(container, buildLayoutParams())
                isAttached = true
            }
            container.animate().alpha(1f).setDuration(FADE_MS).start()
            container.postDelayed(hideRunnable, DURATION_MS)
        } catch (e: WindowManager.BadTokenException) {
            Log.w("BetterKeyNav", "Failed to show status toast", e)
            isAttached = false
        }
    }

    fun hide() {
        container.removeCallbacks(hideRunnable)
        container.animate().cancel()
        removeNow()
    }

    private fun fadeOutAndRemove() {
        container.animate().alpha(0f).setDuration(FADE_MS).withEndAction { removeNow() }.start()
    }

    private fun removeNow() {
        if (!isAttached) return
        try {
            windowManager.removeView(container)
        } catch (e: IllegalArgumentException) {
            Log.w("BetterKeyNav", "Failed to hide status toast", e)
        } finally {
            isAttached = false
        }
    }

    // Re-resolved on every show so a light/dark switch while the service runs is picked up.
    private fun applyColors() {
        val (background, text) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val night = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
            if (night) {
                context.getColor(android.R.color.system_neutral1_800) to
                    context.getColor(android.R.color.system_neutral1_50)
            } else {
                context.getColor(android.R.color.system_neutral1_50) to
                    context.getColor(android.R.color.system_neutral1_900)
            }
        } else {
            // Classic pre-12 toast: translucent dark grey, white text.
            Color.argb(0xE6, 0x32, 0x32, 0x32) to Color.WHITE
        }
        container.background = GradientDrawable().apply {
            cornerRadius = dp(28).toFloat()
            setColor(background)
        }
        textView.setTextColor(text)
    }

    private fun buildLayoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        y = dp(64)
    }

    private fun dp(value: Int): Int = (value * density).toInt()

    private companion object {
        const val DURATION_MS = 2_000L
        const val FADE_MS = 150L
    }
}
