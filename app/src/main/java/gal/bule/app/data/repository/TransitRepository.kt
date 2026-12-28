package gal.bule.app.data.repository

import gal.bule.app.data.model.TransitDataset
import gal.bule.app.data.model.TransitLine
import gal.bule.app.data.model.TransitStop

/**
 * Read-only boundary between the app UI and whichever data provider is active.
 * Implementations can later combine locally imported GTFS with verified APIs.
 */
interface TransitRepository {
    suspend fun getDataset(): TransitDataset
    suspend fun searchLines(query: String): List<TransitLine>
    suspend fun searchStops(query: String): List<TransitStop>
}
