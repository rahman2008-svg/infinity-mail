package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmailEntity
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    viewModel: MainViewModel,
    onMenuClick: () -> Unit,
    onComposeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emails by viewModel.filteredEmails.collectAsState()
    val activeEmail by viewModel.activeEmail.collectAsState()
    val selectedFolder by viewModel.selectedFolder.collectAsState()
    val isFocusedInbox by viewModel.isFocusedInbox.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showAiSummaryDialog by remember { mutableStateOf(false) }
    var aiSummaryText by remember { mutableStateOf("") }
    var summaryLoading by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Outlook Search/Title Top Bar
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 2.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Geometric Balance Brand Initials Avatar
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { onMenuClick() }
                                .testTag("menu_avatar_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "IM",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        // Search bar
                        TextField(
                            value = searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            placeholder = { Text("Search mail, folders, people...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                disabledContainerColor = MaterialTheme.colorScheme.surface,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .testTag("inbox_search_input"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Infinity AI Assistant Quick Access Icon
                        IconButton(
                            onClick = {
                                viewModel.askAI("What are my key tasks for today based on my emails?")
                                showAiSummaryDialog = true
                            },
                            modifier = Modifier.testTag("ai_assistant_icon")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Infinity AI Assistant",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Folder title or Focused/Other tab switches
                    if (selectedFolder.equals("Inbox", ignoreCase = true)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TabRow(
                                selectedTabIndex = if (isFocusedInbox) 0 else 1,
                                modifier = Modifier
                                    .width(260.dp)
                                    .height(38.dp),
                                divider = {},
                                indicator = { tabPositions ->
                                    TabRowDefaults.SecondaryIndicator(
                                        Modifier
                                            .tabIndicatorOffset(tabPositions[if (isFocusedInbox) 0 else 1])
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
                                        height = 4.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            ) {
                                Tab(
                                    selected = isFocusedInbox,
                                    onClick = { viewModel.setFocusedInbox(true) },
                                    text = { Text("Focused", fontWeight = FontWeight.Bold) }
                                )
                                Tab(
                                    selected = !isFocusedInbox,
                                    onClick = { viewModel.setFocusedInbox(false) },
                                    text = { Text("Other", fontWeight = FontWeight.Bold) }
                                )
                            }
                        }
                    } else {
                        // Display clean folder name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (selectedFolder) {
                                    "Sent" -> Icons.Filled.Send
                                    "Drafts" -> Icons.Filled.EditNote
                                    "Archive" -> Icons.Filled.Archive
                                    "Junk" -> Icons.Filled.ReportGmailerrorred
                                    "Deleted" -> Icons.Filled.Delete
                                    else -> Icons.Filled.Folder
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = selectedFolder,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${emails.size} items",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            // Emails List
            if (emails.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MarkEmailRead,
                            contentDescription = "No Mail",
                            modifier = Modifier.size(72.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Inbox Zero",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your inbox is pristine. Use Infinity AI to draft new messages or plan your schedules.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 4.dp)
                ) {
                    items(emails, key = { it.id }) { email ->
                        EmailRow(
                            email = email,
                            onEmailClick = { viewModel.selectEmail(email) },
                            onStarClick = { viewModel.toggleEmailStarred(email.id) },
                            onDeleteClick = { viewModel.deleteEmail(email.id) }
                        )
                    }
                }
            }
        }

        // FAB to Compose New Mail
        FloatingActionButton(
            onClick = onComposeClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("compose_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Filled.Edit, contentDescription = "Compose")
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Mail", fontWeight = FontWeight.Bold)
            }
        }

        // Full Email Details Overlay Panel (Outlook Details)
        AnimatedVisibility(
            visible = activeEmail != null,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(250)) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(250)) + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            activeEmail?.let { email ->
                EmailDetailPanel(
                    email = email,
                    viewModel = viewModel,
                    onBackClick = { viewModel.selectEmail(null) }
                )
            }
        }

        // AI Assistant Dialog overlay
        if (showAiSummaryDialog) {
            AlertDialog(
                onDismissRequest = {
                    showAiSummaryDialog = false
                    viewModel.clearAiResponse()
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Infinity AI Copilot", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    val aiResult by viewModel.aiResponse.collectAsState()
                    val isAiLoading by viewModel.isAiLoading.collectAsState()
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (isAiLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        Text(
                            text = aiResult,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAiSummaryDialog = false }) {
                        Text("Awesome")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailDetailPanel(
    email: EmailEntity,
    viewModel: MainViewModel,
    onBackClick: () -> Unit
) {
    var aiSummary by remember { mutableStateOf("") }
    var showAiReplyDraft by remember { mutableStateOf("") }
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Email Thread", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleEmailStarred(email.id) }) {
                        Icon(
                            imageVector = if (email.isStarred) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Star",
                            tint = if (email.isStarred) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { viewModel.deleteEmail(email.id) }) {
                        Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Delete")
                    }
                    IconButton(onClick = { viewModel.moveEmailToFolder(email.id, "Archive") }) {
                        Icon(imageVector = Icons.Outlined.Archive, contentDescription = "Archive")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header: Subject Line
            Text(
                text = email.subject,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Sender Card Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avatarColor = remember(email.senderName) {
                    val colors = listOf("#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5", "#2196F3", "#00BCD4", "#009688", "#4CAF50", "#FF9800")
                    colorFromHex(colors[Math.abs(email.senderName.hashCode()) % colors.size])
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getInitials(email.senderName),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = email.senderName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "To: ${email.recipientEmail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = formatTimestamp(email.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(bottom = 16.dp))

            // AI Co-pilot Box inside email detail (Outlook summary feature!)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "AI",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Infinity AI assistant",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isAiLoading && aiSummary.isEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                    } else if (aiSummary.isNotEmpty()) {
                        Text(
                            text = aiSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 12.dp),
                            lineHeight = 20.sp
                        )
                        TextButton(
                            onClick = { aiSummary = "" },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Clear Summary")
                        }
                    } else {
                        Text(
                            text = "Need a quick digest? Let Gemini analyze and summarize this email thread instantly.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                viewModel.summarizeEmail(email.id) { summary ->
                                    aiSummary = summary
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("ai_summarize_button")
                        ) {
                            Text("Summarize Thread")
                        }
                    }
                }
            }

            // Email Body Content
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                color = Color.Transparent
            ) {
                Text(
                    text = email.body,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 24.sp
                )
            }

            HorizontalDivider(modifier = Modifier.padding(bottom = 16.dp))

            // AI Reply Assistant (Outlook Intelligent Reply Suggestion!)
            Text(
                text = "Smart Quick Replies",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val replies = listOf("Decline politely", "Accept & Sync", "Thank Sender")
                replies.forEach { tone ->
                    OutlinedButton(
                        onClick = {
                            viewModel.generateEmailReply(email.id, tone) { reply ->
                                showAiReplyDraft = reply
                            }
                        },
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(tone)
                    }
                }
            }

            if (isAiLoading && showAiReplyDraft.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }

            // Interactive AI Generated Reply Box
            AnimatedVisibility(visible = showAiReplyDraft.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("AI Suggested Response", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showAiReplyDraft = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = showAiReplyDraft,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = {
                                    // Set reply text to clipboard or directly compose
                                    viewModel.composeEmail(
                                        to = email.senderEmail,
                                        subject = "Re: ${email.subject}",
                                        body = showAiReplyDraft
                                    )
                                    showAiReplyDraft = ""
                                    onBackClick() // close panel after sending
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Send Reply")
                            }
                        }
                    }
                }
            }
        }
    }
}
