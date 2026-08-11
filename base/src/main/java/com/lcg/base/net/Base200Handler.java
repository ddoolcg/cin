package com.lcg.base.net;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.lcg.base.bean.CommentData;
import com.lcg.mylibrary.net.ResponseHandler;
import com.lcg.mylibrary.utils.Token;
import com.lcg.mylibrary.utils.UIUtils;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import okhttp3.Call;

/**
 * 正常数据和错误都通过200放回的数据处理器，主线程执行on方法。
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 2.0
 * @since 2016/10/14 14:17
 */

public abstract class Base200Handler<D> implements ResponseHandler {
    @Override
    public void start(Call call) {
        UIUtils.runInMainThread(() -> onStart(call));
    }

    @Override
    public void netFinish() {
        UIUtils.runInMainThread(this::onNetFinish);
    }

    @Override
    public void fail(final int code, String errorData) {
        UIUtils.runInMainThread(() -> onFail(code, errorData));
    }

    @Override
    public void success(String successData) {
        try {
            boolean fail;
            CommentData object = JSON.parseObject(successData, CommentData.class);
            int code = object.getCode();
            fail = code != 200;
            Object data = object.getData();
            //
            if (fail) {
                fail(code, successData);
            } else {
                Type type = getType();
                if (type.equals(String.class)) {
                    UIUtils.runInMainThread(() -> onSuccess((D) String.valueOf(data)));
                } else if (type.equals(Unit.class)) {
                    UIUtils.runInMainThread(() -> onSuccess((D) Unit.INSTANCE));
                } else if (data == null) {
                    fail(code, successData);
                } else {
                    final D data1 = parse(type, data);//解析失败会抛异常，不要放到lambda
                    UIUtils.runInMainThread(() -> onSuccess(data1));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            fail(200, successData);
        }
    }

    /**
     * 解析真正的数据
     */
    private D parse(Type type, Object data) throws Exception {
        D data1;
        if (data instanceof JSON) {//这样做是为了适配基础类型
            String jsonString = ((JSON) data).toJSONString();
            data1 = JSON.parseObject(jsonString, type, new Feature[0]);
        } else {//string或基本数据类型的包装类
            if (type.equals(data.getClass())) {//都是String.class
                data1 = (D) data;
            } else if (type.equals(String.class)) {//请求的是String，但数据不是String
                data1 = (D) String.valueOf(data);
            } else if (data.getClass().getSimpleName().toLowerCase().startsWith(type.toString())) {//基本数据类型及其包装类
                data1 = (D) data;
            } else {//返回的是基础数据类型，解析要求不匹配
                throw new Exception(data.getClass().toString() + " 解析不到 " + type.toString());
            }
        }
        return data1;
    }

    /**
     * 获取数据类型；多级泛型，拿不到需要重写。
     */
    protected Type getType() {
        ParameterizedType type = (ParameterizedType) this.getClass()
                .getGenericSuperclass();
        return type.getActualTypeArguments()[0];
    }

    /**
     * 网络连接之前调用
     */
    public void onStart(Call call) {
    }

    /**
     * 网络执行完后调用
     */
    public abstract void onNetFinish();

    /**
     * 网络异常调用
     */
    public void onFail(int code, String data) {
        if (code == 401) {
            Function1<Boolean, Unit> subscriber = Token.INSTANCE.getLoginSubscriber();
            if (subscriber != null) {
                subscriber.invoke(false);
                return;
            }
        }
        //
        if (code == -1) {
            if (data != null && data.startsWith("javax.net.ssl.SSLHandshakeException")) {
                UIUtils.showToastSafe("正在同步时间，请稍后再试");
            } else {
                UIUtils.showToastSafe("网络堵塞！");
            }
        } else {
            CommentData comment = null;
            try {
                comment = JSON.parseObject(data, CommentData.class);
            } catch (Exception ignored) {
            }
            if (comment == null) {
                UIUtils.showToastSafe("服务器繁忙（" + code + "）！");
            } else if (!TextUtils.isEmpty(comment.getMessage())) {
                UIUtils.showToastSafe(comment.getMessage());
            } else {
                UIUtils.showToastSafe("服务器繁忙（" + comment.getCode() + "）！");
            }
        }
    }

    /**
     * 服务器返回正确的数据时调用
     *
     * @param data 数据
     */
    public abstract void onSuccess(@NonNull D data);
}
