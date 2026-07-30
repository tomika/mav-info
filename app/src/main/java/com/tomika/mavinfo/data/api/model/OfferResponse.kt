package com.tomika.mavinfo.data.api.model

import com.google.gson.annotations.SerializedName

data class OfferResponse(
    @SerializedName("travelOffers") val travelOffers: List<TravelOfferDto>? = null,
    @SerializedName("d") val d: OfferResponseData? = null
)

data class OfferResponseData(
    @SerializedName("travelOffers") val travelOffers: List<TravelOfferDto>? = null
)

data class TravelOfferDto(
    @SerializedName("departureTime") val departureTime: String? = null,
    @SerializedName("arrivalTime") val arrivalTime: String? = null,
    @SerializedName("plannedDepartureTime") val plannedDepartureTime: String? = null,
    @SerializedName("plannedArrivalTime") val plannedArrivalTime: String? = null,
    @SerializedName("trainList") val trainList: List<TrainDto>? = null,
    @SerializedName("travelTime") val travelTime: Int? = null,
    @SerializedName("travelTimeMinute") val travelTimeMinute: Int? = null,
    @SerializedName("depatureDelay") val departureDelay: Int? = null,
    @SerializedName("startStation") val startStation: String? = null,
    @SerializedName("endStation") val endStation: String? = null
)

data class TrainDto(
    @SerializedName("trainNumber") val trainNumber: String? = null,
    @SerializedName("trainType") val trainType: String? = null,
    @SerializedName("serviceName") val serviceName: String? = null,
    @SerializedName("line") val line: String? = null
)
