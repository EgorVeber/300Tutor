package com.v_points.app.ui_core.components.serve_stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
fun ServeStatsTable(
    modifier: Modifier = Modifier,
    stats: List<ServeStatUiModel>,
    statTypes: List<ServeStatType> = ServeStatType.entries
) {
    val cellHeight = 40.dp
    val nameColWidth = 90.dp
    val paramColWidth = 60.dp
    val totalColWidth = 60.dp
    val scrollableWidth = paramColWidth * statTypes.size

    // Цвета для выделения
    val mvpColor = Color(0xFFB8860B) // Темно-золотой
    val worstColor = Color(0xFFC62828) // Темно-красный
    val currentUserBackground = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) // Легкий фон для вас

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
    ) {
        // 1. ЛЕВАЯ ЧАСТЬ (Имена)
        Column(
            modifier = Modifier
                .width(nameColWidth)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier.height(cellHeight).fillMaxWidth().border(0.5.dp, Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text("Игрок", fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
            }

            stats.forEach { stat ->
                val rowBg = if (stat.isCurrentUser) currentUserBackground else Color.Transparent

                // Цвет и вес шрифта для имени
                val textColor = when {
                    stat.isWorst -> worstColor
                    stat.isMvp -> mvpColor
                    else -> MaterialTheme.colorScheme.onSurface
                }
                val fontWeight = if (stat.isMvp || stat.isWorst || stat.isCurrentUser) FontWeight.Bold else FontWeight.Normal

                Box(
                    modifier = Modifier
                        .height(cellHeight)
                        .fillMaxWidth()
                        .background(rowBg)
                        .border(0.5.dp, Color.LightGray)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = stat.userName,
                        fontSize = 11.sp,
                        fontWeight = fontWeight,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2. ЦЕНТРАЛЬНАЯ ЧАСТЬ (Параметры)
        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier.width(scrollableWidth)
            ) {
                Row {
                    statTypes.forEach { statType ->
                        Box(
                            modifier = Modifier
                                .width(paramColWidth)
                                .height(cellHeight)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(0.5.dp, Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = statType.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                stats.forEach { stat ->
                    val rowBg = if (stat.isCurrentUser) currentUserBackground else Color.Transparent

                    // Для параметров выделяем только MVP и Худшего
                    val paramFontWeight = if (stat.isMvp || stat.isWorst) FontWeight.Bold else FontWeight.Normal
                    val paramColor = when {
                        stat.isWorst -> worstColor
                        stat.isMvp -> mvpColor
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Row(modifier = Modifier.background(rowBg)) {
                        statTypes.forEach { statType ->
                            val value = statType.getValue(stat)
                            Box(
                                modifier = Modifier
                                    .width(paramColWidth)
                                    .height(cellHeight)
                                    .border(0.5.dp, Color.LightGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = value.toString(),
                                    fontSize = 12.sp,
                                    fontWeight = paramFontWeight,
                                    color = paramColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. ПРАВАЯ ЧАСТЬ (Итог)
        Column(
            modifier = Modifier
                .width(totalColWidth)
                .background(MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Box(
                modifier = Modifier.height(cellHeight).fillMaxWidth().border(0.5.dp, Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text("ИТОГ", fontWeight = FontWeight.Bold, fontSize = 10.sp, maxLines = 1)
            }

            stats.forEach { stat ->
                var positive = 0
                var negative = 0
                statTypes.forEach { type ->
                    val value = type.getValue(stat)
                    if (type.isPositive) positive += value else negative += value
                }

                val rowBg = if (stat.isCurrentUser) currentUserBackground else Color.Transparent

                // Итог выделяем цветом ТОЛЬКО для MVP и Худшего. Обычные - нейтральные.
                val totalColor = when {
                    stat.isWorst -> worstColor
                    stat.isMvp -> mvpColor
                    else -> MaterialTheme.colorScheme.onSurface // Возвращаем нейтральный цвет
                }

                // Жирным делаем только MVP и Худшего
                val totalFontWeight = if (stat.isMvp || stat.isWorst) FontWeight.Bold else FontWeight.Normal

                Box(
                    modifier = Modifier
                        .height(cellHeight)
                        .fillMaxWidth()
                        .background(rowBg)
                        .border(0.5.dp, Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$positive/$negative",
                        fontWeight = totalFontWeight,
                        fontSize = 12.sp,
                        color = totalColor
                    )
                }
            }
        }
    }
}
val mockStatsV2 = listOf(
    // 1. Текущий пользователь (стоит первым). Не MVP, не худший.
    ServeStatUiModel("1", "u1", "Вы (Иван И.)", 5, 5, 2, 1, 0, 2, isCurrentUser = true),

    // 2. Обычный игрок
    ServeStatUiModel("2", "u2", "Петр П.", 3, 4, 4, 0, 1, 3),

    // 3. Обычный игрок
    ServeStatUiModel("3", "u3", "Сидор С.", 1, 2, 1, 0, 5, 5),

    // 4. MVP (жирный золотой текст)
    ServeStatUiModel("4", "u4", "Алексей А.", 2, 10, 0, 3, 2, 2, isMvp = true),

    // 5. Обычный игрок
    ServeStatUiModel("5", "u5", "Александр С.", 8, 8, 8, 8, 6, 6),

    // 6. Худший игрок (жирный красный текст)
    ServeStatUiModel("6", "u6", "Николай К.", 0, 0, 0, 0, 8, 8, isWorst = true),

    // 7. Обычный игрок
    ServeStatUiModel("7", "u7", "Попов П.", 0, 1, 1, 0, 2, 2),

    // 8. Обычный игрок (идеальный баланс)
    ServeStatUiModel("8", "u8", "Дмитрий В.", 5, 5, 5, 5, 5, 5),

    // 9. Обычный игрок
    ServeStatUiModel("9", "u9", "Андрей С.", 0, 1, 10, 0, 1, 1),

    // 10. Обычный игрок
    ServeStatUiModel("10", "u10", "Сергей М.", 1, 1, 1, 1, 1, 1),

    // 11. Игрок, который одновременно Текущий пользователь и MVP
    // (должен иметь фон текущего пользователя и золотой жирный текст)
    ServeStatUiModel("11", "u11", "Вы (Владимир Н.)", 6, 12, 3, 2, 1, 1, isCurrentUser = true, isMvp = true),

    // 12. Обычный игрок
    ServeStatUiModel("12", "u12", "Максим Ф.", 2, 3, 4, 5, 1, 2)
)

// === ПРЕВЬЮ ===
@Preview(name = "ServeStatsTable - 12 валидных записей", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun PreviewServeStatsTable_12ValidRecords() {
    val mockStatsV2 = listOf(
        // 1. Текущий пользователь (стоит первым). Не MVP, не худший.
        ServeStatUiModel("1", "u1", "Иван И.", 5, 5, 2, 1, 0, 2, isCurrentUser = true),

        // 2. Обычный игрок
        ServeStatUiModel("2", "u2", "Петр П.", 3, 4, 4, 0, 1, 3),

        // 3. Обычный игрок
        ServeStatUiModel("3", "u3", "Сидор С.", 1, 2, 1, 0, 5, 5),

        // 4. MVP (жирный золотой текст)
        ServeStatUiModel("4", "u4", "Алексей А.", 2, 10, 0, 3, 2, 2, isMvp = true),

        // 5. Обычный игрок
        ServeStatUiModel("5", "u5", "Александр С.", 8, 8, 8, 8, 6, 6),

        // 6. Худший игрок (жирный красный текст)
        ServeStatUiModel("6", "u6", "Николай К.", 0, 0, 0, 0, 8, 8, isWorst = true),

        // 7. Обычный игрок
        ServeStatUiModel("7", "u7", "Попов П.", 0, 1, 1, 0, 2, 2),

        // 8. Обычный игрок (идеальный баланс)
        ServeStatUiModel("8", "u8", "Дмитрий В.", 5, 5, 5, 5, 5, 5),

        // 9. Обычный игрок
        ServeStatUiModel("9", "u9", "Андрей С.", 0, 1, 10, 0, 1, 1),

        // 10. Обычный игрок
        ServeStatUiModel("10", "u10", "Сергей М.", 1, 1, 1, 1, 1, 1),

        // 11. Игрок, который одновременно Текущий пользователь и MVP
        // (должен иметь фон текущего пользователя и золотой жирный текст)
        ServeStatUiModel("11", "u11", "Владимир Н.", 6, 12, 3, 2, 1, 1, ),

        // 12. Обычный игрок
        ServeStatUiModel("12", "u12", "Максим Ф.", 2, 3, 4, 5, 1, 2)
    )

    MaterialTheme {
        ServeStatsTable(
            stats = mockStatsV2,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        )
    }
}