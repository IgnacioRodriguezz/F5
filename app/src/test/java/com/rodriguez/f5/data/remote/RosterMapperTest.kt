package com.rodriguez.f5.data.remote

import com.google.gson.Gson
import com.rodriguez.f5.data.remote.dto.TeamDetailResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Guards the squad parser against the shapes ESPN actually uses.
 *
 * The photograph field arrives as an object for some players and as a plain
 * string for others. Reading it as an object made every team that contained
 * one such player fail to load, so both forms are covered here.
 */
class RosterMapperTest {

    private val gson = Gson()

    private fun parse(json: String): TeamDetailResponse =
        gson.fromJson(json, TeamDetailResponse::class.java)

    @Test
    fun `a squad mixing both photograph shapes is read whole`() {
        val response = parse(
            """
            {"team":{"id":"5","displayName":"Boca","athletes":[
              {"id":"1","displayName":"Uno","jersey":"1","age":30,
               "position":{"abbreviation":"G"},"headshot":{"href":"https://a/1.png"}},
              {"id":"2","displayName":"Dos","jersey":"2","age":25,
               "position":{"abbreviation":"D"},"headshot":"https://a/2.png"},
              {"id":"3","displayName":"Tres","jersey":"3","age":22,
               "position":{"abbreviation":"M"}}
            ]}}
            """.trimIndent()
        )

        val players = EspnMapper.toPlayers(response.team?.athletes, "5")

        assertEquals("No player is dropped", 3, players.size)
        assertEquals("https://a/1.png", players[0].photoUrl)
        assertEquals("https://a/2.png", players[1].photoUrl)
        assertNull("A player with no photograph is still read", players[2].photoUrl)
    }

    @Test
    fun `a player without an id is skipped instead of breaking the squad`() {
        val response = parse(
            """{"team":{"id":"5","athletes":[{"displayName":"Sin id"},{"id":"9","displayName":"Con id"}]}}"""
        )
        val players = EspnMapper.toPlayers(response.team?.athletes, "5")

        assertEquals(1, players.size)
        assertEquals("Con id", players.first().name)
    }

    @Test
    fun `an absent squad yields no players`() {
        assertEquals(emptyList<Any>(), EspnMapper.toPlayers(null, "5"))
    }
}
