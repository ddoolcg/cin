package com.lcg.ycjy.bean

import java.io.Serializable

data class Category(
    var extra: String? = null, // crmebimage/public/maintain/2021/12/25/3a395df3d79a40a08cbc938c35e2dc35b84sujo2yn.png
    var id: String? = null, // 245
    var name: String? = null, // 热门推荐
    var path: String? = null, // /0/272/
    var pid: Int? = null, // 0
    var sort: Int? = null, // 0
    var status: Int? = null, // 1
    var type: Int? = null, // 1
    var url: String? = null,
    var child: ArrayList<Category>? = null
) : Serializable