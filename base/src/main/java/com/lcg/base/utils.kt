package com.lcg.base

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Environment
import com.lcg.mylibrary.net.FileDownloadHandler
import com.lcg.mylibrary.net.HttpManager
import com.lcg.mylibrary.utils.MD5
import com.lcg.mylibrary.utils.ThreadPoolUntil
import com.lcg.mylibrary.utils.UIUtils
import okhttp3.Call
import java.io.File
import java.text.SimpleDateFormat
import java.util.*


/**
 * 杂项工具
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2019/1/16 10:07
 */
private val sdf by lazy { SimpleDateFormat() }
infix fun Date.format(format: String): String {
    return try {
        sdf.applyPattern(format)
        sdf.format(this)
    } catch (e: Exception) {
        e.printStackTrace()
        "程序异常"
    }
}

fun Any.bean2map(): HashMap<String, String> {
    val map = hashMapOf<String, String>()
    val clazz = this::class.java
    val fields = clazz.declaredFields
    fields.forEach {
        try {
            it.isAccessible = true
            val obj = it.get(this)
            if (obj != null) {
                when (obj) {
                    is Array<*> -> {
                        map[it.name] = obj.joinToString(",") {
                            obj.toString()
                        }
                    }
                    is Iterable<*> -> {
                        map[it.name] = obj.joinToString(",") {
                            obj.toString()
                        }
                    }
                    else -> {
                        map[it.name] = obj.toString()
                    }
                }
            }
        } catch (e: Exception) {
        }
    }
    return map
}

/**just startActivityForResult code=clazz.unitNo.hashCode() and 0X0000ffff*/
fun <T : Activity> Activity.startActivityForResult(clazz: Class<T>) {
    startActivityForResult(Intent(this, clazz), clazz.getRequestCode())
}

/**just startActivityForResult code=clazz.unitNo.hashCode() and 0X0000ffff*/
fun <T : Activity> Class<T>.getRequestCode() = this.name.hashCode() and 0X0000ffff

/**线程池执行线程*/
fun thread(runnable: () -> Unit) {
    ThreadPoolUntil.getInstance().run(runnable)
}

/**UI线程*/
fun ui(runnable: () -> Unit) {
    UIUtils.runInMainThread(runnable)
}

/**
 * 文件下载保存位置
 */
@JvmOverloads
fun getCacheFile(url: String, fileName: String = ""): File {
    //path
    val path = UIUtils.getContext().cacheDir.path + if (url.isEmpty()) {
        ""
    } else {
        try {
            val uri = Uri.parse(url)
            "/" + MD5.GetMD5Code(uri.host + uri.path)
        } catch (e: Exception) {
            "/" + MD5.GetMD5Code(url)
        }
    }
    //segment
    val segment = when {
        fileName.isNotEmpty() -> fileName
        url.isEmpty() -> ""
        url.endsWith(".apk") -> {
            try {
                val uri = Uri.parse(url)
                uri.lastPathSegment
            } catch (e: Exception) {
                ""
            }
        }
        else -> ""
    }
    //
    val f = if (segment.isNullOrEmpty()) {
        File(path)
    } else {
        File("$path/$segment")
    }
    f.parentFile.mkdirs()
    return f
}

/**清理文件*/
fun clearOldFile(limitDays: Int = 7, limitSize: Long = Long.MAX_VALUE) {
    val limitTime = System.currentTimeMillis() - limitDays * 24 * 3600000
    fun delete(file: File) {
        if (file.isDirectory) {
            file.listFiles()?.forEach {
                delete(it)
            }
            if (file.listFiles().isNullOrEmpty()) {
                file.delete()
            }
        } else if (limitTime - file.lastModified() > 0 || file.length() > limitSize) {
            file.delete()
        }
    }
    thread {
        UIUtils.getContext().cacheDir.listFiles()?.forEach {
            delete(it)
        }
        //清理公共目录下的文件
        val path = getPublicFilePath()
        val file = File(path)
        if (file.exists())
            delete(file)
    }
}

/**释放空间*/
fun freeCache(freeSize: Long) {
    fun delete(file: File) {
        if (file.isDirectory) {
            file.listFiles()?.forEach {
                delete(it)
            }
            if (file.listFiles().isNullOrEmpty()) {
                file.delete()
            }
        } else {
            file.delete()
        }
    }
    thread {
        val externalStorageDirectory = Environment.getExternalStorageDirectory()
        UIUtils.getContext().cacheDir.listFiles()?.sortedBy {
            it.lastModified()
        }?.forEach {
            if (externalStorageDirectory.freeSpace < freeSize)
                delete(it)
        }
    }
}

/**
 * 文件下载保存位置
 */
fun getPublicFile(url: String, fileName: String = ""): File {
    val path = getPublicFilePath()
    val segment = if (fileName.isNotEmpty()) {
        "/$fileName"
    } else {
        val name = try {
            Uri.parse(url).path?.replace("/", "_")
        } catch (e: Exception) {
            null
        }
        if (name.isNullOrEmpty())
            ""
        else
            "/$name"
    }
    //
    val f = File(path + SimpleDateFormat("yyyy-MM").format(Date()) + segment)
    f.parentFile.mkdirs()
    return f
}

/**获取公共存储目录的路径*/
fun getPublicFilePath(): String {
    return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path + "/.lcg"
}

fun download(
    url: String,
    handler: FileDownloadHandler,
    fileName: String = "",
    isCache: Boolean = true,
    restart: Boolean = false
): Call? {
    return try {
        val file = if (isCache) getCacheFile(url, fileName) else getPublicFile(url, fileName)
        if (restart)
            file.delete() //不支持断点的话需要删除该缓存文件
        HttpManager.getInstance().download(url, file, handler)
    } catch (e: Exception) {
        handler.fail(-1, e)
        null
    }
}

/**oss图片压缩*/
fun String.imgOssResize(w: Int, h: Int = w): String {
    return if ("^http[s]?://.+\\.aliyuncs\\.com/.+".toRegex().matches(this)) {
        when {
            this.contains("x-oss-process=image/resize,") -> {
                this
            }
            this.contains("?") -> {
                "${this}x-oss-process=image/resize,m_fill,h_$h,w_$w"
            }
            else -> {
                "$this?x-oss-process=image/resize,m_fill,h_$h,w_$w"
            }
        }
    } else {
        this
    }
}
