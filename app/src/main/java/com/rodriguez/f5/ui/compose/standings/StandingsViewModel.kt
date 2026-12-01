package com.rodriguez.f5.ui.compose.standings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rodriguez.f5.F5Application
import com.rodriguez.f5.data.repository.RepositoryResult
import com.rodriguez.f5.domain.catalog.CompetitionCatalog
import com.rodriguez.f5.domain.model.Competition
import com.rodriguez.f5.domain.model.StandingGroup
import com.rodriguez.f5.ui.common.UiState
import kotlinx.coroutines.launch
import java.io.IOException

/** Everything the standings screen needs to draw itself. */
data class StandingsUi(
    val competition: Competition,
    val groups: List<StandingGroup>
)

/**
 * AndroidViewModel because the repository needs the application context to
 * reach the database: ViewModel(application) -> Repository(context) -> Helper.
 */
class StandingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        (application as F5Application).container.footballRepository

    private val _competition = MutableLiveData(CompetitionCatalog.default)
    val competition: LiveData<Competition> = _competition

    private val _state = MutableLiveData<UiState<StandingsUi>>(UiState.Loading)
    val state: LiveData<UiState<StandingsUi>> = _state

    init {
        loadStandings()
    }

    fun selectCompetition(competition: Competition) {
        if (competition.slug == _competition.value?.slug) return
        _competition.value = competition
        loadStandings()
    }

    fun retry() = loadStandings(forceRefresh = true)

    private fun loadStandings(forceRefresh: Boolean = false) {
        val current = _competition.value ?: CompetitionCatalog.default
        _state.value = UiState.Loading

        viewModelScope.launch {
            if (!current.hasStandings) {
                _state.value = UiState.Empty(
                    current.name + " se juega por eliminación directa, así que no tiene tabla de posiciones."
                )
                return@launch
            }

            when (val result = repository.getStandings(current.slug, forceRefresh)) {
                is RepositoryResult.Fresh -> _state.value = toState(current, result.data, false, 0L)
                is RepositoryResult.Cached ->
                    _state.value = toState(current, result.data, true, result.syncedAtMillis)
                is RepositoryResult.Failed -> _state.value = UiState.Error(messageFor(result.cause))
            }
        }
    }

    private fun toState(
        competition: Competition,
        groups: List<StandingGroup>,
        fromCache: Boolean,
        syncedAt: Long
    ): UiState<StandingsUi> =
        if (groups.isEmpty()) {
            UiState.Empty("Todavía no hay posiciones publicadas para " + competition.name + ".")
        } else {
            UiState.Success(StandingsUi(competition, groups), fromCache, syncedAt)
        }

    /** Technical failures are turned into something a person can act on. */
    private fun messageFor(cause: Throwable): String = when (cause) {
        is IOException -> "No se pudo conectar. Revisá tu conexión e intentá de nuevo."
        else -> "No se pudieron cargar las posiciones."
    }
}
