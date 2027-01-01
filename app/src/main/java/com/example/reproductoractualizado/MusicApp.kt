package com.example.reproductoractualizado

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.launch
import java.text.Normalizer

private const val OPEN_PLAYER_ON_SONG_CLICK = true

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

private fun String.normalized(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .lowercase()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicApp(viewModel: PlayerViewModel = viewModel()) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val visibleSongs = remember(state.songs, query) {
        val q = query.trim().normalized()
        state.songs.withIndex().filter { (_, song) ->
            q.isEmpty() ||
                    song.title.normalized().contains(q) ||
                    song.artist.normalized().contains(q)

        }
    }

    val audioPermission = Manifest.permission.READ_MEDIA_AUDIO

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                audioPermission
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val audioPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasPermission = granted

        }

    LaunchedEffect(hasPermission) {
        if (hasPermission) viewModel.loadSongs()
        else audioPermissionLauncher.launch(audioPermission)
    }

    val scaffoldState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()
    val sheetExpanded = scaffoldState.bottomSheetState.targetValue == SheetValue.Expanded
    val currentSong = state.songs.getOrNull(state.currentIndex)
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler(enabled = sheetExpanded) {
        scope.launch { scaffoldState.bottomSheetState.partialExpand() }
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 92.dp + navBarInset,
        sheetDragHandle = null,
        sheetShadowElevation = 8.dp,
        modifier = Modifier.imePadding(),
        sheetContent = {
            Crossfade(
                targetState = sheetExpanded,
                modifier = Modifier.fillMaxHeight(),
                label = "nowPlaying"
            ) { expanded ->
                if (expanded) {
                    FullPlayer(
                        song = currentSong,
                        state = state,
                        onCollapse = {
                            scope.launch { scaffoldState.bottomSheetState.partialExpand() }
                        },
                        onPlayPause = viewModel::togglePlayPause,
                        onPrevious = viewModel::previous,
                        onNext = viewModel::next,
                        onCycleMode = viewModel::cycleMode,
                        onSeek = viewModel::seekTo
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SheetHandle()
                        MiniPlayer(
                            song = currentSong,
                            state = state,
                            onPlayPause = viewModel::togglePlayPause,
                            onCycleMode = viewModel::cycleMode,
                            onExpand = {
                                scope.launch { scaffoldState.bottomSheetState.expand() }
                            }
                        )
                    }
                }

            }
        }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            if (hasPermission && state.songs.isNotEmpty()) {
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = { focusManager.clearFocus() }
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when{
                    !hasPermission -> Message("Necesito permiso para leer tu música") {
                        Button(onClick = { audioPermissionLauncher.launch(audioPermission) }) {
                            Text(
                                "Dar permiso"
                            )
                        }
                    }

                    state.loaded && state.songs.isEmpty() -> Message("No se han encontrado canciones")

                    visibleSongs.isEmpty() && query.isNotBlank() ->
                        Message("Sin resultados para \"$query\"")
                    else -> SongList(visibleSongs, state.currentIndex) { index ->
                        focusManager.clearFocus()
                        query = ""
                        viewModel.playAt(index)
                        if(OPEN_PLAYER_ON_SONG_CLICK){
                            scope.launch { scaffoldState.bottomSheetState.expand() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Message(text: String, action: @Composable (() -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text)
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}

@Composable
private fun SongList(
    songs: List<IndexedValue<Song>>,
    currentIndex: Int,
    onSongClick: (Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(songs, key = { it.value.id }) { (index, song) ->
            val selected = index == currentIndex
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 3.dp
            ) {
                ListItem(
                    headlineContent = {
                        Text(
                            song.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    supportingContent = {
                        Text(
                            song.artist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onSongClick(index) }
                )
            }

        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Buscar canción o artista") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
}
