/*
 * Copyright (C) 2017 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.lcg.base.vm

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseFragment

private val factory by lazy { ViewModelProvider.NewInstanceFactory() }

/**获取ViewModel*/
@MainThread
fun <T : ViewModel> BaseFragment.getViewModel(modelClass: Class<T>): T {
    return ViewModelProvider(ViewModelStores.of(this), factory).get(modelClass)
}

/**获取ViewModel*/
@MainThread
fun <T : ViewModel> BaseActivity.getViewModel(modelClass: Class<T>): T {
    return ViewModelProvider(ViewModelStores.of(this), factory).get(modelClass)
}
