package com.lcg.base

import com.lcg.mylibrary.net.BaseResponseHandler
import com.lcg.mylibrary.net.HttpManager
import com.lcg.mylibrary.utils.UIUtils
import java.io.File

/**
 * Track：一般用于在线联调或者用户一些日志收集
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2018/6/13 16:15
 */
object TrackUtil {
    /*****************debug使用 start***********************/
    var debug = true
    private val appName = UIUtils.getPackageInfo().packageName
    private val sb by lazy { StringBuffer() }
    fun add(content: String) {
        if (debug)
            sb.append("$content\n")
    }

    fun clear() {
        if (debug)
            sb.delete(0, sb.length)
    }

    /**提交debug到服务器*/
    fun commit() {
        if (debug && sb.isNotEmpty())
            addTrack(appName, sb.toString()) { clear() }
    }
    /*****************debug使用 end***********************/
}

private const val s = "https://appadmin.shiguangshufang.com/api/android/track"

/**添加一个track*/
fun addTrack(name: String, content: String, file: File? = null, finish: (() -> Unit) = {}) {
    val hashMapOf: HashMap<String, Any> = hashMapOf(
        "ver" to UIUtils.getPackageInfo().versionName,
        "app_name" to name,
        "content" to content
    )
    if (file != null) {
        hashMapOf["file"] = file
        HttpManager.getInstance()
            .upload(s, hashMapOf, object : BaseResponseHandler<String, String>() {
                override fun onNetFinish() {
                    finish()
                }

                override fun onSuccess(data: String?) {}
            })
    } else {
        HttpManager.getInstance().post(s, hashMapOf as java.util.HashMap<String, String>,
            object : BaseResponseHandler<String, String>() {
                override fun onNetFinish() {
                    finish()
                }

                override fun onSuccess(data: String?) {}
            })
    }
}