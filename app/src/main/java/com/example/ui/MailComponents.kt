package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContactEntity
import com.example.data.EmailEntity
import java.text.SimpleDateFormat
import java.util.*

// Helper function to get color from hex
fun colorFromHex(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color(0xFF2196F3)
    }
}

// Get initials from name
fun getInitials(name: String): String {
    if (name.isBlank()) return "?"
    val parts = name.trim().split("\\s+".toRegex())
    return if (parts.size >= 2) {
        (parts[0].take(1) + parts[1].take(1)).uppercase()
    } else {
        name.take(2).uppercase()
    }
}

// Helper for formatting timestamps
fun formatTimestamp(timestamp: Long): String {
    val date = Date(timestamp)
    val now = Calendar.getInstance()
    val emailCal = Calendar.getInstance().apply { time = date }
    
    return if (now.get(Calendar.DATE) == emailCal.get(Calendar.DATE)) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(date)
    } else if (now.get(Calendar.WEEK_OF_YEAR) == emailCal.get(Calendar.WEEK_OF_YEAR)) {
        SimpleDateFormat("E h:mm a", Locale.getDefault()).format(date)
    } else {
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(date)
    }
}

@Composable
fun EmailRow(
    email: EmailEntity,
    onEmailClick: () -> Unit,
    onStarClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("email_item_${email.id}")
            .clickable { onEmailClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (email.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Unread Blue Dot Indicator (Outlook style)
            Box(
                modifier = Modifier
                    .padding(end = 8.dp, top = 16.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (email.isRead) Color.Transparent else MaterialTheme.colorScheme.primary)
            )

            // Contact Avatar or Initials
            val avatarColor = remember(email.senderName) {
                val colors = listOf("#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5", "#2196F3", "#00BCD4", "#009688", "#4CAF50", "#FF9800")
                colorFromHex(colors[Math.abs(email.senderName.hashCode()) % colors.size])
            }
            
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getInitials(email.senderName),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = email.senderName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (email.isRead) FontWeight.Normal else FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Text(
                        text = formatTimestamp(email.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (email.isRead) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary,
                        fontWeight = if (email.isRead) FontWeight.Normal else FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = email.subject,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (email.isRead) FontWeight.Normal else FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = email.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Star and Delete Icons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = onStarClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (email.isStarred) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Star",
                        tint = if (email.isStarred) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
                
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun DrawerContent(
    accounts: List<com.example.data.AccountEntity>,
    selectedAccountEmail: String,
    selectedFolder: String,
    onAccountSelect: (String) -> Unit,
    onFolderSelect: (String) -> Unit,
    onSettingsSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = 16.dp, bottom = 16.dp)
    ) {
        // App Identity
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.MailOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Infinity Mail+",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // Accounts Header
        Text(
            text = "ACCOUNTS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        // Accounts List
        accounts.forEach { account ->
            val isSelected = account.email == selectedAccountEmail
            val color = remember { colorFromHex(account.avatarColorHex) }
            
            NavigationDrawerItem(
                label = {
                    Column {
                        Text(
                            text = account.name,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 15.sp
                        )
                        Text(
                            text = account.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                selected = isSelected,
                onClick = { onAccountSelect(account.email) },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) color else color.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getInitials(account.name),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // Folders Header
        Text(
            text = "FOLDERS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        // Folders List (Inbox, Sent, Drafts, Archive, Junk, Deleted)
        val folders = listOf(
            FolderItem("Inbox", Icons.Outlined.Inbox, Icons.Filled.Inbox),
            FolderItem("Sent", Icons.Outlined.Send, Icons.Filled.Send),
            FolderItem("Drafts", Icons.Outlined.EditNote, Icons.Filled.EditNote),
            FolderItem("Archive", Icons.Outlined.Archive, Icons.Filled.Archive),
            FolderItem("Junk", Icons.Outlined.ReportGmailerrorred, Icons.Filled.ReportGmailerrorred),
            FolderItem("Deleted", Icons.Outlined.Delete, Icons.Filled.Delete)
        )

        folders.forEach { item ->
            val isSelected = item.name.equals(selectedFolder, ignoreCase = true)
            NavigationDrawerItem(
                label = { Text(text = item.name, fontSize = 15.sp) },
                selected = isSelected,
                onClick = { onFolderSelect(item.name) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.name
                    )
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider()

        // Settings / Debug options
        NavigationDrawerItem(
            label = { Text("Settings & Accounts", fontSize = 15.sp) },
            selected = false,
            onClick = onSettingsSelect,
            icon = { Icon(imageVector = Icons.Outlined.Settings, contentDescription = "Settings") },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

data class FolderItem(
    val name: String,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
