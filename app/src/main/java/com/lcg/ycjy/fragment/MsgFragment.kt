package com.lcg.ycjy.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lcg.mylibrary.BaseFragment
import com.lcg.mylibrary.utils.inflateBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.FragmentMsgBinding
import com.lcg.ycjy.model.main.Msg
import com.lcg.ycjy.unreadMsgNum
import com.lcg.ycjy.unreadMsgNumMLD

@SuppressLint("UseRequireInsteadOfGet")
class MsgFragment : BaseFragment() {
    val model by lazy { Msg(this) }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflateBinding<FragmentMsgBinding>(
            R.layout.fragment_msg,
            container,
            false
        ).also { it.model = model }.root
    }

    override fun onResume() {
        super.onResume()
        onHiddenChanged(isHidden)
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            unreadMsgNum {
                unreadMsgNumMLD.value = it
            }
            model.resetPage()
            model.load()
        }
    }
}