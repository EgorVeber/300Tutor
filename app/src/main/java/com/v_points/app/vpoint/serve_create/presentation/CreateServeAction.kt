package com.v_points.app.vpoint.serve_create.presentation

sealed interface CreateServeAction {
    data object OnNameClick : CreateServeAction
    data object OnCreateClick : CreateServeAction
}
