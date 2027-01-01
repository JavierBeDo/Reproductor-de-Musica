package com.example.reproductoractualizado

import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NowPlayingTest {

    @get:Rule
    val compose = createComposeRule()

    private val song = Song(1L, "Mi canción", "Mi artista", Uri.EMPTY)
    private val events = mutableListOf<String>()

    private fun showMini(song: Song?, state: PlayerUiState = PlayerUiState()) {
        compose.setContent {
            MaterialTheme {
                MiniPlayer(
                    song = song,
                    state = state,
                    onPlayPause = { events += "playPause" },
                    onCycleMode = { events += "mode" },
                    onExpand = { events += "expand" }
                )
            }
        }
    }

    private fun showFull(song: Song?, state: PlayerUiState = PlayerUiState()) {
        compose.setContent {
            MaterialTheme {
                FullPlayer(
                    song = song,
                    state = state,
                    onCollapse = { events += "collapse" },
                    onPlayPause = { events += "playPause" },
                    onPrevious = { events += "previous" },
                    onNext = { events += "next" },
                    onCycleMode = { events += "mode" },
                    onSeek = { events += "seek" }
                )
            }
        }
    }

    private fun click(description: String) =
        compose.onNodeWithContentDescription(description).performClick()

    @Test
    fun miniPlayer_muestraLaCancionYRespondeALosToques() {
        showMini(song)

        compose.onNodeWithText("Mi canción").assertIsDisplayed()
        click("Reproducir")
        click("Reproducción normal")
        compose.onNodeWithText("Mi canción").performClick()

        compose.runOnIdle { assertEquals(listOf("playPause", "mode", "expand"), events) }
    }

    @Test
    fun miniPlayer_sinCancionMuestraElAviso() {
        showMini(null)
        compose.onNodeWithText("Nada reproduciéndose").assertIsDisplayed()
    }

    @Test
    fun miniPlayer_reflejaPausaYModoBucle() {
        showMini(song, PlayerUiState(isPlaying = true, mode = PlayMode.LOOP))
        compose.onNodeWithContentDescription("Pausar").assertIsDisplayed()
        compose.onNodeWithContentDescription("Bucle").assertIsDisplayed()
    }

    @Test
    fun fullPlayer_muestraTituloArtistaYTiempos() {
        showFull(song, PlayerUiState(positionMs = 65_000, durationMs = 185_000))

        listOf("Mi canción", "Mi artista", "01:05", "03:05").forEach {
            compose.onNodeWithText(it).assertIsDisplayed()
        }
    }

    @Test
    fun fullPlayer_cadaBotonLlamaASuAccion() {
        showFull(song, PlayerUiState(mode = PlayMode.SHUFFLE))

        listOf("Minimizar", "Aleatorio", "Anterior", "Reproducir", "Siguiente").forEach(::click)

        compose.runOnIdle {
            assertEquals(listOf("collapse", "mode", "previous", "playPause", "next"), events)
        }
    }

    @Test
    fun fullPlayer_sinCancionMuestraElAviso() {
        showFull(null)
        compose.onNodeWithText("Nada reproduciéndose").assertIsDisplayed()
        compose.onNodeWithText("Elige una canción").assertIsDisplayed()
    }
}
