package com.v_points.app.vpoint.fiersote.data.models.json_games

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class JsonGameResponse(
    @DocumentId val id: String? = null,
    val timestamp: Timestamp? = null, // <-- Меняем Long на Timestamp
    val data: String? = null
)