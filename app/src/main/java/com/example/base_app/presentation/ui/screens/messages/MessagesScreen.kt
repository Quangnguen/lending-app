package com.example.base_app.presentation.ui.screens.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.base_app.presentation.ui.components.*
import com.example.base_app.presentation.ui.navigation.AppBottomNavigation
import com.example.base_app.presentation.ui.theme.*

@Composable
fun MessagesScreen(
    navController: NavController? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(MessageFilter.ALL) }
    
    // Sample data - trong thực tế sẽ lấy từ ViewModel
    val sampleMessages = remember {
        listOf(
            MessageItem(
                id = "1",
                name = "Trần Minh B",
                message = "Tôi đã chuyển khoản ETH vào ví...",
                time = "5p trước",
                avatarColor = Color(0xFF6366F1),
                avatarInitials = "TB",
                hasUnreadMessage = true,
                isOnline = true
            ),
            MessageItem(
                id = "2",
                name = "Lê Thị C",
                message = "Thỏa thuận đã được xác nhận trên...",
                time = "10:33",
                avatarColor = Color(0xFF8B5CF6),
                avatarInitials = "LC",
                isOnline = false
            ),
            MessageItem(
                id = "3",
                name = "Nguyễn Văn D",
                message = "Cảm ơn bạn đã hỗ trợ!",
                time = "Hôm qua",
                avatarColor = Color(0xFF10B981),
                avatarInitials = "ND",
                isOnline = false
            ),
            MessageItem(
                id = "4",
                name = "Phạm Thu E",
                message = "Lãi suất bạn đề xuất hơi cao.",
                time = "Hôm qua",
                avatarColor = Color(0xFFEF4444),
                avatarInitials = "PT",
                hasUnreadMessage = true,
                isOnline = false
            ),
            MessageItem(
                id = "5",
                name = "Hệ thống",
                message = "Yêu cầu KYC của bạn đã được duyệt.",
                time = "12/10",
                avatarColor = Color(0xFF3B82F6),
                avatarInitials = "HT",
                isAdmin = true,
                isOnline = false
            ),
            MessageItem(
                id = "6",
                name = "Hoàng Gia F",
                message = "Đã nhận được tiền. Cảm ơn!",
                time = "10/10",
                avatarColor = Color(0xFFF59E0B),
                avatarInitials = "HG",
                isOnline = true
            )
        )
    }
    
    // Filter messages based on search query
    val filteredMessages = remember(searchQuery, selectedFilter, sampleMessages) {
        sampleMessages.filter { message ->
            val matchesSearch = searchQuery.isEmpty() ||
                    message.name.contains(searchQuery, ignoreCase = true) ||
                    message.message.contains(searchQuery, ignoreCase = true)
            
            val matchesFilter = when (selectedFilter) {
                MessageFilter.ALL -> true
                MessageFilter.LENDERS -> message.id in listOf("1", "3", "6") // Demo logic
                MessageFilter.BORROWERS -> message.id in listOf("2", "4") // Demo logic
            }
            
            matchesSearch && matchesFilter
        }
    }
    
    // Đếm số tin nhắn chưa đọc
    val unreadCount = sampleMessages.count { it.hasUnreadMessage }
    
    Scaffold(
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "messages",
                onItemClick = {},
                navController = navController
            )
        },
        containerColor = AppBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(AppBackground)
        ) {
            // 1. Header
            item {
                MessagesHeader(newMessageCount = unreadCount)
            }
            
            // 2. Search Bar
            item {
                MessageSearchBar(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // 3. Filter Chips
            item {
                MessageFilterChips(
                    selectedFilter = selectedFilter,
                    onFilterSelected = { selectedFilter = it }
                )
            }
            
            // 4. Messages List
            if (filteredMessages.isEmpty()) {
                item {
                    EmptyMessagesState()
                }
            } else {
                items(filteredMessages) { message ->
                    MessageListItem(
                        message = message,
                        onClick = {
                            navController?.navigate("chat/${message.id}")
                        }
                    )
                    
                    // Divider giữa các item
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                        thickness = 0.5.dp,
                        color = TextGray.copy(alpha = 0.2f)
                    )
                }
            }
            
            // Spacer cuối
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
