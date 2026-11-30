package com.v_points.app.ui_core.components.serve_stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin


// ==========================================
// ВАРИАНТ 2: КАРТОЧКИ (Card List)
// ==========================================
@Composable
fun ServeStatsCards(stats: List<ServeStatUiModel>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(stats) { stat ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (stat.isMvp) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stat.userName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        if (stat.isMvp) Text(
                            "⭐ MVP",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatBadge("Эйс", stat.ace, Color(0xFF4CAF50))
                        StatBadge("Прием", stat.grace, Color(0xFF2196F3))
                        StatBadge("Сетка", stat.net, Color(0xFFFF9800))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatBadge("Аут", stat.out, Color(0xFFF44336))
                        StatBadge("Ошибка", stat.notReception, Color(0xFF9E9E9E))
                        StatBadge("Переход", stat.transitionBall, Color(0xFF9C27B0))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

// ==========================================
// ВАРИАНТ 3: ПРОГРЕСС-БАРЫ (Ranking)
// ==========================================
@Composable
fun ServeStatsRanked(stats: List<ServeStatUiModel>, modifier: Modifier = Modifier) {
    val maxAce = stats.maxOfOrNull { it.ace }?.coerceAtLeast(1) ?: 1
    LazyColumn(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        item {
            Text("Лучшие по эйсам", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
        }
        items(stats.sortedByDescending { it.ace }) { stat ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    stat.userName,
                    modifier = Modifier.width(100.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                        .background(Color.LightGray, RoundedCornerShape(12.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = stat.ace.toFloat() / maxAce)
                            .fillMaxHeight()
                            .background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(12.dp)
                            )
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(stat.ace.toString(), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// ВАРИАНТ 4: КОМПАКТНЫЙ СПИСОК (Compact List)
// ==========================================
@Composable
fun ServeStatsCompactList(
    stats: List<ServeStatUiModel>,
    onItemClick: (ServeStatUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(stats) { stat ->
            ListItem(
                headlineContent = { Text(stat.userName) },
                supportingContent = { Text("Эйсы: ${stat.ace} | Прием: ${stat.grace}") },
                trailingContent = {
                    AssistChip(onClick = { onItemClick(stat) }, label = { Text("Подробнее") })
                },
                modifier = Modifier.clickable { onItemClick(stat) }
            )
            HorizontalDivider()
        }
    }
}

// ==========================================
// ВАРИАНТ 5: РАДАР-ДИАГРАММА (Canvas)
// ==========================================
@Composable
fun PlayerRadarChart(stat: ServeStatUiModel, modifier: Modifier = Modifier) {
    // Максимальные значения для нормализации (чтобы график не вылезал за пределы)
    val maxValues = mapOf(
        "ace" to 10,
        "grace" to 10,
        "net" to 10,
        "notReception" to 10,
        "out" to 10,
        "transitionBall" to 10
    )
    val values =
        listOf(stat.ace, stat.grace, stat.net, stat.notReception, stat.out, stat.transitionBall)
    val labels = listOf("Эйс", "Прием", "Сетка", "Ошибка", "Аут", "Переход")
    val maxVal = 10f // Условный максимум для шкалы
    val primary40 = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
    val primary = MaterialTheme.colorScheme.primary
    Column(modifier = modifier) {
        Text(
            "Профиль: ${stat.userName}",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(32.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2

            val numAxes = 6
            val angleStep = (2 * Math.PI / numAxes).toFloat()
            val gridPaint = Color.LightGray

            for (i in 1..3) { // 3 кольца
                val r = radius * (i / 3f)
                val path = Path()
                for (j in 0 until numAxes) {
                    val angle = j * angleStep - Math.PI.toFloat() / 2
                    val x = center.x + r * cos(angle)
                    val y = center.y + r * sin(angle)
                    if (j == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, gridPaint, style = Stroke(width = 1.dp.toPx()))
            }

            // 2. Рисуем оси
            for (j in 0 until numAxes) {
                val angle = j * angleStep - Math.PI.toFloat() / 2
                val x = center.x + radius * cos(angle)
                val y = center.y + radius * sin(angle)
                drawLine(gridPaint, center, Offset(x, y), strokeWidth = 1.dp.toPx())
            }

            // 3. Рисуем полигон данных
            val dataPath = Path()
            values.forEachIndexed { j, value ->
                val angle = j * angleStep - Math.PI.toFloat() / 2
                val normalizedValue = (value / maxVal).coerceIn(0f, 1f)
                val r = radius * normalizedValue
                val x = center.x + r * cos(angle)
                val y = center.y + r * sin(angle)
                if (j == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
            }
            dataPath.close()
            drawPath(dataPath, primary40)
            drawPath(dataPath, primary, style = Stroke(width = 2.dp.toPx()))
        }
    }
}

// ==========================================
// ПРЕВЬЮ (Проверка всех вариантов)
// ==========================================
val mockStats = listOf(
    ServeStatUiModel("1", "u1", "Иван Ит", 5, 3, 2, 1, 0, 2, isMvp = true),
    ServeStatUiModel("2", "u2", "Петр Пе", 3, 1, 4, 0, 1, 3),
    ServeStatUiModel("3", "u3", "Алексей Ал", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("4", "u4", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("5", "u5", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("6", "u6", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("7", "u7", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("8", "u8", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("9", "u9", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("10", "u10", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("11", "u11", "Сидор Си", 7, 0, 1, 2, 2, 1),
    ServeStatUiModel("12", "u12", "Алексей Ал", 2, 5, 0, 3, 0, 0)
)

@Preview(name = "1. Таблица", showBackground = true, widthDp = 600, heightDp = 300)
@Composable
fun PreviewTable() {
    MaterialTheme { ServeStatsTable(stats = mockStats) }
}

@Preview(name = "6. Инвертированная таблица", showBackground = true, widthDp = 400, heightDp = 400)
@Composable
fun PreviewTransposedTable() {
    MaterialTheme {
        ServeStatsTransposedTable(
            stats = mockStats,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}

@Preview(name = "2. Карточки", showBackground = true, widthDp = 300, heightDp = 400)
@Composable
fun PreviewCards() {
    MaterialTheme { ServeStatsCards(stats = mockStats) }
}

@Preview(name = "3. Прогресс-бары", showBackground = true, widthDp = 300, heightDp = 300)
@Composable
fun PreviewRanked() {
    MaterialTheme { ServeStatsRanked(stats = mockStats) }
}

@Preview(name = "4. Компактный список", showBackground = true, widthDp = 300, heightDp = 300)
@Composable
fun PreviewCompact() {
    MaterialTheme { ServeStatsCompactList(stats = mockStats, onItemClick = {}) }
}

@Preview(name = "5. Радар одного игрока", showBackground = true, widthDp = 300, heightDp = 350)
@Composable
fun PreviewRadar() {
    MaterialTheme { PlayerRadarChart(stat = mockStats.first()) }
}