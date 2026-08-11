package com.lcg.ycjy.bean


data class FileInfo(
    var extName: String? = null,
    var fileName: String? = null,
    var fileSize: Int? = null, // 0
    var type: String? = null,
    var url: String? = null
)