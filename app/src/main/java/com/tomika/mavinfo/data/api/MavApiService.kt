package com.tomika.mavinfo.data.api

import com.tomika.mavinfo.data.api.model.OfferRequest
import com.tomika.mavinfo.data.api.model.OfferResponse
import com.tomika.mavinfo.data.api.model.StationSearchRequest
import com.tomika.mavinfo.data.api.model.StationSearchResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface MavApiService {

    @POST("GetStationList")
    suspend fun searchStations(
        @Body request: StationSearchRequest
    ): StationSearchResponse

    @POST("GetOfferRequest")
    suspend fun getOffers(
        @Body request: OfferRequest
    ): OfferResponse
}
