package com.tomika.mavinfo.domain.usecase

import com.tomika.mavinfo.domain.model.Station
import com.tomika.mavinfo.domain.repository.TimetableRepository

class SearchStationsUseCase(private val repository: TimetableRepository) {
    suspend operator fun invoke(query: String): Result<List<Station>> {
        if (query.length < 2) return Result.success(emptyList())
        return repository.searchStations(query)
    }
}
