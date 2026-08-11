package com.lcg.ycjy.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.lcg.ycjy.R

/**
 * Spinner适配器
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class SpinnerAdapter(
    context: Context,
    private val array: ArrayList<Any>,
    private val firstShowAll: Boolean = false
) : ArrayAdapter<String>(context, R.layout.spinner_item) {
    override fun getCount(): Int = array.size
    override fun getItem(position: Int): String {
        val any = array[position]
        return if (any is String) any else any.toString()
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View = super.getDropDownView(position, convertView, parent)
        val tv = view as TextView
        tv.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
        if (firstShowAll && position == 0) tv.text = "全部"
        return view
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View = super.getDropDownView(position, convertView, parent)
        val tv = view as TextView
        tv.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_down_full, 0)
        return view
    }

    /**更新数据*/
    fun update(newArray: ArrayList<Any>) {
        array.clear()
        array.addAll(newArray)
        notifyDataSetChanged()
    }
}