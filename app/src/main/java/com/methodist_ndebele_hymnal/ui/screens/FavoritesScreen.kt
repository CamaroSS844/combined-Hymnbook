package com.methodist_ndebele_hymnal.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.methodist_ndebele_hymnal.data.model.Hymn
import com.methodist_ndebele_hymnal.ui.components.CollectionSelectorPills
import com.methodist_ndebele_hymnal.ui.components.ConfirmationDialog
import com.methodist_ndebele_hymnal.ui.components.EmptyStateView
import com.methodist_ndebele_hymnal.ui.components.HymnListItem
import com.methodist_ndebele_hymnal.ui.components.LanguageSelectionBottomSheet
import com.methodist_ndebele_hymnal.ui.viewmodel.HymnViewModel

@Composable
fun FavoritesScreen(
    viewModel: HymnViewModel,
    onNavigateToHymn: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favoriteHymns.collectAsStateWithLifecycle()
    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()
    var hymnToRemove by remember { mutableStateOf<Hymn?>(null) }
    var isClearAllDialogOpen by remember { mutableStateOf(false) }
    var isLanguageSheetOpen by remember { mutableStateOf(false) }

    val activeCollection = homeUiState.activeCollection

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("favorites_screen"),
        floatingActionButton = {
            if (favorites.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { isClearAllDialogOpen = true },
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = CircleShape,
                    modifier = Modifier.testTag("fav_clear_all_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear all favorites"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${activeCollection.displayName} Favorites",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (favorites.isEmpty()) "No saved ${activeCollection.displayName} hymns" else "${favorites.size} hymns saved in ${activeCollection.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Collection selector pills (switch favorites scope seamlessly)
                CollectionSelectorPills(
                    activeCollection = activeCollection,
                    availableCollections = homeUiState.availableCollections,
                    onSelectCollection = { collectionId ->
                        viewModel.switchCollection(collectionId)
                    },
                    onOpenAllLanguages = {
                        isLanguageSheetOpen = true
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (favorites.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            icon = Icons.Default.FavoriteBorder,
                            title = "No ${activeCollection.displayName} Favorites",
                            subtitle = "Tap the heart icon while reading any ${activeCollection.displayName} hymn to save it here"
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("favorites_list")
                    ) {
                        items(
                            items = favorites,
                            key = { it.compositeId }
                        ) { hymn ->
                            HymnListItem(
                                hymn = hymn,
                                isFavorite = true,
                                onClick = { onNavigateToHymn(hymn.number) },
                                onLongClick = { hymnToRemove = hymn }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }

    // Single item removal confirmation dialog
    if (hymnToRemove != null) {
        ConfirmationDialog(
            title = "Remove from Favorites",
            message = "Do you want to remove ${activeCollection.displayName} Hymn ${hymnToRemove?.number} (${hymnToRemove?.title}) from your favorites?",
            confirmButtonText = "Remove",
            isDestructive = true,
            onConfirm = {
                hymnToRemove?.let { viewModel.removeFavorite(it.number, it.collectionId) }
                hymnToRemove = null
            },
            onDismiss = { hymnToRemove = null }
        )
    }

    // Bulk clear all favorites confirmation dialog
    if (isClearAllDialogOpen) {
        ConfirmationDialog(
            title = "Clear ${activeCollection.displayName} Favorites",
            message = "Are you sure you want to remove all hymns from your ${activeCollection.displayName} favorites list? Other hymn book favorites will remain safe.",
            confirmButtonText = "Clear All",
            isDestructive = true,
            onConfirm = {
                viewModel.clearAllFavorites(activeCollection.id)
                isClearAllDialogOpen = false
            },
            onDismiss = { isClearAllDialogOpen = false }
        )
    }

    if (isLanguageSheetOpen) {
        LanguageSelectionBottomSheet(
            activeCollectionId = activeCollection.id,
            allCollections = homeUiState.allCollectionsWithUpcoming,
            onSelectCollection = { collectionId ->
                viewModel.switchCollection(collectionId)
            },
            onDismiss = { isLanguageSheetOpen = false }
        )
    }
}
