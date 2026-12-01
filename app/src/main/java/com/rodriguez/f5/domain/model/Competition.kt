package com.rodriguez.f5.domain.model

enum class Region(val label: String) {
    ARGENTINA("Argentina"),
    CONMEBOL("Conmebol"),
    EUROPE("Europa")
}

data class QualificationZone(
    val fromPosition: Int,
    val toPosition: Int,
    val label: String,
    val kind: ZoneKind
) {
    fun contains(position: Int): Boolean = position in fromPosition..toPosition
}

enum class ZoneKind { QUALIFIES, PLAYOFF, RELEGATION_PLAYOFF, RELEGATED, ELIMINATED }

data class Competition(
    val slug: String,
    val name: String,
    val region: Region,
    val hasStandings: Boolean,
    val qualificationZones: List<QualificationZone> = emptyList()
) {
    fun zoneFor(position: Int): QualificationZone? =
        qualificationZones.firstOrNull { it.contains(position) }
}
