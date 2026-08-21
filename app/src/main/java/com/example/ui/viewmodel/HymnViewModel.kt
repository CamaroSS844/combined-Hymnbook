package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.datasource.HymnCollections
import com.example.data.local.HymnDatabase
import com.example.data.model.Hymn
import com.example.data.model.HymnCollection
import com.example.data.preferences.AppFontFamily
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.ReaderPreferences
import com.example.data.preferences.ThemeMode
import com.example.data.repository.HymnRepository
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

    init {
        val database = HymnDatabase.getInstance(application)
        val preferencesRepository = PreferencesRepository(application)
        repository = HymnRepository(database.favoritesDao(), preferencesRepository)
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

    val favoriteHymns: StateFlow<List<Hymn>> = repository.activeCollectionId
        .flatMapLatest { collectionId -> repository.getFavoriteHymns(collectionId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readerPreferences: StateFlow<ReaderPreferences> = repository.readerPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderPreferences())

    val homeUiState: StateFlow<HomeUiState> = combine(
        repository.activeCollectionId,
        _searchQuery,
        _isHomeKeypadOpen,
        _isCollectionSwitcherOpen
    ) { collectionId, query, isKeypadOpen, isSwitcherOpen ->
        val collection = repository.getCollection(collectionId)
        val hymns = repository.searchHymns(collectionId, query)
        HomeUiState(
            activeCollection = collection,
            availableCollections = availableCollections,
            allCollectionsWithUpcoming = allCollectionsWithUpcoming,
            searchQuery = query,
            hymns = hymns,
            isKeypadOpen = isKeypadOpen,
            isCollectionSwitcherOpen = isSwitcherOpen
        )
    }.combine(favoriteHymns) { homeState, favorites ->
        homeState.copy(favoriteNumbers = favorites.map { it.number }.toSet())
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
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
        return favoriteHymns.value.any { it.number == number && it.collectionId == collectionId }
    }

    fun toggleFavorite(number: Int, collectionId: String = activeCollectionId.value) {
        viewModelScope.launch(Dispatchers.IO) {
            val isCurrentFav = isFavoriteHymn(number, collectionId)
            repository.toggleFavorite(collectionId, number, isCurrentFav)
        }
    }

    fun removeFavorite(number: Int, collectionId: String = activeCollectionId.value) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFavorite(collectionId, number)
        }
    }

    fun clearAllFavorites(collectionId: String = activeCollectionId.value) {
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
}
