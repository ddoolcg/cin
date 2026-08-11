package com.lcg.ycjy.bean

import java.io.Serializable

data class Role(
    /**60=物业 40=监管 40=专家 31=采购（施工安装） 30=采购（建造使用） 21=企业设计师 20=个人设计师 10=企业*/
    var id: String? = null, // 60
    var roleIcon: String? = null, // null
    var roleName: String? = null, // 物业
    var status: Int? = null, // 1
) : Serializable