package com.example.noteslist.ui.view.list

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView
import com.example.noteslist.R
import com.example.noteslist.ui.utils.dp

class DateSeparatorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    private val labelView = AppCompatTextView(context).apply {
        textSize = 12f
        setTextColor(0xFF5D5D6F.toInt())
    }

    private val chipHorizontalPadding = dp(16)
    private val chipVerticalPadding = dp(6)
    private val itemVerticalPadding = dp(12)
    private val chipCornerRadius = dp(20).toFloat()

    private val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFDCD0FF.toInt()
    }

    private var chipLeft = 0f
    private var chipTop = 0f
    private var chipRight = 0f
    private var chipBottom = 0f

    init {
        setWillNotDraw(false)
        addView(labelView)
    }

    fun setText(text: String) {
        labelView.text = text
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        measureChild(
            labelView,
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )

        val chipWidth = labelView.measuredWidth + chipHorizontalPadding * 2
        val chipHeight = labelView.measuredHeight + chipVerticalPadding * 2

        val desiredWidth = MeasureSpec.getSize(widthMeasureSpec)
        val desiredHeight = chipHeight + itemVerticalPadding * 2

        val measuredWidth = resolveSize(desiredWidth, widthMeasureSpec)
        val measuredHeight = resolveSize(desiredHeight, heightMeasureSpec)

        setMeasuredDimension(measuredWidth, measuredHeight)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val chipWidth = labelView.measuredWidth + chipHorizontalPadding * 2
        val chipHeight = labelView.measuredHeight + chipVerticalPadding * 2

        val chipLeftInt = (measuredWidth - chipWidth) / 2
        val chipTopInt = itemVerticalPadding
        val chipRightInt = chipLeftInt + chipWidth
        val chipBottomInt = chipTopInt + chipHeight

        chipLeft = chipLeftInt.toFloat()
        chipTop = chipTopInt.toFloat()
        chipRight = chipRightInt.toFloat()
        chipBottom = chipBottomInt.toFloat()

        val textLeft = chipLeftInt + chipHorizontalPadding
        val textTop = chipTopInt + chipVerticalPadding
        val textRight = textLeft + labelView.measuredWidth
        val textBottom = textTop + labelView.measuredHeight

        labelView.layout(textLeft, textTop, textRight, textBottom)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRoundRect(
            chipLeft,
            chipTop,
            chipRight,
            chipBottom,
            chipCornerRadius,
            chipCornerRadius,
            chipPaint
        )
    }
}