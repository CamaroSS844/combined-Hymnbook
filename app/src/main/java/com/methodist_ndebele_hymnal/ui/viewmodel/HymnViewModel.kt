package com.methodist_ndebele_hymnal.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.methodist_ndebele_hymnal.data.datasource.HymnCollections
import com.methodist_ndebele_hymnal.data.local.HymnDatabase
import com.methodist_ndebele_hymnal.data.model.Hymn
import com.methodist_ndebele_hymnal.data.model.HymnCollection
import com.methodist_ndebele_hymnal.data.preferences.AppFontFamily
import com.methodist_ndebele_hymnal.data.preferences.PreferencesRepository
import com.methodist_ndebele_hymnal.data.preferences.ReaderPreferences
import com.methodist_ndebele_hymnal.data.preferences.ThemeMode
import com.methodist_ndebele_hymnal.data.repository.HymnRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class HomeUiState(
    val activeCollection: HymnCollection = HymnCollections.NDEBELE,
    val availableCollections: List<HymnCollection> = HymnCollections.availableCollections,
    val allCollectionsWithUpcoming: List<HymnCollection> = HymnCollections.allCollectionsWithUpcoming,
    val searchQuery: String = "",
    val hymns: List<Hymn> = emptyList(),
    val favoriteNumbers: Set<Int> = emptySet(),
    val isKeypadOpen: Boolean = false,
    val isCollectionSwitcherOpen: Boolean = false
)

@Immutable
data class HymnDetailUiState(
    val hymn: Hymn? = null,
    val activeCollection: HymnCollection = HymnCollections.NDEBELE,
    val isFavorite: Boolean = false,
    val isKeypadOpen: Boolean = false,
    val isDisplaySettingsOpen: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HymnViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: HymnRepository
    private val _favoriteKeys = MutableStateFlow<Set<String>>(emptySet())
    val favoriteKeys: StateFlow<Set<String>> = _favoriteKeys.asStateFlow()

    init {
        val database = HymnDatabase.getInstance(application)
        val preferencesRepository = PreferencesRepository(application)
        repository = HymnRepository(database.favoritesDao(), preferencesRepository)

        // Observe all favorite entities from DB and keep in-memory set in sync
        viewModelScope.launch {
            repository.getAllFavorites().collect { entities ->
                _favoriteKeys.value = entities.map { "${it.collectionId}_${it.hymnNumber}" }.toSet()
            }
        }
    }

    val activeCollectionId: StateFlow<String> = repository.activeCollectionId
        .stateIn(viewModelScope, SharingStarted.Eagerly, "ndebele")

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isHomeKeypadOpen = MutableStateFlow(false)
    val isHomeKeypadOpen = _isHomeKeypadOpen.asStateFlow()

    private val _isCollectionSwitcherOpen = MutableStateFlow(false)
    val isCollectionSwitcherOpen = _isCollectionSwitcherOpen.asStateFlow()

    val availableCollections: List<HymnCollection> = repository.getCollections()
    val allCollectionsWithUpcoming: List<HymnCollection> = repository.getAllCollectionsWithUpcoming()

    val favoriteHymns: StateFlow<List<Hymn>> = combine(
        repository.activeCollectionId,
        _favoriteKeys
    ) { collectionId, keys ->
        val collectionHymns = repository.getHymnsForCollection(collectionId)
        collectionHymns.filter { "${it.collectionId}_${it.number}" in keys }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readerPreferences: StateFlow<ReaderPreferences> = repository.readerPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderPreferences())

    val homeUiState: StateFlow<HomeUiState> = combine(
        repository.activeCollectionId,
        _searchQuery,
        _favoriteKeys
    ) { collectionId, query, keys ->
        val collection = repository.getCollection(collectionId)
        val hymns = repository.searchHymns(collectionId, query)
        val favNumbers = hymns.filter { "${it.collectionId}_${it.number}" in keys }.map { it.number }.toSet()
        HomeUiState(
            activeCollection = collection,
            availableCollections = availableCollections,
            allCollectionsWithUpcoming = allCollectionsWithUpcoming,
            searchQuery = query,
            hymns = hymns,
            favoriteNumbers = favNumbers
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HomeUiState(
            activeCollection = HymnCollections.NDEBELE,
            hymns = repository.getHymnsForCollection("ndebele")
        )
    )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun setHomeKeypadOpen(open: Boolean) {
        _isHomeKeypadOpen.value = open
    }

    fun setCollectionSwitcherOpen(open: Boolean) {
        _isCollectionSwitcherOpen.value = open
    }

    fun switchCollection(collectionId: String) {
        viewModelScope.launch {
            repository.switchCollection(collectionId)
            _searchQuery.value = "" // clear search on language change
            _isCollectionSwitcherOpen.value = false
        }
    }

    fun getActiveCollection(): HymnCollection {
        return repository.getCollection(activeCollectionId.value)
    }

    fun getHymn(number: Int, collectionId: String = activeCollectionId.value): Hymn? =
        repository.getHymnByNumber(collectionId, number)

    fun isFavoriteHymn(number: Int, collectionId: String = activeCollectionId.value): Boolean {
        return "${collectionId}_$number" in _favoriteKeys.value
    }

    fun toggleFavorite(number: Int, collectionId: String = activeCollectionId.value) {
        val key = "${collectionId}_$number"
        val wasFavorite = key in _favoriteKeys.value
        // 1. Instant optimistic state update on main thread
        if (wasFavorite) {
            _favoriteKeys.value = _favoriteKeys.value - key
        } else {
            _favoriteKeys.value = _favoriteKeys.value + key
        }
        // 2. Persist to database in background
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.toggleFavorite(collectionId, number, wasFavorite)
            } catch (e: Exception) {
                // Rollback optimistic state if DB write fails
                _favoriteKeys.value = if (wasFavorite) {
                    _favoriteKeys.value + key
                } else {
                    _favoriteKeys.value - key
                }
            }
        }
    }

    fun removeFavorite(number: Int, collectionId: String = activeCollectionId.value) {
        val key = "${collectionId}_$number"
        _favoriteKeys.value = _favoriteKeys.value - key
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.removeFavorite(collectionId, number)
            } catch (e: Exception) {
                // Background error recovery
            }
        }
    }

    fun clearAllFavorites(collectionId: String = activeCollectionId.value) {
        _favoriteKeys.value = _favoriteKeys.value.filterNot { it.startsWith("${collectionId}_") }.toSet()
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllFavorites(collectionId)
        }
    }

    fun setFontSize(size: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFontSize(size)
        }
    }

    fun setFontFamily(fontFamily: AppFontFamily) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFontFamily(fontFamily)
        }
    }

    fun setLineSpacing(spacing: Float) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateLineSpacing(spacing)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateThemeMode(mode)
        }
    }

    fun setKeepScreenOn(keepScreenOn: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateKeepScreenOn(keepScreenOn)
        }
    }
}
