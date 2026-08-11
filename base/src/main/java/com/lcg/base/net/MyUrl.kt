package com.lcg.base.net

import com.alibaba.fastjson.JSON
import com.lcg.base.db.DBHelper
import com.lcg.base.db.HttpCache
import com.lcg.base.thread
import com.lcg.base.ui
import com.lcg.mylibrary.net.*
import com.lcg.mylibrary.utils.UIUtils
import okhttp3.Call
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

/**
 * 联网，扩展了缓存功能
 *
 * 该类扩展的请求方法，都开启了缓存功能
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2019/12/26 14:58
 */
class MyUrl(private val path: String) :
    HttpUrl(if (path.startsWith("http")) path else BASE_URL + path) {
    private var style = DataStyle.other
    private var url = if (path.startsWith("http")) path else BASE_URL + path

    /** 正常的额数据风格样式*/
    fun dataStyle(style: DataStyle): MyUrl {
        this.style = style
        return this
    }

    /**带缓存的请求*/
    inline fun <reified T> get(crossinline observable: ((cache: Boolean, data: T) -> Unit)): Call {
        return get(object : OnCacheEnableListener<T>() {
            override fun onSuccess(cache: Boolean, data: T) {
                observable(cache, data)
            }
        })
    }

    /**带缓存的请求*/
    inline fun <reified T> post(crossinline observable: ((cache: Boolean, data: T) -> Unit)): Call {
        return post(object : OnCacheEnableListener<T>() {
            override fun onSuccess(cache: Boolean, data: T) {
                observable(cache, data)
            }
        })
    }

    /**带缓存的请求*/
    inline fun <reified T> delete(crossinline observable: ((cache: Boolean, data: T) -> Unit)): Call {
        return delete(object : OnCacheEnableListener<T>() {
            override fun onSuccess(cache: Boolean, data: T) {
                observable(cache, data)
            }
        })
    }

    /**带缓存的请求*/
    inline fun <reified T> put(crossinline observable: ((cache: Boolean, data: T) -> Unit)): Call {
        return put(object : OnCacheEnableListener<T>() {
            override fun onSuccess(cache: Boolean, data: T) {
                observable(cache, data)
            }
        })
    }

    /**带缓存的请求*/
    fun <T> get(listener: OnCacheEnableListener<T>? = null): Call {
        return HttpManager.getInstance().get(url, formMap, getResponse(listener = listener))
    }

    /**带缓存的请求*/
    fun <T> post(listener: OnCacheEnableListener<T>? = null): Call {
        return when {
            formMap != null -> HttpManager.getInstance()
                .post(url, formMap, getResponse(listener = listener))
            body != null -> HttpManager.getInstance()
                .post(url, body, getResponse(listener = listener))
            else -> HttpManager.getInstance()
                .post(url, hashMapOf(), getResponse(listener = listener))
        }
    }

    /**带缓存的请求*/
    fun <T> delete(listener: OnCacheEnableListener<T>? = null): Call {
        return when {
            formMap != null -> HttpManager.getInstance()
                .delete(url, formMap, getResponse(listener = listener))
            body != null -> HttpManager.getInstance()
                .delete(url, body, getResponse(listener = listener))
            else -> HttpManager.getInstance().delete(url, getResponse(listener = listener))
        }
    }

    /**带缓存的请求*/
    fun <T> put(listener: OnCacheEnableListener<T>? = null): Call {
        return when {
            formMap != null -> HttpManager.getInstance()
                .put(url, formMap, getResponse(listener = listener))
            body != null -> HttpManager.getInstance()
                .put(url, body, getResponse(listener = listener))
            else -> HttpManager.getInstance()
                .put(url, hashMapOf(), getResponse(listener = listener))
        }
    }

    private fun <T> getResponse(listener: OnCacheEnableListener<T>? = null): ResponseHandler {
        return if (style == DataStyle.full) {
            object : BaseResponseHandler<T, String>() {
                override fun onStart(call: Call) {
                    progress?.showProgressDialog(msg!!, call)
                    getCache(listener)
                }

                override fun onNetFinish() {
                    if (progressDialogClose)
                        progress?.dismissProgressDialog(msg!!)
                }

                override fun onFail(code: Int, data: String?) {
                    if (!breakFail(code, data))
                        super.onFail(code, data)
                }

                override fun onSuccess(data: T) {
                    success(data, listener)
                }

                override fun getType(position: Int): Type {
                    return if (position == 0) {
                        type(listener)
                    } else {
                        super.getType(position)
                    }
                }
            }
        } else {
            object : Base200Handler<T>() {
                override fun onStart(call: Call) {
                    progress?.showProgressDialog(msg!!, call)
                    getCache(listener)
                }

                override fun onNetFinish() {
                    if (progressDialogClose)
                        progress?.dismissProgressDialog(msg!!)
                }

                override fun onFail(code: Int, data: String?) {
                    if (!breakFail(code, data))
                        super.onFail(code, data)
                }

                override fun onSuccess(data: T) {
                    success(data, listener)
                }

                override fun getType(): Type {
                    return type(listener)
                }
            }
        }
    }

    /**缓存*/
    @Volatile
    var httpCache: HttpCache? = null
    private var responseHashCode: Int? = null
    private fun <T> getCache(listener: OnCacheEnableListener<T>?) {
        thread {
            httpCache = try {
                val request = if (formMap == null) {
                    body
                } else {
                    formMap.toString()
                }
                val eq = dao.queryBuilder().where().eq("url", path)
                if (request != null)
                    eq.and().eq("request", request)
                eq.queryForFirst()
            } catch (e: Exception) {
                null
            }
            httpCache?.run {
                val type = type(listener)
                val data: T?
                if (type != String::class.java) {
                    data = try {
                        responseHashCode = this.response.hashCode()
                        JSON.parseObject(this.response, type, *arrayOfNulls(0))
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    data = this.response as T
                }
                //
                if (data != null) {
                    ui {
                        progress?.dismissProgressDialog()
                        listener?.onSuccess(true, data)
                    }
                }
            }
        }
    }

    private fun <T> success(data: T, listener: OnCacheEnableListener<T>?) {
        val response = JSON.toJSONString(data)
        val hashCode = response.hashCode()
        if (hashCode != responseHashCode)
            try {
                listener?.onSuccess(false, data)
            } catch (e: Exception) {
                e.printStackTrace()
                if (!breakFail(200, "{\"msg\":\"服务器数据不匹配\"}"))
                    UIUtils.showToastSafe("服务器数据不匹配")
                return
            }
        if (httpCache == null) { //新建
            httpCache = HttpCache().apply {
                url = path
                request = if (formMap == null) {
                    body
                } else {
                    formMap.toString()
                }
            }
        }
        httpCache!!.response = response
        dao.createOrUpdate(httpCache)
    }

    private fun breakFail(code: Int, data: String?): Boolean {
        var breakable = false
        if (fail != null)
            breakable = fail!!.invoke(code, data)
        if (!breakable && failDefault != null)
            breakable = failDefault!!.invoke(code, data)
        return breakable
    }

    private fun <T> type(listener: OnCacheEnableListener<T>?): Type {
        val clazz = listener?.javaClass
        val genericSuperclass = clazz?.genericSuperclass
        val type = genericSuperclass as? ParameterizedType
        val arguments = type?.actualTypeArguments
        return arguments?.get(0) ?: String::class.java
    }

    /*****************************************************/
    override fun <T> responseHandler(listener: OnSuccessListener<T>?): ResponseHandler {
        return if (style == DataStyle.full) {
            super.responseHandler(listener)
        } else {
            object : Base200Handler<T>() {
                override fun onStart(call: Call) {
                    progress?.showProgressDialog(msg!!, call)
                }

                override fun onNetFinish() {
                    if (progressDialogClose)
                        progress?.dismissProgressDialog(msg!!)
                }

                override fun onFail(code: Int, data: String?) {
                    if (!breakFail(code, data))
                        super.onFail(code, data)
                }

                override fun onSuccess(data: T) {
                    listener?.onSuccess(data)
                }

                override fun getType(): Type {
                    return if (listener == null) {
                        String::class.java
                    } else {
                        val clazz = listener.javaClass
                        val genericSuperclass = clazz.genericSuperclass
                        val type = genericSuperclass as? ParameterizedType
                        val arguments = type?.actualTypeArguments
                        arguments?.get(0) ?: String::class.java
                    }
                }
            }
        }
    }

    companion object {
        private val dao by lazy {
            DBHelper.instance.getDao(HttpCache::class.java)
        }
        var BASE_URL = ""
    }
}

/**success的数据解析风格*/
enum class DataStyle {
    /**全是有效数据风格*/
    full,

    /**CommentData风格*/
    other
}

/**使用缓存功能的数据成功监听，支持泛型套泛型*/
abstract class OnCacheEnableListener<T> {
    /**
     * 成功监听
     * @param cache 是否是缓存
     */
    abstract fun onSuccess(cache: Boolean, data: T)
}