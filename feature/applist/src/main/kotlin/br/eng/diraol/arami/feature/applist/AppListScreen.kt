package br.eng.diraol.arami.feature.applist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.model.AppListDisplayMode
import br.eng.diraol.arami.core.ui.components.AlphabetSidebar
import br.eng.diraol.arami.core.ui.components.AppIcon
import kotlinx.coroutines.launch

@Composable
fun AppListScreen(
    onBack: () -> Unit = {},
    onOpenPrivateSpace: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AppListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is AppListUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading...", color = Color.White)
            }
        }
        is AppListUiState.Success -> {
            AppListContent(
                state = state,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onAppClicked = viewModel::onAppClicked,
                onHideApp = viewModel::onHideApp,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun AppListContent(
    state: AppListUiState.Success,
    onSearchQueryChanged: (String) -> Unit,
    onAppClicked: (AppInfo) -> Unit,
    onHideApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Build letter-to-index mapping for alphabet sidebar
    val letterIndexMap by remember(state.apps) {
        derivedStateOf {
            val map = mutableMapOf<Char, Int>()
            state.apps.forEachIndexed { index, app ->
                val firstChar = app.label.firstOrNull()?.uppercaseChar() ?: '#'
                val letter = if (firstChar in 'A'..'Z') firstChar else '#'
                if (letter !in map) {
                    map[letter] = index
                }
            }
            map
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
            .systemBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search bar
            AppSearchBar(
                query = state.searchQuery,
                onQueryChanged = onSearchQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )

            // App list
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 36.dp), // room for alphabet sidebar
                ) {
                    items(
                        items = state.apps,
                        key = { "${it.packageName}:${it.activityName}" },
                    ) { app ->
                        AppListItem(
                            app = app,
                            displayMode = state.displayMode,
                            isMonochrome = state.isMonochromeEnabled,
                            onClick = { onAppClicked(app) },
                            onHide = { onHideApp(app) },
                        )
                    }
                }

                // Alphabet sidebar on the right
                if (state.searchQuery.isBlank()) {
                    AlphabetSidebar(
                        availableLetters = letterIndexMap.keys,
                        onLetterSelected = { letter ->
                            val index = letterIndexMap[letter] ?: return@AlphabetSidebar
                            coroutineScope.launch {
                                listState.animateScrollToItem(index)
                            }
                        },
                        textColor = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.CenterEnd),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChanged,
            singleLine = true,
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        fontSize = 16.sp,
                    )
                }
                innerTextField()
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppListItem(
    app: AppInfo,
    displayMode: AppListDisplayMode,
    isMonochrome: Boolean,
    onClick: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { showMenu = true },
                )
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (displayMode == AppListDisplayMode.ICON_AND_TEXT) {
                AppIcon(
                    packageName = app.packageName,
                    userHandle = app.userHandle,
                    isGrayscale = isMonochrome,
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
        ) {
            DropdownMenuItem(
                text = { Text("Hide") },
                onClick = {
                    showMenu = false
                    onHide()
                },
            )
        }
    }
}
