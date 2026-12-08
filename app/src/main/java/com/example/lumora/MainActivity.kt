package com.example.lumora

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lumora.core.camera.CameraManager
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.ui.camera.CameraScreen
import com.example.lumora.ui.camera.CameraViewModel
import com.example.lumora.ui.editor.EditorScreen
import com.example.lumora.ui.editor.EditorViewModel
import com.example.lumora.ui.filmroll.FilmRollScreen
import com.example.lumora.ui.filmroll.FilmRollViewModel
import com.example.lumora.ui.filters.FilterLibraryScreen
import com.example.lumora.ui.filters.FilterLibraryViewModel
import com.example.lumora.ui.gallery.GalleryScreen
import com.example.lumora.ui.gallery.GalleryViewModel
import com.example.lumora.ui.navigation.AppViewModel
import com.example.lumora.ui.navigation.LumoraBottomNavigation
import com.example.lumora.ui.navigation.Screen
import com.example.lumora.ui.profile.ProfileScreen
import com.example.lumora.ui.profile.ProfileViewModel
import com.example.lumora.ui.theme.LumoraDarkBg
import com.example.lumora.ui.theme.LumoraGold
import com.example.lumora.ui.theme.LumoraSurface
import com.example.lumora.ui.theme.LumoraTextLight
import com.example.lumora.ui.theme.LumoraTextMuted
import com.example.lumora.ui.theme.LumoraTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var cameraManager: CameraManager

    @Inject
    lateinit var filterEngine: FilterEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LumoraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LumoraMainApp(
                        cameraManager = cameraManager,
                        filterEngine = filterEngine
                    )
                }
            }
        }
    }
}

@Composable
fun LumoraMainApp(
    cameraManager: CameraManager,
    filterEngine: FilterEngine,
    appViewModel: AppViewModel = hiltViewModel(),
    cameraViewModel: CameraViewModel = hiltViewModel(),
    filterLibraryViewModel: FilterLibraryViewModel = hiltViewModel(),
    filmRollViewModel: FilmRollViewModel = hiltViewModel(),
    galleryViewModel: GalleryViewModel = hiltViewModel(),
    editorViewModel: EditorViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val navState by appViewModel.navState.collectAsState()
    val context = LocalContext.current

    // Request necessary permissions on app launch
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        if (!cameraGranted) {
            Toast.makeText(context, "Camera permission needed to capture photos", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val needed = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    // Handle incoming cross-screen filter selection for Camera
    LaunchedEffect(navState.activeFilterForCamera) {
        navState.activeFilterForCamera?.let { filter ->
            cameraViewModel.selectFilter(filter)
            appViewModel.clearActiveFilterForCamera()
        }
    }

    // Handle incoming cross-screen filter selection for Editor
    LaunchedEffect(navState.activeFilterForEditor) {
        navState.activeFilterForEditor?.let { filter ->
            editorViewModel.selectFilter(filter.id)
            appViewModel.clearActiveFilterForEditor()
        }
    }

    Scaffold(
        bottomBar = {
            val currentScreen = navState.currentScreen
            if (currentScreen.isBottomNavTab || currentScreen == Screen.FilmRoll) {
                LumoraBottomNavigation(
                    currentScreen = currentScreen,
                    onScreenSelected = { screen -> appViewModel.navigateTo(screen) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (navState.currentScreen) {
                Screen.Camera -> {
                    CameraScreen(
                        viewModel = cameraViewModel,
                        cameraManager = cameraManager,
                        filterEngine = filterEngine,
                        onNavigateToGallery = { appViewModel.navigateTo(Screen.Gallery) },
                        onNavigateToSettings = { appViewModel.navigateTo(Screen.Profile) },
                        onPhotoCapturedNav = { path ->
                            appViewModel.openInEditor(path)
                        },
                        onNavigateToFilmRoll = { appViewModel.navigateTo(Screen.FilmRoll) }
                    )
                }
                Screen.Filters -> {
                    FilterLibraryScreen(
                        viewModel = filterLibraryViewModel,
                        onUseInCamera = { filter ->
                            appViewModel.useFilterInCamera(filter)
                        },
                        onApplyInEditor = { filter ->
                            appViewModel.applyFilterInEditor(filter)
                        }
                    )
                }
                Screen.FilmRoll -> {
                    FilmRollScreen(
                        viewModel = filmRollViewModel,
                        onOpenInEditor = { imageUri, document ->
                            appViewModel.openInEditor(imageUri, document)
                        }
                    )
                }
                Screen.Gallery -> {
                    GalleryScreen(
                        viewModel = galleryViewModel,
                        onOpenInEditor = { imageUri, document ->
                            appViewModel.openInEditor(imageUri, document)
                        }
                    )
                }
                Screen.Editor -> {
                    val activeUri = navState.activeImageUri
                    if (activeUri.isNullOrBlank()) {
                        EditorEmptyPlaceholderScreen(
                            onOpenGallery = { appViewModel.navigateTo(Screen.Gallery) },
                            onImageSelected = { uriStr ->
                                appViewModel.openInEditor(uriStr)
                            }
                        )
                    } else {
                        EditorScreen(
                            viewModel = editorViewModel,
                            imagePath = activeUri,
                            projectId = navState.activeEditDocument?.id,
                            onNavigateBack = { appViewModel.navigateTo(Screen.Gallery) }
                        )
                    }
                }
                Screen.Profile -> {
                    ProfileScreen(
                        viewModel = profileViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun EditorEmptyPlaceholderScreen(
    onOpenGallery: () -> Unit,
    onImageSelected: (String) -> Unit
) {
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { onImageSelected(it.toString()) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LumoraDarkBg)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = LumoraGold,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "LUMORA Editor Studio",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = LumoraTextLight
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Select a photo from your gallery or import an image to start editing with film borders, date stamps, and color presets.",
                fontSize = 13.sp,
                color = LumoraTextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onOpenGallery,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraGold, contentColor = LumoraDarkBg),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Open Gallery", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        pickerLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraSurface, contentColor = LumoraTextLight),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Import Photo", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
