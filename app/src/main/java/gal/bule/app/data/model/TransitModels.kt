package gal.bule.app.data.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class TransportMode {
    BUS, TRAIN, TRAM, FERRY, OTHER
}

enum class ServiceKind {
    REGULAR, SCHOOL, ON_DEMAND, SEASONAL
}

enum class DataReliability {
    OFFICIAL, VERIFIED_SECONDARY, UNVERIFIED
}

/**
 * Provenance for every imported dataset. Keep attribution and licence alongside
 * the data so the app can disclose where information comes from.
 */
data class DataSource(
    val id: String,
    val name: String,
    val url: String? = null,
    val attribution: String? = null,
    val licence: String? = null,
    val reliability: DataReliability,
    val retrievedAt: LocalDateTime,
    val validUntil: LocalDate? = null
)

data class TransitOperator(
    val id: String,
    val name: String
)

data class TransitLine(
    val id: String,
    val operatorId: String,
    val shortName: String,
    val longName: String? = null,
    val mode: TransportMode = TransportMode.BUS,
    val kind: ServiceKind = ServiceKind.REGULAR,
    val sourceId: String
)

data class TransitStop(
    val id: String,
    val name: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val sourceId: String
)

data class StopTime(
    val stopId: String,
    val sequence: Int,
    val arrival: LocalTime? = null,
    val departure: LocalTime? = null,
    val pickupAllowed: Boolean = true,
    val dropOffAllowed: Boolean = true
)

data class TransitTrip(
    val id: String,
    val lineId: String,
    val serviceId: String,
    val headsign: String? = null,
    val stopTimes: List<StopTime>,
    val sourceId: String
)

data class ServiceCalendar(
    val serviceId: String,
    val operatingDays: Set<DayOfWeek>,
    val startDate: LocalDate,
    val endDate: LocalDate,
    /** true adds a service date; false removes one. */
    val exceptions: Map<LocalDate, Boolean> = emptyMap()
) {
    fun operatesOn(date: LocalDate): Boolean {
        exceptions[date]?.let { return it }
        return !date.isBefore(startDate) &&
            !date.isAfter(endDate) &&
            date.dayOfWeek in operatingDays
    }
}

data class TransitDataset(
    val sources: List<DataSource>,
    val operators: List<TransitOperator>,
    val lines: List<TransitLine>,
    val stops: List<TransitStop>,
    val trips: List<TransitTrip>,
    val calendars: List<ServiceCalendar>
)
