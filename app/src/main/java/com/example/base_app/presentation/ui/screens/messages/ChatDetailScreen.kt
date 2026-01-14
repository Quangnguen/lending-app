package com.example.base_app.presentation.ui.screens.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.base_app.presentation.ui.components.*
import com.example.base_app.presentation.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    navController: NavController? = null,
    chatId: String? = null
) {
    var messageInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    
    // Sample chat info - trong thực tế lấy từ ViewModel theo chatId
    val chatInfo = remember {
        object {
            val name = "Nguyen Van A"
            val isOnline = true
            val avatarColor = Color(0xFFEF4444)
            val avatarInitials = "NA"
        }
    }
    
    // Sample loan request info
    val loanInfo = remember {
        LoanRequestInfo(
            requestId = "#102",
            status = "Waiting for Signature",
            statusColor = GradientStart
        )
    }
    
    // Sample messages - trong thực tế lấy từ ViewModel
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                id = "1",
                content = "Hi, I have uploaded the collateral documents for the loan request.",
                time = "10:20 AM",
                isFromMe = false
            ),
            ChatMessage(
                id = "2",
                content = "Thanks, Nguyen. I see them now. I will review the smart contract terms shortly.",
                time = "10:25 AM",
                isFromMe = true
            ),
            ChatMessage(
                id = "3",
                content = "Here is the draft contract reference for your review before signing.",
                time = "10:28 AM",
                isFromMe = false,
                attachment = ChatAttachment(
                    fileName = "Smart_Contract_v1.pdf",
                    fileSize = "2.4 MB",
                    fileType = "PDF"
                )
            ),
            ChatMessage(
                id = "4",
                content = "Looks acceptable. I'll proceed with the signature.",
                time = "10:30 AM",
                isFromMe = true
            )
        )
    }
    
    Scaffold(
        topBar = {
            ChatDetailHeader(
                name = chatInfo.name,
                isOnline = chatInfo.isOnline,
                avatarColor = chatInfo.avatarColor,
                avatarInitials = chatInfo.avatarInitials,
                onBackClick = {
                    navController?.popBackStack()
                },
                onInfoClick = {
                    // TODO: Show chat info/settings
                }
            )
        },
        bottomBar = {
            ChatInputField(
                value = messageInput,
                onValueChange = { messageInput = it },
                onSendClick = {
                    if (messageInput.isNotBlank()) {
                        // Thêm tin nhắn mới
                        messages.add(
                            ChatMessage(
                                id = System.currentTimeMillis().toString(),
                                content = messageInput,
                                time = "Just now",
                                isFromMe = true
                            )
                        )
                        messageInput = ""
                    }
                },
                onAttachClick = {
                    // TODO: Open file picker
                }
            )
        },
        containerColor = AppBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(AppBackground),
            state = listState,
            reverseLayout = false
        ) {
            // 1. Loan Request Banner
            item {
                LoanRequestBanner(
                    loanInfo = loanInfo,
                    onViewContractClick = {
                        // TODO: Navigate to contract detail
                    }
                )
            }
            
            // 2. Date separator
            item {
                ChatDateSeparator(date = "Today, 10:25 AM")
            }
            
            // 3. System message về smart contract
            item {
                SystemMessage(
                    message = "Smart Contract 0x71C...842 created on chain."
                )
            }
            
            // 4. Messages
            items(messages) { message ->
                if (message.isSystemMessage) {
                    SystemMessage(message = message.content)
                } else {
                    ChatBubble(message = message)
                }
            }
            
            // Spacer cuối
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
