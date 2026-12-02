package com.v_points.app.vpoint.fiersote.data.models.json_games

import com.google.gson.annotations.SerializedName

data class ServeStatJsonResponse(
    @SerializedName("TeamName") val teamName: String? = null,
    @SerializedName("StartP") val startP: Int? = null,
    @SerializedName("EndP") val endP: Int? = null,
    @SerializedName("UserName") val userName: String? = null,
    @SerializedName("Out") val out: Int? = null,
    @SerializedName("Net") val net: Int? = null,
    @SerializedName("Undershoot") val undershoot: Int? = null,
    @SerializedName("Clean") val clean: Int? = null,
    @SerializedName("Grace") val grace: Int? = null,
    @SerializedName("Ace") val ace: Int? = null,
    @SerializedName("NotReception") val notReception: Int? = null,
    @SerializedName("TransitionBall") val transitionBall: Int? = null,
    @SerializedName("TotalLabel") val totalLabel: String? = null,
    @SerializedName("SuccessServe") val successServe: Int? = null,
    @SerializedName("ErrorServe") val errorServe: Int? = null
)