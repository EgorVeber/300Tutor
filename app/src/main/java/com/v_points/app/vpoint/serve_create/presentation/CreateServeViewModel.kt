package com.v_points.app.vpoint.serve_create.presentation

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.v_points.app.presentation.common.ResourceProvider
import com.v_points.app.ui_common.coroutines.launchJob
import com.v_points.app.ui_common.flow.SingleSharedFlow
import com.v_points.app.ui_common.fragment.base.BaseViewModel
import com.v_points.app.ui_core.SnackBarType
import com.v_points.app.vpoint.fiersote.domain.ServeStatModel
import com.v_points.app.vpoint.fiersote.domain.json_games.JsonGameModel
import com.v_points.app.vpoint.game_create.presentation.PlayerUiModel
import com.v_points.app.vpoint.games.domain.GetAllJsonGamesUseCase
import com.v_points.app.vpoint.games.domain.GetAllServeStatsUseCase
import com.v_points.app.vpoint.serve_create.di.CreateServeComponentModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class CreateServeViewModel @Inject constructor(
    private val componentModel: CreateServeComponentModel,
    private val getAllJsonGamesUseCase: GetAllJsonGamesUseCase,
    private val resourceProvider: ResourceProvider
) : BaseViewModel() {

    private val state = MutableCreateServeState()
    private val loadingState = MutableStateFlow(false)
    private val navigateAction = SingleSharedFlow<CreateServeNavigateAction>()

    val gameDayId: String get() = componentModel.gameDayId

    init {
        viewModelScope.launchJob(tryBlock = {
            val x: List<JsonGameModel> = getAllJsonGamesUseCase()
            x.forEach { item ->
                Log.d("CreateServeViewModel", item.id)
                Log.d("CreateServeViewModel", item.timestamp.toString())
                item.stats.forEach {
                    Log.d("CreateServeViewModel", it.toString())
                }
            }
        }, catchBlock = { throwable ->
            handleError(throwable)
        })
    }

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
