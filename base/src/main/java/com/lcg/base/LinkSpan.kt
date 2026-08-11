package com.lcg.base

import android.text.TextPaint
import android.text.style.ClickableSpan
import android.view.View

class LinkSpan(
    private val color: Int,
    private val isUnderlineText: Boolean = true,
    private val click: () -> Unit
) : ClickableSpan() {
    override fun onClick(widget: View) {
        click()
    }

    override fun updateDrawState(ds: TextPaint) {
        ds.color = color
        ds.isUnderlineText = isUnderlineText
    }
}