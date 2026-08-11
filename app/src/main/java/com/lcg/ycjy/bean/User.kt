package com.lcg.ycjy.bean

import java.io.Serializable

data class User(
    var key: String? = null,
    var nikeName: String? = null,
    var phone: String? = null,
    var token: String? = null,
    /**login-登录，register-注册,start-注册起始页*/
    var type: String? = null,
    var uid: String? = null, // 0
) : Serializable