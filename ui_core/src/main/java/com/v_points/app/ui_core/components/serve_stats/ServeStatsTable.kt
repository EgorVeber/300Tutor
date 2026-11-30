package com.v_points.app.ui_core.components.serve_stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ServeStatsTable(
    modifier: Modifier = Modifier,
    stats: List<ServeStatUiModel>
) {
    // Считаем итоги
    val totalTransitionBall = remember(stats) { stats.sumOf { it.transitionBall } }
    val totalAce = remember(stats) { stats.sumOf { it.ace } }
    val totalGrace = remember(stats) { stats.sumOf { it.grace } }
    val totalNet = remember(stats) { stats.sumOf { it.net } }
    val totalOut = remember(stats) { stats.sumOf { it.out } }

    val horizontalScrollState = rememberScrollState()

    // Фиксированные размеры
    val nameColWidth = 100.dp
    val statColWidth = 60.dp
    val cellHeight = 32.dp

    // Общая ширина таблицы (вычисляется точно)
    // 1 колонка с именем + 5 колонок со статами
    val tableWidth = nameColWidth + (statColWidth * 5)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalScrollState)
    ) {
        // Задаем жесткую ширину всей таблице
        Column(
            modifier = Modifier
                .width(tableWidth) // Жесткая ширина вместо IntrinsicSize
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
        ) {
            // 1. ЗАГОЛОВОК
            TableRow(backgroundColor = MaterialTheme.colorScheme.surfaceVariant, isHeader = true, rowHeight = cellHeight) {
                TableCell("Игрок", nameColWidth, isHeader = true)
                TableCell("Переход", statColWidth, isHeader = true)
                TableCell("Эйс", statColWidth, isHeader = true)
                TableCell("Прием", statColWidth, isHeader = true)
                TableCell("Сетка", statColWidth, isHeader = true)
                TableCell("Аут", statColWidth, isHeader = true)
            }

            // 2. СПИСОК ИГРОКОВ (Используем обычный Column, а не LazyColumn)
            Column {
                stats.forEach { stat ->
                    val rowColor = if (stat.isMvp) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent
                    TableRow(backgroundColor = rowColor, rowHeight = cellHeight) {
                        TableCell(stat.userName, nameColWidth)
                        TableCell(stat.transitionBall.toString(), statColWidth)
                        TableCell(stat.ace.toString(), statColWidth)
                        TableCell(stat.grace.toString(), statColWidth)
                        TableCell(stat.net.toString(), statColWidth)
                        TableCell(stat.out.toString(), statColWidth)
                    }
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }

            // 3. ИТОГОВАЯ СТРОКА
            TableRow(backgroundColor = MaterialTheme.colorScheme.secondaryContainer, isHeader = true, rowHeight = cellHeight) {
                TableCell("ИТОГО", nameColWidth, isHeader = true)
                TableCell(totalTransitionBall.toString(), statColWidth, isHeader = true)
                TableCell(totalAce.toString(), statColWidth, isHeader = true)
                TableCell(totalGrace.toString(), statColWidth, isHeader = true)
                TableCell(totalNet.toString(), statColWidth, isHeader = true)
                TableCell(totalOut.toString(), statColWidth, isHeader = true)
            }
        }
    }
}

@Composable
private fun TableRow(
    backgroundColor: Color = Color.Transparent,
    isHeader: Boolean = false,
    rowHeight: Dp,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .background(backgroundColor),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun TableCell(
    text: String,
    width: Dp,
    isHeader: Boolean = false
) {
    Text(
        text = text,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp),
        textAlign = TextAlign.Center,
        fontSize = if (isHeader) 12.sp else 13.sp,
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Preview(name = "1. Мало игроков", showBackground = true, widthDp = 400, heightDp = 400)
@Composable
fun PreviewServeStatsTable_Small() {
    val mockStats = listOf(
        ServeStatUiModel("1", "u1", "Иванов", 5, 3, 2, 1, 0, 2, isMvp = true),
        ServeStatUiModel("2", "u2", "Петров", 3, 1, 4, 0, 1, 3),
        ServeStatUiModel("3", "u3", "Сидоров", 7, 0, 1, 2, 2, 1)
    )
    MaterialTheme {
        ServeStatsTable(
            stats = mockStats,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "2. Много игроков", showBackground = true, widthDp = 350, heightDp = 500)
@Composable
fun PreviewServeStatsTable_Many() {
    val manyStats = List(10) { index ->
        ServeStatUiModel(
            statId = "$index",
            userId = "u$index",
            userName = "Игрок ${index + 1}",
            transitionBall = (0..5).random(),
            ace = (0..5).random(),
            grace = (0..5).random(),
            net = (0..5).random(),
            notReception = (0..5).random(),
            out = (0..5).random(),
            isMvp = index == 4
        )
    }
    MaterialTheme {
        ServeStatsTable(
            stats = manyStats,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "3. Пустая таблица", showBackground = true, heightDp = 200)
@Composable
fun PreviewServeStatsTable_Empty() {
    MaterialTheme {
        ServeStatsTable(
            stats = emptyList(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}