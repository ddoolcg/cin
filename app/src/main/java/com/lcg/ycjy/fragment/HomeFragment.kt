package com.lcg.ycjy.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lcg.mylibrary.BaseFragment
import com.lcg.mylibrary.utils.inflateBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.FragmentHomeBinding
import com.lcg.ycjy.model.main.Home

@SuppressLint("UseRequireInsteadOfGet")
class HomeFragment : BaseFragment() {
    val model by lazy { Home(activity!!) }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding =
            inflater.inflateBinding<FragmentHomeBinding>(R.layout.fragment_home, container, false)
        binding.model = model
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        onHiddenChanged(isHidden)
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            model.load()
        }
    }
}