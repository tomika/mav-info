package com.tomika.mavinfo.domain.model

data class TrainDeparture(
    val scheduledDeparture: String,
    val actualDeparture: String,
    val delayMinutes: Int,
    val trainLabel: String,
    val durationMinutes: Int
) {
    val isDelayed: Boolean get() = delayMinutes > 0
}
