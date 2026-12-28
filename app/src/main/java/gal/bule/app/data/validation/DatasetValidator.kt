package gal.bule.app.data.validation

import gal.bule.app.data.model.TransitDataset

data class ValidationIssue(
    val code: String,
    val message: String,
    val recordId: String? = null
)

object DatasetValidator {
    fun validate(dataset: TransitDataset): List<ValidationIssue> = buildList {
        checkUnique(dataset.sources.map { it.id }, "duplicate_source", "source", ::add)
        checkUnique(dataset.operators.map { it.id }, "duplicate_operator", "operator", ::add)
        checkUnique(dataset.lines.map { it.id }, "duplicate_line", "line", ::add)
        checkUnique(dataset.stops.map { it.id }, "duplicate_stop", "stop", ::add)
        checkUnique(dataset.trips.map { it.id }, "duplicate_trip", "trip", ::add)
        checkUnique(dataset.calendars.map { it.serviceId }, "duplicate_calendar", "calendar", ::add)

        val sourceIds = dataset.sources.mapTo(mutableSetOf()) { it.id }
        val operatorIds = dataset.operators.mapTo(mutableSetOf()) { it.id }
        val lineIds = dataset.lines.mapTo(mutableSetOf()) { it.id }
        val stopIds = dataset.stops.mapTo(mutableSetOf()) { it.id }
        val serviceIds = dataset.calendars.mapTo(mutableSetOf()) { it.serviceId }

        dataset.lines.forEach { line ->
            if (line.operatorId !in operatorIds) {
                add(ValidationIssue("missing_operator", "Line references an unknown operator.", line.id))
            }
            if (line.sourceId !in sourceIds) {
                add(ValidationIssue("missing_source", "Line references an unknown data source.", line.id))
            }
        }

        dataset.stops.forEach { stop ->
            if (stop.sourceId !in sourceIds) {
                add(ValidationIssue("missing_source", "Stop references an unknown data source.", stop.id))
            }
            if (stop.latitude != null && stop.latitude !in -90.0..90.0) {
                add(ValidationIssue("invalid_latitude", "Stop latitude is outside -90..90.", stop.id))
            }
            if (stop.longitude != null && stop.longitude !in -180.0..180.0) {
                add(ValidationIssue("invalid_longitude", "Stop longitude is outside -180..180.", stop.id))
            }
        }

        dataset.trips.forEach { trip ->
            if (trip.lineId !in lineIds) {
                add(ValidationIssue("missing_line", "Trip references an unknown line.", trip.id))
            }
            if (trip.serviceId !in serviceIds) {
                add(ValidationIssue("missing_service", "Trip references an unknown service calendar.", trip.id))
            }
            if (trip.sourceId !in sourceIds) {
                add(ValidationIssue("missing_source", "Trip references an unknown data source.", trip.id))
            }
            if (trip.stopTimes.isEmpty()) {
                add(ValidationIssue("empty_trip", "Trip has no stop times.", trip.id))
            }
            if (trip.stopTimes.any { it.stopId !in stopIds }) {
                add(ValidationIssue("missing_stop", "Trip contains a stop that does not exist.", trip.id))
            }
            if (trip.stopTimes.zipWithNext().any { (a, b) -> b.sequence <= a.sequence }) {
                add(ValidationIssue("invalid_stop_sequence", "Stop sequence must increase strictly.", trip.id))
            }
        }
    }

    private fun checkUnique(
        ids: List<String>,
        code: String,
        label: String,
        report: (ValidationIssue) -> Unit
    ) {
        ids.groupingBy { it }.eachCount()
            .filterValues { it > 1 }
            .keys
            .forEach { duplicate ->
                report(ValidationIssue(code, "Duplicate $label identifier.", duplicate))
            }
    }
}
