package com.v_points.app.vpoint.fiersote.data.mappers

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.v_points.app.vpoint.fiersote.data.models.json_games.JsonGameResponse
import com.v_points.app.vpoint.fiersote.data.models.json_games.ServeStatJsonResponse
import com.v_points.app.vpoint.fiersote.domain.json_games.JsonGameModel
import com.v_points.app.vpoint.fiersote.domain.json_games.ServeStatJsonGameModel

fun ServeStatJsonResponse.toServeStatModel(): ServeStatJsonGameModel {
    return ServeStatJsonGameModel(
        teamName = teamName ?: error("ServeStat: teamName null"),
        startP = startP ?:-1,
        endP = endP ?: -1,
        userName = userName ?: error("ServeStat: userName null"),
        out = out ?: 0,
        net = net ?: 0,
        undershoot = undershoot ?: 0,
        clean = clean ?: 0,
        grace = grace ?: 0,
        ace = ace ?: 0,
        notReception = notReception ?: 0,
        transitionBall = transitionBall ?: 0,
        totalLabel = totalLabel ?: "0 из 0",
        successServe = successServe ?: 0,
        errorServe = errorServe ?: 0
    )
}

// Маппер для всего документа
fun JsonGameResponse.toJsonGameModel(): JsonGameModel {
    val validId = id ?: error("JsonGameResponse: id null")
    val validTimestamp = timestamp ?: error("JsonGameResponse: timestamp null")
    val jsonString = data ?: error("JsonGameResponse: data null")

    // Парсим строку JSON в список Response-объектов
    val type = object : TypeToken<List<ServeStatJsonResponse>>() {}.type
    val statsResponse: List<ServeStatJsonResponse> = try {
        Gson().fromJson(jsonString, type) ?: emptyList()
    } catch (e: Exception) {
        error("Ошибка парсинга JSON в data: ${e.message}")
    }

    // Маппим каждый элемент
    val statsModels = statsResponse.mapNotNull { response ->
        runCatching { response.toServeStatModel() }
            .onFailure { e -> println("Ошибка маппинга стата: ${e.message}") }
            .getOrNull()
    }

    return JsonGameModel(
        id = validId,
        timestamp = validTimestamp,
        stats = statsModels
    )
}