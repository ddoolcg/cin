package com.lcg.ycjy.bean

import com.alibaba.fastjson.annotation.JSONField
import com.lcg.mylibrary.utils.emptyTo
import java.io.Serializable

data class UserInfo(
    var account: String? = null,
    var addIp: String? = null,
    var address: String? = null,
    var adminid: String? = null, // 0
    var auditStatus: Int? = null,
    var auditStatusValue: String? = null,
    var auditTime: String? = null,
    var avatar: String? = null,
    var businessCard: String? = null,
    var cardId: String? = null,
    var certification: String? = null,
    var certificationValue: String? = null,
    var cleanTime: String? = null,
    var coreTechnology: String? = null,
    var country: String? = null,
    var createTime: String? = null,
    var devCertification: String? = null,
    var devCertificationValue: String? = null,
    var email: String? = null,
    var enterpriseId: String? = null,
    var enterpriseName: String? = null,
    var enterpriseType: String? = null,
    var enterpriseTypeValue: String? = null,
    var frozenTime: String? = null,
    var isIdentification: String? = null,
    var isIdentificationValue: String? = null,
    var isPerfect: String? = null,
    var isPerfectValue: String? = null,
    var jobCertification: String? = null,
    var jobCertificationValue: String? = null,
    var jobTitle: String? = null,
    var jobTitleValue: String? = null,
    var lastIp: String? = null,
    var lastLoginTime: String? = null,
    var loginType: String? = null,
    var mark: String? = null,
    var monitorLevel: String? = null,
    var monitorLevelValue: String? = null,
    var path: String? = null,
    var phone: String? = null,
    var project: String? = null,
    var projectValue: String? = null,
    var realName: String? = null,
    var refusalCause: String? = null,
    var sex: Int? = null, // 0
    var sexValue: String? = null,
    var status: Int? = null, // 0
    var statusValue: String? = null,
    var subscribe: Boolean? = null, // true
    var subscribeTime: String? = null,
    var synopsis: String? = null,
    var tagId: String? = null,
    var uid: String? = null, // 0
    var updateTime: String? = null,
    var userDept: String? = null,
    var userEnterpriseResponse: UserEnterpriseResponse? = null,
    /**"用户角色-10：企业，20：个人设计师，21：企业设计师，30：建造使用采购，31：施工安装采购，40：专家，50：监管，60：物业")*/
    var userRole: String? = null, // 0
    var userRoleValue: String? = null,
    var userType: String? = null,
    var userTypeValue: String? = null
) : Serializable {
    @JSONField(name = "isFocus")
    var fucos: Int? = null
    var focusNum: Int? = null
    var eid: String? = null // 0
    val certificationText: String
        get() = when (userRole) {
            "20", "21" -> certificationValue ?: certification
            "30" -> devCertificationValue ?: devCertification
            "31" -> jobCertificationValue ?: jobCertification
            "40" -> jobTitleValue ?: jobTitle
            "50" -> monitorLevelValue ?: monitorLevel
            "60" -> project
            else -> enterpriseTypeValue ?: enterpriseType
        } ?: ""
    var enterpriseGrade: String? = null
        get() = field ?: userEnterpriseResponse?.enterpriseGrade

    /*项目评分*/
    var scoreStatus: Int? = null // 0
    var score: String? = null // 0
    var scoreTime: String? = null

    /* 用户审核相关
 * @param  userRole  "用户角色-10：企业，20：个人设计师，21：企业设计师，30：建造使用采购，31：施工安装采购，40：专家，50：监管，60：物业")
 *@param isIdentification = 1;   是否已实名认证
 *@param  firstApprove = 1;       是否首次完善信息审核
 *@param  isPerfect = 1;          是否已完善信息
 *@param  auditStatus = 0         信息审核状态 0: 审核中  1: 审核通过  2: 审核拒绝
 *
 *
if 是否确认角色 == false {
去选角色
} else if 是否实名认证 == false {
去实名认证
} else if 是否完善信息 == false {
去完善信息
} else if 是否首次信息审核 == true && auditStatus != 1 {
去等待审核
}
 */
    @JSONField(name = "isIdentification")
    var identification: Int? = null //是否已实名认证

    @JSONField(name = "firstApprove")
    var firstApprove: Boolean? = null     //是否首次完善信息审核

    @JSONField(name = "isPerfect")
    var perfect: Int? = null      //是否已完善信息
    var tokenResponses: ArrayList<User>? = null
    var nickname: String? = null
        get() {
            return when (userRole) {
                "0" -> "超级管理员"
                "10", "21" -> enterpriseName
                else -> realName
            } emptyTo (field ?: "")
        }
    var fuid: String? = null // 4

    /*post*/
    //    var avatar: String? = null
    //    var businessCard: String? = null
    //    /**设计资质，user_role=40,必填*/
    //    var certification: String? = null
    //    /**开发商资质，user_role=30,必填*/
    //    var devCertification: String? = null
    //    /**级别职称，user_role=40,必填*/
    //    var jobTitle: String? = null
    //    /**所属项目，user_role=60,必填*/
    //    var project: String? = null
    //    /**监管级别，user_role=30,必填*/
    //    var monitorLevel: String? = null
    //
    var latitude: String? = null
    var longitude: String? = null
    var province: String? = null
    var provinceId: String? = null // 0
    var city: String? = null
    var cityId: String? = null // 0
    var district: String? = null
    var districtId: String? = null // 0
    var detail: String? = null
        get() = field ?: address
        set(value) {
            field = value
            address = value
        }

    //
    var enterpriseEmail: String? = null
        get() = field ?: email
        set(value) {
            field = value
            email = value
        }
    //    var enterpriseId: String? = null
    //    var enterpriseName: String? = null
    //    var enterpriseType: String? = null // 0
    //    var enterpriseTypeValue: String? = null
    //
    /**企业联系人电话*/
    var linkmanPhone: String? = null
        get() = field ?: phone
        set(value) {
            field = value
            phone = value
        }
    //    /**联系人手机号码*/
    //    var phone: String? = null
    /**手机号*/
    var phoneNumber: String? = null
        get() = field ?: phone
        set(value) {
            field = value
            phone = value
        }
}

