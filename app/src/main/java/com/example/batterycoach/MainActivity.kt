package com.example.batterycoach

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.batterycoach.ui.AppDetailScreen
import com.example.batterycoach.ui.BatteryLogScreen
import com.example.batterycoach.ui.ChecklistScreen
import com.example.batterycoach.ui.CoachViewModel
import com.example.batterycoach.ui.OnboardingScreen
import com.example.batterycoach.ui.SettingsScreen
import com.example.batterycoach.ui.TodayScreen
import com.example.batterycoach.ui.theme.BatteryCoachTheme
import com.example.batterycoach.ui.theme.Kiln
import com.example.batterycoach.ui.theme.KilnType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BatteryCoachTheme {
                CoachApp(startOnboarding = !Prefs.onboarded(this))
            }
        }
    }
}

private object Route {
    const val ONBOARDING = "onboarding"
    const val TODAY = "today"
    const val LOG = "log"
    const val CHECKLIST = "checklist"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{pkg}"
    fun detail(pkg: String) = "detail/$pkg"
}

private data class Tab(val route: String, val label: String, val glyph: String)

private val tabs = listOf(
    Tab(Route.TODAY, "Today", "◐"),
    Tab(Route.LOG, "Battery log", "∿"),
    Tab(Route.CHECKLIST, "Checklist", "☑"),
    Tab(Route.SETTINGS, "Settings", "⚙"),
)

@Composable
private fun CoachApp(startOnboarding: Boolean) {
    val nav = rememberNavController()
    val vm: CoachViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Re-read usage access and checklist every time the screen comes back (e.g. from Settings).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshAll() }

    val openUsageAccess = {
        context.startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val showBar = tabs.any { it.route == current }

    Scaffold(
        containerColor = Kiln.colors.paper,
        bottomBar = {
            if (showBar) CoachBottomBar(current, onSelect = { route ->
                nav.navigate(route) {
                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            NavHost(
                navController = nav,
                startDestination = if (startOnboarding) Route.ONBOARDING else Route.TODAY,
            ) {
                composable(Route.ONBOARDING) {
                    OnboardingScreen(
                        hasUsageAccess = state.hasUsageAccess,
                        onOpenUsageAccess = openUsageAccess,
                        onFinish = {
                            Prefs.setOnboarded(context)
                            nav.navigate(Route.TODAY) { popUpTo(Route.ONBOARDING) { inclusive = true } }
                        },
                    )
                }
                composable(Route.TODAY) {
                    TodayScreen(
                        state = state,
                        onRange = vm::selectRange,
                        onOpenApp = { pkg -> nav.navigate(Route.detail(pkg)) },
                        onOpenUsageAccess = openUsageAccess,
                    )
                }
                composable(
                    Route.DETAIL,
                    arguments = listOf(navArgument("pkg") { type = NavType.StringType }),
                ) { entry ->
                    val pkg = entry.arguments?.getString("pkg")
                    AppDetailScreen(
                        app = state.apps.firstOrNull { it.packageName == pkg },
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Route.LOG) {
                    BatteryLogScreen(
                        state = state,
                        onRange = vm::selectLogRange,
                        onClear = vm::clearLog,
                    )
                }
                composable(Route.CHECKLIST) { ChecklistScreen(state) }
                composable(Route.SETTINGS) {
                    SettingsScreen(
                        samplingEnabled = state.samplingEnabled,
                        onSampling = vm::setSampling,
                        onClearLog = vm::clearLog,
                        onOpenUsageAccess = openUsageAccess,
                    )
                }
            }
        }
    }
}

@Composable
private fun CoachBottomBar(current: String?, onSelect: (String) -> Unit) {
    val k = Kiln.colors
    NavigationBar(containerColor = k.surface) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick = { onSelect(tab.route) },
                icon = { Text(tab.glyph, style = KilnType.Body, color = k.ink) },
                label = { Text(tab.label, style = KilnType.Caption) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = k.surfaceHigh,
                ),
            )
        }
    }
}
