package com.v_points.app.vpoint.games.presentation

sealed interface GameScreenAction {
    data class OnTopBarActionCLick(val pageIndex: Int) : GameScreenAction
    data object OnBackClick : GameScreenAction
}

sealed interface GameScreenNavigateAction {
    data object OnBackClick : GameScreenNavigateAction
    data class OnCreateGameClick(val one: List<String>, val two: List<String>) :
        GameScreenNavigateAction

    data object OnCreateServeClick : GameScreenNavigateAction
}