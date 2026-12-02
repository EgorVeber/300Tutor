package com.v_points.app.ui_core.components.serve_stats

enum class ServeStatType(
    val label: String,
    val isPositive: Boolean,
    val getValue: (ServeStatUiModel) -> Int
) {
    DEFAULT("Обычная", true, { it.transitionBall }),
    ACE("Эйс", true, { it.ace }),
    NOT_ACE("Бабочка", true, { it.notReception }),
    GRACE("Грязная", true, { it.grace }),
    NET("Сетка", false, { it.net }),
    OUT("Аут", false, { it.out })
}