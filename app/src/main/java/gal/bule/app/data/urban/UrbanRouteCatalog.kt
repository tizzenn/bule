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
    val temporaryNotice: String? = null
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
                    require(directions.isNotEmpty()) { "A line route must contain directions" }
                    require(directions.map { it.id }.distinct().size == directions.size) {
                        "A line route contains duplicate direction IDs"
                    }
                    add(
                        UrbanLineRoute(
                            lineId = line.getString("line_id"),
                            sourceUrl = line.getString("source_url"),
                            directions = directions,
                            serviceType = line.optString("service_type").takeIf { it.isNotBlank() && it != "null" },
                            temporaryNotice = line.optString("temporary_notice").takeIf { it.isNotBlank() && it != "null" }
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
