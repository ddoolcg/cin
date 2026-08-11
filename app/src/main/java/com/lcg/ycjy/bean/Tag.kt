package com.lcg.ycjy.bean

import java.io.Serializable

data class Tag(
    var createTime: String? = null, // 2022-04-10 16:29:36
    var creater: String? = null, // 1
    var id: String? = null, // 5
    var isDefault: Int? = null, // 0
    var modifier: Int? = null, // 1
    var status: Int? = null, // 1
    var tagName: String? = null, // 项目标签2
    var tagType: Int? = null, // 1
    var updateTime: String? = null // 2022-04-10 16:41:24
) : Serializable {
    var userId: String? = null
    val tagId: String?
        get() = id
}