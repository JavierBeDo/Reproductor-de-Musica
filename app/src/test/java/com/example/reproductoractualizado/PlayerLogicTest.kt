package com.example.reproductoractualizado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerLogicTest {

    @Test
    fun `formatTime muestra minutos y segundos con dos cifras`() {
        assertEquals("00:00", formatTime(0))
        assertEquals("00:00", formatTime(999))
        assertEquals("00:59", formatTime(59_999))
        assertEquals("03:05", formatTime(185_000))
    }

    @Test
    fun `formatTime sigue contando minutos pasada la hora`() {
        assertEquals("61:01", formatTime(3_661_000))
    }

    @Test
    fun `la busqueda vacia o en blanco encuentra todo`() {
        assertTrue(matchesSearch("", "Canción", "Artista"))
        assertTrue(matchesSearch("   ", "Canción", "Artista"))
    }

    @Test
    fun `la busqueda encuentra por titulo y por artista`() {
        assertTrue(matchesSearch("noche", "La noche", "Ana"))
        assertTrue(matchesSearch("ana", "La noche", "Ana"))
        assertFalse(matchesSearch("día", "La noche", "Ana"))
    }

    @Test
    fun `la busqueda ignora tildes mayusculas y espacios en los extremos`() {
        assertTrue(matchesSearch("CANCION", "Canción", "Ana"))
        assertTrue(matchesSearch("canción", "CANCION", "Ana"))
        assertTrue(matchesSearch("  Beyonce ", "Halo", "Beyoncé"))
    }

    @Test
    fun `el modo pasa de normal a bucle a aleatorio y vuelve a normal`() {
        assertEquals(PlayMode.LOOP, PlayMode.NORMAL.next())
        assertEquals(PlayMode.SHUFFLE, PlayMode.LOOP.next())
        assertEquals(PlayMode.NORMAL, PlayMode.SHUFFLE.next())
    }

    @Test
    fun `siguiente avanza y vuelve al principio tras la ultima`() {
        assertEquals(1, nextIndex(current = 0, count = 3))
        assertEquals(0, nextIndex(current = 2, count = 3))
        assertEquals(0, nextIndex(current = 0, count = 1))
    }

    @Test
    fun `anterior retrocede y salta a la ultima desde la primera`() {
        assertEquals(1, previousIndex(current = 2, count = 3))
        assertEquals(2, previousIndex(current = 0, count = 3))
        assertEquals(0, previousIndex(current = 0, count = 1))
    }

    @Test
    fun `sin cancion elegida siguiente va a la primera y anterior a la ultima`() {
        assertEquals(0, nextIndex(current = -1, count = 3))
        assertEquals(2, previousIndex(current = -1, count = 3))
    }
}
