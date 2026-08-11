package com.lcg.base.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData

/**
 * 波浪图
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class WaveView : View {
    constructor(ctx: Context) : super(ctx)

    constructor(ctx: Context, attrs: AttributeSet?) : this(ctx, attrs, 0)

    constructor(ctx: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        ctx,
        attrs,
        defStyleAttr
    )

    private val paint = Paint()
    private var index = 0
    private val queue = IntArray(1920)

    init {
        yValue.observe(context as LifecycleOwner) {
            queue[index % 1920] = it
            index++
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        if (canvas != null && index > 0) {
            paint.color = -1
            var sum = 0
            val map = hashMapOf<Int, Int>()
            for (i in 0..1920) {
                val v = queue[(i + index - 1) % 1920]
                canvas.drawLine(
                    1920f - i,
                    1080f,
                    1920f - i,
                    1080f - v,
                    paint
                )
                sum += v
                map[v] = (map[v] ?: 0) + 1
            }
            /**众数*/
            var mode = 0
            var modeCount = 0
            for ((v, c) in map) {
                if (c > modeCount) {
                    mode = v
                    modeCount = c
                } else if (c == modeCount && mode < v) {
                    mode = v
                }
            }
            canvas.drawText("众数：$mode 期望值：${sum / 1920}", 0f, 20f, paint)
            paint.color = 0x7700FF00
            canvas.drawLine(
                0f,
                1080f - mode,
                1920f,
                1080f - mode,
                paint
            )
            paint.color = 0x77FF0000
            canvas.drawLine(
                0f,
                1080f - sum / 1920,
                1920f,
                1080f - sum / 1920,
                paint
            )
        }
    }

    companion object {
        val yValue = MutableLiveData<Int>()
    }
}