package com.pureguard.blocker.service.accessibility

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class BlockOverlayController(private val context: Context, private val onDismissRequested: () -> Unit) {
    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var currentView: View? = null

    fun show(title: String, message: String, autoDismissMs: Long = 0L) {
        handler.post {
            dismissImmediate()
            val container = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(dp(28), dp(40), dp(28), dp(40)); setBackgroundColor(Color.parseColor("#F50B1020"))
            }
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(24), dp(28), dp(24), dp(24))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#FF141B2D")); cornerRadius = dp(28).toFloat()
                    setStroke(dp(1), Color.parseColor("#334F46E5"))
                }
            }
            val tView = TextView(context).apply {
                text = title; setTextColor(Color.WHITE); setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(10))
            }
            val mView = TextView(context).apply {
                text = message; setTextColor(Color.parseColor("#CBD5E1")); setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                gravity = Gravity.CENTER; setPadding(0, 0, 0, dp(24))
            }
            val btn = Button(context).apply {
                text = "Go Back"; isAllCaps = false; setTextColor(Color.WHITE)
                background = GradientDrawable().apply { setColor(Color.parseColor("#FF4F46E5")); cornerRadius = dp(18).toFloat() }
                setOnClickListener { dismiss(); onDismissRequested() }
            }
            card.addView(tView); card.addView(mView); card.addView(btn)
            container.addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            )
            runCatching {
                wm.addView(container, params); currentView = container
                if (autoDismissMs > 0L) handler.postDelayed({ dismissImmediate() }, autoDismissMs)
            }
        }
    }

    fun dismiss() = handler.post { dismissImmediate() }
    private fun dismissImmediate() { currentView?.let { runCatching { wm.removeViewImmediate(it) }; currentView = null } }
    private fun dp(v: Int): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), context.resources.displayMetrics).toInt()
}
