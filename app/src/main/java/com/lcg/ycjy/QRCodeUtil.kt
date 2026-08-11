package com.lcg.ycjy

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.annotation.FloatRange
import androidx.annotation.IntRange
import com.lcg.qrc.zxing.BarcodeFormat
import com.lcg.qrc.zxing.EncodeHintType
import com.lcg.qrc.zxing.QRCodeWriter
import java.util.*

object QRCodeUtil {
    /**
     * 创建二维码位图 (支持自定义配置和自定义样式)
     *
     * @param content          字符串内容
     * @param size             位图宽&高(单位:px)
     * @param margin           空白边距 (可修改,要求:整型且>=0), 传null时,zxing源码默认使用"4"。
     * @param color_black      黑色色块的自定义颜色值
     * @param color_white      白色色块的自定义颜色值
     * @param targetBitmap     目标图片 (如果targetBitmap != null, 黑色色块将会被该图片像素色值替代)
     * @param logoBitmap       logo小图片
     * @param logoPercent      logo小图片在二维码图片中的占比大小,范围[0F,1F],超出范围->默认使用0.2F。
     */
    @JvmOverloads
    fun createQRCodeBitmap(
        content: String,
        @IntRange(from = 1) size: Int,
        @IntRange(from = 0) margin: Int = 4,
        color_black: Int = Color.BLACK,
        color_white: Int = Color.WHITE,
        targetBitmap: Bitmap? = null,
        logoBitmap: Bitmap? = null,
        logoPercent: Float = 0.2f
    ): Bitmap? {
        /* 1.参数合法性判断  */
        if (content.isEmpty()) {
            return null
        }
        try {
            /* 2.设置二维码相关配置,生成BitMatrix(位矩阵)对象  */
            val hints = Hashtable<EncodeHintType, String?>()
            hints[EncodeHintType.CHARACTER_SET] = "UTF-8" // 字符转码格式设置
            hints[EncodeHintType.ERROR_CORRECTION] = "L" // 容错级别设置
            hints[EncodeHintType.MARGIN] = margin.toString() // 空白边距设置
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
            /* 3.根据BitMatrix(位矩阵)对象为数组元素赋颜色值  */
            val target = if (targetBitmap != null) {
                Bitmap.createScaledBitmap(targetBitmap, size, size, false)
            } else {
                null
            }
            val pixels = IntArray(size * size)
            for (y in 0 until size) {
                for (x in 0 until size) {
                    if (bitMatrix[x, y]) { // 黑色色块像素设置
                        if (target != null) {
                            pixels[y * size + x] = target.getPixel(x, y)
                        } else {
                            pixels[y * size + x] = color_black
                        }
                    } else { // 白色色块像素设置
                        pixels[y * size + x] = color_white
                    }
                }
            }
            /* 4.创建Bitmap对象,根据像素数组设置Bitmap每个像素点的颜色值,之后返回Bitmap对象  */
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
            /* 5.为二维码添加logo小图标  */
            return if (logoBitmap != null) {
                addLogo(bitmap, logoBitmap, logoPercent)
            } else bitmap
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    /**
     * 向一张图片中间添加logo小图片(图片合成)
     *
     * @param srcBitmap   原图片
     * @param logoBitmap  logo图片
     * @param logoPercent 百分比 (用于调整logo图片在原图片中的显示大小, 取值范围[0,1], 传值不合法时使用0.2F)
     * 原图片是二维码时,建议使用0.2F,百分比过大可能导致二维码扫描失败。
     * @return
     */
    private fun addLogo(
        srcBitmap: Bitmap?,
        logoBitmap: Bitmap?,
        @FloatRange(from = 0.0, to = 1.0) logoPercent: Float
    ): Bitmap? {
        /* 1. 参数合法性判断  */
        if (srcBitmap == null) {
            return null
        }
        if (logoBitmap == null) {
            return srcBitmap
        }
        /* 2. 获取原图片和Logo图片各自的宽、高值  */
        val srcWidth = srcBitmap.width
        val srcHeight = srcBitmap.height
        val logoWidth = logoBitmap.width
        val logoHeight = logoBitmap.height

        /* 3. 计算画布缩放的宽高比  */
        val scaleWidth = srcWidth * logoPercent / logoWidth
        val scaleHeight = srcHeight * logoPercent / logoHeight

        /* 4. 使用Canvas绘制,合成图片  */
        val bitmap = Bitmap.createBitmap(srcWidth, srcHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawBitmap(srcBitmap, 0f, 0f, null)
        canvas.scale(scaleWidth, scaleHeight, (srcWidth / 2).toFloat(), (srcHeight / 2).toFloat())
        canvas.drawBitmap(
            logoBitmap,
            (srcWidth / 2 - logoWidth / 2).toFloat(),
            (srcHeight / 2 - logoHeight / 2).toFloat(),
            null
        )
        return bitmap
    }
}