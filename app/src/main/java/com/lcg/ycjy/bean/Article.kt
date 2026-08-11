package com.lcg.ycjy.bean

import com.alibaba.fastjson.annotation.JSONField
import java.io.Serializable

data class Article(
    var adminId: Int? = null, // 0
    /**类型1:文章，2:信息，3:公告,4:直播,5:会议*/
    var articleType: Int? = null,
    var author: String? = null,
    /**类型1:文章，2:信息，3:公告,4:直播,5:会议*/
    var cid: String? = null,
    var classifyIds: String? = null,
    var classifyName: String? = null,
    var content: String? = null,
    var descr: String? = null,
    var enterpriseId: String? = null, // 0
    var enterpriseName: String? = null,
    var enterpriseGrade: String? = null,
    var enterpriseTypeValue: String? = null,
    var id: String? = null, // 0
    var imageInput: String? = null,
    var productId: Int? = null, // 0
    var refuseReason: String? = null,
    var shareSynopsis: String? = null,
    var shareTitle: String? = null,
    var sort: Int? = null, // 0
    /**状态（0：未开始，1：正常，3：结束，4：取消）*/
    var status: Int? = null, // 0
    var synopsis: String? = null,
    var themeId: String? = null,
    var themeName: String? = null,
    var title: String? = null,
    var updateTime: String? = null,
    var url: String? = null,
    var visibleRole: String? = null,
    var visit: String? = null
) : Serializable {
    var publishIcon: String? = null
    var publishRole: String? = null
    var uid: String? = null

    @JSONField(name = "isCollect")
    var collection: Int? = null

    @JSONField(name = "collectFlag")
    var collectFlag: Boolean? = null

    @JSONField(name = "isFucos")
    var fucos: Int? = null
    var createTime: String? = null
        get() = if ((field?.length ?: 0) > 10) field?.substring(0..9) else field

    //会议
    var address: String? = null

    /**审核状态（0：申请，1：通过，2：拒绝）*/
    var auditStatus: Int? = null // 0

    /**参会状态：1已邀请: 2已申请 3:待确认参会（未发回执） 4已参会*/
    var attendStatus: Int? = null // 0
    var auditTime: String? = null
    var beginTime: String? = null
    var attendNum: Int? = null // 0
    var classifyId: Int? = null // 0
    var endTime: String? = null
    var materialUrl: String? = null
    var refusalCause: String? = null
    var userRoles: String? = null
    var attendMeetingsUsers: ArrayList<UserInfo>? = null
    var remark: String? = null
}