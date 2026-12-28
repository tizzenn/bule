package gal.bule.app.data.urban

import org.json.JSONObject

data class UrbanRouteDirection(
    val id: String,
    val label: String,
    val origin: String,
    val destination: String,
    val stops: List<String>
)

data class UrbanLineRoute(
    val lineId: String,
    val sourceUrl: String,
    val directions: List<UrbanRouteDirection>,
    val serviceType: String? = null,
    val temporaryNotice: String? = null,
    val temporaryNoticeExpiresAt: String? = null,
    val serviceScheduleSourceUrl: String? = null,
    val serviceScheduleRetrievedAt: String? = null,
    val serviceScheduleNote: String? = null,
    val routeNotice: String? = null,
    val routeNoticeSourceUrl: String? = null,
    val routeNoticeDate: String? = null,
    val serviceTrips: List<UrbanServiceTrip> = emptyList()
)

data class UrbanServiceTrip(
    val id: String,
    val dayType: String,
    val departureTime: String,
    val pattern: String
)

data class UrbanRouteCatalog(
    val datasetId: String,
    val retrievedAt: String,
    val status: String,
    val lines: List<UrbanLineRoute>
) {
    fun routeFor(lineId: String): UrbanLineRoute? = lines.firstOrNull { it.lineId == lineId }

    companion object {
        fun parse(json: String): UrbanRouteCatalog {
            val root = JSONObject(json)
            val source = root.getJSONObject("source")
            val lineArray = root.getJSONArray("lines")
            val lines = buildList {
                for (lineIndex in 0 until lineArray.length()) {
                    val line = lineArray.getJSONObject(lineIndex)
                    val directionArray = line.getJSONArray("directions")
                    val directions = buildList {
                        for (directionIndex in 0 until directionArray.length()) {
                            val direction = directionArray.getJSONObject(directionIndex)
                            val stopArray = direction.getJSONArray("stops")
                            val stops = buildList {
                                for (stopIndex in 0 until stopArray.length()) {
                                    add(stopArray.getString(stopIndex).trim())
                                }
                            }
                            require(stops.isNotEmpty() && stops.all { it.isNotBlank() }) {
                                "A route direction must contain non-empty stop names"
                            }
                            add(
                                UrbanRouteDirection(
                                    id = direction.getString("id"),
                                    label = direction.getString("label"),
                                    origin = direction.getString("origin"),
                                    destination = direction.getString("destination"),
                                    stops = stops
                                )
                            )
                        }
                    }
                    val tripArray = line.optJSONArray("service_trips")
                    val serviceTrips = buildList {
                        if (tripArray != null) {
                            for (tripIndex in 0 until tripArray.length()) {
                                val trip = tripArray.getJSONObject(tripIndex)
                                val departureTime = trip.getString("departure_time")
                                val pattern = trip.getString("pattern").trim()
                                val dayType = trip.getString("day_type").trim()
                                val validTime = departureTime.length == 5 &&
                                    departureTime[2] == ':' &&
                                    departureTime.take(2).all(Char::isDigit) &&
                                    departureTime.takeLast(2).all(Char::isDigit)
                                require(validTime && pattern.isNotBlank() && dayType.isNotBlank()) {
                                    "A service trip must have a valid departure time and pattern"
                                }
                                add(UrbanServiceTrip(
                                    id = trip.getString("id"),
                                    dayType = dayType,
                                    departureTime = departureTime,
                                    pattern = pattern
                                ))
                            }
                        }
                    }
                    require(directions.isNotEmpty() || serviceTrips.isNotEmpty()) {
                        "A line entry must contain route directions or service trips"
                    }
                    require(serviceTrips.map { it.id }.distinct().size == serviceTrips.size) {
                        "A line entry contains duplicate service trip IDs"
                    }
                    require(directions.map { it.id }.distinct().size == directions.size) {
                        "A line route contains duplicate direction IDs"
                    }
                    add(
                        UrbanLineRoute(
                            lineId = line.getString("line_id"),
                            sourceUrl = line.getString("source_url"),
                            directions = directions,
                            serviceType = line.optString("service_type").takeIf { it.isNotBlank() && it != "null" },
                            temporaryNotice = line.optString("temporary_notice").takeIf { it.isNotBlank() && it != "null" },
                            temporaryNoticeExpiresAt = line.optString("temporary_notice_expires_at").takeIf { it.isNotBlank() && it != "null" },
                            serviceScheduleSourceUrl = line.optString("service_schedule_source_url").takeIf { it.isNotBlank() && it != "null" },
                            serviceScheduleRetrievedAt = line.optString("service_schedule_retrieved_at").takeIf { it.isNotBlank() && it != "null" },
                            serviceScheduleNote = line.optString("service_schedule_note").takeIf { it.isNotBlank() && it != "null" },
                            routeNotice = line.optString("route_notice").takeIf { it.isNotBlank() && it != "null" },
                            routeNoticeSourceUrl = line.optString("route_notice_source_url").takeIf { it.isNotBlank() && it != "null" },
                            routeNoticeDate = line.optString("route_notice_date").takeIf { it.isNotBlank() && it != "null" },
                            serviceTrips = serviceTrips
                        )
                    )
                }
            }
            require(lines.isNotEmpty()) { "The urban route catalogue is empty" }
            require(lines.map { it.lineId }.distinct().size == lines.size) {
                "The urban route catalogue contains duplicate line IDs"
            }
            return UrbanRouteCatalog(
                datasetId = root.getString("dataset_id"),
                retrievedAt = source.getString("retrieved_at"),
                status = root.getString("dataset_status"),
                lines = lines
            )
        }
    }
}
