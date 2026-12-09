package com.myexam.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.myexam.app.data.remote.ExamRoomListItem
import com.myexam.app.data.remote.JadwalPayload
import com.myexam.app.data.remote.SimulationRoom
import com.myexam.app.data.remote.StudentProfile
import com.myexam.app.ui.theme.BotanicalForestGreen
import com.myexam.app.ui.theme.BotanicalForestGreenTint
import com.myexam.app.ui.theme.CharcoalInk
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.MutedStone
import com.myexam.app.ui.theme.PureSurface
import com.myexam.app.ui.theme.WarmOffWhite

enum class HomeTab {
    HOME,
    SETTINGS,
    DEVELOPER
}

private data class HomeTabItem(
    val tab: HomeTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val HOME_TAB_ITEMS = listOf(
    HomeTabItem(
        tab = HomeTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    HomeTabItem(
        tab = HomeTab.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings"
    ),
    HomeTabItem(
        tab = HomeTab.DEVELOPER,
        labelRes = R.string.nav_developer,
        selectedIcon = Icons.Filled.Code,
        unselectedIcon = Icons.Outlined.Code,
        testTag = "nav_tab_developer"
    )
)

@Composable
fun HomeShellScreen(
    selectedTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit,
    schoolName: String,
    student: StudentProfile,
    healthStatus: ServerHealthStatus,
    isPinned: Boolean,
    examRooms: List<ExamRoomListItem>,
    simulations: List<SimulationRoom>,
    isLoadingRooms: Boolean,
    roomToken: String,
    isJoining: Boolean,
    errorMessage: String?,
    jadwalPayload: JadwalPayload,
    isLoadingJadwal: Boolean,
    jadwalError: String?,
    onRoomTokenChange: (String) -> Unit,
    onRefreshHealth: () -> Unit,
    onRefreshRooms: () -> Unit,
    onRefreshJadwal: () -> Unit,
    onRequestPinning: () -> Unit,
    onReleasePinning: () -> Unit,
    onJoinRoom: () -> Unit,
    onJoinSimulation: (simulationId: Int, resetSimulation: Boolean) -> Unit,
    onClearJoinError: () -> Unit,
    onConfirmLogout: () -> Unit,
    onResetSchoolConfig: () -> Unit
) {
    BackHandler(enabled = selectedTab != HomeTab.HOME) {
        onSelectTab(HomeTab.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
    ) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = PureSurface,
                    contentColor = CharcoalInk,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    HOME_TAB_ITEMS.forEach { item ->
                        val isSelected = selectedTab == item.tab
                        val label = stringResource(item.labelRes)
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { onSelectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = BotanicalForestGreen,
                                selectedTextColor = BotanicalForestGreen,
                                indicatorColor = BotanicalForestGreenTint,
                                unselectedIconColor = MutedStone,
                                unselectedTextColor = MutedStone
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
                VerticalDivider(color = HairlineBorder, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    HomeTabContent(
                        selectedTab = selectedTab,
                        schoolName = schoolName,
                        student = student,
                        healthStatus = healthStatus,
                        isPinned = isPinned,
                        examRooms = examRooms,
                        simulations = simulations,
                        isLoadingRooms = isLoadingRooms,
                        roomToken = roomToken,
                        isJoining = isJoining,
                        errorMessage = errorMessage,
                        jadwalPayload = jadwalPayload,
                        isLoadingJadwal = isLoadingJadwal,
                        jadwalError = jadwalError,
                        onRoomTokenChange = onRoomTokenChange,
                        onRefreshHealth = onRefreshHealth,
                        onRefreshRooms = onRefreshRooms,
                        onRefreshJadwal = onRefreshJadwal,
                        onRequestPinning = onRequestPinning,
                        onReleasePinning = onReleasePinning,
                        onJoinRoom = onJoinRoom,
                        onJoinSimulation = onJoinSimulation,
                        onClearJoinError = onClearJoinError,
                        onConfirmLogout = onConfirmLogout,
                        onResetSchoolConfig = onResetSchoolConfig
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = WarmOffWhite,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = PureSurface,
                            contentColor = CharcoalInk,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            HOME_TAB_ITEMS.forEach { item ->
                                val isSelected = selectedTab == item.tab
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { onSelectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BotanicalForestGreen,
                                        selectedTextColor = BotanicalForestGreen,
                                        indicatorColor = BotanicalForestGreenTint,
                                        unselectedIconColor = MutedStone,
                                        unselectedTextColor = MutedStone
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    HomeTabContent(
                        selectedTab = selectedTab,
                        schoolName = schoolName,
                        student = student,
                        healthStatus = healthStatus,
                        isPinned = isPinned,
                        examRooms = examRooms,
                        simulations = simulations,
                        isLoadingRooms = isLoadingRooms,
                        roomToken = roomToken,
                        isJoining = isJoining,
                        errorMessage = errorMessage,
                        jadwalPayload = jadwalPayload,
                        isLoadingJadwal = isLoadingJadwal,
                        jadwalError = jadwalError,
                        onRoomTokenChange = onRoomTokenChange,
                        onRefreshHealth = onRefreshHealth,
                        onRefreshRooms = onRefreshRooms,
                        onRefreshJadwal = onRefreshJadwal,
                        onRequestPinning = onRequestPinning,
                        onReleasePinning = onReleasePinning,
                        onJoinRoom = onJoinRoom,
                        onJoinSimulation = onJoinSimulation,
                        onClearJoinError = onClearJoinError,
                        onConfirmLogout = onConfirmLogout,
                        onResetSchoolConfig = onResetSchoolConfig
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTabContent(
    selectedTab: HomeTab,
    schoolName: String,
    student: StudentProfile,
    healthStatus: ServerHealthStatus,
    isPinned: Boolean,
    examRooms: List<ExamRoomListItem>,
    simulations: List<SimulationRoom>,
    isLoadingRooms: Boolean,
    roomToken: String,
    isJoining: Boolean,
    errorMessage: String?,
    jadwalPayload: JadwalPayload,
    isLoadingJadwal: Boolean,
    jadwalError: String?,
    onRoomTokenChange: (String) -> Unit,
    onRefreshHealth: () -> Unit,
    onRefreshRooms: () -> Unit,
    onRefreshJadwal: () -> Unit,
    onRequestPinning: () -> Unit,
    onReleasePinning: () -> Unit,
    onJoinRoom: () -> Unit,
    onJoinSimulation: (simulationId: Int, resetSimulation: Boolean) -> Unit,
    onClearJoinError: () -> Unit,
    onConfirmLogout: () -> Unit,
    onResetSchoolConfig: () -> Unit
) {
    when (selectedTab) {
        HomeTab.HOME -> {
            HomeJoinRoomScreen(
                schoolName = schoolName,
                student = student,
                healthStatus = healthStatus,
                isPinned = isPinned,
                examRooms = examRooms,
                simulations = simulations,
                isLoadingRooms = isLoadingRooms,
                roomToken = roomToken,
                isJoining = isJoining,
                errorMessage = errorMessage,
                jadwalPayload = jadwalPayload,
                isLoadingJadwal = isLoadingJadwal,
                jadwalError = jadwalError,
                onRoomTokenChange = onRoomTokenChange,
                onRefreshHealth = onRefreshHealth,
                onRefreshRooms = onRefreshRooms,
                onRefreshJadwal = onRefreshJadwal,
                onRequestPinning = onRequestPinning,
                onJoinRoom = onJoinRoom,
                onJoinSimulation = onJoinSimulation,
                onClearJoinError = onClearJoinError,
                onConfirmLogout = onConfirmLogout,
                applySafeDrawingInsets = false
            )
        }

        HomeTab.SETTINGS -> {
            SettingsScreen(
                student = student,
                schoolName = schoolName,
                isPinned = isPinned,
                onRequestPinning = onRequestPinning,
                onReleasePinning = onReleasePinning,
                onLogout = onConfirmLogout,
                onResetSchoolConfig = onResetSchoolConfig
            )
        }

        HomeTab.DEVELOPER -> {
            DeveloperScreen()
        }
    }
}
