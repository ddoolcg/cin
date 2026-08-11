package com.lcg.ycjy.fragment

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.ClipboardManager
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import com.lcg.mylibrary.BaseFragment
import com.lcg.mylibrary.fragment.newAlert
import com.lcg.mylibrary.utils.L
import com.lcg.mylibrary.utils.Token
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.getToken
import com.lcg.ycjy.databinding.FragmentWebviewBinding
import kotlin.collections.set
import kotlin.math.sqrt


/**
 * WebView的Fragment容器以及JS实现
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 2.0
 * @since 2015-3-12 上午11:59:22
 */
@SuppressLint("JavascriptInterface", "AddJavascriptInterface", "SetJavaScriptEnabled")
class WebViewFragment : BaseFragment() {
    private var roots: FragmentWebviewBinding? = null
    private var url: String? = null
    private var mListener: OnCloseListener? = null
    private var titleObserver: ((String) -> Unit)? = null

    /**
     * H5的title监听
     */
    fun setTitleObserver(observer: (String) -> Unit) {
        titleObserver = observer
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        roots = FragmentWebviewBinding.inflate(inflater, container, false)
        return roots!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val bundle = arguments
        url = bundle?.getString("url")
        roots!!.wv.isHorizontalScrollBarEnabled = true
        roots!!.wv.isVerticalScrollBarEnabled = true
        webSettings(roots!!.wv.settings)
        //
        roots!!.wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean { //
                // 重写此方法表明点击网页里面的链接还是在当前的webview里跳转，不跳到浏览器那边
                L.i(url)
                if (url.startsWith("alipays:") || url.startsWith("alipay")) {
                    try {
                        startActivity(Intent("android.intent.action.VIEW", Uri.parse(url)))
                    } catch (e: Exception) {
                        val manager = fragmentManager
                        if (manager != null)
                            newAlert {
                                message = "未检测到支付宝客户端，请安装后重试。"
                                setPositive("立即安装") {
                                    it.dismiss()
                                    val aliUrl = Uri.parse("https://d.alipay.com")
                                    startActivity(Intent("android.intent.action.VIEW", aliUrl))
                                }
                                setNegative("取消")
                            }.show(manager, "")
                    }
                    return true
                }
                if (!(url.startsWith("http") || url.startsWith("https"))) {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (e: Exception) {
                        UIUtils.showToastSafe("未找到匹配的应用！")
                    }
                    return true
                }
                loadUrl(url)
                return true
            }
        }
        val client = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if (newProgress < 100) {
                    roots!!.pb.visibility = View.VISIBLE
                    roots!!.tv.visibility = View.VISIBLE
                }
                roots!!.pb.progress = sqrt((100 * newProgress).toDouble()).toInt()
                if (newProgress == 100) {
                    roots!!.pb.visibility = View.GONE
                    roots!!.tv.visibility = View.GONE
                }
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (titleObserver != null) {
                    val forwardList: WebBackForwardList = roots!!.wv.copyBackForwardList()
                    forwardList.currentItem?.title?.run {
                        titleObserver!!.invoke(this)
                    }
                }
            }
        }
        roots!!.wv.webChromeClient = client
        roots!!.wv.addJavascriptInterface(JsInterface(), "nm")
        roots!!.wv.setBackgroundColor(0)
        loadUrl(url)
    }

    private fun webSettings(settings: WebSettings) {
        //        if (VERSION.SDK_INT >= VERSION_CODES.JELLY_BEAN_MR1) {
        //            // 跨域
        //            settings.allowUniversalAccessFromFileURLs = true
        //        }
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.javaScriptEnabled = true
        settings.setRenderPriority(WebSettings.RenderPriority.HIGH)
        settings.cacheMode = WebSettings.LOAD_DEFAULT //设置 缓存模式
        settings.domStorageEnabled = true // 开启 DOM storage API 功能
        settings.databaseEnabled = true //开启 database storage API 功能
        settings.setAppCacheEnabled(true) //开启 Application Caches 功能
        settings.defaultTextEncodingName = "UTF-8" //设置默认的文本编码名称，以便在解码html页面时使用
        settings.allowContentAccess = true //启动或禁用WebView内的内容URL访问
        settings.builtInZoomControls = false //设置WebView是否应该使用其内置的缩放机制
        settings.useWideViewPort = true //设置WebView是否应该支持viewport
        settings.loadWithOverviewMode = true //不管WebView是否在概述模式中载入页面，将内容放大适合屏幕宽度
        settings.loadsImagesAutomatically = true //设置WebView是否应该载入图像资源
        settings.allowFileAccess = true //启用或禁用WebView内的文件访问
        // zoom
        //        settings.layoutAlgorithm = WebSettings.LayoutAlgorithm.NARROW_COLUMNS
        //        settings.useWideViewPort = true
        //        settings.loadWithOverviewMode = true
    }

    fun loadUrl(url: String?) {
        if (url.isNullOrEmpty()) return
        this.url = url
        arguments?.putString("url", url)
        if (roots != null) {
            roots!!.pb.visibility = View.VISIBLE
            roots!!.tv.visibility = View.VISIBLE
            roots!!.pb.progress = 0
            val header = HashMap<String, String>()
            val token = getToken()
            header[Token.TOKEN] = token
            header["os"] = "android"
            header["Referer"] = "http://pxjy.cn" //http://test.cd.pxjy.cn
            roots!!.wv.loadUrl(url, header)
        }
    }

    /**
     * 监听JS调用关闭当前activity
     */
    interface OnCloseListener {
        fun onClose()
    }

    /**
     * js调用JAVA接口，调用方式window.nm.对应方法名。<br></br>
     * 例如：<br></br>
     * `window.nm.close();`<br></br>
     * `window.nm.log("打印日志");`<br></br>
     *
     * @author lei.chuguang Email:475825657@qq.com
     * @version 1.0
     * @since 2015-3-12 上午11:59:22
     */
    inner class JsInterface {
        /**
         * 关闭页面
         */
        @JavascriptInterface
        fun close() {
            if (mListener != null) {
                mListener!!.onClose()
            }
            activity?.finish()
        }

        /**
         * 调用原生日志输出
         *
         * @param s 输出内容
         */
        @JavascriptInterface
        fun log(s: String) {
            L.w("weblog hashCode=" + roots!!.wv.hashCode() + "------------" + s)
        }

        /**
         * 调用toast显示
         *
         * @param s 显示内容
         */
        @JavascriptInterface
        fun toast(s: String) {
            UIUtils.showToastSafe(s)
        }

        /**
         * 返回上一次的网页，如果无则关闭该页面
         */
        @JavascriptInterface
        fun back() {
            UIUtils.runInMainThread {
                if (roots!!.wv.canGoBack()) {
                    roots!!.wv.goBack() // 返回前一个页面
                } else {
                    activity?.finish()
                }
            }
        }


        /**
         * 启用分享
         */
        @JavascriptInterface
        fun share(title: String, text: String) {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_SUBJECT, title)
            intent.putExtra(Intent.EXTRA_TEXT, text)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(Intent.createChooser(intent, title))
        }

        /**
         * 浏览器打开
         */
        @JavascriptInterface
        fun openWithBrowser(url: String) {
            val intent = Intent()
            intent.action = Intent.ACTION_VIEW
            intent.data = Uri.parse(url)
            startActivity(intent)
        }

        /*
         * APP打开
         */
        /* @JavascriptInterface
        public void openWithApp(String url) {
            startActivity(new Intent(activity, WebFullLandscapeActivity.class).putExtra("url",
                    url));
        }*/

        /**
         * 复制
         *
         * @param text
         * @return -1表示复制失败、0表示成功、1表示粘贴板已经存在该内容。
         */
        @JavascriptInterface
        fun copy(text: String): Int {
            if (TextUtils.isEmpty(text)) {
                return -1
            }
            UIUtils.showToastSafe("复制成功")
            val clipboard = activity
                ?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            if (clipboard.hasText()) {
                if (text == clipboard.text.toString()) {
                    return 1
                }
            }
            clipboard.text = text
            return 0
        }

        /**
         * reload解决华为手机hash后reload进度卡在的问题
         */
        @JavascriptInterface
        fun reload() {
            UIUtils.runInMainThread { roots!!.wv.reload() }
        }
    }

    fun onBackPressed(): Boolean {
        return if (roots?.wv != null && roots!!.wv.canGoBack()) {
            val url = roots!!.wv.url
            if (url.isNullOrEmpty() || url.contains("noback=1")) {
                false
            } else {
                roots!!.wv.goBack() // 返回前一个页面
                true
            }
        } else {
            false
        }
    }

    override fun onDestroy() {
        roots?.wv?.destroy()
        super.onDestroy()
    }

    companion object {
        fun newInstance(url: String): WebViewFragment {
            val fragment = WebViewFragment()
            val bundle = Bundle()
            bundle.putString("url", url)
            fragment.arguments = bundle
            return fragment
        }
    }
}
