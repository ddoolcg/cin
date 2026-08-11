package com.lcg.ycjy.bean

/**
 * 分页
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
data class Page<T>(
    var list: ArrayList<T>? = null,
    var page: Int? = null, // 1
    var total: Int? = null, // 8
    var limit: Int? = null, // 20
    var totalPage: Int? = null, // 1
)