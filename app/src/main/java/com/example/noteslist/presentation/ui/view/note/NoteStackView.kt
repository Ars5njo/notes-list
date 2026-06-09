package com.example.noteslist.presentation.ui.view.note

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import androidx.appcompat.widget.AppCompatTextView
import com.example.noteslist.R
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel
import com.example.noteslist.presentation.ui.utils.dp
import kotlin.math.roundToInt

class NoteStackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    private data class AnimatedNoteItem(
        val view: NoteView,
        val expandedHeight: Int,
        val collapsedHeight: Int
    )

    private companion object {
        const val BASE_DURATION_MS = 180L
        const val STEP_DURATION_MS = 35L
        const val MAX_DURATION_MS = 700L
        const val ITEM_DELAY_MS = 20L
        const val COLLAPSE_BUTTON_DELAY_MS = 100L
        const val COLLAPSE_BUTTON_ANIM_DURATION_MS = 200L
    }

    private var stackSpacingPx = dp(20)
    private var stackMaxVisible = 3
    private val noteHeaderHeightPx = dp(44)

    private var allNotes: List<NoteUiModel> = emptyList()
    private var isExpanded = false
    private var isAnimating = false

    private val stackInterpolator = PathInterpolator(0.4f, 0.1f, 0.2f, 1f)

    private val animatedNotes = mutableListOf<AnimatedNoteItem>()
    private var animatedHeights = IntArray(0)
    private var animatedGaps = IntArray(0)

    private var collapseButtonProgress = 0f
    private var stackAnimator: ValueAnimator? = null
    private var collapseButtonAnimator: ValueAnimator? = null
    private var collapseButtonShowRunnable: Runnable? = null

    private val collapseTextView = AppCompatTextView(context).apply {
        text = context.getString(R.string.note_stack_collapse)
        textSize = 16f
        setTextColor(context.getColor(R.color.note_collapse_color))
        alpha = 0f
        scaleX = 0.7f
        scaleY = 0.7f

        setOnClickListener {
            collapse()
        }
    }

    var onNoteClick: ((NoteUiModel) -> Unit)? = null
    var onNoteChanged: ((NoteUiModel) -> Unit)? = null

    init {
        val styledAttributes = context.obtainStyledAttributes(
            attrs,
            R.styleable.NoteStackView,
            defStyleAttr,
            0
        )
        try {
            stackSpacingPx = styledAttributes.getDimensionPixelSize(
                R.styleable.NoteStackView_stackSpacing,
                dp(20)
            )
            stackMaxVisible = styledAttributes.getInt(
                R.styleable.NoteStackView_stackMaxVisible,
                3
            )
        } finally {
            styledAttributes.recycle()
        }

        isClickable = true
        isFocusable = true

        setOnClickListener {
            if (!isExpanded && allNotes.size > 1) {
                expand()
            }
        }
    }

    fun setNotes(notes: List<NoteUiModel>) {
        cancelAnimations()
        allNotes = notes.sortedByDescending { it.createdAt }
        rebuildChildrenForCurrentState()
    }

    fun setStackSettings(
        stackSpacingDp: Int,
        stackMaxVisible: Int
    ) {
        val newStackSpacingPx = dp(stackSpacingDp)
        val newStackMaxVisible = stackMaxVisible.coerceAtLeast(1)

        if (stackSpacingPx == newStackSpacingPx && this.stackMaxVisible == newStackMaxVisible) {
            return
        }

        stackSpacingPx = newStackSpacingPx
        this.stackMaxVisible = newStackMaxVisible
        rebuildChildrenForCurrentState()
    }

    fun expand() {
        if (isExpanded || isAnimating || allNotes.size <= 1) return
        if (measuredWidth == 0) {
            isExpanded = true
            rebuildChildrenForCurrentState()
            return
        }

        isExpanded = true
        prepareExpandedChildren(collapseButtonProgress = 0f)
        startStackAnimation(expanding = true)
    }

    fun collapse() {
        if (!isExpanded || isAnimating) return
        if (measuredWidth == 0) {
            isExpanded = false
            rebuildChildrenForCurrentState()
            return
        }

        prepareExpandedChildren(collapseButtonProgress = 1f)
        startStackAnimation(expanding = false)
    }

    fun toggle() {
        if (isExpanded) collapse() else expand()
    }

    override fun onDetachedFromWindow() {
        cancelAnimations()
        super.onDetachedFromWindow()
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return isAnimating || super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        return isAnimating || super.onTouchEvent(event)
    }

    private fun rebuildChildrenForCurrentState() {
        removeAllViews()
        animatedNotes.clear()
        animatedHeights = IntArray(0)
        animatedGaps = IntArray(0)
        resetCollapseButtonVisuals(progress = if (isExpanded && allNotes.size > 1) 1f else 0f)

        if (allNotes.isEmpty()) {
            requestLayout()
            invalidate()
            return
        }

        if (isExpanded) {
            addExpandedChildren()
            if (allNotes.size > 1) {
                addView(collapseTextView)
            }
        } else {
            val visibleNotes = allNotes.take(stackMaxVisible)

            visibleNotes.forEachIndexed { index, note ->
                val mode = if (index == visibleNotes.lastIndex) {
                    NoteViewMode.FULL
                } else {
                    NoteViewMode.HEADER_ONLY
                }

                addView(createNoteView(note, mode))
            }
        }

        updateInteractionEnabled(enabled = !isAnimating)
        requestLayout()
        invalidate()
    }

    private fun addExpandedChildren() {
        allNotes.forEach { note ->
            addView(createNoteView(note, NoteViewMode.FULL))
        }
    }

    private fun prepareExpandedChildren(collapseButtonProgress: Float) {
        removeAllViews()
        animatedNotes.clear()
        resetCollapseButtonVisuals(progress = collapseButtonProgress)

        allNotes.forEach { note ->
            val noteView = createNoteView(note, NoteViewMode.FULL)
            addView(noteView)
        }

        if (allNotes.size > 1) {
            addView(collapseTextView)
        }

        measureAnimationChildren()
        buildAnimatedNotes()
    }

    private fun buildAnimatedNotes() {
        val noteViews = (0 until childCount)
            .map { getChildAt(it) }
            .filterIsInstance<NoteView>()

        val collapsedVisibleCount = minOf(allNotes.size, stackMaxVisible)

        animatedNotes.clear()
        noteViews.forEachIndexed { index, noteView ->
            val collapsedHeight = when {
                index < collapsedVisibleCount - 1 -> noteHeaderHeightPx
                index == collapsedVisibleCount - 1 -> noteView.measuredHeight
                else -> 0
            }

            animatedNotes += AnimatedNoteItem(
                view = noteView,
                expandedHeight = noteView.measuredHeight,
                collapsedHeight = collapsedHeight
            )
        }

        animatedHeights = IntArray(animatedNotes.size)
        animatedGaps = IntArray(animatedNotes.size)
    }

    private fun measureAnimationChildren() {
        val contentWidth = (measuredWidth - paddingLeft - paddingRight).coerceAtLeast(0)
        val childWidthSpec = MeasureSpec.makeMeasureSpec(contentWidth, MeasureSpec.EXACTLY)
        val childHeightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        val collapseWidthSpec = MeasureSpec.makeMeasureSpec(contentWidth, MeasureSpec.AT_MOST)

        for (index in 0 until childCount) {
            val child = getChildAt(index)
            if (child === collapseTextView) {
                child.measure(collapseWidthSpec, childHeightSpec)
            } else {
                child.measure(childWidthSpec, childHeightSpec)
            }
        }
    }

    private fun startStackAnimation(expanding: Boolean) {
        cancelAnimations()

        isAnimating = true
        updateInteractionEnabled(enabled = false)

        val noteCount = animatedNotes.size
        val totalDurationMs = calculateTotalDuration(noteCount)
        val lastItemDelayMs = ((noteCount - 1).coerceAtLeast(0) * ITEM_DELAY_MS)
        val movementDurationMs = (totalDurationMs - lastItemDelayMs).coerceAtLeast(1L)

        if (!expanding) {
            resetCollapseButtonVisuals(progress = 1f)
        } else {
            resetCollapseButtonVisuals(progress = 0f)
        }

        stackAnimator = ValueAnimator.ofFloat(0f, totalDurationMs.toFloat()).apply {
            duration = totalDurationMs

            addUpdateListener { animator ->
                val elapsedMs = animator.animatedValue as Float
                updateAnimatedLayout(
                    elapsedMs = elapsedMs,
                    movementDurationMs = movementDurationMs,
                    expanding = expanding
                )
            }

            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationStart(animation: Animator) {
                    if (expanding) {
                        updateAnimatedLayout(
                            elapsedMs = 0f,
                            movementDurationMs = movementDurationMs,
                            expanding = true
                        )
                    } else {
                        updateAnimatedLayout(
                            elapsedMs = 0f,
                            movementDurationMs = movementDurationMs,
                            expanding = false
                        )
                    }
                }

                override fun onAnimationEnd(animation: Animator) {
                    stackAnimator = null
                    if (expanding) {
                        scheduleCollapseButtonReveal()
                    } else {
                        isExpanded = false
                        isAnimating = false
                        rebuildChildrenForCurrentState()
                    }
                }
            })

            start()
        }
    }

    private fun updateAnimatedLayout(
        elapsedMs: Float,
        movementDurationMs: Long,
        expanding: Boolean
    ) {
        animatedNotes.forEachIndexed { index, item ->
            val delayedElapsedMs = elapsedMs - index * ITEM_DELAY_MS
            val rawProgress = (delayedElapsedMs / movementDurationMs.toFloat())
                .coerceIn(0f, 1f)
            val progress = stackInterpolator.getInterpolation(rawProgress)

            val startHeight = if (expanding) item.collapsedHeight else item.expandedHeight
            val endHeight = if (expanding) item.expandedHeight else item.collapsedHeight

            val startGap = if (expanding) 0 else if (index == 0) 0 else stackSpacingPx
            val endGap = if (expanding) {
                if (index == 0) 0 else stackSpacingPx
            } else {
                0
            }

            animatedHeights[index] = lerp(startHeight, endHeight, progress)
            animatedGaps[index] = lerp(startGap, endGap, progress)
        }

        if (!expanding) {
            val globalProgress = (elapsedMs / calculateTotalDuration(animatedNotes.size).toFloat())
                .coerceIn(0f, 1f)
            val easedButtonProgress = 1f - stackInterpolator.getInterpolation(globalProgress)
            resetCollapseButtonVisuals(progress = easedButtonProgress)
        }

        requestLayout()
        invalidate()
    }

    private fun scheduleCollapseButtonReveal() {
        if (allNotes.size <= 1) {
            isAnimating = false
            rebuildChildrenForCurrentState()
            return
        }

        collapseButtonShowRunnable = Runnable {
            startCollapseButtonRevealAnimation()
        }.also { runnable ->
            postDelayed(runnable, COLLAPSE_BUTTON_DELAY_MS)
        }
    }

    private fun startCollapseButtonRevealAnimation() {
        collapseButtonAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = COLLAPSE_BUTTON_ANIM_DURATION_MS
            interpolator = stackInterpolator

            addUpdateListener { animator ->
                val progress = animator.animatedValue as Float
                resetCollapseButtonVisuals(progress)
                requestLayout()
                invalidate()
            }

            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    collapseButtonAnimator = null
                    isAnimating = false
                    rebuildChildrenForCurrentState()
                }
            })

            start()
        }
    }

    private fun cancelAnimations() {
        collapseButtonShowRunnable?.let(::removeCallbacks)
        collapseButtonShowRunnable = null

        stackAnimator?.removeAllListeners()
        stackAnimator?.removeAllUpdateListeners()
        stackAnimator?.cancel()
        stackAnimator = null

        collapseButtonAnimator?.removeAllListeners()
        collapseButtonAnimator?.removeAllUpdateListeners()
        collapseButtonAnimator?.cancel()
        collapseButtonAnimator = null

        isAnimating = false
    }

    private fun resetCollapseButtonVisuals(progress: Float) {
        collapseButtonProgress = progress
        collapseTextView.alpha = progress
        val scale = 0.7f + ((1f - 0.7f) * progress)
        collapseTextView.scaleX = scale
        collapseTextView.scaleY = scale
    }

    private fun updateInteractionEnabled(enabled: Boolean) {
        isEnabled = enabled
        collapseTextView.isEnabled = enabled

        for (index in 0 until childCount) {
            getChildAt(index).isEnabled = enabled
        }
    }

    private fun calculateTotalDuration(noteCount: Int): Long {
        return (BASE_DURATION_MS + noteCount * STEP_DURATION_MS)
            .coerceAtMost(MAX_DURATION_MS)
    }

    private fun lerp(start: Int, end: Int, progress: Float): Int {
        return (start + ((end - start) * progress)).roundToInt()
    }

    private fun createNoteView(
        note: NoteUiModel,
        mode: NoteViewMode
    ): NoteView {
        return NoteView(context).apply {
            layoutParams = MarginLayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            )
            setMode(mode)
            setNote(note)

            onNoteClick = { clickedNote ->
                if (!isAnimating) {
                    when {
                        !isExpanded && allNotes.size > 1 && mode == NoteViewMode.HEADER_ONLY -> expand()
                        else -> this@NoteStackView.onNoteClick?.invoke(clickedNote)
                    }
                }
            }

            onNoteLongClick = { pressedNote ->
                if (!isAnimating && !pressedNote.isRead) {
                    val updatedNote = pressedNote.copy(isRead = true)
                    updateInternalNote(updatedNote)
                    setNote(updatedNote)
                    this@NoteStackView.onNoteChanged?.invoke(updatedNote)
                }
            }
        }
    }

    private fun updateInternalNote(updatedNote: NoteUiModel) {
        allNotes = allNotes.map { note ->
            if (note.id == updatedNote.id) {
                updatedNote
            } else {
                note
            }
        }
    }


    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (childCount == 0) {
            setMeasuredDimension(
                resolveSize(suggestedMinimumWidth, widthMeasureSpec),
                resolveSize(suggestedMinimumHeight, heightMeasureSpec)
            )
            return
        }

        val parentWidth = MeasureSpec.getSize(widthMeasureSpec)
        val contentWidth = (parentWidth - paddingLeft - paddingRight).coerceAtLeast(0)

        val childWidthSpec = MeasureSpec.makeMeasureSpec(contentWidth, MeasureSpec.EXACTLY)
        val childHeightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)

        var totalHeight = paddingTop + paddingBottom

        if (isAnimating) {
            for (index in 0 until childCount) {
                val child = getChildAt(index)

                if (child === collapseTextView) {
                    child.measure(collapseWidthSpec(contentWidth), childHeightSpec)
                } else {
                    child.measure(childWidthSpec, childHeightSpec)
                }
            }

            totalHeight += animatedHeights.sum()
            totalHeight += animatedGaps.sum()

            if (allNotes.size > 1) {
                totalHeight += (stackSpacingPx * collapseButtonProgress).roundToInt()
                totalHeight += (collapseTextView.measuredHeight * collapseButtonProgress).roundToInt()
            }
        } else if (isExpanded) {
            var contentHeight = 0

            for (i in 0 until childCount) {
                val child = getChildAt(i)

                if (child === collapseTextView) {
                    child.measure(collapseWidthSpec(contentWidth), childHeightSpec)
                } else {
                    child.measure(childWidthSpec, childHeightSpec)
                }

                contentHeight += child.measuredHeight
                if (i != childCount - 1) {
                    contentHeight += stackSpacingPx
                }
            }

            totalHeight += contentHeight
        } else {
            var currentTop = 0
            var maxBottom = 0

            for (i in 0 until childCount) {
                val child = getChildAt(i)
                child.measure(childWidthSpec, childHeightSpec)

                val childBottom = currentTop + child.measuredHeight
                if (childBottom > maxBottom) {
                    maxBottom = childBottom
                }

                currentTop += child.measuredHeight
            }

            totalHeight += maxBottom
        }

        setMeasuredDimension(
            resolveSize(parentWidth, widthMeasureSpec),
            resolveSize(totalHeight, heightMeasureSpec)
        )
    }

    override fun onLayout(
        changed: Boolean,
        l: Int,
        t: Int,
        r: Int,
        b: Int
    ) {
        if (childCount == 0) return

        val left = paddingLeft
        val right = width - paddingRight

        if (isAnimating) {
            var currentTop = paddingTop

            animatedNotes.forEachIndexed { index, item ->
                currentTop += animatedGaps.getOrElse(index) { 0 }
                val childHeight = animatedHeights.getOrElse(index) { 0 }

                item.view.layout(
                    left,
                    currentTop,
                    right,
                    currentTop + childHeight
                )

                currentTop += childHeight
            }

            if (allNotes.size > 1) {
                val buttonSpacing = (stackSpacingPx * collapseButtonProgress).roundToInt()
                currentTop += buttonSpacing

                val childRight = width - paddingRight
                val childLeft = childRight - collapseTextView.measuredWidth

                collapseTextView.layout(
                    childLeft,
                    currentTop,
                    childRight,
                    currentTop + collapseTextView.measuredHeight
                )
            }
        } else if (isExpanded) {
            var currentTop = paddingTop

            for (i in 0 until childCount) {
                val child = getChildAt(i)
                val childHeight = child.measuredHeight

                if (child === collapseTextView) {
                    val childRight = width - paddingRight
                    val childLeft = childRight - child.measuredWidth

                    child.layout(
                        childLeft,
                        currentTop,
                        childRight,
                        currentTop + childHeight
                    )
                } else {
                    child.layout(
                        paddingLeft,
                        currentTop,
                        width - paddingRight,
                        currentTop + childHeight
                    )
                }

                currentTop += childHeight
                if (i != childCount - 1) {
                    currentTop += stackSpacingPx
                }
            }
        } else {
            var currentTop = paddingTop

            for (i in 0 until childCount) {
                val child = getChildAt(i)
                val childHeight = child.measuredHeight

                child.layout(
                    left,
                    currentTop,
                    right,
                    currentTop + childHeight
                )

                currentTop += childHeight
            }
        }
    }

    override fun generateDefaultLayoutParams(): LayoutParams {
        return MarginLayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        )
    }

    override fun generateLayoutParams(attrs: AttributeSet?): LayoutParams {
        return MarginLayoutParams(context, attrs)
    }

    override fun generateLayoutParams(p: LayoutParams?): LayoutParams {
        return MarginLayoutParams(p)
    }

    override fun checkLayoutParams(p: LayoutParams?): Boolean {
        return p is MarginLayoutParams
    }

    private fun collapseWidthSpec(contentWidth: Int): Int {
        return MeasureSpec.makeMeasureSpec(contentWidth, MeasureSpec.AT_MOST)
    }
}
