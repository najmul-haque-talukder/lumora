package com.example.lumora.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ScreenTest {

    @Test
    fun bottomNavItems_areNotNullAndInitialized() {
        val items = Screen.bottomNavItems
        assertEquals(5, items.size)
        items.forEach { screen ->
            assertNotNull(screen)
            assertNotNull(screen.route)
            assertNotNull(screen.title)
            assertNotNull(screen.icon)
        }
        assertEquals(Screen.Camera, items[0])
        assertEquals(Screen.Filters, items[1])
        assertEquals(Screen.Gallery, items[2])
        assertEquals(Screen.Editor, items[3])
        assertEquals(Screen.Profile, items[4])
    }
}
