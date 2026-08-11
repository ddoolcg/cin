package com.lcg.image

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lcg.base.vm.getViewModel
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter

/**可移除的grid图片,使用帮助：
 *
 * 步骤1.在xml布局文件中使用
 * <include
 * layout="@layout/grid_images_removable"
 * app:mode="@{?}"/>
 *
 * 步骤2.在activity里面监听添加点击[GridImagesRemovableViewModel.addClick] 监听，触发获取照片页面。
 *
 * 步骤3.在activity onActivityResult方法里获取到[GridImagesRemovableViewModel.map]对应的value调用[addImages]添加图片，多个GridImagesRemovable可用tag标记
 *
 * <i>不要使用[GridImagesRemovableViewModel.addClick]的值调用[addImages]添加图片，被回收时设置不是图片</i>
 *
 * 步骤4.可选，[GridImagesRemovableViewModel.refreshData]图片数据刷新监听
 *
 * 参考： app下的AnswerSheetsActivity
 */
class GridImagesRemovable(
    activity: BaseActivity,
    val images: ArrayList<String>,
    val tag: String = "",
    private val maxNum: Int = 9,
    private val enable: Boolean = true,
) : BaseObservableMe(activity) {
    @get:Bindable
    var items = arrayListOf<ItemImagesRemovable>()
    private val vm = activity.getViewModel(GridImagesRemovableViewModel::class.java)

    init {
        refreshData()
        vm.putMode(tag, this)
    }

    /**添加新图*/
    fun addImages(newImages: ArrayList<String>) {
        images.addAll(newImages)
        refreshData()
    }

    /**
     * 刷新数据
     */
    private fun refreshData() {
        items.clear()
        val list = arrayListOf<String>()
        list.addAll(images)
        if (enable && images.size < maxNum && !images.contains("")) {
            list.add("")
        }
        list.mapTo(items) {
            ItemImagesRemovable(activity!!, it, enable, { item ->
                images.remove(item.path)
                refreshData()
            }, { c ->
                if (c.path == "") {//新增
                    vm.addClick.value = this
                } else {//查看大图
                    seeBigImage(items.indexOf(c))
                }
            })
        }
        notifyPropertyChanged(BR.items)
        //  页面刷新了
        vm.refreshData.value = this
    }

    /**查看大图*/
    private fun seeBigImage(position: Int) {
        PreviewActivity.start(activity!!, images, position)
    }
}

/**item*/
class ItemImagesRemovable(
    activity: BaseActivity,
    val path: String,
    val enable: Boolean,
    private val delete: (ItemImagesRemovable) -> Unit,
    private val details: (ItemImagesRemovable) -> Unit
) : CommentAdapter.Item(activity) {
    override var layoutId: Int = if (enable && path == "") {
        R.layout.item_image_add
    } else {
        R.layout.item_image_removable
    }
    override val variableId: Int = BR.item

    //删除
    fun delete(view: View) {
        delete(this)
    }

    fun details(view: View) {
        details(this)
    }
}

/**
 * 可移除的grid图片
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class GridImagesRemovableViewModel : ViewModel() {
    /**刷新数据*/
    val refreshData = MutableLiveData<GridImagesRemovable>()

    /**添加按钮被点击*/
    val addClick = MutableLiveData<GridImagesRemovable>()

    /**管理GridImagesRemovable*/
    private val map = hashMapOf<String, GridImagesRemovable>()
    fun putMode(tag: String, mode: GridImagesRemovable) {
        map[tag] = mode
    }

    fun getMode(tag: String = ""): GridImagesRemovable? {
        val gridImagesRemovable = map[tag]
        return if (addClick.value == null || addClick.value?.tag == gridImagesRemovable?.tag) {
            gridImagesRemovable
        } else {
            null
        }
    }

    fun destroy() {
        map.clear()
    }
}