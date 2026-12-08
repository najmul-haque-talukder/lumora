package com.example.lumora.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraRoll
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val isBottomNavTab: Boolean = true,
) {
    object Camera : Screen("camera", "Camera", Icons.Outlined.PhotoCamera)
    object Filters : Screen("filters", "Filters", Icons.Outlined.AutoAwesome)
    object Gallery : Screen("gallery", "Gallery", Icons.Outlined.Collections)
    object Editor : Screen("editor", "Editor", Icons.Outlined.Tune)
    object Profile : Screen("profile", "Profile", Icons.Outlined.Person)
    object FilmRoll : Screen("film_roll", "Film Roll", Icons.Outlined.CameraRoll, isBottomNavTab = false)

    companion object {
        val bottomNavItems: List<Screen> get() = listOf(Camera, Filters, Gallery, Editor, Profile)
    }
}
