package com.tomika.mavinfo.data.api.model

import com.google.gson.annotations.SerializedName

data class StationSearchResponse(
    @SerializedName("stationList") val stationList: List<StationDto>? = null
)

data class StationDto(
    @SerializedName("stationCode") val stationCode: String,
    @SerializedName("stationName") val stationName: String,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("latitude") val latitude: Double? = null
)
