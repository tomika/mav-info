package com.tomika.mavinfo.domain.usecase

import com.tomika.mavinfo.domain.model.TrainDeparture
import com.tomika.mavinfo.domain.repository.TimetableRepository

class GetDeparturesUseCase(private val repository: TimetableRepository) {
    suspend operator fun invoke(
        startStationCode: String,
        endStationCode: String
    ): Result<List<TrainDeparture>> {
        return repository.getDepartures(startStationCode, endStationCode)
    }
}
