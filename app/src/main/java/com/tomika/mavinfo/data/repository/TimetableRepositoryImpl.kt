package com.tomika.mavinfo.data.repository

import com.tomika.mavinfo.data.api.MavApiService
import com.tomika.mavinfo.data.api.model.OfferRequest
import com.tomika.mavinfo.data.api.model.StationSearchRequest
import com.tomika.mavinfo.data.api.model.TrainDto
import com.tomika.mavinfo.domain.model.Station
import com.tomika.mavinfo.domain.model.TrainDeparture
import com.tomika.mavinfo.domain.repository.TimetableRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimetableRepositoryImpl(
    private val apiService: MavApiService
) : TimetableRepository {

    companion object {
        private const val UAID = "2Juija1mabqr24Blkx1qkXxJ105j"
        private const val TIMESTAMP_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"
        private const val DISPLAY_TIME_FORMAT = "HH:mm"
    }

    private val timestampFormatter = SimpleDateFormat(TIMESTAMP_FORMAT, Locale.getDefault())
    private val displayFormatter = SimpleDateFormat(DISPLAY_TIME_FORMAT, Locale.getDefault())

    override suspend fun searchStations(query: String): Result<List<Station>> {
        return runCatching {
            val response = apiService.searchStations(
                StationSearchRequest(inputText = query, uaid = UAID)
            )
            response.stationList?.map { dto ->
                Station(
                    code = dto.stationCode,
                    name = dto.stationName
                )
            } ?: emptyList()
        }
    }

    override suspend fun getDepartures(
        startStationCode: String,
        endStationCode: String
    ): Result<List<TrainDeparture>> {
        return runCatching {
            val now = timestampFormatter.format(Date())
            val response = apiService.getOffers(
                OfferRequest(
                    startStationCode = startStationCode,
                    endStationCode = endStationCode,
                    utazasIdopont = now,
                    uaid = UAID
                )
            )
            val offers = response.travelOffers
                ?: response.d?.travelOffers
                ?: emptyList()

            offers.take(4).map { offer ->
                val departureTime = offer.departureTime ?: offer.plannedDepartureTime ?: ""
                val plannedTime = offer.plannedDepartureTime ?: departureTime
                val delayMinutes = offer.departureDelay
                    ?: calculateDelay(plannedTime, departureTime)

                val trainInfo = offer.trainList?.firstOrNull()
                val trainLabel = buildTrainLabel(trainInfo)

                TrainDeparture(
                    scheduledDeparture = formatTime(plannedTime),
                    actualDeparture = formatTime(departureTime),
                    delayMinutes = delayMinutes,
                    trainLabel = trainLabel,
                    durationMinutes = offer.travelTimeMinute ?: offer.travelTime ?: 0
                )
            }
        }
    }

    private fun calculateDelay(planned: String, actual: String): Int {
        return try {
            val plannedDate = timestampFormatter.parse(planned) ?: return 0
            val actualDate = timestampFormatter.parse(actual) ?: return 0
            val diffMs = actualDate.time - plannedDate.time
            (diffMs / 60000).toInt().coerceAtLeast(0)
        } catch (e: Exception) {
            0
        }
    }

    private fun formatTime(timestamp: String): String {
        return try {
            val date = timestampFormatter.parse(timestamp) ?: return timestamp
            displayFormatter.format(date)
        } catch (e: Exception) {
            timestamp.take(5)
        }
    }

    private fun buildTrainLabel(train: TrainDto?): String {
        if (train == null) return "–"
        val type = train.trainType ?: train.serviceName ?: ""
        val number = train.trainNumber ?: train.line ?: ""
        return when {
            type.isNotBlank() && number.isNotBlank() -> "$type $number"
            type.isNotBlank() -> type
            else -> number.ifBlank { "–" }
        }
    }
}
