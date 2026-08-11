package com.lcg.ycjy

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.*
import android.os.Bundle
import androidx.multidex.MultiDex
import com.hjq.toast.ToastStrategy
import com.hjq.toast.ToastUtils
import com.lcg.base.MyToastStyle
import com.lcg.base.net.MyUrl
import com.lcg.mylibrary.QAndroid
import com.lcg.mylibrary.net.HttpManager
import com.lcg.mylibrary.utils.*
import com.lcg.ycjy.activity.AuthorActivity
import com.lcg.ycjy.bean.User
import com.tencent.tinker.anno.DefaultLifeCycle
import com.tencent.tinker.entry.DefaultApplicationLike
import com.tencent.tinker.lib.listener.DefaultPatchListener
import com.tencent.tinker.lib.patch.UpgradePatch
import com.tencent.tinker.lib.reporter.DefaultLoadReporter
import com.tencent.tinker.lib.reporter.DefaultPatchReporter
import com.tencent.tinker.lib.tinker.TinkerInstaller
import com.tencent.tinker.lib.util.UpgradePatchRetry
import com.tencent.tinker.loader.shareutil.ShareConstants
import okhttp3.Dispatcher
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLHandshakeException

/**
 * 热更新
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2018/9/11 20:41
 */
@DefaultLifeCycle(
    application = "com.lcg.ycjy.MyApplication",
    flags = ShareConstants.TINKER_ENABLE_ALL,
    loadVerifyFlag = false
)
class MyApplicationLike(
    application: Application,
    tinkerFlags: Int,
    tinkerLoadVerifyFlag: Boolean,
    applicationStartElapsedTime: Long,
    applicationStartMillisTime: Long,
    tinkerResultIntent: Intent
) : DefaultApplicationLike(
    application,
    tinkerFlags,
    tinkerLoadVerifyFlag,
    applicationStartElapsedTime,
    applicationStartMillisTime,
    tinkerResultIntent
) {

    /**
     * install multiDex before install tinker
     * so we don't need to put the tinker lib classes in the main dex
     *
     * @param base
     */
    override fun onBaseContextAttached(base: Context) {
        super.onBaseContextAttached(base)
        MultiDex.install(base)
        UpgradePatchRetry.getInstance(application).setRetryEnable(true)
        val loadReporter = DefaultLoadReporter(application)
        val patchReporter = DefaultPatchReporter(application)
        val patchListener = DefaultPatchListener(application)
        TinkerInstaller.install(
            this,
            loadReporter,
            patchReporter,
            patchListener,
            TinkerResultService::class.java,
            UpgradePatch()
        )
    }

    override fun onCreate() {
        super.onCreate()
        QAndroid.initUIUtils(application)
            .setCrashURL(application, "https://ddoolcg.pythonanywhere.com/error")
            .setTranslucentStatusTheme(translucent = true, fontDark = false)
            .setDebug(BuildConfig.DEBUG)
            .initToken("authorization") {
                if (it) UIUtils.showToastSafe("认证失效，请重新登录")
                AuthorActivity.start()
            }
        ToastUtils.setStrategy(@SuppressLint("HandlerLeak")
        object : ToastStrategy() {
            override fun getDuration(text: CharSequence?): Int {
                return if ((text?.length ?: 0) > 10) 5000 else 2500
            }
        })
        ToastUtils.setStyle(MyToastStyle)
        initHttp()
        registerActivityLifecycle()
        //恢复用户数据
        user = PreferenceKTX.getConfig(User::class.java)
        preInit()
    }

    /**初始化HTTP*/
    private fun initHttp() {
        MyUrl.BASE_URL = BuildConfig.BASE_URL
        HttpManager.getInstance().let {
            val builder: OkHttpClient.Builder = OkHttpClient.Builder()
            builder.dispatcher(Dispatcher().apply {
                maxRequests = 5 //最大连接数
            })
            it.client = builder.build()
            //
            it.setInterceptor(object : Interceptor {
                val maxRetry = 3 //自定义的重试，okHttp已经实现了自动重试，这里只是拦截网络超时时重试
                override fun intercept(chain: Interceptor.Chain): Response {
                    val request = chain.request()
                    var response: Response? = null
                    var count = 0
                    while (count < maxRetry) {
                        try {
                            response = chain.proceed(request)
                        } catch (e: Exception) {
                            if (e is SocketTimeoutException) { //拦截超时异常
                                count++
                                L.i("请求超时，重试次数：${count} ${request.url()}")
                                continue
                            } else {
                                if (e is SSLHandshakeException) { //ssl 时间问题
                                    UIUtils.showToastSafe("请修改系统时间")
                                }
                                throw e
                            }
                        }
                        break
                    }
                    if (response == null) {
                        throw IOException("response = null")
                    }
                    return response
                }
            })
        }
    }

    private fun registerActivityLifecycle() {
        application.registerActivityLifecycleCallbacks(object :
            Application.ActivityLifecycleCallbacks {
            var activityActiveCount = 0
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

            override fun onActivityStarted(activity: Activity) {
                activityActiveCount++
            }

            override fun onActivityStopped(activity: Activity) {
                activityActiveCount--
                if (activityActiveCount <= 0) {
                    lastHotUpdateTime = 0
                }
            }

            override fun onActivityResumed(activity: Activity) {}

            override fun onActivityPaused(activity: Activity) {}

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
            }

            override fun onActivityDestroyed(activity: Activity) {
            }

        })
    }
}