package com.lcg.base.db

import com.j256.ormlite.field.DatabaseField
import com.j256.ormlite.table.DatabaseTable

/**
 * 各类编辑器数据缓存
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
@DatabaseTable
class EditorCache {
    @DatabaseField(generatedId = true)
    var id: Long? = null

    @DatabaseField
    var tag: String? = null

    @DatabaseField
    var content = ""
}