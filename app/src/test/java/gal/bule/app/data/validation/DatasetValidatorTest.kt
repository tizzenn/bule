package gal.bule.app.data.validation

import gal.bule.app.data.model.*
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class DatasetValidatorTest {
    private val source = DataSource(
        id = "source",
        name = "Test source",
        reliability = DataReliability.OFFICIAL,
        retrievedAt = LocalDateTime.of(2026, 1, 1, 0, 0)
    )

    @Test
    fun validDatasetHasNoIssues() {
        val dataset = TransitDataset(
            sources = listOf(source),
            operators = listOf(TransitOperator("operator", "Operator")),
            lines = listOf(TransitLine("line", "operator", "1", sourceId = "source")),
            stops = listOf(TransitStop("stop", "Stop", 42.0, -7.0, "source")),
            trips = listOf(
                TransitTrip(
                    "trip", "line", "weekday",
                    stopTimes = listOf(StopTime("stop", 1, LocalTime.NOON)),
                    sourceId = "source"
                )
            ),
            calendars = listOf(
                ServiceCalendar(
                    "weekday", setOf(java.time.DayOfWeek.MONDAY),
                    LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)
                )
            )
        )

        assertTrue(DatasetValidator.validate(dataset).isEmpty())
    }

    @Test
    fun missingReferencesAreReported() {
        val dataset = TransitDataset(
            sources = listOf(source),
            operators = emptyList(),
            lines = listOf(TransitLine("line", "unknown", "1", sourceId = "unknown")),
            stops = emptyList(),
            trips = emptyList(),
            calendars = emptyList()
        )

        val codes = DatasetValidator.validate(dataset).map { it.code }
        assertTrue("missing_operator" in codes)
        assertTrue("missing_source" in codes)
    }
}
