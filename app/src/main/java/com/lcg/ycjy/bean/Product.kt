package com.lcg.ycjy.bean

import com.alibaba.fastjson.annotation.JSONField
import java.io.Serializable

data class Product(
    var addTime: String? = null, // 0
    var address: String? = null,
    var applicationMaterial: String? = null,
    var applyStatus: Int? = null, // 0
    var applyTime: String? = null,
    var brand: String? = null,
    var caseInfo: String? = null,
    var city: String? = null,
    var cityId: String? = null, // 0
    var createTime: String? = null,
    var description: String? = null,
    var district: String? = null,
    var districtId: String? = null, // 0
    var enterpriseId: String? = null, // 0
    var enterpriseName: String? = null,
    var id: String? = null, // 0
    var image: String? = null,
    var isDel: Boolean? = null, // true
    var isShow: Boolean? = null, // true
    var keyword: String? = null,
    var price: String? = null, // 0
    var prodCateId: String? = null, // 0
    var productDetail: String? = null,
    var projectId: String? = null, // 0
    var province: String? = null,
    var provinceId: Int? = null, // 0
    var sales: Int? = null, // 0
    var sort: Int? = null, // 0
    var specification: String? = null,
    var stock: Int? = null, // 0
    var storeInfo: String? = null,
    var storeName: String? = null,
    var cateName: String? = null,
    var technicalFeature: String? = null,
    var unitName: String? = null,
    var updateTime: String? = null
) : Serializable {
    var cateNameList: ArrayList<String>? = null
    @JSONField(name = "isCollect")
    var collection: Int? = null
}