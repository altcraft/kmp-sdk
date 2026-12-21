package com.altcraft.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altcraft.example.resources.*
import com.altcraft.kmp.inapp.InApp
import org.jetbrains.compose.resources.DrawableResource

private data class Tab(
    val label: String,
    val icon: DrawableResource
)

private val tabs = listOf(
    Tab("Home", Res.drawable.ic_menu_home),
    Tab("Example", Res.drawable.ic_menu_example),
    Tab("Logs", Res.drawable.ic_menu_log),
    Tab("InApp", Res.drawable.ic_in_app),
    Tab("Config", Res.drawable.ic_menu_config)
)

@Composable
fun App(platformContext: Any? = null) {
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        AppState.loadSettings()
        if (AppState.apiUrl.isNotBlank() && !AppState.initialized && !AppState.initializing) {
            AppState.initialize(platformContext)
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 0) {
            InApp.setScreen("home")
        } else if (selectedTab == 3) {
            InApp.setScreen("inapp")
        }
    }

    MaterialTheme {
        Scaffold(
            containerColor = Color.White,
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Top + WindowInsetsSides.Horizontal
            ),
            bottomBar = {
                AppBottomBar(
                    selectedTab = selectedTab,
                    onSelect = { index ->
                        selectedTab = index
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(platformContext)
                    1 -> ExampleScreen()
                    2 -> LogsScreen()
                    3 -> InAppScreen()
                    else -> ConfigScreen(platformContext)
                }
            }
        }
    }
}

@Composable
private fun AppBottomBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            tabs.forEachIndexed { index, tab ->
                Column(
                    modifier = Modifier
                        .clickable { onSelect(index) }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AssetImage(
                        resource = tab.icon,
                        modifier = Modifier.size(23.dp)
                    )
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}
