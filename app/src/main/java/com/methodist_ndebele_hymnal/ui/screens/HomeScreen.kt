package com.methodist_ndebele_hymnal.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.methodist_ndebele_hymnal.R
import com.methodist_ndebele_hymnal.ui.components.CollectionSelectorPills
import com.methodist_ndebele_hymnal.ui.components.EmptyStateView
import com.methodist_ndebele_hymnal.ui.components.HymnListItem
import com.methodist_ndebele_hymnal.ui.components.HymnSearchBar
import com.methodist_ndebele_hymnal.ui.components.LanguageSelectionBottomSheet
import com.methodist_ndebele_hymnal.ui.components.NumericKeypadDialog
import com.methodist_ndebele_hymnal.ui.viewmodel.HymnViewModel

@Composable
fun HomeScreen(
    viewModel: HymnViewModel,
    onNavigateToHymn: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.homeUiState.collectAsStateWithLifecycle()
    var isKeypadOpen by remember { mutableStateOf(false) }
    var isLanguageSheetOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { isKeypadOpen = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("home_fab_keypad")
            ) {
                Icon(
                    imageVector = Icons.Default.Dialpad,
                    contentDescription = "Jump to hymn by number"
                )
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
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = CircleShape,
                        color = androidx.compose.ui.graphics.Color.White,
                        shadowElevation = 2.dp
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hymnal_emblem),
                            contentDescription = "Hymnal emblem",
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { isLanguageSheetOpen = true }
                    ) {
                        Text(
                            text = uiState.activeCollection.displayName.uppercase() + " HYMNAL",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${uiState.activeCollection.nativeTitle} • ${uiState.activeCollection.hymnCount} Hymns",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { isKeypadOpen = true },
                        modifier = Modifier.testTag("home_keypad_header_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dialpad,
                            contentDescription = "Jump to hymn",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Collection selector pills (Ndebele / Nambya)
                CollectionSelectorPills(
                    activeCollection = uiState.activeCollection,
                    availableCollections = uiState.availableCollections,
                    onSelectCollection = { collectionId ->
                        viewModel.switchCollection(collectionId)
                    },
                    onOpenAllLanguages = {
                        isLanguageSheetOpen = true
                    }
                )

                // Search Bar
                HymnSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                // Results count or Category label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.searchQuery.isEmpty()) {
                            "All ${uiState.activeCollection.displayName} Hymns (${uiState.activeCollection.hymnCount})"
                        } else {
                            "Search Results (${uiState.hymns.size})"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Hymn Index List
                if (uiState.hymns.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            icon = Icons.Default.SearchOff,
                            title = "No hymns found in ${uiState.activeCollection.displayName}",
                            subtitle = "Try searching with a different hymn number, title, or lyric phrase"
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("hymn_list")
                    ) {
                        items(
                            items = uiState.hymns,
                            key = { it.compositeId }
                        ) { hymn ->
                            HymnListItem(
                                hymn = hymn,
                                isFavorite = hymn.number in uiState.favoriteNumbers,
                                onClick = { onNavigateToHymn(hymn.number) }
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

    if (isKeypadOpen) {
        NumericKeypadDialog(
            maxHymnNumber = uiState.activeCollection.hymnCount,
            onDismiss = { isKeypadOpen = false },
            onNavigateToHymn = { number ->
                onNavigateToHymn(number)
            }
        )
    }

    if (isLanguageSheetOpen) {
        LanguageSelectionBottomSheet(
            activeCollectionId = uiState.activeCollection.id,
            allCollections = uiState.allCollectionsWithUpcoming,
            onSelectCollection = { collectionId ->
                viewModel.switchCollection(collectionId)
            },
            onDismiss = { isLanguageSheetOpen = false }
        )
    }
}
