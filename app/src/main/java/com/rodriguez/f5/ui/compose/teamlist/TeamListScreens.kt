package com.rodriguez.f5.ui.compose.teamlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.app.Application
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rodriguez.f5.F5Application
import com.rodriguez.f5.data.local.dao.TeamDao
import com.rodriguez.f5.data.repository.FootballRepository
import com.rodriguez.f5.domain.model.Team
import com.rodriguez.f5.ui.compose.components.CrestSize
import com.rodriguez.f5.ui.compose.components.EmptyState
import com.rodriguez.f5.ui.compose.components.TeamCrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Row shared by the favourites and the search results. */
@Composable
fun TeamRow(team: Team, onClick: (Team) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick(team) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TeamCrest(url = team.crestUrl, size = CrestSize.MEDIUM)
        Spacer(Modifier.width(14.dp))
        Text(
            text = team.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------- Favourites ----------

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as F5Application).container.footballRepository

    private val _teams = MutableLiveData<List<Team>>(emptyList())
    val teams: LiveData<List<Team>> = _teams

    fun refresh() {
        viewModelScope.launch { _teams.value = repository.getFavoriteTeams() }
    }
}

@Composable
fun FavoritesRoute(viewModel: FavoritesViewModel, onTeamClick: (Team) -> Unit) {
    val teams by viewModel.teams.observeAsState(emptyList())

    if (teams.isEmpty()) {
        EmptyState(
            message = "Todavía no guardaste ningún equipo.\nAbrí un equipo desde la tabla y tocá la estrella."
        )
    } else {
        LazyColumn(Modifier.fillMaxSize()) {
            items(teams, key = { it.id }) { TeamRow(it, onTeamClick) }
        }
    }
}

// ---------- Search ----------

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val teamDao = (application as F5Application).container.teamDao

    private val _query = MutableLiveData("")
    val query: LiveData<String> = _query

    private val _results = MutableLiveData<List<Team>>(emptyList())
    val results: LiveData<List<Team>> = _results

    /** Searches what is already cached, so it answers instantly and offline. */
    fun onQueryChange(text: String) {
        _query.value = text
        viewModelScope.launch {
            _results.value = withContext(Dispatchers.IO) { teamDao.search(text) }
        }
    }

}

@Composable
fun SearchRoute(viewModel: SearchViewModel, onTeamClick: (Team) -> Unit) {
    val query by viewModel.query.observeAsState("")
    val results by viewModel.results.observeAsState(emptyList())

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            label = { Text("Buscar equipo") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        when {
            query.isBlank() -> EmptyState("Escribí el nombre de un equipo.")
            results.isEmpty() -> EmptyState("Sin resultados para \"$query\".")
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(results, key = { it.id }) { TeamRow(it, onTeamClick) }
            }
        }
    }
}
