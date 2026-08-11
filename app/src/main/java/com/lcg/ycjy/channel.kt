package com.lcg.ycjy

import androidx.lifecycle.MutableLiveData
import cn.jpush.android.api.JPushInterface
import com.lcg.mylibrary.utils.PreferenceKTX
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.bean.MsgRed
import com.lcg.ycjy.bean.User

/**
 * 数据通道
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
/**用户*/
var user: User? = null
    set(value) {
        field = value
        if (!PreferenceKTX.getBoolean("init", true))
            JPushInterface.setAlias(UIUtils.getContext(), 1, value?.uid)
    }

/**未读消息数*/
val unreadMsgNumMLD = MutableLiveData<ArrayList<MsgRed>>()