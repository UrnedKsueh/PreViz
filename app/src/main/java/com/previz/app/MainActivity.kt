package com.previz.app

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val crash = CrashLog.read(this)
        if (crash != null) {
            showCrashScreen(crash)
            return
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            PreVizApp()
        }
    }

    private fun showCrashScreen(text: String) {
        val white = android.graphics.Color.WHITE
        val root = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.BLACK)
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(40 + bars.left, 40 + bars.top, 40 + bars.right, 40 + bars.bottom)
            insets
        }
        root.addView(android.widget.TextView(this).apply {
            this.text = "PreViz crashed last time"
            textSize = 20f
            setTextColor(white)
        })
        val trace = android.widget.TextView(this).apply {
            this.text = text
            textSize = 11f
            setTextColor(0xFFCCCCCC.toInt())
            setTextIsSelectable(true)
            setPadding(0, 24, 0, 24)
        }
        root.addView(
            android.widget.ScrollView(this).apply { addView(trace) },
            android.widget.LinearLayout.LayoutParams(android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        )
        val row = android.widget.LinearLayout(this).apply { orientation = android.widget.LinearLayout.HORIZONTAL }
        val copy = android.widget.Button(this).apply {
            this.text = "Copy"
            setOnClickListener {
                val cm = getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("crash", text))
                android.widget.Toast.makeText(this@MainActivity, "Copied", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        val open = android.widget.Button(this).apply {
            this.text = "Open PreViz"
            setOnClickListener {
                CrashLog.clear(this@MainActivity)
                recreate()
            }
        }
        row.addView(copy, android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(open, android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(row)
        setContentView(root)
    }
}

@Composable
fun PreVizApp(vm: AppViewModel = viewModel()) {
    FreeOrientation()
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.autoSync() }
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
                                        onOpenPanel = { id, panel -> nav.navigate("editor/$id?panel=$panel") }
                                    )
                                }
                            }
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
