package com.wave.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wave.app.data.AppSettings
import com.wave.app.ui.goals.GoalsScreen
import com.wave.app.ui.home.ExpenseSheet
import com.wave.app.ui.home.HomeScreen
import com.wave.app.ui.lock.PinLockScreen
import com.wave.app.ui.onboarding.OnboardingScreen
import com.wave.app.ui.profile.ProfileSheet
import com.wave.app.ui.settings.SettingsScreen
import com.wave.app.ui.summary.SummaryScreen
import com.wave.app.ui.theme.WaveBlue
import com.wave.app.ui.welcome.WelcomeScreen

enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Ana Sayfa", Icons.Rounded.Home),
    SUMMARY("Aylık Özet", Icons.Rounded.CalendarMonth),
    GOALS("Hedefler", Icons.Rounded.Flag),
    SETTINGS("Ayarlar", Icons.Rounded.Settings)
}

@Composable
fun WaveRoot(viewModel: WaveViewModel, settings: AppSettings) {
    var showProfiles by rememberSaveable { mutableStateOf(false) }
    val openProfiles = { showProfiles = true }

    when {
        !viewModel.welcomeShown -> WelcomeScreen(
            nickname = settings.nickname,
            onNicknameSaved = viewModel::saveNickname,
            onFinished = viewModel::finishWelcome
        )
        !settings.onboardingDone -> OnboardingScreen(onFinish = viewModel::finishOnboarding)
        settings.pin != null && !viewModel.isUnlocked -> PinLockScreen(
            correctPin = settings.pin,
            onUnlocked = viewModel::unlock,
            onSwitchProfile = openProfiles
        )
        else -> MainScreen(viewModel, settings, openProfiles)
    }

    if (showProfiles) {
        val profiles by viewModel.profiles.collectAsStateWithLifecycle()
        ProfileSheet(
            profiles = profiles,
            activeId = viewModel.activeProfileId,
            onDismiss = { showProfiles = false },
            onSelect = {
                showProfiles = false
                viewModel.switchProfile(it)
            },
            onCreate = {
                showProfiles = false
                viewModel.createProfile(it)
            }
        )
    }
}

@Composable
private fun MainScreen(viewModel: WaveViewModel, settings: AppSettings, onOpenProfiles: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var showAddExpense by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == MainTab.HOME || selectedTab == MainTab.SUMMARY) {
                FloatingActionButton(
                    onClick = { showAddExpense = true },
                    containerColor = WaveBlue,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Harcama ekle")
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            MainTab.HOME -> HomeScreen(viewModel, settings.nickname.orEmpty(), onOpenProfiles, contentModifier)
            MainTab.SUMMARY -> SummaryScreen(viewModel, contentModifier)
            MainTab.GOALS -> GoalsScreen(viewModel, contentModifier)
            MainTab.SETTINGS -> SettingsScreen(viewModel, settings, onOpenProfiles, contentModifier)
        }
    }

    if (showAddExpense) {
        ExpenseSheet(
            existing = null,
            onDismiss = { showAddExpense = false },
            onSave = {
                viewModel.saveExpense(it)
                showAddExpense = false
            },
            onDelete = null
        )
    }
}
