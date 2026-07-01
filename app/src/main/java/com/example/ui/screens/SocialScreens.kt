package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.VoiceChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val BackgroundDark = CosmicDarkBg
val CardDark = CosmicDarkCard
val AccentPurple = PrimaryNeon

// Helper to get color gradients based on cover photos
@Composable
fun getProfileCoverBrush(coverName: String): Brush {
    return when (coverName) {
        "gradient_sunset" -> Brush.verticalGradient(listOf(Color(0xFFFF5F6D), Color(0xFFFFC371)))
        "gradient_purple" -> Brush.verticalGradient(listOf(Color(0xFF8A2387), Color(0xFFE94057)))
        "gradient_neon" -> Brush.verticalGradient(listOf(Color(0xFF00F260), Color(0xFF0575E6)))
        "gradient_ocean" -> Brush.verticalGradient(listOf(Color(0xFF2193b0), Color(0xFF6dd5ed)))
        else -> Brush.verticalGradient(listOf(Color(0xFF1E1B24), Color(0xFF2D2930)))
    }
}

// -----------------------------------------------------------------------------
// USER PROFILE SCREEN
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    uid: String,
    navController: NavController,
    viewModel: VoiceChatViewModel
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val currentUser by viewModel.currentUserProfile.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val friendsMap by viewModel.friendsMap.collectAsState()
    val followersMap by viewModel.followersMap.collectAsState()
    val followingMap by viewModel.followingMap.collectAsState()
    val blockedMap by viewModel.blockedMap.collectAsState()

    // Determine target user
    val targetUser = if (uid == "me" || uid == currentUser?.uid) {
        currentUser
    } else {
        allUsers.find { it.uid == uid }
    }

    if (targetUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("User Profile Not Found", color = Color.White)
        }
        return
    }

    val isMe = targetUser.uid == currentUser?.uid
    val isFollowing = followersMap[targetUser.uid]?.contains(currentUser?.uid ?: "") == true
    val isFriend = friendsMap[currentUser?.uid ?: ""]?.contains(targetUser.uid) == true
    val isBlocked = blockedMap[currentUser?.uid ?: ""]?.contains(targetUser.uid) == true

    // Dialog state for reporting
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    // Dialog state for block confirmation
    var showBlockConfirm by remember { mutableStateOf(false) }

    // Dialog state for room invitation
    var showInviteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isMe) "My Profile" else "${targetUser.name}'s Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!isMe) {
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString("https://socialvoicechat.com/profile/${targetUser.uid}"))
                            Toast.makeText(context, "Profile link copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share Profile")
                        }
                        IconButton(onClick = { showReportDialog = true }) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = "Report User", tint = Color.Red)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        containerColor = BackgroundDark,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // COVER & PROFILE PHOTO BOX
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                // COVER PHOTO BRUSH
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(getProfileCoverBrush(targetUser.coverPhoto))
                ) {
                    // Aesthetic backdrop shading overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                    )
                }

                // PROFILE PHOTO
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(CardDark)
                        .border(
                            width = 3.dp,
                            color = when (targetUser.vipLevel) {
                                1 -> Color.LightGray
                                2 -> Color(0xFF2196F3)
                                3 -> Color(0xFF9C27B0)
                                4 -> AccentGold
                                else -> Color.Gray
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile Photo",
                        tint = AccentGold.copy(alpha = 0.8f),
                        modifier = Modifier.size(70.dp)
                    )
                    // Mini online status circle overlay
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (targetUser.onlineStatus == "Online") Color.Green else Color.Gray)
                            .border(2.dp, CardDark, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }

            // USER CORE INFO
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = targetUser.name,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (targetUser.verificationBadge.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified Profile",
                            tint = Color(0xFF2196F3),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "@${targetUser.username}",
                    color = AccentGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp)
                )

                // Level / VIP Badges Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0))))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Lv.${targetUser.level}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (targetUser.vipLevel > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.horizontalGradient(listOf(AccentGold, Color(0xFFFFB300))))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("VIP ${targetUser.vipLevel}", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    if (targetUser.agencyBadge.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE91E63))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(targetUser.agencyBadge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // UID row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text("UID: ${targetUser.uid}", color = TextGray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(targetUser.uid))
                            Toast.makeText(context, "UID Copied!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CopyAll, contentDescription = "Copy UID", tint = AccentGold, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // BIO & STATS CARD
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Bio text
                        Text(
                            text = targetUser.bio.ifEmpty { "This profile hasn't configured a bio yet." },
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(bottom = 16.dp))

                        // Followers / Following / Friends Counts Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "${targetUser.followers}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Followers", color = TextGray, fontSize = 12.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "${targetUser.following}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Following", color = TextGray, fontSize = 12.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "${targetUser.friends}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Friends", color = TextGray, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // MORE DETAILED SPECIFIC ATTRIBUTES
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        ProfileDetailRow(icon = Icons.Default.Flag, title = "Country", value = targetUser.country)
                        ProfileDetailRow(icon = Icons.Default.Language, title = "Language", value = targetUser.language)
                        ProfileDetailRow(icon = Icons.Default.Wc, title = "Gender", value = targetUser.gender)
                        ProfileDetailRow(icon = Icons.Default.Cake, title = "Beans Received", value = "${targetUser.beans} Beans")
                        ProfileDetailRow(icon = Icons.Default.Star, title = "Total Room Visits", value = "${targetUser.totalRoomVisits} visits")
                        ProfileDetailRow(
                            icon = Icons.Default.CalendarToday,
                            title = "Registration Date",
                            value = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(targetUser.createdDate))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // INTERACTIVE ACTION BUTTONS FOR NON-ME USERS
                if (!isMe) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // PRIMARY CHAT & FRIEND ACTION ROW
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Message button
                            Button(
                                onClick = {
                                    navController.navigate("private_chat/${targetUser.uid}")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Message, contentDescription = "Message")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Send Message")
                            }

                            // Friend Button
                            Button(
                                onClick = {
                                    if (isFriend) {
                                        viewModel.removeFriend(targetUser.uid)
                                        Toast.makeText(context, "Removed from Friends", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.sendFriendRequest(targetUser.uid)
                                        Toast.makeText(context, "Friend Request Sent!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFriend) Color.Gray else AccentGold
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFriend) Icons.Default.Favorite else Icons.Default.PersonAdd,
                                    contentDescription = "Friend Action",
                                    tint = if (isFriend) Color.White else Color.Black
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isFriend) "Friends" else "Add Friend",
                                    color = if (isFriend) Color.White else Color.Black
                                )
                            }
                        }

                        // FOLLOW & INVITE ROW
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Follow/Unfollow button
                            Button(
                                onClick = {
                                    if (isFollowing) {
                                        viewModel.unfollowUser(targetUser.uid)
                                    } else {
                                        viewModel.followUser(targetUser.uid)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFollowing) Color(0xFF2D2930) else Color(0xFF673AB7)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                border = if (isFollowing) BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)) else null
                            ) {
                                Icon(
                                    imageVector = if (isFollowing) Icons.Default.Check else Icons.Default.NotificationsActive,
                                    contentDescription = "Follow Action"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isFollowing) "Following" else "Follow")
                            }

                            // Invite to Room
                            Button(
                                onClick = { showInviteDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.VoiceChat, contentDescription = "Invite")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Invite")
                            }
                        }

                        // BLOCK BUTTON
                        Button(
                            onClick = { showBlockConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.6f))
                        ) {
                            Text(text = if (isBlocked) "Unblock User" else "Block User", color = Color.Red)
                        }
                    }
                } else {
                    // It is me, show Edit Profile
                    Button(
                        onClick = {
                            navController.navigate("profile_setup")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit My Profile Settings")
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // 1. REPORT USER DIALOG
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report User", color = Color.White) },
            text = {
                Column {
                    Text("Help us keep our community safe. Please explain why you are reporting ${targetUser.name}:", color = Color.White)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        placeholder = { Text("Spam, harassment, inappropriate stream...", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reportReason.isNotBlank()) {
                            Toast.makeText(context, "Thank you! Your report has been submitted for review.", Toast.LENGTH_LONG).show()
                            showReportDialog = false
                            reportReason = ""
                        } else {
                            Toast.makeText(context, "Please enter a reason", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = CardDark
        )
    }

    // 2. BLOCK CONFIRMATION DIALOG
    if (showBlockConfirm) {
        AlertDialog(
            onDismissRequest = { showBlockConfirm = false },
            title = { Text(if (isBlocked) "Unblock User?" else "Block ${targetUser.name}?", color = Color.White) },
            text = {
                Text(
                    text = if (isBlocked) {
                        "Are you sure you want to unblock ${targetUser.name}? They will be able to message you and search for you again."
                    } else {
                        "Are you sure you want to block ${targetUser.name}? This will unfriend them, unfollow them, and block all mutual incoming messages."
                    },
                    color = Color.White
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isBlocked) {
                            viewModel.unblockUser(targetUser.uid)
                            Toast.makeText(context, "User unblocked", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.blockUser(targetUser.uid)
                            Toast.makeText(context, "User blocked", Toast.LENGTH_SHORT).show()
                        }
                        showBlockConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockConfirm = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = CardDark
        )
    }

    // 3. INVITE TO ROOM DIALOG
    if (showInviteDialog) {
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Invite to Voice Room", color = Color.White) },
            text = {
                Text("Send an instant FCM system message inviting ${targetUser.name} to join your room?", color = Color.White)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.sendPrivateMessageExtended(
                            recipientUid = targetUser.uid,
                            content = "Hey! I am inviting you to join my active Voice chat room. Click here to chat! 🎙️",
                            type = "forward"
                        )
                        FirebaseManager.addNotificationLog("FCM Service pushed voice invitation to ${targetUser.name}")
                        Toast.makeText(context, "Room invitation pushed successfully!", Toast.LENGTH_SHORT).show()
                        showInviteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Send Invitation")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = CardDark
        )
    }
}

@Composable
fun ProfileDetailRow(icon: ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = AccentGold, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, color = TextGray, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(text = value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}


// -----------------------------------------------------------------------------
// PRIVATE ONE-TO-ONE MESSAGING SCREEN
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateChatScreen(
    peerUid: String,
    navController: NavController,
    viewModel: VoiceChatViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val allUsers by viewModel.allUsers.collectAsState()
    val privateMessages by viewModel.privateMessages.collectAsState()
    val conversations by viewModel.conversations.collectAsState()
    val currentUser by viewModel.currentUserProfile.collectAsState()

    val peerUser = allUsers.find { it.uid == peerUid }
    val chatMessages = privateMessages[peerUid] ?: emptyList()
    val chatConv = conversations.find { it.peerUid == peerUid }

    // Clear unread count on open
    LaunchedEffect(peerUid) {
        viewModel.clearUnreadCounter(peerUid)
    }

    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Scroll to bottom when messages list size increases
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    // Dialog sheets
    var showMediaSheet by remember { mutableStateOf(false) }
    var showStickerSheet by remember { mutableStateOf(false) }
    var showGifSheet by remember { mutableStateOf(false) }

    // Replying context
    var replyToMessage by remember { mutableStateOf<PrivateMessage?>(null) }

    // Editing message context
    var editingMessage by remember { mutableStateOf<PrivateMessage?>(null) }
    var editingTextInput by remember { mutableStateOf("") }

    // Voice record simulate states
    var isRecording by remember { mutableStateOf(false) }
    var recordStartTime by remember { mutableStateOf(0L) }
    var voicePlaybackSpeed by remember { mutableStateOf(1.0f) }

    // Capture Image mockup state
    var showImagePreviewDialog by remember { mutableStateOf<String?>(null) }
    var imageCompressProgress by remember { mutableStateOf(0.7f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CardDark)
                                .clickable {
                                    navController.navigate("user_profile/$peerUid")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = "Avatar", tint = AccentGold, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = peerUser?.name ?: "Social Friend",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    navController.navigate("user_profile/$peerUid")
                                }
                            )
                            val isTyping = chatConv?.isTyping == true
                            Text(
                                text = if (isTyping) "Typing..." else (peerUser?.onlineStatus ?: "Offline"),
                                color = if (isTyping) Color.Green else TextGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Chat control actions
                    var showMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Chat settings")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(CardDark)
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (chatConv?.isPinned == true) "Unpin Chat" else "Pin Chat", color = Color.White) },
                            onClick = {
                                viewModel.toggleChatConversationPin(peerUid)
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (chatConv?.isMuted == true) "Unmute Chat" else "Mute Chat", color = Color.White) },
                            onClick = {
                                viewModel.toggleChatConversationMute(peerUid)
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Archive Chat", color = Color.White) },
                            onClick = {
                                viewModel.toggleChatConversationArchive(peerUid)
                                showMenu = false
                                navController.popBackStack()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Conversation", color = Color.Red) },
                            onClick = {
                                viewModel.deleteChatConversation(peerUid)
                                showMenu = false
                                navController.popBackStack()
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardDark)
            )
        },
        containerColor = BackgroundDark,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // MAIN MESSAGE LIST
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(chatMessages) { message ->
                    // Skip if deleted for current user
                    if (!message.deletedForUids.contains(currentUser?.uid ?: "")) {
                        MessageBubble(
                            message = message,
                            isMe = message.senderUid == currentUser?.uid,
                            onReply = { replyToMessage = message },
                            onEdit = {
                                editingMessage = message
                                editingTextInput = message.content
                            },
                            onStar = {
                                viewModel.starPrivateMessage(peerUid, message.messageId, !message.isStarred)
                                Toast.makeText(context, if (message.isStarred) "Unstarred" else "Starred!", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteForMe = {
                                viewModel.deletePrivateMessageForMe(peerUid, message.messageId)
                                Toast.makeText(context, "Deleted for you", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteForEveryone = {
                                viewModel.deletePrivateMessageForEveryone(peerUid, message.messageId)
                                Toast.makeText(context, "Deleted for everyone", Toast.LENGTH_SHORT).show()
                            },
                            onForward = {
                                Toast.makeText(context, "Message forwarded to friends list!", Toast.LENGTH_SHORT).show()
                            },
                            playbackSpeed = voicePlaybackSpeed,
                            onSpeedToggle = {
                                voicePlaybackSpeed = when (voicePlaybackSpeed) {
                                    1.0f -> 1.5f
                                    1.5f -> 2.0f
                                    else -> 1.0f
                                }
                            },
                            onImagePreview = { url ->
                                showImagePreviewDialog = url
                            }
                        )
                    }
                }
            }

            // REPLYING BOX BAR
            if (replyToMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardDark)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Replying to ${replyToMessage!!.senderName}", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(replyToMessage!!.content, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { replyToMessage = null }, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Reply", tint = Color.White)
                    }
                }
            }

            // INLINE EDITING BAR
            if (editingMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardDark)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Editing message", color = AccentPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        BasicTextField(
                            value = editingTextInput,
                            onValueChange = { editingTextInput = it },
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    IconButton(onClick = {
                        if (editingTextInput.isNotBlank()) {
                            viewModel.editPrivateMessage(peerUid, editingMessage!!.messageId, editingTextInput)
                        }
                        editingMessage = null
                    }, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Apply Edit", tint = Color.Green)
                    }
                    IconButton(onClick = { editingMessage = null }, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel Edit", tint = Color.White)
                    }
                }
            }

            // BOTTOM CONTROL INPUT PANEL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardDark)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ATTACHMENT PLUS BUTTON
                IconButton(onClick = { showMediaSheet = !showMediaSheet }) {
                    Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Attachments", tint = AccentGold, modifier = Modifier.size(28.dp))
                }

                // CHAT INPUT FIELD
                OutlinedTextField(
                    value = textInput,
                    onValueChange = {
                        textInput = it
                        // Trigger typing indicator mockup
                        if (it.isNotEmpty()) {
                            viewModel.setTypingIndicator(peerUid, true)
                        } else {
                            viewModel.setTypingIndicator(peerUid, false)
                        }
                    },
                    placeholder = { Text("Type a message...", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = BackgroundDark,
                        unfocusedContainerColor = BackgroundDark,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(max = 100.dp)
                        .testTag("chat_input_field"),
                    shape = RoundedCornerShape(20.dp),
                    trailingIcon = {
                        Row {
                            IconButton(onClick = { showStickerSheet = !showStickerSheet }) {
                                Text("😀", fontSize = 20.sp)
                            }
                            IconButton(onClick = { showGifSheet = !showGifSheet }) {
                                Text("GIF", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendPrivateMessageExtended(
                                recipientUid = peerUid,
                                content = textInput,
                                replyToId = replyToMessage?.messageId ?: "",
                                replyToSender = replyToMessage?.senderName ?: "",
                                replyToText = replyToMessage?.content ?: ""
                            )
                            textInput = ""
                            replyToMessage = null
                            viewModel.setTypingIndicator(peerUid, false)
                        }
                    })
                )

                // SEND / VOICE RECORD ACTION BUTTON
                Spacer(modifier = Modifier.width(4.dp))
                if (textInput.isBlank()) {
                    // Voice Recorder Mic Icon
                    IconButton(
                        onClick = {
                            if (!isRecording) {
                                isRecording = true
                                recordStartTime = System.currentTimeMillis()
                                Toast.makeText(context, "Voice recording started...", Toast.LENGTH_SHORT).show()
                            } else {
                                isRecording = false
                                val duration = ((System.currentTimeMillis() - recordStartTime) / 1000).coerceAtLeast(1).toInt()
                                viewModel.sendPrivateMessageExtended(
                                    recipientUid = peerUid,
                                    content = "Voice Message ($duration s) 🎙️",
                                    type = "voice",
                                    mediaUrl = "audio_mock_file",
                                    mediaDuration = duration
                                )
                                Toast.makeText(context, "Recording sent successfully!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isRecording) Color.Red else AccentPurple)
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Voice Record Mic",
                            tint = Color.White
                        )
                    }
                } else {
                    // Normal Send Icon
                    IconButton(
                        onClick = {
                            viewModel.sendPrivateMessageExtended(
                                recipientUid = peerUid,
                                content = textInput,
                                replyToId = replyToMessage?.messageId ?: "",
                                replyToSender = replyToMessage?.senderName ?: "",
                                replyToText = replyToMessage?.content ?: ""
                            )
                            textInput = ""
                            replyToMessage = null
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AccentGold)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send Message", tint = Color.Black)
                    }
                }
            }

            // ATTACHMENT DRAWER PANEL
            if (showMediaSheet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundDark)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AttachmentItem(icon = Icons.Default.CameraAlt, title = "Camera", color = Color(0xFFE91E63)) {
                        showImagePreviewDialog = "captured_mock_image"
                        showMediaSheet = false
                    }
                    AttachmentItem(icon = Icons.Default.PhotoLibrary, title = "Gallery", color = Color(0xFF2196F3)) {
                        showImagePreviewDialog = "gallery_mock_image"
                        showMediaSheet = false
                    }
                    AttachmentItem(icon = Icons.Default.AttachFile, title = "File Sharing", color = Color(0xFFFF9800)) {
                        viewModel.sendPrivateMessageExtended(
                            recipientUid = peerUid,
                            content = "InFriend_Specification.pdf (1.2 MB) 📄",
                            type = "file",
                            fileName = "InFriend_Specification.pdf",
                            fileSize = "1.2 MB"
                        )
                        showMediaSheet = false
                    }
                }
            }

            // STICKER SHEET PANEL
            if (showStickerSheet) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundDark)
                        .padding(12.dp)
                ) {
                    Text("Select Sticker", color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("🐱💖", "🍌😂", "🎙️🔥", "🎲👑", "👑🌟", "🐻💢").forEach { stickerEmoji ->
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CardDark)
                                    .clickable {
                                        viewModel.sendPrivateMessageExtended(
                                            recipientUid = peerUid,
                                            content = "$stickerEmoji sticker",
                                            type = "sticker",
                                            mediaUrl = stickerEmoji
                                        )
                                        showStickerSheet = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(stickerEmoji, fontSize = 28.sp)
                            }
                        }
                    }
                }
            }

            // GIF REACTION PANEL
            if (showGifSheet) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundDark)
                        .padding(12.dp)
                ) {
                    Text("GIF Memes & Reactions", color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            "🎉 Party Time" to "https://media.giphy.com/media/l0ExdPQgssZO14PCg/giphy.gif",
                            "🏆 Ludo Champion" to "https://media.giphy.com/media/xT0xeJpD8e4DYnCHq8/giphy.gif",
                            "😲 Epic Shock" to "https://media.giphy.com/media/3o7527pa7qs9kCG78A/giphy.gif",
                            "👋 Wave Hello" to "https://media.giphy.com/media/l41JWb1IdgnbeitgI/giphy.gif"
                        ).forEach { (gifName, gifUrl) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(45.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AccentPurple)
                                    .clickable {
                                        viewModel.sendPrivateMessageExtended(
                                            recipientUid = peerUid,
                                            content = "GIF: $gifName 🎬",
                                            type = "gif",
                                            mediaUrl = gifUrl
                                        )
                                        showGifSheet = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(gifName, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }

    // 4. IMAGE MOCKUP PREVIEW DIALOG WITH COMPRESSION SLIDER & DOWNLOADS
    if (showImagePreviewDialog != null) {
        val imageSource = showImagePreviewDialog!!
        Dialog(onDismissRequest = { showImagePreviewDialog = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Image Compressor & Preview", color = AccentGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    // IMAGE CANVAS MOCKUP
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BackgroundDark),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageSource == "captured_mock_image" || imageSource == "gallery_mock_image") {
                            Icon(imageVector = Icons.Default.Image, contentDescription = "Preview", tint = AccentGold, modifier = Modifier.size(60.dp))
                            Text(
                                "Compressed Preview Size: ${(2.4 * imageCompressProgress).toString().take(4)} MB",
                                color = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(8.dp),
                                fontSize = 12.sp
                            )
                        } else {
                            // Display as profile/sticker icon
                            Text(imageSource, fontSize = 48.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (imageSource == "captured_mock_image" || imageSource == "gallery_mock_image") {
                        // Slider for Compression
                        Text("Quality Compression: ${(imageCompressProgress * 100).toInt()}%", color = Color.White, fontSize = 13.sp)
                        Slider(
                            value = imageCompressProgress,
                            onValueChange = { imageCompressProgress = it },
                            colors = SliderDefaults.colors(thumbColor = AccentGold, activeTrackColor = AccentGold)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { showImagePreviewDialog = null }) {
                            Text("Cancel", color = Color.White)
                        }
                        Button(
                            onClick = {
                                if (imageSource == "captured_mock_image" || imageSource == "gallery_mock_image") {
                                    viewModel.sendPrivateMessageExtended(
                                        recipientUid = peerUid,
                                        content = "Shared an Image (Compressed to ${(imageCompressProgress * 100).toInt()}%) 🖼️",
                                        type = "image",
                                        mediaUrl = "https://socialvoicechat.com/mock_image.jpg",
                                        fileName = "chat_image.jpg"
                                    )
                                    Toast.makeText(context, "Image compressed and sent!", Toast.LENGTH_SHORT).show()
                                } else {
                                    // Simulated download for incoming image
                                    Toast.makeText(context, "Image saved to downloads/gallery!", Toast.LENGTH_LONG).show()
                                }
                                showImagePreviewDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold)
                        ) {
                            Text(if (imageSource.startsWith("mock") || imageSource.endsWith("image")) "Compress & Send" else "Download to Storage", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: PrivateMessage,
    isMe: Boolean,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onStar: () -> Unit,
    onDeleteForMe: () -> Unit,
    onDeleteForEveryone: () -> Unit,
    onForward: () -> Unit,
    playbackSpeed: Float,
    onSpeedToggle: () -> Unit,
    onImagePreview: (String) -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            // Reply highlight block above message
            if (message.replyToId.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "↳ ${message.replyToSender}: ${message.replyToText}",
                        color = AccentGold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
            }

            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMe) 16.dp else 4.dp,
                            bottomEnd = if (isMe) 4.dp else 16.dp
                        )
                    )
                    .background(if (isMe) AccentPurple else CardDark)
                    .combinedClickable(
                        onLongClick = { expandedMenu = true },
                        onClick = {
                            if (message.type == "image" || message.type == "sticker" || message.type == "gif") {
                                onImagePreview(message.mediaUrl)
                            }
                        }
                    )
                    .padding(12.dp)
            ) {
                Column {
                    // Star tag
                    if (message.isStarred) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "Starred Message", tint = AccentGold, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Starred", color = AccentGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Content based on message type
                    when (message.type) {
                        "voice" -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play Voice", tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text("Voice recording (${message.mediaDuration}s)", color = Color.White, fontSize = 13.sp)
                                    Row {
                                        TextButton(
                                            onClick = onSpeedToggle,
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.height(24.dp)
                                        ) {
                                            Text("Speed: ${playbackSpeed}x", color = AccentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        "image" -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.Image, contentDescription = "Attached Image", tint = AccentGold, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Click to Preview / Download", color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }
                        }
                        "sticker" -> {
                            Text(message.mediaUrl, fontSize = 42.sp, textAlign = TextAlign.Center)
                        }
                        "gif" -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.VideoFile, contentDescription = "GIF Reaction", tint = AccentGold, modifier = Modifier.size(40.dp))
                                Text(message.content, color = Color.White, fontSize = 13.sp)
                            }
                        }
                        "file" -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.AttachFile, contentDescription = "Document File", tint = AccentGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(message.fileName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(message.fileSize, color = TextGray, fontSize = 11.sp)
                                }
                            }
                        }
                        "forward" -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BackgroundDark),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("Room Invitation", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(message.content, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                        else -> {
                            Text(text = message.content, color = Color.White, fontSize = 14.sp)
                        }
                    }

                    // Edit indicator
                    if (message.isEdited) {
                        Text(
                            text = "edited",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 9.sp,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }

            // Message Status / Receipts Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
            ) {
                val timeFormatted = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(message.timestamp))
                Text(text = timeFormatted, color = TextGray, fontSize = 10.sp)
                if (isMe) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (message.status == "read") Icons.Default.DoneAll else Icons.Default.Done,
                        contentDescription = "Read Status",
                        tint = if (message.status == "read") Color(0xFF2196F3) else TextGray,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // POPUP LONG-PRESS ACTION MENU
            DropdownMenu(
                expanded = expandedMenu,
                onDismissRequest = { expandedMenu = false },
                modifier = Modifier.background(CardDark)
            ) {
                DropdownMenuItem(
                    text = { Text("Reply", color = Color.White) },
                    onClick = {
                        onReply()
                        expandedMenu = false
                    }
                )
                if (isMe && message.type == "text") {
                    DropdownMenuItem(
                        text = { Text("Edit Message", color = Color.White) },
                        onClick = {
                            onEdit()
                            expandedMenu = false
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text(if (message.isStarred) "Unstar" else "Star Message", color = Color.White) },
                    onClick = {
                        onStar()
                        expandedMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Forward Message", color = Color.White) },
                    onClick = {
                        onForward()
                        expandedMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete for Me", color = Color.White) },
                    onClick = {
                        onDeleteForMe()
                        expandedMenu = false
                    }
                )
                if (isMe) {
                    DropdownMenuItem(
                        text = { Text("Delete for Everyone", color = Color.Red) },
                        onClick = {
                            onDeleteForEveryone()
                            expandedMenu = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AttachmentItem(icon: ImageVector, title: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = Color.White)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = title, color = Color.White, fontSize = 12.sp)
    }
}


// -----------------------------------------------------------------------------
// SOCIAL SYSTEM DASHBOARD SCREEN
// -----------------------------------------------------------------------------
@Composable
fun SocialDashboardScreen(
    navController: NavController,
    viewModel: VoiceChatViewModel
) {
    val context = LocalContext.current

    val allUsers by viewModel.allUsers.collectAsState()
    val friendRequests by viewModel.friendRequests.collectAsState()
    val friendsMap by viewModel.friendsMap.collectAsState()
    val followersMap by viewModel.followersMap.collectAsState()
    val followingMap by viewModel.followingMap.collectAsState()
    val currentUser by viewModel.currentUserProfile.collectAsState()

    var activeSubTab by remember { mutableStateOf("friends") } // "friends", "requests", "suggestions"
    var searchQuery by remember { mutableStateOf("") }

    val myFriendsUids = friendsMap[currentUser?.uid ?: ""] ?: emptyList()
    val myFollowingUids = followingMap[currentUser?.uid ?: ""] ?: emptyList()

    // Filtered lists based on search
    val filteredFriends = allUsers.filter { u ->
        myFriendsUids.contains(u.uid) && (u.name.contains(searchQuery, ignoreCase = true) || u.country.contains(searchQuery, ignoreCase = true))
    }

    val filteredSuggestions = allUsers.filter { u ->
        u.uid != currentUser?.uid && !myFriendsUids.contains(u.uid) &&
                (u.name.contains(searchQuery, ignoreCase = true) || u.country.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(CardDark)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Social Hub", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                // Sub-tabs Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SocialTabButton(text = "Friends (${filteredFriends.size})", active = activeSubTab == "friends") {
                        activeSubTab = "friends"
                    }
                    SocialTabButton(text = "Requests (${friendRequests.size})", active = activeSubTab == "requests") {
                        activeSubTab = "requests"
                    }
                    SocialTabButton(text = "Suggestions", active = activeSubTab == "suggestions") {
                        activeSubTab = "suggestions"
                    }
                }

                // Live search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search users by name, country...", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = BackgroundDark,
                        unfocusedContainerColor = BackgroundDark,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(10.dp),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
                    }
                )
            }
        },
        containerColor = BackgroundDark,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeSubTab) {
                "friends" -> {
                    if (filteredFriends.isEmpty()) {
                        EmptySocialState("No friends found. Try adding some from suggestions!")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredFriends) { friend ->
                                FriendItemRow(friend = friend, onChatClick = {
                                    navController.navigate("private_chat/${friend.uid}")
                                }, onProfileClick = {
                                    navController.navigate("user_profile/${friend.uid}")
                                })
                            }
                        }
                    }
                }
                "requests" -> {
                    if (friendRequests.isEmpty()) {
                        EmptySocialState("No pending friend requests.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(friendRequests) { request ->
                                RequestItemCard(
                                    request = request,
                                    onAccept = {
                                        viewModel.acceptFriendRequest(request.id)
                                        Toast.makeText(context, "Request accepted! You are now friends.", Toast.LENGTH_SHORT).show()
                                    },
                                    onReject = {
                                        viewModel.rejectFriendRequest(request.id)
                                        Toast.makeText(context, "Request rejected", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
                "suggestions" -> {
                    if (filteredSuggestions.isEmpty()) {
                        EmptySocialState("No suggestions found.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredSuggestions) { user ->
                                SuggestionItemRow(
                                    user = user,
                                    isFollowing = myFollowingUids.contains(user.uid),
                                    onFollowToggle = {
                                        if (myFollowingUids.contains(user.uid)) {
                                            viewModel.unfollowUser(user.uid)
                                        } else {
                                            viewModel.followUser(user.uid)
                                        }
                                    },
                                    onAddFriend = {
                                        viewModel.sendFriendRequest(user.uid)
                                        Toast.makeText(context, "Friend Request Sent!", Toast.LENGTH_SHORT).show()
                                    },
                                    onProfileClick = {
                                        navController.navigate("user_profile/${user.uid}")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SocialTabButton(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) AccentPurple else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (active) Color.White else TextGray,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FriendItemRow(friend: UserProfile, onChatClick: () -> Unit, onProfileClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProfileClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(BackgroundDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Person, contentDescription = "Friend avatar", tint = AccentGold, modifier = Modifier.size(24.dp))
                if (friend.onlineStatus == "Online") {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                            .border(1.5.dp, CardDark, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = friend.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (friend.vipLevel > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AccentGold)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("V${friend.vipLevel}", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Text(text = friend.country, color = TextGray, fontSize = 11.sp)
            }

            IconButton(onClick = onChatClick) {
                Icon(imageVector = Icons.Default.Chat, contentDescription = "Chat", tint = AccentGold)
            }
        }
    }
}

@Composable
fun RequestItemCard(request: FriendRequest, onAccept: () -> Unit, onReject: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(BackgroundDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Person, contentDescription = "Request avatar", tint = AccentGold)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = request.senderName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(text = "${request.senderCountry} • Lv.${request.senderLevel}", color = TextGray, fontSize = 11.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onReject,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.05f))
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Reject", tint = Color.Red, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onAccept,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentGold)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Accept", tint = Color.Black, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun SuggestionItemRow(
    user: UserProfile,
    isFollowing: Boolean,
    onFollowToggle: () -> Unit,
    onAddFriend: () -> Unit,
    onProfileClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProfileClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(BackgroundDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Person, contentDescription = "avatar", tint = AccentGold)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = user.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (user.vipLevel > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AccentGold)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("V${user.vipLevel}", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Text(text = "${user.country} • Lv.${user.level}", color = TextGray, fontSize = 11.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Quick Follow
                Button(
                    onClick = onFollowToggle,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowing) Color.Gray else AccentPurple
                    ),
                    modifier = Modifier.height(30.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(if (isFollowing) "Following" else "Follow", fontSize = 10.sp, color = Color.White)
                }

                // Quick Friend Request
                IconButton(
                    onClick = onAddFriend,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AccentGold)
                ) {
                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add Friend", tint = Color.Black, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun EmptySocialState(desc: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = Icons.Default.People, contentDescription = "Social Icon", tint = TextGray, modifier = Modifier.size(60.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = desc, color = TextGray, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}
