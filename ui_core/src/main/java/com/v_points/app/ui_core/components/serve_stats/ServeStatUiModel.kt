package com.v_points.app.ui_core.components.serve_stats

data class ServeStatUiModel(
    val statId: String,
    val userId: String,
    val userName: String,
    val transitionBall: Int,
    val ace: Int,
    val grace: Int,
    val net: Int,
    val notReception: Int,
    val out: Int,
    val isMvp: Boolean = false,
    val isWorst: Boolean = false,
    val isCurrentUser: Boolean = false // Флаг для текущего пользователя
)