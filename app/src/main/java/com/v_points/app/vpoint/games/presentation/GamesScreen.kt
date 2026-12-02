package com.v_points.app.vpoint.games.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.v_points.app.ui_core.components.day.GameUiModel
import com.v_points.app.ui_core.components.day.GamesListCardV4
import com.v_points.app.ui_core.components.participant.ParticipantsCardCompactV2
import com.v_points.app.ui_core.components.participant.PlayerUiModel
import com.v_points.app.ui_core.components.participant.TeamParticipantsUiModel
import com.v_points.app.ui_core.components.serve_stats.ServeStatsTable
import com.v_points.app.ui_core.components.serve_stats.ServeStatsTransposedTable
import com.v_points.app.ui_core.components.serve_stats.mockStats
import com.v_points.app.ui_core.components.serve_stats.mockStatsV2
import kotlinx.coroutines.launch

@Composable
fun GamesScreen(
    viewModel: GamesViewModel,
) {
    val state: MutableGamesState = viewModel.getScreenGameState()
    GamesScreenContent(state = state, onAction = viewModel::onAction)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreenContent(
    state: GamesState,
    onAction: (GameScreenAction) -> Unit,
) {
    val tabs = listOf("Игры", "Подачи", "Оценка")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        TopAppBar(
            title = {
                Text(text = state.title)
            },

            navigationIcon = {
                IconButton(onClick = {
                    onAction.invoke(
                        GameScreenAction.OnBackClick
                    )
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }, actions = {
                IconButton(onClick = {
                    onAction.invoke(
                        GameScreenAction.OnTopBarActionCLick(pagerState.currentPage)
                    )
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
        Column {
            TabRow(selectedTabIndex = pagerState.currentPage) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        text = { Text(text = title) }
                    )
                }
            }
            val data = state.gamesContentState as? GamesContentState.Content ?: return@Column

            HorizontalPager(
                state = pagerState,
            ) { page ->
                when (page) {
                    0 -> {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(PaddingValues(top = 8.dp, bottom = 24.dp)),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ParticipantsCardCompactV2(data.participantsBlock)
                            GamesListCardV4(games = data.gamesBlock)
                        }
                    }

                    1 -> {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(PaddingValues(bottom = 24.dp)),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ServeStatsTransposedTable(mockStats)
                        }
                    }

                    2 -> {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .padding(PaddingValues(bottom = 24.dp)),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = androidx.compose.ui.Alignment.TopCenter
                            ) {
                                ServeStatsTable(stats = mockStatsV2)
                            }
                        }
                    }

                    else -> {}
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GamesScreenContentPreview() {
    val mockParticipants = TeamParticipantsUiModel(
        teamOneName = "К1",
        teamTwoName = "К2",
        teamOnePlayers = listOf(
            PlayerUiModel("1", "Иван", 67), PlayerUiModel("2", "Вячеслав", 72),
            PlayerUiModel("3", "Максим", 80), PlayerUiModel("4", "Дима", 55),
            PlayerUiModel("5", "Егор", 90), PlayerUiModel("6", "Вадим", 61)
        ),
        teamTwoPlayers = listOf(
            PlayerUiModel("7", "Евгений", 65), PlayerUiModel("8", "Юля", 78),
            PlayerUiModel("9", "Света", 45), PlayerUiModel("10", "Саша", 88),
            PlayerUiModel("11", "Дарья", 70), PlayerUiModel("12", "Олеся", 59)
        )
    )

    MaterialTheme {
        GamesScreenContent(
            state = MutableGamesState().apply {
                title = "17 Октября 2026"
                gamesContentState = GamesContentState.Content(
                    gamesBlock = listOf(
                        GameUiModel("1", "Игра 1", "3 : 1", 5, 5),
                        GameUiModel("2", "Игра 2", "2 : 3", 4, 4),
                        GameUiModel("3", "Игра 3", "1 : 3", 6, 6)
                    ),
                    participantsBlock = mockParticipants
                )
            },
            onAction = {}
        )
    }
}