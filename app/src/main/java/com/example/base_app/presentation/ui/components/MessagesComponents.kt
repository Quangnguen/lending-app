package com.example.base_app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.base_app.presentation.ui.theme.*

// Data class cho tin nhắn
data class MessageItem(
    val id: String,
    val name: String,
    val message: String,
    val time: String,
    val avatarColor: Color,
    val avatarInitials: String,
    val hasUnreadMessage: Boolean = false,
    val isAdmin: Boolean = false,
    val isOnline: Boolean = false
)

// Enum cho loại filter
enum class MessageFilter(val label: String) {
    ALL("Tất cả"),
    LENDERS("Người cho vay"),
    BORROWERS("Người đi vay")
}

// Header tin nhắn
@Composable
fun MessagesHeader(
    newMessageCount: Int = 0
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Tin nhắn",
            color = TextWhite,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        if (newMessageCount > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Bạn có $newMessageCount tin nhắn mới",
                color = GradientStart,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// Thanh tìm kiếm
@Composable
fun MessageSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        placeholder = {
            Text(
                "Tìm người dùng hoặc tin nhắn...",
                color = TextGray
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = TextGray
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CardBackground,
            unfocusedContainerColor = CardBackground,
            focusedBorderColor = CyanButton,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = CyanButton,
            focusedTextColor = TextWhite,
            unfocusedTextColor = TextWhite
        ),
        shape = RoundedCornerShape(24.dp),
        singleLine = true
    )
}

// Filter chips
@Composable
fun MessageFilterChips(
    selectedFilter: MessageFilter,
    onFilterSelected: (MessageFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(MessageFilter.entries) { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                filter = filter
            )
        }
    }
}

@Composable
private fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    filter: MessageFilter
) {
    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(GradientStart, GradientEnd)
    )
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (selected) {
                    Modifier.background(gradientBrush)
                } else {
                    Modifier
                        .background(CardBackground)
                        .border(
                            width = 1.dp,
                            color = TextGray.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(20.dp)
                        )
                }
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = filter.label,
            color = if (selected) AppBackground else TextGray,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

// Avatar với initials
@Composable
fun MessageAvatar(
    initials: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    isOnline: Boolean = false,
    size: Int = 48
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = TextWhite,
                fontSize = (size / 3).sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Online indicator
        if (isOnline) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(AppBackground)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(GreenSuccess)
                )
            }
        }
    }
}

// Item tin nhắn
@Composable
fun MessageListItem(
    message: MessageItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        MessageAvatar(
            initials = message.avatarInitials,
            backgroundColor = message.avatarColor,
            isOnline = message.isOnline
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Nội dung
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message.name,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                
                // Admin badge
                if (message.isAdmin) {
                    Spacer(modifier = Modifier.width(8.dp))
                    AdminBadge()
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = message.message,
                color = TextGray,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Thời gian
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = message.time,
                color = TextGray,
                fontSize = 12.sp
            )
            
            // Unread indicator
            if (message.hasUnreadMessage) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CyanButton)
                )
            }
        }
    }
}

// Admin badge
@Composable
fun AdminBadge(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF374151))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "ADMIN",
            color = GradientStart,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Empty state
@Composable
fun EmptyMessagesState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "💬",
            fontSize = 48.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Chưa có tin nhắn nào",
            color = TextWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Bắt đầu cuộc trò chuyện mới với người cho vay hoặc người đi vay",
            color = TextGray,
            fontSize = 14.sp
        )
    }
}
