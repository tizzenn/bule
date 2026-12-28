package gal.bule.app.data.urban

import org.json.JSONObject

data class OfficialUrbanLine(
    val id: String,
    val code: String,
    val name: String,
    val sourceUrl: String
)

data class UrbanLineCatalog(
    val datasetId: String,
    val sourceName: String,
    val sourceUrl: String,
    val retrievedAt: String,
    val status: String,
    val lines: List<OfficialUrbanLine>
) {
    companion object {
        fun parse(json: String): UrbanLineCatalog {
            val root = JSONObject(json)
            val source = root.getJSONObject("source")
            val lineArray = root.getJSONArray("lines")
            val lines = buildList {
                for (index in 0 until lineArray.length()) {
                    val item = lineArray.getJSONObject(index)
                    add(
                        OfficialUrbanLine(
                            id = item.getString("id"),
                            code = item.getString("code"),
                            name = item.getString("name"),
                            sourceUrl = item.getString("source_url")
                        )
                    )
                }
            }
            require(lines.isNotEmpty()) { "The urban line catalogue is empty" }
            require(lines.map { it.id }.distinct().size == lines.size) {
                "The urban line catalogue contains duplicate IDs"
            }
            return UrbanLineCatalog(
                datasetId = root.getString("dataset_id"),
                sourceName = source.getString("name"),
                sourceUrl = source.getString("url"),
                retrievedAt = source.getString("retrieved_at"),
                status = root.getString("dataset_status"),
                lines = lines
            )
        }
    }
}
