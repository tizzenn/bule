package gal.bule.app.data.urban

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class UrbanDayType {
    WEEKDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY_OR_HOLIDAY,
    HIGH_SEASON
}

enum class UrbanDirection {
    OUTBOUND,
    INBOUND,
    CIRCULAR,
    UNKNOWN
}

data class UrbanLine(
    val id: String,
    val code: String,
    val name: String,
    val description: String? = null,
    val sourceId: String
)

data class UrbanStop(
    val id: String,
    val name: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val sourceId: String
)

data class UrbanStopOnRoute(
    val stopId: String,
    val order: Int,
    /** Null means the published source does not provide an exact passing time. */
    val publishedTime: LocalTime? = null
)

data class UrbanRoute(
    val id: String,
    val lineId: String,
    val direction: UrbanDirection,
    val destination: String? = null,
    val stops: List<UrbanStopOnRoute>,
    val sourceId: String
)

data class UrbanDeparture(
    val id: String,
    val lineId: String,
    val routeId: String,
    val dayType: UrbanDayType,
    val departureFromTerminal: LocalTime,
    val seasonLabel: String? = null,
    val validFrom: LocalDate? = null,
    val validUntil: LocalDate? = null,
    val sourceId: String
)

data class UrbanHoliday(
    val date: LocalDate,
    val name: String? = null,
    val sourceId: String
)

data class UrbanDatasetMetadata(
    val sourceName: String,
    val sourceUrl: String?,
    val retrievedAt: LocalDateTime,
    val sourceVersion: String? = null,
    val attribution: String? = null,
    val licence: String? = null
)

/**
 * The city timetable distinguishes weekday, Friday, Saturday, Sunday/holiday
 * and high-season operation. Keep those categories separate rather than
 * flattening them into a generic weekly calendar.
 */
data class OurenseUrbanDataset(
    val metadata: UrbanDatasetMetadata,
    val lines: List<UrbanLine>,
    val stops: List<UrbanStop>,
    val routes: List<UrbanRoute>,
    val departures: List<UrbanDeparture>,
    val holidays: List<UrbanHoliday>
)
