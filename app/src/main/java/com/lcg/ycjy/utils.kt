package com.lcg.ycjy

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toFile
import androidx.viewpager.widget.ViewPager
import androidx.viewpager2.widget.ViewPager2
import cn.jiguang.api.JCoreInterface
import cn.jiguang.share.android.api.JShareInterface
import cn.jpush.android.api.JPushInterface
import com.lcg.base.getCacheFile
import com.lcg.base.getPublicFilePath
import com.lcg.base.view.CircleFlowIndicator
import com.lcg.mylibrary.utils.PreferenceKTX
import com.lcg.mylibrary.utils.UIUtils
import java.io.File
import java.io.FileOutputStream


/**
 * 工具类、扩展方法
 *
 * @author lei.chuguang Email:475825657@qq.com
 */

/**格式化时长*/
inline val Int.formatTime: String
    get() {
        val seconds = this % 60
        val minutes = this / 60 % 60
        val hours = this / 3600
        return if (hours > 0)
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        else
            "%02d:%02d".format(minutes, seconds)
    }

/**格式化分钟：%d小时%02d分钟*/
val Int.formatStudyMinutes: String
    get() {
        val hours = this / 60
        val minutes = this % 60
        return when {
            hours == 0 -> "${minutes}分钟"
            minutes == 0 -> "${hours}小时"
            else -> "${hours}时${minutes}分"
        }
    }

/**绑定[CircleFlowIndicator]*/
fun ViewPager2.bind(cfi: CircleFlowIndicator, auto: Boolean = false) {
    val run = object : Runnable {
        override fun run() {
            UIUtils.removeCallbacks(this)
            setCurrentItem(currentItem + 1, cfi.count > 1)
        }
    }
    val l = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            val count = cfi.count
            if (count > 0)
                cfi.setCurrentPosition(position % count)
        }

        override fun onPageScrollStateChanged(state: Int) {
            if (auto)
                if (state == ViewPager2.SCROLL_STATE_IDLE) {
                    UIUtils.postDelayed(4000, run)
                } else if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                    UIUtils.removeCallbacks(run)
                }
        }
    }
    addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View?) {
            if (auto) UIUtils.postDelayed(4000, run)
            registerOnPageChangeCallback(l)
        }

        override fun onViewDetachedFromWindow(v: View?) {
            UIUtils.removeCallbacks(run)
            unregisterOnPageChangeCallback(l)
        }
    })
}

/**绑定[CircleFlowIndicator]*/
fun ViewPager.bind(cfi: CircleFlowIndicator) {
    val run = object : Runnable {
        override fun run() {
            UIUtils.removeCallbacks(this)
            setCurrentItem(currentItem + 1, cfi.count > 1)
        }
    }
    addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View?) {
            UIUtils.postDelayed(4000, run)
        }

        override fun onViewDetachedFromWindow(v: View?) {
            UIUtils.removeCallbacks(run)
        }
    })
    addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
        override fun onPageScrollStateChanged(state: Int) {
            if (state == ViewPager.SCROLL_STATE_IDLE) {
                UIUtils.postDelayed(4000, run)
            } else if (state == ViewPager.SCROLL_STATE_DRAGGING) {
                UIUtils.removeCallbacks(run)
            }
        }

        override fun onPageScrolled(
            position: Int,
            positionOffset: Float,
            positionOffsetPixels: Int
        ) {
        }

        override fun onPageSelected(position: Int) {
            val count = cfi.count
            if (count > 0)
                cfi.setCurrentPosition(position % count)
        }
    })
}

/**从parent remove*/
fun View.free() {
    (parent as? ViewGroup)?.removeView(this)
}

/**安全的方式添加view*/
fun ViewGroup.addViewSafe(view: View, layoutParams: ViewGroup.LayoutParams? = null) {
    val parent = view.parent
    if (parent == this) {
        if (layoutParams != null)
            this.updateViewLayout(view, layoutParams)
    } else {
        (parent as? ViewGroup)?.removeView(view)
        if (layoutParams == null) {
            addView(view)
        } else {
            addView(view, layoutParams)
        }
    }
}

val String.imgFullUrl: String
    get() {
        val host = "http://oss.yucaizhihui.cn/"
        return if (this.contains("://")) {
            this
        } else {
            "${host}$this"
        }
    }

/**toFile扩展的增强*/
fun Uri.getFile(): File? {
    if (this.scheme == "file") {
        return toFile()
    } else {
        try {
            val input = UIUtils.getContext().contentResolver.openInputStream(this)
                ?: return null
            val file = getCacheFile(this.toString(), this.lastPathSegment ?: "")
            val out = FileOutputStream(file)
            input.copyTo(out)
            input.close()
            out.close()
            return file
        } catch (e: Exception) {
            return null
        }
    }
}

/**角色图标*/
val String?.userRoleIcon: Drawable?
    get() = when (this) {
        "10" -> UIUtils.getDrawable(R.drawable.ic_role_qy)
        "20" -> UIUtils.getDrawable(R.drawable.ic_role_sj)
        "21" -> UIUtils.getDrawable(R.drawable.ic_role_qysj)
        "30" -> UIUtils.getDrawable(R.drawable.ic_role_cgjz)
        "31" -> UIUtils.getDrawable(R.drawable.ic_role_cgsg)
        "40" -> UIUtils.getDrawable(R.drawable.ic_role_zj)
        "50" -> UIUtils.getDrawable(R.drawable.ic_role_jg)
        "60" -> UIUtils.getDrawable(R.drawable.ic_role_wy)
        else -> UIUtils.getDrawable(R.drawable.ic_role_admin)
    }

/**角色颜色*/
val String?.userRoleColor: Int
    get() = when (this) {
        "10" -> Color.parseColor("#97BDFF")
        "20", "21" -> Color.parseColor("#FFAFAF")
        "30", "31" -> Color.parseColor("#B6F2FB")
        "40" -> Color.parseColor("#B7F4FF")
        "50" -> Color.parseColor("#FFD6A7")
        "60" -> Color.parseColor("#C7FFB5")
        else -> Color.parseColor("#56A7EE")
    }

/**消息类型图标*/
val Int?.msgTypeIcon: Drawable
    get() = when (this) {
        1 -> UIUtils.getDrawable(R.drawable.ic_msg_type_meeting)
        2 -> UIUtils.getDrawable(R.drawable.ic_msg_type_project)
        3 -> UIUtils.getDrawable(R.drawable.ic_msg_type_product)
        4 -> UIUtils.getDrawable(R.drawable.ic_msg_type_meeting)
        else -> UIUtils.getDrawable(R.drawable.ic_msg_type_sys)
    }

/**截图保存*/
fun View.cut(): String {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
    val canvas = Canvas(bitmap)
    //如果不设置canvas画布为白色，则生成透明
    canvas.drawColor(UIUtils.getColor(R.color.them))
    draw(canvas)
    val s = getPublicFilePath() + "/share/${System.currentTimeMillis()}.jpg"
    val file: File = File(s).parentFile
    if (!file.exists()) {
        file.mkdirs()
    }
    bitmap.compress(Bitmap.CompressFormat.JPEG, 70, FileOutputStream(s))
    return s
}

fun preInit() {
    //极光
    if (!PreferenceKTX.getBoolean("init", true)) {
        val context = UIUtils.getContext()
        JShareInterface.setDebugMode(false)
        JPushInterface.setDebugMode(false)
        JShareInterface.init(context)
        JPushInterface.init(context)
        JCoreInterface.setWakeEnable(context, false)
    }
}