package app.tiffin.launcher

import android.animation.TimeAnimator
import android.content.Context
import android.view.View
import android.widget.LinearLayout
import kotlin.math.max
import kotlin.math.roundToInt

/** The lines under the weather. Its height follows them smoothly, so what is below slides instead of jumping. */
class NoteBox(ctx: Context) : LinearLayout(ctx) {
    private var now = 0f
    private var target = 0f
    private var anim: TimeAnimator? = null

    init { orientation = VERTICAL }

    /** Swaps the lines. An empty list folds the box away and drops the old lines once they are out of sight. */
    fun show(lines: List<View>) {
        if (lines.isNotEmpty() || !isLaidOut) removeAllViews()
        for (v in lines) addView(v, LayoutParams(-1, -2).apply { topMargin = context.dpi(6) })
        val to = if (lines.isEmpty()) 0f else fullHeight()
        anim?.cancel(); anim = null
        target = to
        if (!isLaidOut || to == now) { settle(); return }
        val from = now
        anim = glide(320L, { anim = null; settle() }) { x ->
            now = from + (to - from) * EASE.getInterpolation(x)
            alpha = (now / max(1f, max(from, to))).coerceIn(0f, 1f)
            requestLayout()
        }
    }

    private fun settle() {
        now = target
        alpha = 1f
        if (target == 0f) removeAllViews()
        requestLayout()
    }

    private fun fullHeight(): Float {
        val w = if (width > 0) MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY) else MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        super.onMeasure(w, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        return measuredHeight.toFloat()
    }

    override fun onMeasure(ws: Int, hs: Int) {
        super.onMeasure(ws, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        // Not moving: always the real height, also after the font size changed.
        if (anim == null && target > 0f) { target = measuredHeight.toFloat(); now = target }
        setMeasuredDimension(measuredWidth, now.roundToInt())
    }
}