data class UserEnterpriseResponse(
    var account: String? = null,
    var businessAddress: String? = null,
    var businessCard: String? = null,
    var businessModel: String? = null,
    var businessModelValue: String? = null,
    var businessType: String? = null,
    var businessTypeValue: String? = null,
    var certification: String? = null,
    var city: String? = null,
    var constructionLevel: String? = null,
    var createTime: String? = null,
    var detail: String? = null,
    var district: String? = null,
    var enterpriseEmail: String? = null,
    var enterpriseGrade: String? = null, // 0
    var enterpriseName: String? = null,
    var enterpriseNature: String? = null,
    var enterpriseType: String? = null,
    var id: String? = null, // 0
    var industryCategory: String? = null,
    var industryCategoryName: String? = null,
    var latitude: String? = null,
    var longitude: String? = null,
    var mainBusiness: String? = null,
    var plantArea: String? = null,
    var plantNature: String? = null,
    var plantNatureValue: String? = null,
    var province: String? = null,
    var recordUnit: String? = null,
    var serviceAreaCode: String? = null,
    var serviceAreaName: String? = null,
    var serviceScope: String? = null,
    var staffNumber: Int? = null, // 0
    var synopsis: String? = null,
    var technicalCore: String? = null,
    var uid: String? = null, // 0
    var updateTime: String? = null,
    var userDept: String? = null,
    var userRole: String? = null,
    var yearlyCapacity: String? = null,
    var yearlyTurnover: String? = null // 0
) : Serializable {
    var linkmanName: String? = null
        get() = field ?: ""
    var linkmanPhone: String? = null
        get() = field ?: ""
    var salesmanName: String? = null
        get() = field ?: ""
    var salesmanPhone: String? = null
        get() = field ?: ""
    var technicianName: String? = null
        get() = field ?: ""
    var technicianPhone: String? = null
        get() = field ?: ""
}