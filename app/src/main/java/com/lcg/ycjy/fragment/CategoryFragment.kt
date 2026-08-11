package com.lcg.ycjy.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import com.lcg.mylibrary.BaseFragment
import com.lcg.mylibrary.utils.inflateBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.FragmentCategoryBinding
import com.lcg.ycjy.model.main.Category

@SuppressLint("UseRequireInsteadOfGet")
class CategoryFragment : BaseFragment() {
    val model by lazy { Category(activity!!) }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflateBinding<FragmentCategoryBinding>(
            R.layout.fragment_category,
            container,
            false
        ).also {
            //设置占用span大小
            val ssl = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    val type = it.rv.adapter?.getItemViewType(position)
                    return if (type == R.layout.item_grid_title || type == R.layout.item_category_project) 3 else 1
                }
            }
            (it.rv.layoutManager as? GridLayoutManager)?.spanSizeLookup = ssl
            it.model = model
        }.root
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