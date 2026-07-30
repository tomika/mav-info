package com.tomika.mavinfo.domain.repository

import com.tomika.mavinfo.domain.model.Station
import com.tomika.mavinfo.domain.model.TrainDeparture

interface TimetableRepository {
    suspend fun searchStations(query: String): Result<List<Station>>
    suspend fun getDepartures(startStationCode: String, endStationCode: String): Result<List<TrainDeparture>>
}
