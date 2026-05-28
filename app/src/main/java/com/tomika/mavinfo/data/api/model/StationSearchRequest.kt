package com.tomika.mavinfo.data.api.model

import com.google.gson.annotations.SerializedName

data class StationSearchRequest(
    @SerializedName("inputText") val inputText: String,
    @SerializedName("UAID") val uaid: String,
    @SerializedName("Nyelv") val nyelv: String = "HU"
)
