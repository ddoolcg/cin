package com.lcg.base.bean

import java.io.Serializable

/**
 * 更新信息

 * @author lei.chuguang Email:475825657@qq.com
 * *
 * @since 2016-9-27 下午3:53:47
 * *
 * @version 1.0
 */
data class AppUpdater(
    /**新版本名称*/
    var versionName: String = "",
    /**新版本描述说明*/
    var des: String = "",
    /**新版本下载地址*/
    var url: String = "",
    /**新版本版本号*/
    var versionCode: Int = 0,
    /**该版本的重要程度*/
    var importance: Int = 0,
    /**文件大小*/
    var size: Int = 0,
    var cachePath: String? = null,
) : Serializable {
    companion object {
        /** 错误  */
        val importance_error = 0

        /** 最新版本，无需更新  */
        val importance_no = 1

        /** 小改动，只是提示  */
        val importance_infor = 2

        /** 比较重要的更新，建议更新  */
        val importance_warn = 3

        /** 重大BUG更新，强制更新  */
        val importance_enforced = 4
    }

}