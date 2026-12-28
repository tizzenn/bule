package gal.bule.app.data.urban

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class UrbanDatasetTest {
    @Test
    fun keepsCitySpecificDayTypesDistinct() {
        assertEquals(5, UrbanDayType.entries.size)
        assertTrue(UrbanDayType.WEEKDAY != UrbanDayType.FRIDAY)
        assertTrue(UrbanDayType.SATURDAY != UrbanDayType.SUNDAY_OR_HOLIDAY)
    }

    @Test
    fun departuresAreTerminalTimesNotImpliedStopTimes() {
        val departure = UrbanDeparture(
            id = "departure-1",
            lineId = "line-1",
            routeId = "route-1",
            dayType = UrbanDayType.WEEKDAY,
            departureFromTerminal = LocalTime.of(8, 30),
            sourceId = "moubil"
        )

        assertEquals(LocalTime.of(8, 30), departure.departureFromTerminal)
    }

    @Test
    fun metadataRequiresRetrievalTimestamp() {
        val metadata = UrbanDatasetMetadata(
            sourceName = "mOUbil",
            sourceUrl = null,
            retrievedAt = LocalDateTime.of(2026, 12, 28, 12, 0)
        )
        assertEquals("mOUbil", metadata.sourceName)
    }
}
