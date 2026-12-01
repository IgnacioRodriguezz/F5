package com.rodriguez.f5.ui.compose.team

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rodriguez.f5.F5Application
import com.rodriguez.f5.data.repository.RepositoryResult
import com.rodriguez.f5.domain.model.Player
import com.rodriguez.f5.domain.model.PositionGroup
import com.rodriguez.f5.domain.model.Team
import com.rodriguez.f5.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

/** A squad split into the four usual lines. */
data class SquadSection(val group: PositionGroup, val players: List<Player>)

data class TeamDetailUi(
    val team: Team,
    val sections: List<SquadSection>,
    val isFavorite: Boolean
)

class TeamDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        (application as F5Application).container.footballRepository

    private val _state = MutableStateFlow<UiState<TeamDetailUi>>(UiState.Loading)
    val state: StateFlow<UiState<TeamDetailUi>> = _state.asStateFlow()

    private var competitionSlug: String = ""
    private var team: Team? = null

    /** Called once by the screen, since the team is chosen by the user. */
    fun start(competitionSlug: String, team: Team) {
        if (this.team?.id == team.id) return
        this.competitionSlug = competitionSlug
        this.team = team
        loadSquad()
    }

    fun retry() = loadSquad()

    fun toggleFavorite() {
        val current = team ?: return
        viewModelScope.launch {
            val nowFavorite = repository.toggleFavorite(current.id)
            val shown = _state.value
            if (shown is UiState.Success) {
                _state.value = shown.copy(data = shown.data.copy(isFavorite = nowFavorite))
            }
        }
    }

    private fun loadSquad() {
        val current = team ?: return
        _state.value = UiState.Loading

        viewModelScope.launch {
            val favorite = repository.isFavorite(current.id)
            when (val result = repository.getSquad(competitionSlug, current.id)) {
                is RepositoryResult.Fresh -> _state.value = toState(current, result.data, favorite, false, 0L)
                is RepositoryResult.Cached ->
                    _state.value = toState(current, result.data, favorite, true, result.syncedAtMillis)
                is RepositoryResult.Failed -> _state.value = UiState.Error(messageFor(result.cause))
            }
        }
    }

    private fun toState(
        team: Team,
        players: List<Player>,
        favorite: Boolean,
        fromCache: Boolean,
        syncedAt: Long
    ): UiState<TeamDetailUi> {
        val sections = PositionGroup.entries.mapNotNull { group ->
            val ofGroup = players.filter { PositionGroup.fromAbbreviation(it.position) == group }
            if (ofGroup.isEmpty()) null else SquadSection(group, ofGroup)
        }
        return UiState.Success(TeamDetailUi(team, sections, favorite), fromCache, syncedAt)
    }

    private fun messageFor(cause: Throwable): String = when (cause) {
        is IOException -> "No se pudo conectar. Revisá tu conexión e intentá de nuevo."
        else -> "No se pudo cargar el plantel."
    }
}
