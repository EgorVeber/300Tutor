package com.v_points.app.vpoint.games.data

import com.v_points.app.vpoint.fiersote.data.FirestoreDataSource
import com.v_points.app.vpoint.fiersote.data.mappers.toGameModel
import com.v_points.app.vpoint.fiersote.data.mappers.toJsonGameModel
import com.v_points.app.vpoint.fiersote.data.models.GameResponse
import com.v_points.app.vpoint.fiersote.data.models.json_games.JsonGameResponse
import com.v_points.app.vpoint.fiersote.domain.GameModel
import com.v_points.app.vpoint.fiersote.domain.json_games.JsonGameModel
import javax.inject.Inject

class GamesRepository @Inject constructor(
    private val dataSource: FirestoreDataSource
) {
    suspend fun getAllGames(): List<GameModel> = dataSource.getAllGames()
        .mapNotNull { doc -> doc.toObject(GameResponse::class.java)?.toGameModel() }

    suspend fun getGamesForDay(dayId: String): List<GameModel> = dataSource.getGamesForDay(dayId)
        .mapNotNull { doc ->
            doc.toObject(GameResponse::class.java)?.toGameModel()
        }

    suspend fun addGameToDay(game: GameModel): String {
        return dataSource.addGameToDay(game)
    }

    suspend fun getAllJsonGames(): List<JsonGameModel> {
        return dataSource.getAllJsonGames().mapNotNull { doc ->
            runCatching {
                val response = doc.toObject(JsonGameResponse::class.java)
                    ?: error("Не удалось распарсить JsonGameResponse для ${doc.id}")
                response.toJsonGameModel()
            }.onFailure { e ->
                println("Ошибка обработки документа ${doc.id}: ${e.message}")
            }.getOrNull()
        }
    }

}
