package com.rodriguez.f5.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Local database, written directly on SQLite as the assignment requires.
 *
 * It stores two different things: a cache of everything downloaded, so the app
 * works without network, and the user's own data, which is only the favourites
 * and must never be dropped by a cache refresh.
 */
class FootballDatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ${Team.TABLE} (
                ${Team.ID} TEXT PRIMARY KEY,
                ${Team.NAME} TEXT NOT NULL,
                ${Team.SHORT_NAME} TEXT NOT NULL,
                ${Team.CREST_URL} TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${CompetitionTeam.TABLE} (
                ${CompetitionTeam.COMPETITION_SLUG} TEXT NOT NULL,
                ${CompetitionTeam.TEAM_ID} TEXT NOT NULL,
                PRIMARY KEY (${CompetitionTeam.COMPETITION_SLUG}, ${CompetitionTeam.TEAM_ID})
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${Standing.TABLE} (
                ${Standing.COMPETITION_SLUG} TEXT NOT NULL,
                ${Standing.GROUP_NAME} TEXT NOT NULL,
                ${Standing.GROUP_ORDER} INTEGER NOT NULL,
                ${Standing.POSITION} INTEGER NOT NULL,
                ${Standing.TEAM_ID} TEXT NOT NULL,
                ${Standing.PLAYED} INTEGER NOT NULL,
                ${Standing.WON} INTEGER NOT NULL,
                ${Standing.DRAWN} INTEGER NOT NULL,
                ${Standing.LOST} INTEGER NOT NULL,
                ${Standing.GOALS_FOR} INTEGER NOT NULL,
                ${Standing.GOALS_AGAINST} INTEGER NOT NULL,
                ${Standing.POINTS} INTEGER NOT NULL,
                PRIMARY KEY (${Standing.COMPETITION_SLUG}, ${Standing.GROUP_NAME}, ${Standing.TEAM_ID})
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${Match.TABLE} (
                ${Match.ID} TEXT PRIMARY KEY,
                ${Match.COMPETITION_SLUG} TEXT NOT NULL,
                ${Match.HOME_TEAM_ID} TEXT NOT NULL,
                ${Match.AWAY_TEAM_ID} TEXT NOT NULL,
                ${Match.HOME_SCORE} INTEGER,
                ${Match.AWAY_SCORE} INTEGER,
                ${Match.KICKOFF} INTEGER NOT NULL,
                ${Match.STATUS} TEXT NOT NULL,
                ${Match.MINUTE} INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${Player.TABLE} (
                ${Player.ID} TEXT PRIMARY KEY,
                ${Player.TEAM_ID} TEXT NOT NULL,
                ${Player.NAME} TEXT NOT NULL,
                ${Player.POSITION} TEXT NOT NULL,
                ${Player.SHIRT_NUMBER} INTEGER,
                ${Player.AGE} INTEGER,
                ${Player.NATIONALITY} TEXT,
                ${Player.PHOTO_URL} TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${Favorite.TABLE} (
                ${Favorite.ENTITY_TYPE} TEXT NOT NULL,
                ${Favorite.ENTITY_ID} TEXT NOT NULL,
                ${Favorite.ADDED_AT} INTEGER NOT NULL,
                PRIMARY KEY (${Favorite.ENTITY_TYPE}, ${Favorite.ENTITY_ID})
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${SyncMeta.TABLE} (
                ${SyncMeta.KEY} TEXT PRIMARY KEY,
                ${SyncMeta.LAST_UPDATED} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL("CREATE INDEX idx_standing_competition ON ${Standing.TABLE}(${Standing.COMPETITION_SLUG})")
        db.execSQL("CREATE INDEX idx_match_competition ON ${Match.TABLE}(${Match.COMPETITION_SLUG})")
        db.execSQL("CREATE INDEX idx_match_kickoff ON ${Match.TABLE}(${Match.KICKOFF})")
        db.execSQL("CREATE INDEX idx_player_team ON ${Player.TABLE}(${Player.TEAM_ID})")
    }

    /**
     * Everything except favourites is a cache that can be rebuilt from the
     * network, so upgrading drops and recreates it. Favourites are copied
     * across instead of being lost.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        val savedFavorites = readFavorites(db)

        listOf(
            Team.TABLE, CompetitionTeam.TABLE, Standing.TABLE,
            Match.TABLE, Player.TABLE, Favorite.TABLE, SyncMeta.TABLE
        ).forEach { db.execSQL("DROP TABLE IF EXISTS $it") }

        onCreate(db)
        savedFavorites.forEach { (type, id, addedAt) ->
            db.execSQL(
                "INSERT OR IGNORE INTO ${Favorite.TABLE} " +
                    "(${Favorite.ENTITY_TYPE}, ${Favorite.ENTITY_ID}, ${Favorite.ADDED_AT}) VALUES (?, ?, ?)",
                arrayOf(type, id, addedAt)
            )
        }
    }

    private fun readFavorites(db: SQLiteDatabase): List<Triple<String, String, Long>> {
        val result = mutableListOf<Triple<String, String, Long>>()
        runCatching {
            db.rawQuery(
                "SELECT ${Favorite.ENTITY_TYPE}, ${Favorite.ENTITY_ID}, ${Favorite.ADDED_AT} FROM ${Favorite.TABLE}",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    result += Triple(cursor.getString(0), cursor.getString(1), cursor.getLong(2))
                }
            }
        }
        return result
    }

    /**
     * Table and column names.
     *
     * They live inside the helper so everything about the schema is in one
     * place and any class can reach them as FootballDatabaseHelper.Team.ID.
     */
object Team {
    const val TABLE = "team"
    const val ID = "id"
    const val NAME = "name"
    const val SHORT_NAME = "short_name"
    const val CREST_URL = "crest_url"
    }

    object CompetitionTeam {
    const val TABLE = "competition_team"
    const val COMPETITION_SLUG = "competition_slug"
    const val TEAM_ID = "team_id"
    }

    object Standing {
    const val TABLE = "standing_row"
    const val COMPETITION_SLUG = "competition_slug"
    const val GROUP_NAME = "group_name"
    const val GROUP_ORDER = "group_order"
    const val POSITION = "position"
    const val TEAM_ID = "team_id"
    const val PLAYED = "played"
    const val WON = "won"
    const val DRAWN = "drawn"
    const val LOST = "lost"
    const val GOALS_FOR = "goals_for"
    const val GOALS_AGAINST = "goals_against"
    const val POINTS = "points"
    }

    object Match {
    const val TABLE = "match_row"
    const val ID = "id"
    const val COMPETITION_SLUG = "competition_slug"
    const val HOME_TEAM_ID = "home_team_id"
    const val AWAY_TEAM_ID = "away_team_id"
    const val HOME_SCORE = "home_score"
    const val AWAY_SCORE = "away_score"
    const val KICKOFF = "kickoff"
    const val STATUS = "status"
    const val MINUTE = "minute"
    }

    object Player {
    const val TABLE = "player"
    const val ID = "id"
    const val TEAM_ID = "team_id"
    const val NAME = "name"
    const val POSITION = "position"
    const val SHIRT_NUMBER = "shirt_number"
    const val AGE = "age"
    const val NATIONALITY = "nationality"
    const val PHOTO_URL = "photo_url"
    }

    object Favorite {
    const val TABLE = "favorite"
    const val ENTITY_TYPE = "entity_type"
    const val ENTITY_ID = "entity_id"
    const val ADDED_AT = "added_at"

    const val TYPE_TEAM = "team"
    }

    object SyncMeta {
    const val TABLE = "sync_meta"
    const val KEY = "key"
    const val LAST_UPDATED = "last_updated"
    }

    companion object {
        private const val DATABASE_NAME = "f5.db"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var instance: FootballDatabaseHelper? = null

        /** A single helper per process: SQLiteOpenHelper is thread safe, several are not. */
        fun getInstance(context: Context): FootballDatabaseHelper =
            instance ?: synchronized(this) {
                instance ?: FootballDatabaseHelper(context).also { instance = it }
            }
    }
}
