package com.lcg.ycjy.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isGone
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseFragment
import com.lcg.mylibrary.utils.inflateBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.FragmentArticlesBinding
import com.lcg.ycjy.model.item.ItemArticle
import com.lcg.ycjy.queryUserCollect
import okhttp3.Call

@SuppressLint("UseRequireInsteadOfGet")
class ArticlesFragment : BaseFragment() {
    @AutoField
    var uid: String? = null
    val items = arrayListOf<ItemArticle>()
    var binding: FragmentArticlesBinding? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflateBinding<FragmentArticlesBinding>(
            R.layout.fragment_articles,
            container,
            false
        ).also {
            binding = it
        }.root
    }

    override fun onResume() {
        super.onResume()
        onHiddenChanged(isHidden)
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            queryUserCollect(uid) {
                items.clear()
                it.list?.mapTo(items) { ItemArticle(activity!!, it) }
                binding?.items = items
                binding?.empty = items.isEmpty()
            }
        }
    }

    override fun showProgressDialog(
        msg: String,
        call: Call?,
        cancelable: Boolean,
        canceledOnTouchOutside: Boolean
    ) {
        binding?.pb?.isGone = false
    }

    override fun dismissProgressDialog(msg: String?) {
        binding?.pb?.isGone = true
    }

    companion object {
        fun newInstance(uid: String?): ArticlesFragment {
            val fragment = ArticlesFragment()
            fragment.arguments = BundleArticlesFragmentBuilder().setUid(uid).build()
            return fragment
        }
    }
}