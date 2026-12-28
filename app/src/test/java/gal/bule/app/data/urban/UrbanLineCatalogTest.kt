package gal.bule.app.data.urban

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UrbanLineCatalogTest {
    @Test
    fun parsesOfficialLineCatalogue() {
        val json = """
            {
              "dataset_id": "ourense-urban-lines",
              "dataset_status": "catalogue_only",
              "source": {
                "name": "Avanza Ourense",
                "url": "https://ourense.avanzagrupo.com/gl/inicio",
                "retrieved_at": "2026-12-28"
              },
              "lines": [
                {"id": "L1", "code": "1", "name": "6º Instituto - Berrocás"},
                {"id": "L14A", "code": "14A", "name": "Valdorregueiro - Universidade Laboral (Cuña)"}
              ]
            }
        """.trimIndent()

        val catalogue = UrbanLineCatalog.parse(json)

        assertEquals("Avanza Ourense", catalogue.sourceName)
        assertEquals(2, catalogue.lines.size)
        assertEquals("14A", catalogue.lines[1].code)
    }

    @Test
    fun rejectsDuplicateLineIds() {
        val json = """
            {
              "dataset_id": "test",
              "dataset_status": "catalogue_only",
              "source": {"name": "test", "url": "https://example.org", "retrieved_at": "2026-12-28"},
              "lines": [
                {"id": "L1", "code": "1", "name": "A"},
                {"id": "L1", "code": "2", "name": "B"}
              ]
            }
        """.trimIndent()

        assertThrows(IllegalArgumentException::class.java) {
            UrbanLineCatalog.parse(json)
        }
    }
}
