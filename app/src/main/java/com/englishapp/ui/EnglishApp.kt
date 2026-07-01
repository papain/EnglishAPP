package com.englishapp.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("speak", "说", Icons.Filled.Mic),
    Tab("today", "每日", Icons.Filled.Today),
    Tab("progress", "进步", Icons.Filled.BarChart),
    Tab("me", "我的", Icons.Filled.Person),
)

@Composable
fun EnglishApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "speak",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("speak") { SpeakScreen() }
            composable("today") { PlaceholderScreen("每日 10 分钟训练", "下个阶段接入：根据你的薄弱音/词/语法生成每天的练习。") }
            composable("progress") { PlaceholderScreen("进步", "下个阶段接入：长期总结你持续发不好的音、老念错的词、反复犯的语法错误。") }
            composable("me") { PlaceholderScreen("我的", "口音基线：美音 (General American)。离线包、TTS、隐私设置将放在这里。") }
        }
    }
}
