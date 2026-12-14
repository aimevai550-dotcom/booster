package com.example.booster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.booster.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            BoosterTheme {
                Box(Modifier.fillMaxSize()) {
                    BoosterApp()
                    Scanlines()
                }
            }
        }
    }
}

@Composable
fun BoosterApp() {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("⚡" to "BOOST", "☢" to "PURGE", "▦" to "APPS", "⚙" to "TOOLS")

    Scaffold(
        containerColor = Neon.Bg,
        bottomBar = {
            NavigationBar(containerColor = Neon.Panel) {
                tabs.forEachIndexed { i, (icon, label) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Text(icon) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Neon.Cyan,
                            selectedTextColor = Neon.Cyan,
                            unselectedIconColor = Neon.Dim,
                            unselectedTextColor = Neon.Dim,
                            indicatorColor = Neon.Cyan.copy(alpha = 0.18f),
                        ),
                    )
                }
            }
        }
    ) { padding ->
        val m = Modifier.padding(padding)
        when (tab) {
            0 -> DashboardScreen(m)
            1 -> CleanerScreen(m)
            2 -> AppsScreen(m)
            else -> ToolsScreen(m)
        }
    }
}
