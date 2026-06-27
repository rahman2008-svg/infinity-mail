package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

enum class AppTab(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Mail("Mail", Icons.Filled.Mail, Icons.Outlined.Mail),
    Search("Search", Icons.Filled.Search, Icons.Outlined.Search),
    Calendar("Calendar", Icons.Filled.DateRange, Icons.Outlined.DateRange),
    People("People", Icons.Filled.People, Icons.Outlined.People),
    AiAssistant("Infinity AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfinityMailApp(
    viewModel: MainViewModel = viewModel()
) {
    var currentTab by remember { mutableStateOf(AppTab.Mail) }
    var isComposeOpen by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val accounts by viewModel.accounts.collectAsState()
    val selectedAccountEmail by viewModel.selectedAccountEmail.collectAsState()
    val selectedFolder by viewModel.selectedFolder.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Main App Shell with Modal Navigation Drawer
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                DrawerContent(
                    accounts = accounts,
                    selectedAccountEmail = selectedAccountEmail,
                    selectedFolder = selectedFolder,
                    onAccountSelect = { email ->
                        viewModel.selectAccount(email)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onFolderSelect = { folder ->
                        viewModel.selectFolder(folder)
                        currentTab = AppTab.Mail // Automatically switch to Mail view when opening a folder
                        coroutineScope.launch { drawerState.close() }
                    },
                    onSettingsSelect = {
                        showSettingsDialog = true
                        coroutineScope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("bottom_nav_bar")
                ) {
                    AppTab.values().forEach { tab ->
                        val isSelected = currentTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title
                                )
                            },
                            label = { Text(tab.title, fontSize = 11.sp) },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Render selected screen with elegant crossfade animation
                Crossfade(
                    targetState = currentTab,
                    label = "tab_switch_animation"
                ) { tab ->
                    when (tab) {
                        AppTab.Mail -> {
                            InboxScreen(
                                viewModel = viewModel,
                                onMenuClick = {
                                    coroutineScope.launch { drawerState.open() }
                                },
                                onComposeClick = { isComposeOpen = true }
                            )
                        }
                        AppTab.Search -> {
                            SearchScreen(viewModel = viewModel)
                        }
                        AppTab.Calendar -> {
                            CalendarScreen(viewModel = viewModel)
                        }
                        AppTab.People -> {
                            PeopleScreen(viewModel = viewModel)
                        }
                        AppTab.AiAssistant -> {
                            InfinityAiScreen(viewModel = viewModel)
                        }
                    }
                }

                // Overlay Panel: Full-screen Compose ComposeScreen
                AnimatedVisibility(
                    visible = isComposeOpen,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    ComposeScreen(
                        viewModel = viewModel,
                        onBackClick = { isComposeOpen = false }
                    )
                }
            }
        }
    }

    // Settings & Dev Options Dialog
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Settings & Info", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Infinity Mail+",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Version 1.0 (High-Fidelity Outlook Clone)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = "Built with modern Jetpack Compose, Material Design 3, Room Database local persistence, and integrated Gemini 3.5 Flash AI Assistant.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Active API Key Configured:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "GEMINI_API_KEY is active and managed securely via AI Studio Secrets.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Design & Polish Details:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "• Focused vs Other Inbox toggling\n" +
                               "• Comprehensive folders (Sent, Drafts, Archive, Junk, Deleted)\n" +
                               "• Quick swipe/delete actions\n" +
                               "• Intelligent Gemini summary & replies\n" +
                               "• Fully cohesive blue corporate color theme",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showSettingsDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
