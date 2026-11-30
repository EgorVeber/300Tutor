package com.v_points.app.vpoint.serve_create.di

import androidx.lifecycle.ViewModel
import com.v_points.app.di.common.ViewModelInjectMapKey
import com.v_points.app.vpoint.serve_create.presentation.CreateServeViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
abstract class CreateServeModule {
    @Binds
    @IntoMap
    @ViewModelInjectMapKey(CreateServeViewModel::class)
    abstract fun getCreateServeViewModel(createServeViewModel: CreateServeViewModel): ViewModel
}
