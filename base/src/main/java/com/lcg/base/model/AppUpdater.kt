package com.lcg.base.model

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.SystemClock
import android.provider.Settings
import android.text.TextUtils
import android.view.View
import androidx.core.content.FileProvider
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.MutableLiveData
import com.lcg.annotation.AutoField
import com.lcg.base.addTrack
import com.lcg.base.bean.AppUpdater
import com.lcg.base.download
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.PermissionsActivity
import com.lcg.mylibrary.fragment.newAlert
import com.lcg.mylibrary.net.FileDownloadHandler
import com.lcg.mylibrary.utils.PreferenceKTX
import com.lcg.mylibrary.utils.UIUtils
import okhttp3.Call
import java.io.File
import java.text.DecimalFormat

/**
 * 更新信息
 * @author lei.chuguang Email:475825657@qq.com
 */
class AppUpdater(activity: BaseActivity) : BaseObservableMe(activity) {
    @AutoField
    var updater: AppUpdater? = null
    val ver = "最新版本：" + updater!!.versionName
    var type: String? = null
    val size: String
    val tip = updater!!.des.replace("\n", "<br/>")
    var closeText: String? = null

    @get:Bindable
    var progress: Int = 0
        private set(value) {
            if (field != value) {
                field = value
                notifyPropertyChanged(BR.progress)
            }
        }

    @get:Bindable
    var isShowProgress: Boolean = false
        private set(value) {
            field = value
            notifyPropertyChanged(BR.showProgress)
        }
    private var download: Call? = null
    private val packageInfo = UIUtils.getPackageInfo()
    private val packageName = packageInfo.packageName

    init {
        var size = updater!!.size.toFloat()
        val df = DecimalFormat("##0.00")
        if (size > 1024) {
            size /= (1024f * 1024f)
        }
        this.size = "新版本大小：" + df.format(size.toDouble()) + "M"
        when (updater!!.importance) {
            AppUpdater.importance_enforced -> {
                type = "类型：重大更新"
                closeText = ""
            }
            AppUpdater.importance_warn -> {
                type = "类型：重要更新"
                closeText = "以后再说"
            }
            AppUpdater.importance_infor -> {
                type = "类型：建议更新"
                closeText = "忽略"
            }
            else -> {
            }
        }
    }

    fun cancel(v: View?) {
        when {
            isShowProgress -> {
                download?.cancel()
                isShowProgress = false
            }
            updater!!.importance == AppUpdater.importance_enforced -> {
            }
            else -> {
                PreferenceKTX.setInt(
                    "VERSION_CODE",
                    updater?.versionCode ?: packageInfo.versionCode
                )
                activity!!.finish()
            }
        }
    }

    fun update(v: View?) {
        //检查缓存文件
        val cachePath = updater!!.cachePath
        if (cachePath != null) {
            val file = File(cachePath)
            if (file.exists()) {
                installApk(file)
                return
            }
        }
        //无缓存文件
        checkPermissions {
            if (getConnectedType() == ConnectivityManager.TYPE_MOBILE) {
                newAlert {
                    message = "您当前使用的网络为运营商网络，更新将消耗较大流量，是否继续更新？"
                    setNegative()
                    setPositive {
                        it.dismiss()
                        download()
                    }
                }.show(activity!!)
            } else {
                download()
            }
        }
    }

    /**检查权限*/
    private fun checkPermissions(success: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                success()
            } else {
                UIUtils.showToastSafe("更新APP需要存储权限")
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                activity!!.startActivityForResult(intent, PERMISSION_CODE)
            }
        } else {
            (activity as PermissionsActivity).requestPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE) {
                if (it) {
                    success()
                } else {
                    UIUtils.showToastSafe("写入存储权限被禁用")
                }
            }
        }
    }

    private var failCount = 0

    /**
     * 下载
     */
    fun download() {
        isShowProgress = true
        download = download(updater!!.url, object : FileDownloadHandler() {
            private val size = updater!!.size
            private var lastTime = 0L
            override fun progress(bytesWritten: Long, totalSize: Long) {
                val t = SystemClock.elapsedRealtime()
                if (t - lastTime > 100) {
                    lastTime = t
                    progress = if (size > totalSize)
                        (bytesWritten * 100 / size).toInt()
                    else
                        (bytesWritten * 100 / totalSize).toInt()
                }
            }

            override fun onSuccess(file: File) {
                updater!!.cachePath = file.path
                progress = 100
                isShowProgress = false
                installApk(file)
            }

            override fun onFail(code: Int, t: Throwable?) {
                failCount++
                if (failCount > 2) {
                    if (failCount == 3) {
                        addTrack(packageName, "下载失败:${t?.message}")
                    }
                    UIUtils.showToastSafe("下载失败，请稍后重新下载！")
                    error()
                    isShowProgress = false
                } else {
                    download()
                }
            }
        }, isCache = false)
    }

    /**安装APK*/
    private fun installApk(file: File) {
        if (isHuawei()) {//处理部分华为手机只有使用系统APP才能安装应用的问题,所以废弃华为内部安装
            UIUtils.showToastSafe("下载完成，请使用文件浏览器安装更新！")//xxx 引导需要优化
            error()
        } else {
            val pm = activity!!.packageManager
            val info = pm.getPackageArchiveInfo(file.path, PackageManager.GET_ACTIVITIES)
            if (info == null || TextUtils.isEmpty(info.versionName) || info.applicationInfo == null || activity.packageName != info.applicationInfo.packageName) {
                file.delete()
                UIUtils.showToastSafe(if (info == null) "文件损坏，请稍后重新下载！" else "服务器繁忙，请稍后重试！")
                error()
                return
            }
            //
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                try {
                    FileProvider.getUriForFile(activity, "${packageName}.FileProvider", file)
                } catch (e: Exception) {
                    //os不兼容
                    e.printStackTrace()
                    addTrack(
                        packageName,
                        "${Build.MANUFACTURER} ${Build.VERSION.SDK_INT} 更新不兼容:${e.message}"
                    )
                    UIUtils.showToastSafe("安装文件损坏，请重新下载！")
                    file.delete()
                    error()
                    return
                }
            } else {
                Uri.fromFile(file)
            }
            installApk.value = Unit
            val i = Intent(Intent.ACTION_VIEW)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            i.setDataAndType(uri, "application/vnd.android.package-archive")
            activity.startActivity(i)
        }
    }

    private fun isHuawei() = "HUAWEI".equals(Build.MANUFACTURER, true)
            || (Build.MODEL != null && Build.MODEL.contains("HUAWEI", true))

    /**无法解决的错误处理*/
    private fun error() {
        activity!!.finish()
    }

    /**
     * 获取当前网络类型
     *
     * @return 以下之一： [ConnectivityManager.TYPE_MOBILE],
     * [ConnectivityManager.TYPE_WIFI],
     * [ConnectivityManager.TYPE_WIMAX],
     * [ConnectivityManager.TYPE_ETHERNET],
     * [ConnectivityManager.TYPE_BLUETOOTH], 或者被
     * [ConnectivityManager]定义的其他类型
     */
    private fun getConnectedType(): Int {
        val manager =
            activity!!.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val mNetworkInfo = manager.activeNetworkInfo
        if (mNetworkInfo != null && mNetworkInfo.isAvailable) {
            return mNetworkInfo.type
        }
        return -1
    }

    companion object {
        val installApk = MutableLiveData<Unit>()
        const val PERMISSION_CODE = 100
    }
}
