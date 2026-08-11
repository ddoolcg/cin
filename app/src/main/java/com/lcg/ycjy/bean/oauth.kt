package com.lcg.ycjy.bean

data class WXToken(
    var accessToken: String? = null, // ACCESS_TOKEN
    var expiresIn: Long? = null, // 7200
    var openid: String? = null, // OPENID
    var refreshToken: String? = null, // REFRESH_TOKEN
    var scope: String? = null, // SCOPE
    var unionid: String? = null // o6_bmasdasdsad6_2sgVt7hMZOPfL
)

data class WXUserInfo(
    var headimgurl: String? = null, // ACCESS_TOKEN
    var nickname: String? = null, // OPENID
    var sex: String? = null, // REFRESH_TOKEN
)