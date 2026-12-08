package com.yogi.akshar

import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

object C {
    const val BG = 0xFF14122B.toInt()
    const val CARD = 0xFF211E42.toInt()
    const val CARD2 = 0xFF302C5C.toInt()
    const val TEXT = 0xFFF6F4FF.toInt()
    const val SUB = 0xFFB3AEDB.toInt()
    const val ACCENT = 0xFFFFD23F.toInt()
    const val RED = 0xFFEF476F.toInt()
    const val GREEN = 0xFF06D6A0.toInt()
    /** tile colours, used in turn */
    val TILES = intArrayOf(
        0xFFEF476F.toInt(), 0xFFF78C2B.toInt(), 0xFF06B48A.toInt(),
        0xFF118AB2.toInt(), 0xFF8E5BD9.toInt(), 0xFFD9489B.toInt()
    )
}

object Store {
    private lateinit var sp: SharedPreferences
    fun init(ctx: Context) {
        if (!::sp.isInitialized) sp = ctx.applicationContext.getSharedPreferences("yogiakshar", Context.MODE_PRIVATE)
    }
    fun int(k: String, d: Int): Int = sp.getInt(k, d)
    fun setInt(k: String, v: Int) { sp.edit().putInt(k, v).apply() }
}

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
fun Context.dpf(v: Float): Float = v * resources.displayMetrics.density

fun rounded(color: Int, radius: Float, strokeW: Int = 0, strokeColor: Int = 0): GradientDrawable =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius
        if (strokeW > 0) setStroke(strokeW, strokeColor)
    }

fun Context.ripple(color: Int, radiusDp: Float): RippleDrawable =
    RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), rounded(color, dpf(radiusDp)), null)

fun Context.label(s: CharSequence, size: Float = 15f, color: Int = C.TEXT, bold: Boolean = false): TextView =
    TextView(this).apply {
        text = s
        setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

fun Context.vbox(): LinearLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
fun Context.hbox(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
}

fun <T : View> T.lin(w: Int = MATCH, h: Int = WRAP, weight: Float = 0f, l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0): T {
    layoutParams = LinearLayout.LayoutParams(w, h, weight).also { it.setMargins(l, t, r, b) }
    return this
}

fun Context.card(color: Int = C.CARD): LinearLayout = vbox().apply {
    background = rounded(color, dpf(20f))
    setPadding(dp(16), dp(12), dp(16), dp(12))
    layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).also { it.setMargins(dp(14), dp(6), dp(14), dp(6)) }
}

fun Context.chip(s: String, selected: Boolean, onClick: () -> Unit): TextView =
    label(s, 17f, if (selected) Color.BLACK else C.TEXT, true).apply {
        gravity = Gravity.CENTER
        background = ripple(if (selected) C.ACCENT else C.CARD2, 14f)
        setPadding(dp(6), dp(11), dp(6), dp(11))
        setOnClickListener { onClick() }
    }

fun Context.button(s: String, color: Int = C.ACCENT, textColor: Int = Color.BLACK, onClick: () -> Unit): TextView =
    label(s, 18f, textColor, true).apply {
        gravity = Gravity.CENTER
        background = ripple(color, 16f)
        setPadding(dp(10), dp(14), dp(10), dp(14))
        setOnClickListener { onClick() }
    }

fun Context.toast(s: String) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show() }

/** A square tile with one big letter. */
class Tile(ctx: Context) : TextView(ctx) {
    init {
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        includeFontPadding = false
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, widthMeasureSpec)
    }
}

/** Shows the letter very large and pale; the child draws over it with a finger. */
class TracePad(ctx: Context) : View(ctx) {
    var letter: String = ""
        set(v) { field = v; clear() }

    private val ghost = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x40FFFFFF
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = C.ACCENT
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private var lx = 0f
    private var ly = 0f

    init { background = rounded(C.CARD, ctx.dpf(24f)) }

    fun clear() { path.reset(); invalidate() }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat()
        val h = height.toFloat()
        var size = h * 0.62f
        ghost.textSize = size
        val tw = ghost.measureText(letter)
        if (tw > w * 0.86f && tw > 0f) { size *= w * 0.86f / tw; ghost.textSize = size }
        val fm = ghost.fontMetrics
        c.drawText(letter, w / 2f, h / 2f - (fm.ascent + fm.descent) / 2f, ghost)
        pen.strokeWidth = (h * 0.035f).coerceAtLeast(8f)
        c.drawPath(path, pen)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                path.moveTo(e.x, e.y)
                path.lineTo(e.x + 0.1f, e.y + 0.1f)
                lx = e.x; ly = e.y
            }
            MotionEvent.ACTION_MOVE -> {
                path.quadTo(lx, ly, (lx + e.x) / 2f, (ly + e.y) / 2f)
                lx = e.x; ly = e.y
            }
            MotionEvent.ACTION_UP -> path.lineTo(e.x, e.y)
        }
        invalidate()
        return true
    }
}
