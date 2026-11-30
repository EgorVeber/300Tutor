package com.v_points.app.vpoint.serve_create.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

interface CreateServeState {
    val serveName: String
    val isCreateEnabled: Boolean
}

class MutableCreateServeState : CreateServeState {
    override var serveName: String by mutableStateOf("")
    override var isCreateEnabled: Boolean by mutableStateOf(false)
}
