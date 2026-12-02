package com.v_points.app.vpoint.games.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import coil.size.Dimension
import com.v_points.app.ui_core.components.day.GameUiModel
import com.v_points.app.ui_core.components.day.GamesListCardV4
import com.v_points.app.ui_core.components.participant.ParticipantsCardCompactV2
import com.v_points.app.ui_core.components.participant.PlayerUiModel
import com.v_points.app.ui_core.components.participant.TeamParticipantsUiModel
import com.v_points.app.ui_core.components.serve_stats.ServeStatUiModel
import com.v_points.app.ui_core.components.serve_stats.ServeStatsTable
import com.v_points.app.ui_core.components.serve_stats.ServeStatsTransposedTable
import com.v_points.app.ui_core.components.serve_stats.mockStats
import com.v_points.app.ui_core.components.serve_stats.mockStatsV2
import ir.mahozad.android.component.Alignment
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
    val pagerState = rememberPagerState(pageCount = { tabs.size }, initialPage = 2)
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
                        GameScreenAction.OnCreateGameClick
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



@Preview(name = "ServeStatsTable - Все варианты", showBackground = true, widthDp = 400, heightDp = 750)
@Composable
fun PreviewServeStatsTable_AllVariants() {
    val mockStats = listOf(
        // 1. Явный лидер (много плюсов, мало минусов) + MVP
        ServeStatUiModel("1", "u1", "Иван И.", 5, 10, 2, 1, 0, 2, isMvp = true),

        // 2. Хороший игрок (плюсов больше, но не критично)
        ServeStatUiModel("2", "u2", "Петр П.", 3, 4, 4, 0, 1, 3),

        // 3. Игрок с перевесом в минус
        ServeStatUiModel("3", "u3", "Сидор С.", 1, 0, 1, 0, 5, 5),

        // 4. Идеальный баланс (поровну)
        ServeStatUiModel("4", "u4", "Алексей А.", 2, 3, 0, 3, 2, 6),

        // 5. Очень много действий, но и ошибок хватает
        ServeStatUiModel("5", "u5", "Александр С.", 8, 8, 8, 8, 6, 6),

        // 6. Игрок-невидимка (все по нулям)
        ServeStatUiModel("6", "u6", "Николай К.", 0, 0, 0, 0, 0, 0),

        // 7. MVP с отрицательным балансом (бывает и такое, например, по голосованию)
        ServeStatUiModel("7", "u7", "Попов П.", 0, 1, 1, 0, 8, 8, isMvp = true),

        // 8. Ровный середнячок
        ServeStatUiModel("8", "u8", "Дмитрий В.", 5, 5, 5, 5, 5, 5),

        // 9. Специалист по приему
        ServeStatUiModel("9", "u9", "Андрей С.", 0, 1, 10, 0, 1, 1),

        // 10. Специалист по подачам (эйсам)
        ServeStatUiModel("10", "u10", "Сергей М.", 1, 12, 0, 1, 2, 2),

        // 11. Много брака
        ServeStatUiModel("11", "u11", "Владимир Н.", 1, 1, 1, 1, 10, 10),

        // 12. Еще один лидер
        ServeStatUiModel("12", "u12", "Максим Ф.", 6, 6, 6, 6, 2, 2)
    )

    MaterialTheme {
        ServeStatsTable(
            stats = mockStats,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        )
    }
}