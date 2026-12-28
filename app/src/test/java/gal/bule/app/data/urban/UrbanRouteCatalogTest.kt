package gal.bule.app.data.urban

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class UrbanRouteCatalogTest {
    private val fixture = """
        {
          "dataset_id": "ourense-urban-routes",
          "dataset_status": "partial_routes_no_timetables",
          "source": {"name": "Avanza Ourense", "retrieved_at": "2026-12-28"},
          "lines": [
            {
              "line_id": "L7",
              "source_url": "https://example.org/l7",
              "directions": [
                {"id": "outbound", "label": "Ida", "origin": "Cudeiro", "destination": "Valenzá", "stops": ["Cudeiro", "Valenzá"]},
                {"id": "inbound", "label": "Volta", "origin": "Valenzá", "destination": "Cudeiro", "stops": ["Valenzá", "Cudeiro"]}
              ]
            }
          ]
        }
    """.trimIndent()

    @Test
    fun parsesThePublishedUrbanAsset() {
        val asset = java.io.File("src/main/assets/ourense/urban-routes.json")
        val catalog = UrbanRouteCatalog.parse(asset.readText())

        assertEquals(16, catalog.lines.size)
        assertEquals(32, catalog.routeFor("L12")!!.serviceTrips.size)
        assertEquals(0, catalog.routeFor("L12")!!.directions.size)
        assertEquals(2, catalog.routeFor("L4")!!.directions.size)
        val line2 = catalog.routeFor("L2")!!
        assertEquals(32, line2.serviceTrips.count { it.dayType == "weekdays" && it.pattern == "Ida · Covadonga → Berrocás" })
        assertEquals(32, line2.serviceTrips.count { it.dayType == "weekdays" && it.pattern == "Volta · Berrocás → Covadonga" })
        assertEquals(46, line2.serviceTrips.count { it.dayType == "saturdays" })
        assertEquals(44, line2.serviceTrips.count { it.dayType == "sundays_holidays" })
        assertEquals("2026-12-28", line2.serviceScheduleRetrievedAt)
        val line3 = catalog.routeFor("L3")!!
        assertEquals(32, line3.serviceTrips.count { it.dayType == "weekdays" && it.pattern.startsWith("Ida") })
        assertEquals(32, line3.serviceTrips.count { it.dayType == "weekdays" && it.pattern.startsWith("Volta") })
        assertEquals(19, line3.serviceTrips.count { it.dayType == "saturdays" && it.pattern.startsWith("Ida") })
        assertEquals(19, line3.serviceTrips.count { it.dayType == "saturdays" && it.pattern.startsWith("Volta") })
        assertEquals(12, line3.serviceTrips.count { it.dayType == "sundays_holidays" && it.pattern.startsWith("Ida") })
        assertEquals(12, line3.serviceTrips.count { it.dayType == "sundays_holidays" && it.pattern.startsWith("Volta") })
        assertEquals("22:10", line3.serviceTrips.first { it.id == "weekday-out-32" }.departureTime)
        assertEquals(51, line3.directions.first { it.id == "outbound" }.stops.size)
        assertEquals(51, line3.directions.first { it.id == "inbound" }.stops.size)
        assertEquals("RÚA DA RÁBEDA S/N", line3.directions.first { it.id == "outbound" }.stops[49])
        assertEquals("APARCAMIENTO HOTEL AURIENSE", line3.directions.first { it.id == "outbound" }.stops[50])
        assertEquals("RÚA DA RÁBEDA S/N", line3.directions.first { it.id == "inbound" }.stops[1])
        assertEquals("APARCAMIENTO HOTEL AURINSE", line3.directions.first { it.id == "inbound" }.stops[0])
        assertEquals("2026-12-28", line3.serviceScheduleRetrievedAt)
        assertNotNull(line3.serviceScheduleNote)
        assertEquals("2026-05-25", line3.routeNoticeDate)
        assertNotNull(line3.routeNotice)
        assertEquals("Ida · Santa Cruz → Xardín do Posío (servizo parcial)", line3.serviceTrips.first { it.id == "weekday-out-32" }.pattern)
    }

    @Test
    fun parsesDirectionsAndOrderedStops() {
        val catalog = UrbanRouteCatalog.parse(fixture)
        val route = catalog.routeFor("L7")

        assertNotNull(route)
        assertEquals(2, route!!.directions.size)
        assertEquals(listOf("Cudeiro", "Valenzá"), route.directions[0].stops)
        assertNull(catalog.routeFor("L16"))
    }

    @Test
    fun parsesOptionalServiceMetadata() {
        val withMetadata = fixture.replace(
            "\"source_url\": \"https://example.org/l7\"",
            "\"source_url\": \"https://example.org/l7\", \"service_type\": \"night_moucho_bus\", \"temporary_notice\": \"Diversion temporal\", \"temporary_notice_expires_at\": \"2026-12-31\""
        )
        val route = UrbanRouteCatalog.parse(withMetadata).routeFor("L7")!!

        assertEquals("night_moucho_bus", route.serviceType)
        assertEquals("Diversion temporal", route.temporaryNotice)
        assertEquals("2026-12-31", route.temporaryNoticeExpiresAt)
    }

    @Test
    fun parsesServiceTripsWithoutInventingLinearRoute() {
        val serviceOnly = """
            {
              "dataset_id": "ourense-urban-routes",
              "dataset_status": "partial_routes_and_weekday_services",
              "source": {"name": "Avanza Ourense", "retrieved_at": "2026-12-28"},
              "lines": [{
                "line_id": "L12",
                "source_url": "https://example.org/l12",
                "directions": [],
                "service_trips": [
                  {"id": "weekday-01", "day_type": "weekdays", "departure_time": "07:45", "pattern": "Fechos · Fonsillón"}
                ]
              }]
            }
        """.trimIndent()
        val route = UrbanRouteCatalog.parse(serviceOnly).routeFor("L12")!!

        assertEquals(0, route.directions.size)
        assertEquals(1, route.serviceTrips.size)
        assertEquals("weekdays", route.serviceTrips.single().dayType)
        assertEquals("07:45", route.serviceTrips.single().departureTime)
        assertEquals("Fechos · Fonsillón", route.serviceTrips.single().pattern)

        val invalidTime = serviceOnly.replace("\"07:45\"", "\"7:5\"")
        assertThrows(IllegalArgumentException::class.java) {
            UrbanRouteCatalog.parse(invalidTime)
        }
    }

    @Test
    fun rejectsDuplicateDirectionIds() {
        val duplicate = fixture.replace("\"id\": \"inbound\"", "\"id\": \"outbound\"")
        assertThrows(IllegalArgumentException::class.java) {
            UrbanRouteCatalog.parse(duplicate)
        }
    }

    @Test
    fun rejectsBlankStopNames() {
        val invalid = fixture.replace("\"Cudeiro\", \"Valenzá\"", "\"Cudeiro\", \"\"")
        assertThrows(IllegalArgumentException::class.java) {
            UrbanRouteCatalog.parse(invalid)
        }
    }
}
