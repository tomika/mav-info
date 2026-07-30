package com.tomika.mavinfo.data.api.model

import com.google.gson.annotations.SerializedName

data class OfferRequest(
    @SerializedName("startStationCode") val startStationCode: String,
    @SerializedName("endStationCode") val endStationCode: String,
    @SerializedName("utazasIdopont") val utazasIdopont: String,
    @SerializedName("utazasTipus") val utazasTipus: String = "ODAÚT",
    @SerializedName("utasok") val utasok: List<PassengerDto> = listOf(PassengerDto()),
    @SerializedName("UAID") val uaid: String,
    @SerializedName("Nyelv") val nyelv: String = "HU"
)

data class PassengerDto(
    @SerializedName("utasTipus") val utasTipus: String = "HU_FELNOTT",
    @SerializedName("kedvezmenyAzonosito") val kedvezmenyAzonosito: Any? = null
)
