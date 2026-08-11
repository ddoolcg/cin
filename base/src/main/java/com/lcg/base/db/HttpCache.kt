package com.lcg.base.db

import com.j256.ormlite.field.DatabaseField
import com.j256.ormlite.table.DatabaseTable

/**
 * http数据缓存
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2020/1/7 18:51
 */
@DatabaseTable
class HttpCache {
    @DatabaseField(generatedId = true)
    var id: Long? = null

    @DatabaseField
    var url = ""

    @DatabaseField
    var request: String? = null

    @DatabaseField
    var response = ""
}