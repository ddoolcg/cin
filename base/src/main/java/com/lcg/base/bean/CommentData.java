package com.lcg.base.bean;

import java.io.Serializable;

/**
 * 通用数据处理
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2019/12/26 15:19
 */
public class CommentData<T> implements Serializable {
    private String message;
    private int code;
    private T data;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}
