package com.lcg.ycjy.bean

import java.io.Serializable

data class Msg(
    /**参会状态：1已邀请: 2已申请 3:待确认参会（未发回执） 4已参会*/
    var attendStatus: Int? = null, // 0
    /**业务ID（会议ID，项目ID，产品ID，课程ID，-1系统）*/
    var businessId: String? = null, // 0
    var createTime: String? = null,
    var creator: String? = null, // 0
    var id: String? = null, // 0
    var isDeleted: Int? = null, // 0
    var isRead: Int? = null, // 0
    var messageContent: MessageContent? = null,
    var modifier: String? = null, // 0
    /**消息类别（1：会议，2：项目，3：产品，4：课程，5：系统）*/
    var msgType: Int? = null, // 0
    var toUid: String? = null, // 0
    var updateTime: String? = null
) : Serializable

data class MessageContent(
    var describe: String? = null,
    var id: String? = null, // 0
    var image: String? = null,
    var msg: String? = null,
    var title: String? = null
) : Serializable

data class MsgRed(
    /**消息类别（1：会议，2：项目，3：产品，4：课程，5：系统）*/
    var msgType: Int? = null, // 0
    var noReadCount: Int? = null, // 0
) : Serializable