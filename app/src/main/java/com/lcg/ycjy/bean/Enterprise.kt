package com.lcg.ycjy.bean

import java.io.Serializable

data class Enterprise(
    var businessAddress: String? = null, // 陕西省西安市新城区
    var businessCard: String? = null, // tgzximage/public/maintain/2021/12/25/9b7ccec87366454098153196b5ab091cqhibrmf8c5.png
    var certification: String? = null, // 50名高级工程师
    var city: String? = null,
    var cityId: String? = null, // 0
    var constructionLevel: String? = null, // 一级
    var createTime: String? = null, // 2022-03-28 22:21:15
    var detail: String? = null, // 玫瑰大楼A座
    var district: String? = null,
    var districtId: String? = null, // 0
    var enterpriseEmail: String? = null, // 12345@test.com
    var enterpriseName: String? = null, // 中芯时代
    var enterpriseNature: String? = null, // 自然人投资或控股
    var enterpriseType: String? = null, // 1000
    var enterpriseTypeValue: String? = null, // 1000
    var id: String? = null, // 1
    var uid: String? = null, // 1
    var industryCategory: String? = null, // 批发和零售
    var latitude: String? = null, // 0
    var linkmanName: String? = null, // 张三
    var linkmanPhone: String? = null, // 15200000000
    var longitude: String? = null, // 0
    var mainBusiness: String? = null, // 计算机应用开发
    var province: String? = null,
    var provinceId: String? = null, // 0
    var salesmanName: String? = null, // 李四
    var salesmanPhone: String? = null, // 15300000000
    var serviceAreaCode: String? = null, // 610000
    var serviceAreaName: String? = null, // 陕西
    var serviceScope: String? = null, // 工商服务，计算机
    var staffNumber: Int? = null, // 1000
    var technicianName: String? = null, // 王五
    var technicianPhone: String? = null, // 15310000000
    var updateTime: String? = null, // 2022-04-05 23:16:06
    var enterpriseGrade: String? = null, // 2022-04-05 23:16:06
    var industryCategoryName: String? = null, // 2022-04-05 23:16:06
    var userRole: String? = null, // 10
    var yearlyTurnover: String? = null, //
    var avatar: String? = null
) : Serializable