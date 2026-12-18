package org.gasczoology.valueeducation

import java.text.Normalizer
import java.util.Locale
import org.json.JSONObject

private val spaces = Regex("\\s+")
private val invisible = Regex("[\u200B-\u200D\uFEFF]")
internal fun norm(value: String) = Normalizer.normalize(
    value.replace(invisible, ""), Normalizer.Form.NFC
).lowercase(Locale.ROOT).replace(spaces, " ").trim()

// Restrict stemming to known terms. Arbitrary suffix removal changes Tamil meanings.
private val terms = mapOf(
    "சமூகநீதிக்கு" to "சமூக நீதி", "சமூகநீதியில்" to "சமூக நீதி",
    "அரசியலமைப்புச்" to "அரசமைப்பு", "அரசியலமைப்பை" to "அரசமைப்பு",
    "உரிமைகள்" to "உரிமை", "உரிமைகளின்" to "உரிமை", "உரிமைகளை" to "உரிமை",
    "மனிதஉரிமைகள்" to "மனித உரிமை", "மனிதஉரிமை" to "மனித உரிமை",
    "ஊடகங்களில்" to "ஊடக", "ஊடகத்தை" to "ஊடக",
    "வேலையின்மை" to "வேலைவாய்ப்பின்மை", "வேலைஇன்மை" to "வேலைவாய்ப்பின்மை",
    "சமத்துவத்தின்" to "சமத்துவ", "விழுமியங்களை" to "விழுமிய",
    "சமூகநீதி" to "சமூக நீதி", "சமுகநீதி" to "சமூக நீதி",
    "சமூகநீதியின்" to "சமூக நீதி", "சமூகநீதியை" to "சமூக நீதி",
    "நீதியின்" to "நீதி", "நீதிக்கு" to "நீதி", "நீதியை" to "நீதி",
    "அரசியலமைப்பு" to "அரசமைப்பு", "அரசியலமைப்பின்" to "அரசமைப்பு",
    "அரசமைப்பின்" to "அரசமைப்பு", "அரசமைப்பை" to "அரசமைப்பு",
    "விழுமியங்கள்" to "விழுமிய", "விழுமியங்களின்" to "விழுமிய",
    "விழுமியம்" to "விழுமிய", "ஊடகங்கள்" to "ஊடக", "ஊடகம்" to "ஊடக",
    "ஊடகங்களின்" to "ஊடக", "சமத்துவம்" to "சமத்துவ", "சமத்துவத்தை" to "சமத்துவ"
)
private val separators = Regex("[\\p{P}\\s]+")
internal fun searchable(value: String) = norm(value).split(separators)
    .joinToString(" ") { terms[it] ?: it }.trim()
internal fun matchesText(index: String, query: String) = SearchQuery(query).matches(index)

internal class SearchQuery(query: String) {
    private val words = searchable(query).split(" ").filter { it.isNotEmpty() }.distinct()
    fun matches(index: String) = words.isNotEmpty() && words.all { index.contains(it) }
}

internal fun parseBook(raw: String): JSONObject {
    val root = JSONObject(raw)
    val units = root.getJSONArray("units")
    val ids = mutableSetOf<String>()
    require(units.length() > 0)
    for (i in 0 until units.length()) {
        val chapters = units.getJSONObject(i).getJSONArray("chapters")
        require(chapters.length() > 0)
        for (j in 0 until chapters.length()) {
            val chapter = chapters.getJSONObject(j)
            val id = chapter.getString("id")
            require(id.isNotBlank() && ids.add(id))
            for (language in listOf("en","ta"))
                require(chapter.getJSONObject("title").getString(language).isNotBlank())
        }
    }
    return root
}

internal fun toggleId(old: Set<String>, id: String) = if (id in old) old - id else old + id

internal fun score(keys: Map<String, Int>, answers: JSONObject): Pair<Int, Int> {
    var attempted = 0
    var correct = 0
    for ((id, key) in keys) {
        val answer = answers.optInt(id, -1)
        if (answer !in 0..3) continue
        attempted++
        if (answer == key) correct++
    }
    return correct to attempted
}
