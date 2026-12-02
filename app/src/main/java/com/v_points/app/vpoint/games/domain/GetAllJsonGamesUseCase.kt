package com.v_points.app.vpoint.games.domain

import com.v_points.app.vpoint.fiersote.domain.json_games.JsonGameModel
import com.v_points.app.vpoint.games.data.GamesRepository
import javax.inject.Inject

class GetAllJsonGamesUseCase @Inject constructor(
    private val gamesRepository: GamesRepository
) {
    suspend operator fun invoke(): List<JsonGameModel> {
        return gamesRepository.getAllJsonGames()
    }
}