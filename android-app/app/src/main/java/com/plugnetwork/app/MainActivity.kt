package com.plugnetwork.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) { App() }
        }
    }

    @Composable private fun App(vm: AppViewModel = viewModel()) {
        LaunchedEffect(vm.secureScreen) {
            if (vm.secureScreen) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        val nav = rememberNavController()
        val contacts by vm.contacts.collectAsState(emptyList())
        Scaffold(bottomBar = {
            NavigationBar {
                val current = nav.currentBackStackEntryAsState().value?.destination?.route
                listOf("contacts" to "👤", "qr" to "🔳", "network" to "📶", "settings" to "⚙️").forEach { (route, icon) ->
                    NavigationBarItem(
                        selected = current == route,
                        onClick = { nav.navigate(route) { popUpTo("contacts"); launchSingleTop = true } },
                        icon = { Text(icon) },
                        label = { Text(route.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }) { pad ->
            NavHost(nav, "contacts", Modifier.padding(pad).consumeWindowInsets(pad).imePadding().padding(16.dp)) {
                composable("contacts") { ContactsScreen(vm, contacts) { nav.navigate(it) } }
                composable("qr") { QrScreen(vm) }
                composable("network") { NetworkScreen() }
                composable("settings") { SettingsScreen(vm) }
                composable("chat/{id}") { e ->
                    contacts.find { it.id == e.arguments?.getString("id") }?.let { ChatScreen(vm, it) }
                }
                composable("call/{id}") { e ->
                    contacts.find { it.id == e.arguments?.getString("id") }?.let { CallScreen(it) }
                }
            }
        }
    }
}
