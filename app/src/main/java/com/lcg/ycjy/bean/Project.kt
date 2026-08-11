package com.lcg.ycjy.bean

import com.alibaba.fastjson.annotation.JSONField
import java.io.Serializable

data class Project(
    var createTime: String? = null, // 2022-04-09 17:44:10
    var creater: Int? = null, // 2147483647
    var enterpriseId: String? = null, // 2
    var id: String? = null, // 0
    var productId: String? = null, // 1
    var projectDetails: String? = null, // ：陕西中芯时代信息科技有限公司成立于2020年03月24日，注册地位于陕西省西安市长安区韦曲街办建材街城兴阳光家园2号楼1单元1503室，法定代表人为王钺天。经营范围包括一般项目：互联网数据服务；软件开发；网络与信息安全软件开发；信息技术咨询服务；技术服务、技术开发、技术咨询、技术交流、技术转让、技术推广；计算机软硬件及辅助设备批发；计算机软硬件及辅助设备零售；软件销售
    var projectImg: String? = null, // tgzximage/public/maintain/2021/12/25/7de81090b87a4325a603e056a660c620q50t3etnee.png
    var projectSynopsis: String? = null, // ：陕西中芯时代信息科技有限公司成立于2020年03月24日，注册地位于陕西省西安市长安区韦曲街办建材街城兴阳光家园2号楼1单元1503室，法定代表人为王钺天。经营范围包括一般项目：互联网数据服务；软件开发；网络与信息安全软件开发；信息技术咨询服务；技术服务、技术开发、技术咨询、技术交流、技术转让、技术推广；计算机软硬件及辅助设备批发；计算机软硬件及辅助设备零售；软件销售
    var projectTitle: String? = null, // 芯片制造
    var uid: String? = null, // 3
    var updateTime: String? = null, // 2022-05-03 21:26:37
    var enterpriseName: String? = null,
    var author: String? = null,
    var enterpriseNature: String? = null,
    var productForProjectList: ArrayList<ProductForProject>? = null,
    var projectUserList: ArrayList<UserInfo>? = null,
    var roleName: String? = null,
    var cateName: String? = null,
) : Serializable {
    @JSONField(name = "isShow")
    var show: Int? = null // 0

    @JSONField(name = "isCollect")
    var collection: Int? = null

    @JSONField(name = "isFocus")
    var focus: Int? = null
    var scoreLevel: Int? = null
    var publishRole: String? = null
    var publishIcon: String? = null
}

data class ProductForProject(
    var cateName: String? = null,
    var image: String? = null,
    var prodCateName: String? = null,
    var specification: String? = null,
    var storeName: String? = null
) : Serializable