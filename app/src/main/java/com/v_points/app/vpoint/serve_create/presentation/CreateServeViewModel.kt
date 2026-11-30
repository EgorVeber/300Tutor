package com.v_points.app.vpoint.serve_create.presentation

import androidx.lifecycle.viewModelScope
import com.v_points.app.presentation.common.ResourceProvider
import com.v_points.app.ui_common.coroutines.launchJob
import com.v_points.app.ui_common.flow.SingleSharedFlow
import com.v_points.app.ui_common.fragment.base.BaseViewModel
import com.v_points.app.ui_core.SnackBarType
import com.v_points.app.vpoint.serve_create.di.CreateServeComponentModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed interface CreateServeNavigateAction {
    data class ShowSnack(val message: String, val snackBarType: SnackBarType) :
        CreateServeNavigateAction

    data object SuccessCreated : CreateServeNavigateAction
}

class CreateServeViewModel @Inject constructor(
    private val componentModel: CreateServeComponentModel,
    private val resourceProvider: ResourceProvider
) : BaseViewModel() {

    private val state = MutableCreateServeState()
    private val loadingState = MutableStateFlow(false)
    private val navigateAction = SingleSharedFlow<CreateServeNavigateAction>()

    val gameDayId: String get() = componentModel.gameDayId

    fun getState(): CreateServeState = state
    fun getLoadingState() = loadingState.asStateFlow()
    fun getNavigateAction(): Flow<CreateServeNavigateAction> = navigateAction

    fun onAction(action: CreateServeAction) {
        when (action) {
            is CreateServeAction.OnNameClick -> {
                state.serveName = "Новая подача"
                state.isCreateEnabled = true
            }

            is CreateServeAction.OnCreateClick -> {
                createServe()
            }
        }
    }

    private fun createServe() {
        viewModelScope.launchJob(tryBlock = {
            loadingState.tryEmit(true)
            navigateAction.tryEmit(
                CreateServeNavigateAction.ShowSnack(
                    "Подача успешно создана для дня: $gameDayId",
                    SnackBarType.SUCCESS
                )
            )
            navigateAction.tryEmit(CreateServeNavigateAction.SuccessCreated)
        }, catchBlock = { throwable ->
            handleError(throwable)
            navigateAction.tryEmit(
                CreateServeNavigateAction.ShowSnack(
                    throwable.localizedMessage ?: "Ошибка создания подачи",
                    SnackBarType.ERROR
                )
            )
        }, finallyBlock = {
            loadingState.tryEmit(false)
        })
    }
}
