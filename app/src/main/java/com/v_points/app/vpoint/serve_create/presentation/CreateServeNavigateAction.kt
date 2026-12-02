package com.v_points.app.vpoint.serve_create.presentation

import com.v_points.app.ui_core.SnackBarType

sealed interface CreateServeNavigateAction {
    data class ShowSnack(val message: String, val snackBarType: SnackBarType) :
        CreateServeNavigateAction

    data object SuccessCreated : CreateServeNavigateAction
}