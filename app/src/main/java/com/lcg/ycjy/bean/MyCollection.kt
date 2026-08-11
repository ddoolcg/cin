package com.lcg.ycjy.bean

import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.annotation.JSONField

/**
 * 我的收藏
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2022/7/11 21:11
 */
data class MyCollection(
    /**课程课时*/
    var classHour: String? = null,
    /**课程分类名称*/
    var cname: String? = null,
    /**企业图像*/
    var eimage: String? = null,
    /**企业名称（项目中、产品中）*/
    var ename: String? = null,
    /**大图（课程图片，会议图片、项目图片，产品图片...）*/
    var image: String? = null,
    /**课程参与人数*/
    var participationNum: Int? = null, // 0
    /**发布时间*/
    var pdate: String? = null,
    /**标题（课程名称、会议名称、项目名称、产品名称...）*/
    var title: String? = null,
    /**收藏类别（1：项目，2：产品，3：资讯，4：课程,5:会议）*/
    var type: Int? = null, // 0
    var uid: String? = null // 0
) {
    @JSONField(name = "object")
    var data: JSONObject? = null
}
