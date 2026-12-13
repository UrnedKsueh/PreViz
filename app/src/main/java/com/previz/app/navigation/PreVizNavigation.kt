package com.previz.app.navigation

import com.previz.app.screens.ProfilePage
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.previz.app.screens.AnimaticScreen
import com.previz.app.screens.AppViewModel
import com.previz.app.screens.EditorScreen
import com.previz.app.screens.ExportScreen
import com.previz.app.screens.components.FreeOrientation
import com.previz.app.screens.HomeScreen
import com.previz.app.ui.theme.LocalPalette
import com.previz.app.ui.theme.LocalStore
import com.previz.app.ui.theme.ModeAccent
import com.previz.app.ui.theme.PreVizTheme
import com.previz.app.screens.StructureScreen
import com.previz.app.datasource.ThemeMode

@Composable
fun PreVizApp(vm: AppViewModel = viewModel()) {
    FreeOrientation()
    // sync when the app comes to the front and again when it is left
    val owner = androidx.compose.ui.platform.LocalContext.current as? androidx.lifecycle.LifecycleOwner
    androidx.compose.runtime.DisposableEffect(owner) {
        val watcher = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START || event == androidx.lifecycle.Lifecycle.Event.ON_STOP) vm.requestSync()
        }
        owner?.lifecycle?.addObserver(watcher)
        onDispose { owner?.lifecycle?.removeObserver(watcher) }
    }
    com.previz.app.screens.IntroOverlay(vm)
    val nav = rememberNavController()
    val mode by vm.themeMode.collectAsState()
    // every accent in the app follows the mode that is switched on
    val appModeNow by vm.appMode.collectAsState()
    ModeAccent.current = appModeNow.accent
    val systemDark = isSystemInDarkTheme()
    val homeDark = when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    // The canvas, timeline and export screens stay dark; the theme choice styles Home and its sheets.
    PreVizTheme(dark = true) {
        CompositionLocalProvider(LocalStore provides vm.store) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                NavHost(navController = nav, startDestination = "home") {
                    composable("home") {
                        PreVizTheme(dark = homeDark) {
                            Surface(Modifier.fillMaxSize(), color = LocalPalette.current.bg) {
                                androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
                                    HomeScreen(
                                        vm = vm,
                                        onOpenProject = { nav.navigate("editor/$it?panel=") },
                                        onOpenPanel = { id, panel -> nav.navigate("editor/$id?panel=$panel") },
                                        onProfile = { nav.navigate("profile") }
                                    )
                                }
                            }
                        }
                    }
                    composable("profile") {
                        PreVizTheme(dark = homeDark) {
                            ProfilePage(vm, onBack = { nav.popBackStack() }, onOpenProject = { nav.navigate("editor/$it?panel=") })
                        }
                    }
                    composable(
                        route = "editor/{projectId}?panel={panel}",
                        arguments = listOf(navArgument("panel") { type = NavType.StringType; defaultValue = "" })
                    ) { entry ->
                        val id = entry.arguments?.getString("projectId") ?: ""
                        EditorScreen(
                            projectId = id,
                            initialPanel = entry.arguments?.getString("panel") ?: "",
                            vm = vm,
                            onHome = { nav.popBackStack("home", false) },
                            onExport = { nav.navigate("export/$id") },
                            onAnimatic = { loop -> nav.navigate("animatic/$id?loop=$loop") },
                            onStructure = { nav.navigate("structure/$id") }
                        )
                    }
                    composable("structure/{projectId}") { entry ->
                        val id = entry.arguments?.getString("projectId") ?: ""
                        StructureScreen(
                            projectId = id,
                            vm = vm,
                            onBack = { nav.popBackStack() },
                            onOpenPanel = { panel ->
                                nav.popBackStack()
                                nav.navigate("editor/$id?panel=$panel")
                            }
                        )
                    }
                    composable(
                        "animatic/{projectId}?loop={loop}",
                        arguments = listOf(navArgument("loop") { type = NavType.BoolType; defaultValue = false })
                    ) { entry ->
                        AnimaticScreen(
                            entry.arguments?.getString("projectId") ?: "", vm,
                            startLoop = entry.arguments?.getBoolean("loop") ?: false
                        ) { nav.popBackStack() }
                    }
                    composable("export/{projectId}") { entry ->
                        ExportScreen(entry.arguments?.getString("projectId") ?: "", vm) { nav.popBackStack() }
                    }
                }
            }
        }
    }
}
