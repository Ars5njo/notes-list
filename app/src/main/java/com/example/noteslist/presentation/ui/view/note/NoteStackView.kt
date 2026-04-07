package com.example.noteslist.presentation.ui.view.note

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView
import com.example.noteslist.R
import com.example.noteslist.presentation.ui.view.note.model.NoteUiModel
import com.example.noteslist.presentation.ui.utils.dp

class NoteStackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    private var stackSpacingPx = dp(20)
    private var stackMaxVisible = 3

    private var allNotes: List<NoteUiModel> = emptyList()
    private var isExpanded = false

    private val collapseTextView = AppCompatTextView(context).apply {
        text = context.getString(R.string.note_stack_collapse)
        textSize = 16f
        setTextColor(context.getColor(R.color.note_collapse_color))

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
        allNotes = notes.sortedByDescending { it.createdAt }
        rebuildChildren()
    }

    fun expand() {
        if (isExpanded) return
        isExpanded = true
        rebuildChildren()
    }

    fun collapse() {
        if (!isExpanded) return
        isExpanded = false
        rebuildChildren()
    }

    fun toggle() {
        if (isExpanded) collapse() else expand()
    }

    private fun rebuildChildren() {
        removeAllViews()

        if (allNotes.isEmpty()) {
            requestLayout()
            invalidate()
            return
        }

        if (isExpanded) {
            allNotes.forEach { note ->
                addView(createNoteView(note, NoteViewMode.FULL))
            }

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

        requestLayout()
        invalidate()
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
                when {
                    !isExpanded && allNotes.size > 1 && mode == NoteViewMode.HEADER_ONLY -> expand()
                    else -> this@NoteStackView.onNoteClick?.invoke(clickedNote)
                }
            }

            onNoteChanged = { updatedNote ->
                updateInternalNote(updatedNote)
                this@NoteStackView.onNoteChanged?.invoke(updatedNote)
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

        if (isExpanded) {
            var contentHeight = 0

            for (i in 0 until childCount) {
                val child = getChildAt(i)

                if (child === collapseTextView) {
                    val collapseWidthSpec = MeasureSpec.makeMeasureSpec(contentWidth, MeasureSpec.AT_MOST)
                    val collapseHeightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                    child.measure(collapseWidthSpec, collapseHeightSpec)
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

        if (isExpanded) {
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
}
