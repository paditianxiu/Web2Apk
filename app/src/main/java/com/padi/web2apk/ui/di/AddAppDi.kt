package com.padi.web2apk.ui.di

import com.padi.web2apk.ui.viewModel.AddAppViewModel
import com.padi.web2apk.ui.viewModel.MainViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val addAppModule = module {
    viewModel { AddAppViewModel(androidApplication()) }
}

val mainModule = module {
    viewModel {
        MainViewModel(androidApplication())
    }
}
