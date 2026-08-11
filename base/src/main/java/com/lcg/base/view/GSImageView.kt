package com.lcg.base.view

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.AttributeSet
import android.widget.ImageView
import androidx.core.graphics.*
import androidx.core.graphics.drawable.toDrawable
import com.lcg.base.R


/**
 * 高斯背景ImageView
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
@SuppressLint("AppCompatCustomView")
class GSImageView : ImageView {
    var showOriginal = true

    constructor(context: Context) : super(context) {
        init(context, null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init(context, attrs)
    }

    private fun init(context: Context, attrs: AttributeSet?) {
        val typedArray: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.GSImageView)
        showOriginal = typedArray.getBoolean(R.styleable.GSImageView_showOriginal, true)
        typedArray.recycle()
    }


    override fun setImageBitmap(bm: Bitmap?) {
        bm?.let {
            val bitmap = it.scale(it.width / 3, it.height / 3)
            background = blurBitmap(bitmap).toDrawable(resources)
                .apply { this.alpha = 64 }
            bitmap.recycle()
        }
        if (showOriginal)
            super.setImageBitmap(bm)
    }

    override fun setImageDrawable(drawable: Drawable?) {
        drawable?.let {
            val (oldLeft, oldTop, oldRight, oldBottom) = it.bounds
            val w = it.intrinsicWidth
            val h = it.intrinsicHeight
            if (w > 0 && h > 0) {
                val bitmap = Bitmap.createBitmap(w / 2, h / 2, Bitmap.Config.ARGB_8888)
                it.setBounds(w / -4, h / -4, w * 3 / 4, h * 3 / 4)
                it.draw(Canvas(bitmap))
                it.setBounds(oldLeft, oldTop, oldRight, oldBottom)
                background = blurBitmap(bitmap).toDrawable(resources)
                    .apply { this.alpha = 64 }
                bitmap.recycle()
            }
        }
        if (showOriginal)
            super.setImageDrawable(drawable)
    }

    private fun blurBitmap(inputBitmap: Bitmap): Bitmap {
        val outputBitmap = Bitmap.createBitmap(inputBitmap)
        // 创建RenderScript内核对象
        val rs = RenderScript.create(context)
        // 创建一个模糊效果的RenderScript的工具对象
        val blurScript = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
        // 由于RenderScript并没有使用VM来分配内存,所以需要使用Allocation类来创建和分配内存空间
        // 创建Allocation对象的时候其实内存是空的,需要使用copyTo()将数据填充进去
        val tmpIn: Allocation = Allocation.createFromBitmap(rs, inputBitmap)
        val tmpOut: Allocation = Allocation.createFromBitmap(rs, outputBitmap)
        // 设置渲染的模糊程度, 25f是最大模糊度
        blurScript.setRadius(25f)
        // 设置blurScript对象的输入内存
        blurScript.setInput(tmpIn)
        // 将输出数据保存到输出内存中
        blurScript.forEach(tmpOut)
        // 将数据填充到Allocation中
        tmpOut.copyTo(outputBitmap)
        return outputBitmap
    }
}
