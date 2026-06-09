package com.example.noteslist.presentation.ui.view.list

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.view.isVisible
import com.example.noteslist.presentation.ui.utils.dp

class ShimmerNotesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(224, 224, 232)
    }
    private val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shimmerMatrix = Matrix()
    private val shimmerColors = intArrayOf(
        Color.TRANSPARENT,
        Color.argb(120, 255, 255, 255),
        Color.TRANSPARENT
    )
    private val shimmerPositions = floatArrayOf(0f, 0.5f, 1f)
    private var shimmerShader: LinearGradient? = null
    private var shimmerProgress = 0f
    private var animator: ValueAnimator? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (isVisible) {
            startShimmer()
        }
    }

    override fun onDetachedFromWindow() {
        stopShimmer()
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == VISIBLE) {
            startShimmer()
        } else {
            stopShimmer()
        }
    }

    override fun onSizeChanged(
        width: Int,
        height: Int,
        oldWidth: Int,
        oldHeight: Int
    ) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        updateShimmerShader(width)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val horizontalPadding = dp(16).toFloat()
        val topPadding = dp(16).toFloat()
        val cardGap = dp(12).toFloat()
        val cardHeight = dp(112).toFloat()
        val cornerRadius = dp(20).toFloat()
        val contentWidth = width - horizontalPadding * 2f
        val shimmerWidth = width * 0.7f
        val shimmerStart = -shimmerWidth + (width + shimmerWidth * 2f) * shimmerProgress

        shimmerShader ?: updateShimmerShader(width)
        shimmerMatrix.setTranslate(shimmerStart, 0f)
        shimmerShader?.setLocalMatrix(shimmerMatrix)

        var top = topPadding
        while (top < height) {
            canvas.drawRoundRect(
                horizontalPadding,
                top,
                horizontalPadding + contentWidth,
                top + cardHeight,
                cornerRadius,
                cornerRadius,
                basePaint
            )
            canvas.drawRoundRect(
                horizontalPadding,
                top,
                horizontalPadding + contentWidth,
                top + cardHeight,
                cornerRadius,
                cornerRadius,
                shimmerPaint
            )
            top += cardHeight + cardGap
        }
    }

    private fun startShimmer() {
        if (animator?.isStarted == true) {
            return
        }

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1100L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                shimmerProgress = animation.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun stopShimmer() {
        animator?.cancel()
        animator = null
    }

    private fun updateShimmerShader(width: Int) {
        if (width <= 0) {
            shimmerShader = null
            shimmerPaint.shader = null
            return
        }

        val shimmerWidth = width * 0.7f
        shimmerShader = LinearGradient(
            0f,
            0f,
            shimmerWidth,
            0f,
            shimmerColors,
            shimmerPositions,
            Shader.TileMode.CLAMP
        )
        shimmerPaint.shader = shimmerShader
    }
}
