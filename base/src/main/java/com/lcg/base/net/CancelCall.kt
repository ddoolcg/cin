package com.lcg.base.net

import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response
import okio.Timeout

/**
 * @author lei.chuguang Email:475825657@qq.com
 */
class CancelCall(private val cancel: () -> Unit) : Call {
    var executed = true
    override fun clone(): Call {
        return CancelCall(cancel)
    }

    override fun request(): Request? {
        return null
    }

    override fun execute(): Response? {
        return null
    }

    override fun enqueue(responseCallback: Callback) {}

    override fun cancel() {
        executed = false
        cancel.invoke()
    }

    override fun isExecuted(): Boolean {
        return executed
    }

    override fun isCanceled(): Boolean {
        return executed
    }

    override fun timeout(): Timeout? {
        return null
    }
}