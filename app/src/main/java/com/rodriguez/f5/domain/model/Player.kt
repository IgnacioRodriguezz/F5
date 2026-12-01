package com.rodriguez.f5.domain.model

data class Player(
    val id: String,
    val teamId: String,
    val name: String,
    val position: String,
    val shirtNumber: Int?,
    val age: Int?,
    val nationality: String?,
    val photoUrl: String?
)

enum class PositionGroup(val label: String) {
    GOALKEEPER("Arqueros"),
    DEFENDER("Defensores"),
    MIDFIELDER("Mediocampistas"),
    FORWARD("Delanteros"),
    OTHER("Otros");

    companion object {
        fun fromAbbreviation(abbreviation: String?): PositionGroup = when (abbreviation?.uppercase()) {
            "G", "GK" -> GOALKEEPER
            "D", "CB", "LB", "RB", "DF" -> DEFENDER
            "M", "CM", "DM", "AM", "MF" -> MIDFIELDER
            "F", "ST", "CF", "LW", "RW", "FW" -> FORWARD
            else -> OTHER
        }
    }
}
