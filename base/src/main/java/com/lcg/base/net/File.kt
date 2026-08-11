package com.lcg.base.net

import android.os.SystemClock
import com.lcg.mylibrary.ProgressDialogInterface
import com.lcg.mylibrary.net.FileDownloadHandler
import com.lcg.mylibrary.utils.L
import com.lcg.mylibrary.utils.UIUtils
import okhttp3.Call
import java.io.File


/**文件下载
 * @param url 下载的url
 * @param fileName 文件名称，文件分享可能需要自定义文件名称；已经下载完成则保持原状。
 * @param success 下载成功回调
 */
@JvmOverloads
fun ProgressDialogInterface?.download(
    url: String,
    fileName: String = "",
    isCache: Boolean = true,
    restart: Boolean = false,
    fail: ((Boolean) -> Unit)? = { if (it) UIUtils.showToastSafe("下载失败") },
    success: ((File) -> Unit) = { UIUtils.showToastSafe("下载成功！") }
) {
    var call: Call? = null
    call = com.lcg.base.download(url, object : FileDownloadHandler() {
        val mb = 1024 * 1024f
        var lastTime = SystemClock.elapsedRealtime()
        override fun onSuccess(p0: File) {
            success.invoke(p0)
            L.i("下载成功：${p0.path}")
        }

        override fun onProgress(bytesWritten: Long, totalSize: Long) {
            val elapsedRealtime = SystemClock.elapsedRealtime()
            if (call != null && elapsedRealtime - lastTime > 1000) {
                lastTime = elapsedRealtime
                this@download?.showProgressDialog(
                    "下载进度：%.2fMB/%.2fMB".format(
                        bytesWritten / mb,
                        totalSize / mb
                    ), call
                )
            }
        }

        override fun onFail(code: Int, t: Throwable?) {
            fail?.invoke(call?.isCanceled == false)
            L.i("更新失败$code")
        }

        override fun onNetFinish() {
            this@download?.dismissProgressDialog()
        }
    }, fileName, isCache, restart)
    if (call != null)
        this?.showProgressDialog("初始化中...", call)
}