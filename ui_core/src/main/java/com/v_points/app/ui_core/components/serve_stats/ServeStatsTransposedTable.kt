package com.v_points.app.ui_core.components.serve_stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ServeStatsTransposedTable(
    stats: List<ServeStatUiModel>,
    modifier: Modifier = Modifier
) {
    val paramColWidth = 70.dp
    val playerColWidth = 60.dp
    val rowHeight = 35.dp
    val headerHeight = 40.dp

    // Параметры (строки)
    val parameters = listOf(
        "Переход" to { stat: ServeStatUiModel -> stat.transitionBall },
        "Эйс" to { stat: ServeStatUiModel -> stat.ace },
        "Прием" to { stat: ServeStatUiModel -> stat.grace },
        "Сетка" to { stat: ServeStatUiModel -> stat.net },
        "Аут" to { stat: ServeStatUiModel -> stat.out },
        "Ошибка" to { stat: ServeStatUiModel -> stat.notReception }
    )

    // Общая ширина правой части (все игроки)
    val rightPartWidth = playerColWidth * stats.size

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
    ) {
        // ЛЕВАЯ КОЛОНКА (Фиксированная, без скролла)
        Column(
            modifier = Modifier
                .width(paramColWidth)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            // Заголовок (пустой угол)
            Box(
                modifier = Modifier
                    .height(headerHeight)
                    .fillMaxWidth()
                    .border(0.5.dp, Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text("Параметр", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            // Строки параметров
            parameters.forEach { (label, _) ->
                Box(
                    modifier = Modifier
                        .height(rowHeight)
                        .fillMaxWidth()
                        .border(0.5.dp, Color.LightGray)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(label, fontWeight = FontWeight.Medium, fontSize = 10.sp)
                }
            }
            // Итоговая строка (в левой колонке)
            Box(
                modifier = Modifier
                    .height(rowHeight)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .border(0.5.dp, Color.LightGray)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text("ИТОГО", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // ПРАВАЯ КОЛОНКА (Прокручиваемая, все игроки)
        Row(
            modifier = Modifier
                .width(rightPartWidth) // Явно задаем ширину, чтобы не было ошибки бесконечности
                .horizontalScroll(rememberScrollState())
        ) {
            stats.forEach { stat ->
                Column(
                    modifier = Modifier
                        .width(playerColWidth)
                        .background(
                            if (stat.isMvp) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            else Color.Transparent
                        )
                ) {
                    // Имя игрока (заголовок)
                    Box(
                        modifier = Modifier
                            .height(headerHeight)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(0.5.dp, Color.LightGray)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stat.userName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Значения параметров
                    parameters.forEach { (_, valueSelector) ->
                        val value = valueSelector(stat)
                        Box(
                            modifier = Modifier
                                .height(rowHeight)
                                .fillMaxWidth()
                                .border(0.5.dp, Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(value.toString(), fontSize = 14.sp)
                        }
                    }
                    // Итог по игроку
                    val total = parameters.sumOf { (_, selector) -> selector(stat) }
                    Box(
                        modifier = Modifier
                            .height(rowHeight)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .border(0.5.dp, Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(total.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Preview(name = "6. Инвертированная таблица", showBackground = true, widthDp = 400, heightDp = 400)
@Composable
fun PreviewTransposedTableV2() {
    MaterialTheme {
        ServeStatsTransposedTable(
            stats = mockStats,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}
