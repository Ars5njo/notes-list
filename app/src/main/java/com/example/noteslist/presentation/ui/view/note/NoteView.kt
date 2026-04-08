package com.example.noteslist.presentation.ui.view.note

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.withTranslation
import com.example.noteslist.R
import com.example.noteslist.presentation.ui.utils.dp
import com.example.noteslist.presentation.ui.utils.sp
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel
import kotlin.math.cos
import kotlin.math.sin

class NoteView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var cachedBodyLayout: StaticLayout? = null
    private var cachedBodyWidth: Int = -1
    private var cachedBodyText: String? = null

    private var currentModel: NoteUiModel? = null

    var onNoteClick: ((NoteUiModel) -> Unit)? = null
    var onNoteLongClick: ((NoteUiModel) -> Unit)? = null
    var onReadChanged: ((Boolean) -> Unit)? = null
    var onNoteChanged: ((NoteUiModel) -> Unit)? = null

    private var headerBackgroundColor: Int = Color.GRAY
    private var headerTextColor: Int = Color.WHITE
    private var bodyBackgroundColor: Int = Color.WHITE
    private var bodyTextColor: Int = Color.BLACK
    private var indicatorColor: Int = Color.RED
    private var importantIconColor: Int = Color.YELLOW
    private var cornerRadius: Float = 0f

    private val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyTextPaintCompat = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val fadePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val timeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val importantPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val importantPath = Path()

    private var titleText = "Some default header"
    private var bodyText = "Some default body..."
    private var timeText = "22.02.26 8:08"
    private var isRead = false
    private var isImportant = false

    private var mode: NoteViewMode = NoteViewMode.HEADER_ONLY

    fun setMode(newMode: NoteViewMode) {
        if (mode == newMode) return
        mode = newMode
        requestLayout()
        invalidate()
    }

    fun setNote(model: NoteUiModel) {
        currentModel = model

        titleText = model.title
        bodyText = model.body
        timeText = model.time
        isImportant = model.isImportant
        isRead = model.isRead

        applyStyleForState(isRead)
        requestLayout()
        invalidate()
    }

    init {
        val styledAttributes =
            context.obtainStyledAttributes(attrs, R.styleable.NoteView, defStyleAttr, 0)

        try {
            headerBackgroundColor = styledAttributes.getColor(
                R.styleable.NoteView_headerBackgroundColor,
                headerBackgroundColor
            )
            headerTextColor = styledAttributes.getColor(
                R.styleable.NoteView_headerTextColor,
                headerTextColor
            )
            bodyBackgroundColor = styledAttributes.getColor(
                R.styleable.NoteView_bodyBackgroundColor,
                bodyBackgroundColor
            )
            bodyTextColor = styledAttributes.getColor(
                R.styleable.NoteView_bodyTextColor,
                bodyTextColor
            )
            indicatorColor = styledAttributes.getColor(
                R.styleable.NoteView_indicatorColor,
                indicatorColor
            )
            importantIconColor = styledAttributes.getColor(
                R.styleable.NoteView_importantIconColor,
                importantIconColor
            )
            cornerRadius = styledAttributes.getDimension(
                R.styleable.NoteView_noteCornerRadius,
                cornerRadius
            )
        } finally {
            styledAttributes.recycle()
        }

        headerPaint.color = headerBackgroundColor
        bodyPaint.color = bodyBackgroundColor

        headerTextPaint.apply {
            color = headerTextColor
            textSize = sp(24)
            typeface = Typeface.DEFAULT_BOLD
        }

        bodyTextPaint.apply {
            color = bodyTextColor
            textSize = sp(16)
        }

        bodyTextPaintCompat.set(bodyTextPaint)

        timeTextPaint.apply {
            color = bodyTextColor
            textSize = sp(12)
        }

        indicatorPaint.color = indicatorColor

        importantPaint.apply {
            style = Paint.Style.FILL
            color = importantIconColor
        }

        isClickable = true
        isFocusable = true

        setOnClickListener {
            currentModel?.let { model ->
                onNoteClick?.invoke(model)
            }
        }

        setOnLongClickListener {
            val model = currentModel ?: return@setOnLongClickListener false
            onNoteLongClick?.invoke(model)
            onNoteLongClick != null
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthPx = MeasureSpec.getSize(widthMeasureSpec)
        val resolvedWidth = resolveSize(widthPx, widthMeasureSpec)
        val headerHeight = dp(44)

        if (mode == NoteViewMode.HEADER_ONLY) {
            val desiredHeight = paddingTop + headerHeight + paddingBottom
            val resolvedHeight = resolveSize(desiredHeight, heightMeasureSpec)
            setMeasuredDimension(resolvedWidth, resolvedHeight)
            return
        }

        val horizontalPadding = dp(16) * 2
        val bodyTopPadding = dp(12)
        val bodyBottomGap = dp(12)
        val bodyWidth = (resolvedWidth - horizontalPadding).coerceAtLeast(0)

        if (cachedBodyLayout == null || cachedBodyWidth != bodyWidth || cachedBodyText != bodyText) {
            cachedBodyWidth = bodyWidth
            cachedBodyText = bodyText
            cachedBodyLayout = buildBodyLayout(bodyWidth)
        }

        val bodyLayoutHeight = cachedBodyLayout?.height ?: 0

        val timeMarginBottom = dp(12)
        val timeFontMetrics = timeTextPaint.fontMetrics
        val timeTextHeight = (-timeFontMetrics.ascent + timeFontMetrics.descent).toInt()
        val timeAreaHeight = timeMarginBottom + timeTextHeight

        val indicatorRadius = dp(6)
        val indicatorMarginBottom = dp(16)
        val indicatorAreaHeight = indicatorMarginBottom + indicatorRadius * 2

        val bottomReservedHeight = maxOf(timeAreaHeight, indicatorAreaHeight)

        val desiredHeight =
            paddingTop +
                    headerHeight +
                    bodyTopPadding +
                    bodyLayoutHeight +
                    bodyBottomGap +
                    bottomReservedHeight +
                    paddingBottom

        val resolvedHeight = resolveSize(desiredHeight, heightMeasureSpec)
        setMeasuredDimension(resolvedWidth, resolvedHeight)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        val headerHeight = dp(44).toFloat()
        val radius = cornerRadius

        if (mode == NoteViewMode.FULL) {
            drawCard(canvas, viewWidth, viewHeight, radius)
            drawHeaderCard(canvas, viewWidth, headerHeight, radius)
            drawBodyText(canvas, viewWidth, headerHeight)
            drawCreationTime(canvas, viewWidth, viewHeight)
            drawIndicator(canvas)
        } else {
            drawHeaderOnlyCard(canvas, viewWidth, headerHeight, radius)
        }

        drawImportantIcon(canvas, viewWidth, headerHeight)
        drawHeaderText(canvas, viewWidth, headerHeight)
    }

    private fun drawCard(
        canvas: Canvas,
        viewWidth: Float,
        viewHeight: Float,
        radius: Float
    ) {
        canvas.drawRoundRect(0f, 0f, viewWidth, viewHeight, radius, radius, bodyPaint)
    }

    private fun drawHeaderCard(
        canvas: Canvas,
        viewWidth: Float,
        headerHeight: Float,
        radius: Float
    ) {
        canvas.drawRoundRect(0f, 0f, viewWidth, headerHeight, radius, radius, headerPaint)
        canvas.drawRect(0f, radius, viewWidth, headerHeight, headerPaint)
    }

    private fun drawImportantIcon(
        canvas: Canvas,
        viewWidth: Float,
        headerHeight: Float
    ) {
        if (!isImportant) return

        val outerRadius = dp(10).toFloat()
        val innerRadius = outerRadius * 0.5f
        val margin = dp(12).toFloat()
        val centerX = viewWidth - margin - outerRadius
        val centerY = headerHeight / 2f

        buildStarPath(importantPath, centerX, centerY, outerRadius, innerRadius)
        canvas.drawPath(importantPath, importantPaint)
    }

    private fun drawIndicator(canvas: Canvas) {
        val radius = dp(6).toFloat()
        val indicatorCenterX = dp(16).toFloat() + radius
        val indicatorCenterY = height - dp(16) - radius

        canvas.drawCircle(
            indicatorCenterX,
            indicatorCenterY,
            radius,
            indicatorPaint
        )
    }

    private fun drawHeaderText(
        canvas: Canvas,
        viewWidth: Float,
        headerHeight: Float
    ) {
        headerTextPaint.textAlign = Paint.Align.CENTER

        val headerFontMetrics = headerTextPaint.fontMetrics
        val headerBaseline =
            headerHeight / 2f - (headerFontMetrics.ascent + headerFontMetrics.descent) / 2f

        val titleHorizontalPadding = dp(16) * 2f
        val importantIconReservedWidth = if (isImportant) dp(10) * 2f + dp(12) else 0f
        val maxTitleWidth = viewWidth - titleHorizontalPadding - importantIconReservedWidth

        val ellipsizedTitle = TextUtils.ellipsize(
            titleText,
            TextPaint(headerTextPaint),
            maxTitleWidth,
            TextUtils.TruncateAt.END
        ).toString()

        canvas.drawText(ellipsizedTitle, viewWidth / 2f, headerBaseline, headerTextPaint)
    }

    private fun drawBodyText(
        canvas: Canvas,
        viewWidth: Float,
        headerHeight: Float
    ) {
        val bodyLeft = dp(16).toFloat()
        val bodyTop = headerHeight + dp(12)
        val bodyWidth = (viewWidth - dp(16) * 2f).toInt().coerceAtLeast(0)

        if (cachedBodyLayout == null || cachedBodyWidth != bodyWidth || cachedBodyText != bodyText) {
            cachedBodyWidth = bodyWidth
            cachedBodyText = bodyText
            cachedBodyLayout = buildBodyLayout(bodyWidth)
        }

        val bodyLayout = cachedBodyLayout ?: return

        canvas.withTranslation(bodyLeft, bodyTop) {
            bodyLayout.draw(this)

            val fadeWidth = dp(24).toFloat()
            val fadeStartX = (bodyWidth - fadeWidth).coerceAtLeast(0f)

            fadePaint.shader = LinearGradient(
                fadeStartX,
                0f,
                bodyWidth.toFloat(),
                0f,
                intArrayOf(Color.TRANSPARENT, bodyPaint.color),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )

            drawRect(
                fadeStartX,
                0f,
                bodyWidth.toFloat(),
                bodyLayout.height.toFloat(),
                fadePaint
            )
        }
    }

    private fun drawHeaderOnlyCard(
        canvas: Canvas,
        viewWidth: Float,
        headerHeight: Float,
        radius: Float
    ) {
        canvas.drawRoundRect(0f, 0f, viewWidth, headerHeight, radius, radius, headerPaint)
    }

    private fun buildBodyLayout(bodyWidth: Int): StaticLayout {
        return StaticLayout.Builder
            .obtain(bodyText, 0, bodyText.length, bodyTextPaintCompat, bodyWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setMaxLines(2)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
    }

    private fun drawCreationTime(
        canvas: Canvas,
        viewWidth: Float,
        viewHeight: Float
    ) {
        timeTextPaint.textAlign = Paint.Align.RIGHT
        val timeX = viewWidth - dp(12)
        val timeY = viewHeight - dp(12)
        canvas.drawText(timeText, timeX, timeY, timeTextPaint)
    }

    private fun buildStarPath(
        path: Path,
        centerX: Float,
        centerY: Float,
        outerRadius: Float,
        innerRadius: Float
    ) {
        path.reset()

        val pointsCount = 10
        val angleStep = Math.PI * 2.0 / pointsCount
        val startAngle = -Math.PI / 2.0

        for (pointIndex in 0 until pointsCount) {
            val radius = if (pointIndex % 2 == 0) outerRadius else innerRadius
            val angle = startAngle + pointIndex * angleStep
            val x = centerX + (cos(angle) * radius).toFloat()
            val y = centerY + (sin(angle) * radius).toFloat()

            if (pointIndex == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        path.close()
    }

    private fun applyStyleForState(isRead: Boolean) {
        val styleRes = if (isRead) R.style.NoteStyle_Read else R.style.NoteStyle_NotRead

        val styledAttributes =
            context.obtainStyledAttributes(null, R.styleable.NoteView, 0, styleRes)

        try {
            headerBackgroundColor = styledAttributes.getColor(
                R.styleable.NoteView_headerBackgroundColor,
                headerBackgroundColor
            )
            headerTextColor = styledAttributes.getColor(
                R.styleable.NoteView_headerTextColor,
                headerTextColor
            )
            bodyBackgroundColor = styledAttributes.getColor(
                R.styleable.NoteView_bodyBackgroundColor,
                bodyBackgroundColor
            )
            bodyTextColor = styledAttributes.getColor(
                R.styleable.NoteView_bodyTextColor,
                bodyTextColor
            )
            indicatorColor = styledAttributes.getColor(
                R.styleable.NoteView_indicatorColor,
                indicatorColor
            )
            importantIconColor = styledAttributes.getColor(
                R.styleable.NoteView_importantIconColor,
                importantIconColor
            )
            cornerRadius = styledAttributes.getDimension(
                R.styleable.NoteView_noteCornerRadius,
                cornerRadius
            )
        } finally {
            styledAttributes.recycle()
        }

        headerPaint.color = headerBackgroundColor
        bodyPaint.color = bodyBackgroundColor
        headerTextPaint.color = headerTextColor
        bodyTextPaint.color = bodyTextColor
        bodyTextPaintCompat.set(bodyTextPaint)
        timeTextPaint.color = bodyTextColor
        indicatorPaint.color = indicatorColor
        importantPaint.color = importantIconColor
    }

    fun toggleRead() {
        setReadInternal(!isRead, notify = true)
    }

    fun setRead(read: Boolean) {
        setReadInternal(read, notify = true)
    }

    private fun setReadInternal(newValue: Boolean, notify: Boolean) {
        if (isRead == newValue) return

        isRead = newValue
        applyStyleForState(isRead)
        invalidate()

        if (!notify) return

        onReadChanged?.invoke(isRead)

        currentModel?.let { model ->
            val updatedModel = model.copy(isRead = isRead)
            currentModel = updatedModel
            onNoteChanged?.invoke(updatedModel)
        }
    }
}

enum class NoteViewMode {
    FULL,
    HEADER_ONLY
}
