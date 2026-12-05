package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.os.Build
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Minimal programmatic UI kit: dark theme, big touch targets, plain labels. No XML layouts and no
 * Material dependency keeps the APK small and the code easy to audit.
 */
object Ui {
    val BG = Color.parseColor("#0E1116")
    val SURFACE = Color.parseColor("#171B22")
    val SURFACE2 = Color.parseColor("#1F2530")
    val GOLD = Color.parseColor("#D4AF37")
    val TEXT = Color.parseColor("#E8E6E1")
    val MUTED = Color.parseColor("#9AA0A6")
    val OK = Color.parseColor("#6FD3A0")
    val WARN = Color.parseColor("#F0B450")
    val BAD = Color.parseColor("#FF6B6B")

    fun Context.dp(v: Int): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    fun rounded(ctx: Context, color: Int, radiusDp: Int = 16, stroke: Int? = null): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = with(ctx) { dp(radiusDp).toFloat() }
            if (stroke != null) setStroke(with(ctx) { dp(1) }, stroke)
        }

    /** Root: scrollable column with padding, edge-to-edge safe. Returns the inner column. */
    fun screen(a: Activity, title: String, subtitle: String? = null): LinearLayout {
        val scroll = ScrollView(a).apply { setBackgroundColor(BG); isFillViewport = true }
        val col = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            with(a) { setPadding(dp(18), dp(18), dp(18), dp(32)) }
        }
        scroll.addView(col)
        a.setContentView(scroll)
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        col.addView(text(a, title, 26f, TEXT, bold = true))
        if (subtitle != null) col.addView(text(a, subtitle, 14f, MUTED).apply { with(a) { setPadding(0, dp(4), 0, dp(8)) } })
        return col
    }

    fun text(ctx: Context, s: CharSequence, sizeSp: Float = 15f, color: Int = TEXT, bold: Boolean = false, mono: Boolean = false): TextView =
        TextView(ctx).apply {
            text = s
            setTextColor(color)
            textSize = sizeSp
            if (bold) setTypeface(typeface, Typeface.BOLD)
            if (mono) typeface = Typeface.MONOSPACE
            setTextIsSelectable(mono)
            setLineSpacing(0f, 1.15f)
        }

    fun section(ctx: Context, s: String): TextView = text(ctx, s, 17f, GOLD, bold = true).apply {
        with(ctx) { setPadding(0, dp(22), 0, dp(6)) }
    }

    fun button(ctx: Context, label: String, primary: Boolean = false, big: Boolean = false, onClick: () -> Unit): Button =
        Button(ctx).apply {
            text = label
            isAllCaps = false
            textSize = if (big) 22f else 16f
            setTextColor(if (primary) Color.BLACK else TEXT)
            if (primary) setTypeface(typeface, Typeface.BOLD)
            val bg = rounded(ctx, if (primary) GOLD else SURFACE2, if (big) 28 else 14, if (primary) null else Color.parseColor("#2C3440"))
            background = RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), bg, null)
            if (Build.VERSION.SDK_INT >= 21) stateListAnimator = null
            minHeight = with(ctx) { dp(if (big) 96 else 56) }
            with(ctx) { setPadding(dp(16), dp(10), dp(16), dp(10)) }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = with(ctx) { dp(if (big) 14 else 8) }
            }
            setOnClickListener { onClick() }
        }

    fun smallButton(ctx: Context, label: String, onClick: () -> Unit): Button = button(ctx, label) { onClick() }.apply {
        textSize = 14f
        minHeight = with(ctx) { dp(44) }
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            topMargin = with(ctx) { dp(6) }; marginEnd = with(ctx) { dp(6) }
        }
    }

    fun row(ctx: Context, vararg views: View): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        views.forEach { addView(it) }
    }

    fun card(ctx: Context, accent: Int? = null): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(ctx, SURFACE, 16, accent)
        with(ctx) { setPadding(dp(14), dp(12), dp(14), dp(12)) }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = with(ctx) { dp(10) }
        }
    }

    fun switch(ctx: Context, label: String, checked: Boolean, onChange: (Boolean) -> Unit): Switch = Switch(ctx).apply {
        text = label
        setTextColor(TEXT)
        textSize = 15f
        isChecked = checked
        with(ctx) { setPadding(0, dp(10), 0, dp(10)) }
        setOnCheckedChangeListener { _, v -> onChange(v) }
    }

    fun check(ctx: Context, label: String, checked: Boolean, onChange: (Boolean) -> Unit): CheckBox = CheckBox(ctx).apply {
        text = label
        setTextColor(TEXT)
        textSize = 15f
        isChecked = checked
        buttonTintList = ColorStateList.valueOf(GOLD)
        setOnCheckedChangeListener { _, v -> onChange(v) }
    }

    fun input(ctx: Context, value: String, hint: String, multiline: Boolean = false, secret: Boolean = false): EditText = EditText(ctx).apply {
        setText(value)
        this.hint = hint
        setTextColor(TEXT)
        setHintTextColor(MUTED)
        textSize = 14f
        background = rounded(ctx, SURFACE2, 12)
        with(ctx) { setPadding(dp(12), dp(10), dp(12), dp(10)) }
        inputType = when {
            secret -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            multiline -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            else -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        }
        if (multiline) { minLines = 4; gravity = Gravity.TOP or Gravity.START }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = with(ctx) { dp(6) }
        }
    }

    fun disclaimer(ctx: Context): View = card(ctx, WARN).apply {
        addView(text(ctx, com.markouzelac.privacyhardening.core.tr(
            "⚠ Ova aplikacija smanjuje praćenje i blokira poznatu infrastrukturu, ali NE MOŽE jamčiti zaštitu od naprednog zero-click spywarea (Pegasus, Predator, Graphite…). Za to su ključni ažuriranja sustava, Napredna zaštita (Android 16+) i operativna sigurnost.",
            "⚠ This app reduces tracking and blocks known infrastructure, but it CANNOT guarantee protection against sophisticated zero-click spyware (Pegasus, Predator, Graphite…). OS updates, Advanced Protection (Android 16+) and operational security are what matter there."),
            13f, WARN))
    }
}
