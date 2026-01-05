package com.yura.lumina

import android.content.Context
import android.util.AttributeSet
import android.widget.ScrollView

class MaxHeightScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ScrollView(context, attrs, defStyleAttr) {

    private var maxHeight = 0

    init {
        // Set max height to 60% of screen height
        val displayMetrics = context.resources.displayMetrics
        maxHeight = (displayMetrics.heightPixels * 0.6).toInt()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var newHeightMeasureSpec = heightMeasureSpec

        if (maxHeight > 0) {
            val heightMode = MeasureSpec.getMode(heightMeasureSpec)
            var heightSize = MeasureSpec.getSize(heightMeasureSpec)

            if (heightMode == MeasureSpec.AT_MOST || heightMode == MeasureSpec.UNSPECIFIED) {
                heightSize = heightSize.coerceAtMost(maxHeight)
            }

            newHeightMeasureSpec = MeasureSpec.makeMeasureSpec(heightSize, heightMode)
        }

        super.onMeasure(widthMeasureSpec, newHeightMeasureSpec)
    }

    fun setMaxHeight(height: Int) {
        maxHeight = height
        requestLayout()
    }
}