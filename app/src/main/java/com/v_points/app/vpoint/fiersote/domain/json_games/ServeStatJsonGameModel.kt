package com.v_points.app.vpoint.fiersote.domain.json_games

data class ServeStatJsonGameModel(
    val teamName: String,
    val startP: Int,
    val endP: Int,
    val userName: String,
    val out: Int,
    val net: Int,
    val undershoot: Int,
    val clean: Int,
    val grace: Int,
    val ace: Int,
    val notReception: Int,
    val transitionBall: Int,
    val totalLabel: String,
    val successServe: Int,
    val errorServe: Int
)

data class JsonGameModel(
    val id: String,
    val timestamp: Long,
    val stats: List<ServeStatJsonGameModel>
)