package com.lcg.ycjy.activity

import android.content.Intent
import android.os.Bundle
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.DefaultLifecycleObserver
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityListBinding
import com.lcg.ycjy.model.item.ItemRB

/**列表*/
class ListActivity : BaseActivity() {
    private lateinit var binding: ActivityListBinding
    private lateinit var viewModel: ListViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //初始化viewModel
        val className = intent.getStringExtra("clazz")
        if (className == null) {
            finish()
            return
        }
        val clazz = Class.forName(className) as Class<ListViewModel>
        viewModel = clazz.getConstructor(BaseActivity::class.java).newInstance(this)
        //
        binding = setContentViewBinding(R.layout.activity_list)
        binding.model = viewModel
        lifecycle.addObserver(viewModel)
    }

    companion object {
        /**
         * 开启
         * @param viewModelClass ListViewModel实现类
         * @param bundle 需要传递的数据bundle
         */
        @JvmStatic
        fun <T : ListViewModel> start(
            activity: BaseActivity,
            viewModelClass: Class<T>,
            requestCode: Int? = null,
            bundle: Bundle? = null,
        ) {
            if (requestCode == null) {
                activity.startActivity(
                    Intent(activity, ListActivity::class.java)
                        .putExtra("clazz", viewModelClass.name)
                        .putExtra("bundle", bundle)
                )
            } else {
                activity.startActivityForResult(
                    Intent(activity, ListActivity::class.java)
                        .putExtra("clazz", viewModelClass.name)
                        .putExtra("bundle", bundle), requestCode
                )
            }
        }
    }

    abstract class ListViewModel(val activity: BaseActivity) : BaseObservable(),
        DefaultLifecycleObserver {
        protected var bundle: Bundle? = activity.intent.getBundleExtra("bundle")
        open var title = BaseObservableMe(activity)
        val tabs = arrayListOf<ItemRB>()
        val items = arrayListOf<CommentAdapter.Item>()
        open var adapter = CommentAdapter(items)

        //no data
        open val emptyTip = "暂无数据"

        @get:Bindable
        open var isEmpty = false
            set(value) {
                field = value
                notifyPropertyChanged(BR.empty)
            }

        /**转换返回的列表*/
        open fun <T, R : CommentAdapter.Item> transform(list: ArrayList<T>?, transform: (T) -> R) {
            items.clear()
            list?.mapTo(items, transform)
            isEmpty = items.isEmpty()
            adapter.notifyDataSetChanged()
        }
    }
}
