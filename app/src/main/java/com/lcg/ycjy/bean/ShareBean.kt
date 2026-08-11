package com.lcg.ycjy.bean

import java.io.Serializable

data class ShareBean(
    var title: String? = null, // 2022-04-10 16:29:36
    var content: String? = null, // 1
    var imgs: String? = null, // 5
    var url: String? = null, // 0
    var tip1: String? = null, // 0
    var tip2: String? = null, // 1
) : Serializable