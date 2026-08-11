package com.lcg.ycjy.activity

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.saveToken
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityAuthorBinding
import com.lcg.ycjy.model.Author
import com.lcg.ycjy.user

class AuthorActivity : BaseActivity() {
    private val login by lazy { Author(this) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityAuthorBinding>(R.layout.activity_author)
            .model = login
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        UIUtils.hideInputMethodManager(this)
        return super.dispatchTouchEvent(ev)
    }

    override fun onBackPressed() {
        when (login.type) {
            1, 2 -> login.type = 0
            3 -> login.type = 1
            4 -> login.type = 3
            else -> super.onBackPressed()
        }
    }

    companion object {
        fun start() {
            user = null
            saveToken(null)
            val context = UIUtils.getContext()
            val intent = Intent(context, AuthorActivity::class.java)
            val activity = activities.lastOrNull()
            if (activity == null) {
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
            } else {
                activity.startActivity(intent)
            }
            activities.filter { it !is AuthorActivity }.forEach {
                it.finish()
            }
        }
    }
}