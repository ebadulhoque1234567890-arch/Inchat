package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.VoiceChatViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.content.Intent
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius

// Gifts List
val GIFT_ITEMS = listOf(
    // Static Gifts
    Gift("Rose 🌹", 10, "🌹", "sparkle", "g1", 1, "Static", 10),
    Gift("Heart ❤️", 20, "❤️", "sparkle", "g2", 2, "Static", 20),
    Gift("Lucky Star ⭐", 30, "⭐", "sparkle", "g3", 3, "Static", 30),
    
    // Animated Gifts
    Gift("Magic Wand 🪄", 100, "🪄", "magic", "g4", 10, "Animated", 100),
    Gift("Disco Ball 🪩", 250, "🪩", "disco", "g5", 25, "Animated", 250),
    Gift("Firework 🎆", 400, "🎆", "firework", "g6", 40, "Animated", 400),
    
    // Premium Gifts
    Gift("Sports Car 🏎️", 800, "🏎️", "car", "g7", 80, "Premium", 800),
    Gift("Super Yacht 🚢", 1500, "🚢", "yacht", "g8", 150, "Premium", 1500),
    Gift("Golden Dragon 🐉", 3000, "🐉", "dragon", "g9", 300, "Premium", 3000),
    
    // VIP Exclusive Gifts
    Gift("VIP Crown 👑", 500, "👑", "sparkle", "g10", 50, "VIP Exclusive", 500, true, 1),
    Gift("Angel Wings 🪽", 1200, "🪽", "wings", "g11", 120, "VIP Exclusive", 1200, true, 2),
    Gift("Royal Chariot 🐎", 2500, "🐎", "chariot", "g12", 250, "VIP Exclusive", 2500, true, 3),
    
    // Lucky Gifts
    Gift("Lucky Box 🎁", 50, "🎁", "lucky", "g13", 5, "Lucky", 50),
    Gift("Fortune Cookie 🥠", 80, "🥠", "lucky", "g14", 8, "Lucky", 80),
    
    // Event Gifts
    Gift("Carnival Mask 🎭", 150, "🎭", "magic", "g15", 15, "Event", 150),
    Gift("Summer Shell 🐚", 300, "🐚", "sparkle", "g16", 30, "Event", 300)
)

@Composable
fun VoiceChatAppHost() {
    val navController = rememberNavController()
    val viewModel: VoiceChatViewModel = viewModel()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    
    MyApplicationTheme(darkTheme = isDarkMode) {
        NavHost(
            navController = navController,
            startDestination = "splash"
        ) {
            composable("splash") {
                SplashScreen(navController, viewModel)
            }
            composable("login") {
                LoginScreen(navController, viewModel)
            }
            composable("profile_setup") {
                ProfileSetupScreen(navController, viewModel)
            }
            composable("home") {
                HomeScreen(navController, viewModel)
            }
            composable(
                route = "voice_room/{roomId}",
                arguments = listOf(navArgument("roomId") { type = NavType.StringType })
            ) { backStackEntry ->
                val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
                VoiceRoomScreen(roomId, navController, viewModel)
            }
            composable("shop") {
                ShopScreen(navController, viewModel)
            }
            composable("admin_panel") {
                AdminPanelScreen(navController, viewModel)
            }
            composable("settings") {
                SettingsScreen(navController, viewModel)
            }
            composable("vip_center") {
                VipCenterScreen(navController, viewModel)
            }
            composable("backpack") {
                BackpackScreen(navController, viewModel)
            }
            composable("agency") {
                AgencyScreen(navController, viewModel)
            }
            composable("help_center") {
                HelpCenterScreen(navController, viewModel)
            }
            composable(
                route = "user_profile/{uid}",
                arguments = listOf(navArgument("uid") { type = NavType.StringType })
            ) { backStackEntry ->
                val uid = backStackEntry.arguments?.getString("uid") ?: ""
                UserProfileScreen(uid, navController, viewModel)
            }
            composable(
                route = "private_chat/{peerUid}",
                arguments = listOf(navArgument("peerUid") { type = NavType.StringType })
            ) { backStackEntry ->
                val peerUid = backStackEntry.arguments?.getString("peerUid") ?: ""
                PrivateChatScreen(peerUid, navController, viewModel)
            }
            composable("social_dashboard") {
                SocialDashboardScreen(navController, viewModel)
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 1. SPLASH SCREEN
// -----------------------------------------------------------------------------
@Composable
fun SplashScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    val userProfile by viewModel.currentUserProfile.collectAsState()
    
    LaunchedEffect(Unit) {
        // Aesthetic slow scale-up and check authentication
        delay(2500)
        if (userProfile != null) {
            // Auto-login active
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        } else {
            // No saved profile, go to Auth
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Stylized Mic Icon using Canvas or standard icons with custom background
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(PrimaryNeon, PrimaryDark.copy(alpha = 0.4f))
                        )
                    )
                    .border(2.dp, AccentGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Logo",
                    tint = AccentGold,
                    modifier = Modifier.size(56.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Social Voice Chat",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            
            Text(
                text = "Connect, Vibe, and Chat Globally",
                color = TextGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(64.dp))

            SimpleLoadingAnimation(size = 40.dp)
        }
    }
}

// -----------------------------------------------------------------------------
// 2. LOGIN SCREEN
// -----------------------------------------------------------------------------
@Composable
fun LoginScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var showOtpDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome to InChat",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Select your preferred way to log in",
                color = TextGray,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Email Login card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PrimaryNeon.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .padding(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Email Login / Signup",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name (Optional)", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (email.contains("@")) {
                                isLoading = true
                                viewModel.loginWithEmail(email, name, {
                                    isLoading = false
                                    navController.navigate("profile_setup") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }, { err ->
                                    isLoading = false
                                    Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                })
                            } else {
                                Toast.makeText(context, "Please enter a valid email", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Login with Email", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Phone Login with OTP
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentGold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Phone Number & OTP",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Phone (e.g. +123456789)", color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (phoneNumber.length > 6) {
                                viewModel.loginWithPhone(phoneNumber, { simulatedOtp ->
                                    showOtpDialog = true
                                    otpCode = simulatedOtp
                                    Toast.makeText(context, "Simulated SMS OTP: $simulatedOtp", Toast.LENGTH_LONG).show()
                                }, { err ->
                                    Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                })
                            } else {
                                Toast.makeText(context, "Invalid Phone Number", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Send Verification Code", color = CosmicDarkBg, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Social & Guest Quick Logins
            Text("Or Log In Quick Via", color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Google Login
                Button(
                    onClick = {
                        viewModel.loginWithGoogle({
                            navController.navigate("profile_setup") { popUpTo("login") { inclusive = true } }
                        }, {})
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA4335)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Text("Google", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Facebook Login
                Button(
                    onClick = {
                        viewModel.loginWithFacebook({
                            navController.navigate("profile_setup") { popUpTo("login") { inclusive = true } }
                        }, {})
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Text("Facebook", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Guest Login
                Button(
                    onClick = {
                        viewModel.loginAsGuest {
                            navController.navigate("profile_setup") { popUpTo("login") { inclusive = true } }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TextGray.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Text("Guest", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        // SMS OTP Verification Modal Dialog
        if (showOtpDialog) {
            Dialog(onDismissRequest = { showOtpDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Enter OTP Code",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "A simulated OTP was sent to $phoneNumber. Hint: $otpCode",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        var userOtpInput by remember { mutableStateOf("") }
                        OutlinedTextField(
                            value = userOtpInput,
                            onValueChange = { userOtpInput = it },
                            placeholder = { Text("6-Digit Code", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            textStyle = TextStyle(textAlign = TextAlign.Center),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (userOtpInput == otpCode || userOtpInput == "123456") {
                                    showOtpDialog = false
                                    viewModel.verifyPhoneOtp(phoneNumber, otpCode, {
                                        navController.navigate("profile_setup") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }, { err ->
                                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                    })
                                } else {
                                    Toast.makeText(context, "Invalid OTP code", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Verify Code", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 3. PROFILE CREATION & SETUP SCREEN
// -----------------------------------------------------------------------------
@Composable
fun ProfileSetupScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    val profile by viewModel.currentUserProfile.collectAsState()
    
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Male") }
    var bio by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("United States") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedPhoto by remember { mutableStateOf("avatar_male_1") }

    LaunchedEffect(profile) {
        profile?.let {
            name = it.name
            username = it.username
            selectedGender = it.gender
            bio = it.bio
            selectedCountry = it.country
            selectedLanguage = it.language
            selectedPhoto = it.profilePhoto
        }
    }

    val avatars = listOf(
        "avatar_male_1", "avatar_male_2", "avatar_male_3", "avatar_male_4", "avatar_male_5",
        "avatar_female_1", "avatar_female_2", "avatar_female_3", "avatar_female_4", "avatar_female_5"
    )

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Complete Your Profile",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Set up your public card details for rooms & friendship matches",
                color = TextGray,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Profile Photo Picker
            Text("Select Profile Photo Avatar", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                avatars.forEach { avId ->
                    val isSelected = selectedPhoto == avId
                    Box(
                        modifier = Modifier
                            .clickable { selectedPhoto = avId }
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) AccentGold else TextGray.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .padding(2.dp)
                    ) {
                        AvatarImage(avatarId = avId, size = 56.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Input fields
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display Name", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Gender Cards Selector
            Text("Gender", color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Male", "Female", "Other").forEach { gender ->
                    val isSelected = selectedGender == gender
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryNeon else CosmicDarkCard
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedGender = gender }
                            .border(
                                1.dp,
                                if (isSelected) AccentGold else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (gender) {
                                    "Male" -> "Male ♂️"
                                    "Female" -> "Female ♀️"
                                    else -> "Other ⚧️"
                                },
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Country & Language Inputs (Simple dropdown selectors representation)
            OutlinedTextField(
                value = selectedCountry,
                onValueChange = { selectedCountry = it },
                label = { Text("Country / Region", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = selectedLanguage,
                onValueChange = { selectedLanguage = it },
                label = { Text("Primary Language", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio (Introduce yourself)", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = TextGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (name.isNotBlank() && username.isNotBlank()) {
                        profile?.let {
                            val finalProfile = it.copy(
                                name = name,
                                username = username,
                                gender = selectedGender,
                                bio = bio,
                                country = selectedCountry,
                                language = selectedLanguage,
                                profilePhoto = selectedPhoto
                            )
                            viewModel.updateProfile(finalProfile) {
                                navController.navigate("home") {
                                    popUpTo("profile_setup") { inclusive = true }
                                }
                            }
                        } ?: run {
                            // Backup save
                            navController.navigate("home")
                        }
                    } else {
                        Toast.makeText(navController.context, "Display Name & Username cannot be empty", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Save and Enter App",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------

// -----------------------------------------------------------------------------
// ROOMS TAB PANEL
// -----------------------------------------------------------------------------
@Composable
fun OldRoomsTab(navController: NavController, viewModel: VoiceChatViewModel) {
    val rooms by viewModel.rooms.collectAsState()
    val category by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val userProfile by viewModel.currentUserProfile.collectAsState()

    var showCreateRoomDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Chatting", "Music", "Gaming", "Ludo")

    // Filtered Rooms
    val filteredRooms = rooms.filter { room ->
        (category == "All" || room.category.equals(category, ignoreCase = true)) &&
        (searchQuery.isBlank() || room.title.contains(searchQuery, ignoreCase = true) || room.hostName.contains(searchQuery, ignoreCase = true))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarImage(avatarId = userProfile?.profilePhoto ?: "avatar_male_1", size = 44.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hello, ${userProfile?.name ?: "User"}!",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LevelBadge(level = userProfile?.level ?: 1)
                            Spacer(modifier = Modifier.width(6.dp))
                            if ((userProfile?.vipLevel ?: 0) > 0) {
                                VipBadge(level = userProfile?.vipLevel ?: 0)
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    CoinWidget(amount = userProfile?.coins ?: 0, onClick = { navController.navigate("shop") })
                }
            }

            // Hero Banner
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .border(1.dp, PrimaryNeon.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(PrimaryDark, Color(0xFF160A2D))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentGold)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LIVE EVENT", color = CosmicDarkBg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Weekly Social Stars",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Send gifts to enter the VIP Leaderboard!",
                            color = TextGray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search rooms or hosts...", color = TextGray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = CosmicDarkSurface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                singleLine = true
            )

            // Category Chips list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = cat == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PrimaryNeon else CosmicDarkSurface)
                            .border(
                                1.dp,
                                if (isSelected) AccentGold else Color.Transparent,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.selectCategory(cat) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Rooms List Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filteredRooms) { room ->
                    RoomGridItem(room = room, onClick = {
                        viewModel.joinRoom(room)
                        navController.navigate("voice_room/${room.roomId}")
                    })
                }
            }
        }

        // Floating Action Button to Create a Room
        FloatingActionButton(
            onClick = { showCreateRoomDialog = true },
            containerColor = PrimaryNeon,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("create_room_fab")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Create Room")
        }

        // Room Creation Dialog Panel
        if (showCreateRoomDialog) {
            var rTitle by remember { mutableStateOf("") }
            var rDesc by remember { mutableStateOf("") }
            var rCat by remember { mutableStateOf("Chatting") }
            var rLang by remember { mutableStateOf("English") }
            var rTags by remember { mutableStateOf("Friendly") }

            Dialog(onDismissRequest = { showCreateRoomDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Create Live Voice Room",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = rTitle,
                            onValueChange = { rTitle = it },
                            label = { Text("Room Title", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = rDesc,
                            onValueChange = { rDesc = it },
                            label = { Text("Description", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Category Pick representation
                        Text("Category", color = TextGray, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Chatting", "Music", "Gaming", "Ludo").forEach { c ->
                                val isSelected = rCat == c
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryNeon else CosmicDarkCard)
                                        .clickable { rCat = c }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(c, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = rLang,
                            onValueChange = { rLang = it },
                            label = { Text("Language", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                if (rTitle.isNotBlank()) {
                                    viewModel.createRoom(
                                        title = rTitle,
                                        category = rCat,
                                        desc = rDesc,
                                        tags = rTags.split(","),
                                        lang = rLang
                                    ) {
                                        showCreateRoomDialog = false
                                        navController.navigate("voice_room/${viewModel.currentJoinedRoom.value?.roomId ?: ""}")
                                    }
                                } else {
                                    Toast.makeText(navController.context, "Room title required", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Go Live 🎙️", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OldRoomGridItem(room: VoiceRoom, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
        modifier = Modifier
            .padding(6.dp)
            .clickable(onClick = onClick)
            .border(1.dp, TextGray.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(PrimaryDark.copy(alpha = 0.3f), Color.Transparent)
                        )
                    )
                    .padding(10.dp)
            ) {
                // Category Tag overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(6.dp))
                        .background(PrimaryNeon)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(room.category, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                // Viewer Count overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = AccentGold, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${room.viewerCount} in room", color = Color.White, fontSize = 9.sp)
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = room.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarImage(avatarId = room.hostPhoto, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = room.hostName,
                        color = TextGray,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// FRIENDS / CONVERSATIONS TAB
// -----------------------------------------------------------------------------
@Composable
fun OldSocialTab(navController: NavController, viewModel: VoiceChatViewModel) {
    val privateChats by viewModel.privateChats.collectAsState()
    val notificationLogs by viewModel.notificationLogs.collectAsState()
    var selectedFriendUid by remember { mutableStateOf<String?>(null) }
    var selectedFriendName by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }

    CosmicGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Social Hub",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (selectedFriendUid == null) {
                // Display conversation list and FCM notification logs
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Text(
                            text = "ACTIVE CONVERSATIONS",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    items(privateChats.keys.toList()) { friendUid ->
                        val messages = privateChats[friendUid] ?: emptyList()
                        val lastMsg = messages.lastOrNull()
                        val friendName = lastMsg?.senderName ?: "Friend"
                        val friendPhoto = lastMsg?.senderPhoto ?: "avatar_female_1"

                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .clickable {
                                    selectedFriendUid = friendUid
                                    selectedFriendName = friendName
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarImage(avatarId = friendPhoto, size = 44.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(friendName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        lastMsg?.content ?: "Start chatting",
                                        color = TextGray,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(NeonBlue)
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "FIREBASE CLOUD MESSAGING (FCM) LOGS",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    items(notificationLogs) { log ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp)) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = AccentGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(log, color = TextGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                // Direct message active view
                Column(modifier = Modifier.fillMaxSize()) {
                    // Chat header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicDarkSurface)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedFriendUid = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        AvatarImage(avatarId = "avatar_female_1", size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(selectedFriendName, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    // Messages box
                    val messages = privateChats[selectedFriendUid] ?: emptyList()
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages) { msg ->
                            val isMe = msg.senderUid == "me"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                            ) {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isMe) PrimaryNeon else CosmicDarkCard
                                    )
                                ) {
                                    Text(
                                        msg.content,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Msg composer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicDarkSurface)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("Send private message...", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    viewModel.sendPrivateMessage(selectedFriendUid!!, selectedFriendName, chatInput)
                                    chatInput = ""
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PrimaryNeon)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// -----------------------------------------------------------------------------
// 4. MAIN SCREEN (NAV TAB SHELL FOR PARTY, MESSAGES, SEARCH, MINE)
// -----------------------------------------------------------------------------
@Composable
fun HomeScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val profile by viewModel.currentUserProfile.collectAsState()

    var showCheckInDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showJoinByIdDialog by remember { mutableStateOf(false) }

    if (showCheckInDialog) {
        DailyCheckInDialog(profile, viewModel) { showCheckInDialog = false }
    }

    if (showNotificationsDialog) {
        NotificationsDialog(viewModel) { showNotificationsDialog = false }
    }

    if (showJoinByIdDialog) {
        JoinRoomByIdDialog(navController, viewModel) { showJoinByIdDialog = false }
    }

    Scaffold(
        topBar = {
            TopAppBarSocial(
                profile = profile,
                navController = navController,
                onOpenCheckIn = { showCheckInDialog = true },
                onOpenNotifications = { showNotificationsDialog = true },
                onSelectMineTab = { selectedTab = 3 }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CosmicDarkSurface,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Celebration, contentDescription = "Party") },
                    label = { Text("Party") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryNeon,
                        selectedTextColor = PrimaryNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray,
                        indicatorColor = PrimaryNeon.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Box {
                            Icon(Icons.Default.Mail, contentDescription = "Messages")
                            // Small unread dot
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(AccentPink)
                            )
                        }
                    },
                    label = { Text("Messages") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryNeon,
                        selectedTextColor = PrimaryNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray,
                        indicatorColor = PrimaryNeon.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text("Search") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryNeon,
                        selectedTextColor = PrimaryNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray,
                        indicatorColor = PrimaryNeon.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Mine") },
                    label = { Text("Mine") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryNeon,
                        selectedTextColor = PrimaryNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray,
                        indicatorColor = PrimaryNeon.copy(alpha = 0.2f)
                    )
                )
            }
        },
        containerColor = CosmicDarkBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "tab_switch"
            ) { targetTab ->
                when (targetTab) {
                    0 -> RoomsTab(navController, viewModel, onOpenJoinDialog = { showJoinByIdDialog = true })
                    1 -> SocialTab(navController, viewModel)
                    2 -> SearchTab(navController, viewModel)
                    3 -> MeTab(navController, viewModel)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// TOP APP BAR COMPONENT
// -----------------------------------------------------------------------------
@Composable
fun TopAppBarSocial(
    profile: UserProfile?,
    navController: NavController,
    onOpenCheckIn: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSelectMineTab: () -> Unit
) {
    Surface(
        color = CosmicDarkSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: User avatar & Level
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onSelectMineTab() }
                    .padding(4.dp)
            ) {
                AvatarImage(avatarId = profile?.profilePhoto ?: "avatar_male_1", size = 36.dp)
                Spacer(modifier = Modifier.width(6.dp))
                LevelBadge(level = profile?.level ?: 1)
            }

            // Center: Coin & Diamond Stats Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                CoinWidget(
                    amount = profile?.coins ?: 0,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("shop") }
                )
                DiamondWidget(
                    amount = profile?.diamonds ?: 0,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("shop") }
                )
            }

            // Right: Navigation Icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(onClick = onOpenCheckIn, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Daily Check-in",
                        tint = AccentGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = { navController.navigate("shop") }, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Wallet",
                        tint = NeonBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onOpenNotifications, modifier = Modifier.size(34.dp)) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AccentPink)
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// DIALOG COMPONETS
// -----------------------------------------------------------------------------
@Composable
fun DailyCheckInDialog(profile: UserProfile?, viewModel: VoiceChatViewModel, onDismiss: () -> Unit) {
    var claimedDay by remember { mutableStateOf<Int?>(null) }
    val daysRewards = listOf(50, 100, 150, 200, 250, 300, 500)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
            modifier = Modifier
                .padding(16.dp)
                .border(1.dp, PrimaryNeon.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Daily Check-In",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Collect daily coins to boost your level!",
                    color = TextGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Day cards Grid representation
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (day in 1..4) {
                            val reward = daysRewards[day - 1]
                            val isClaimed = claimedDay != null && claimedDay!! >= day
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isClaimed) PrimaryNeon.copy(alpha = 0.2f) else CosmicDarkCard)
                                    .border(1.dp, if (isClaimed) PrimaryNeon else Color.Transparent, RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Day $day", color = TextGray, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("🪙$reward", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    if (isClaimed) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(10.dp))
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (day in 5..7) {
                            val reward = daysRewards[day - 1]
                            val isClaimed = claimedDay != null && claimedDay!! >= day
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isClaimed) PrimaryNeon.copy(alpha = 0.2f) else CosmicDarkCard)
                                    .border(1.dp, if (isClaimed) PrimaryNeon else Color.Transparent, RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Day $day", color = TextGray, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("🪙$reward", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    if (isClaimed) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(10.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (claimedDay == null) {
                    Button(
                        onClick = {
                            claimedDay = 1
                            viewModel.claimDailyReward(100, 1)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Claim Day 1 (+100 🪙)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Check-In Complete!", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsDialog(viewModel: VoiceChatViewModel, onDismiss: () -> Unit) {
    val logs by viewModel.notificationLogs.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
            modifier = Modifier
                .padding(16.dp)
                .border(1.dp, PrimaryNeon.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Alerts",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (logs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No system notifications", color = TextGray, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(logs.reversed()) { log ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = AccentGold, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(log, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JoinRoomByIdDialog(navController: NavController, viewModel: VoiceChatViewModel, onDismiss: () -> Unit) {
    var searchId by remember { mutableStateOf("") }
    val rooms by viewModel.rooms.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Join Room by ID", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchId,
                    onValueChange = { searchId = it },
                    label = { Text("Room ID", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = PrimaryNeon,
                        unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val target = rooms.find { it.roomId == searchId || it.roomId.contains(searchId) }
                        if (target != null) {
                            viewModel.joinRoom(target)
                            onDismiss()
                            navController.navigate("voice_room/${target.roomId}")
                        } else {
                            Toast.makeText(navController.context, "Room not found", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Join Live Voice 🎙️", color = Color.White)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// PARTY TAB / PAGE
// -----------------------------------------------------------------------------
@Composable
fun RoomsTab(navController: NavController, viewModel: VoiceChatViewModel, onOpenJoinDialog: () -> Unit) {
    val rooms by viewModel.rooms.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    var searchFilterText by remember { mutableStateOf("") }
    var showCreateRoomDialog by remember { mutableStateOf(false) }

    // Sliding banner state
    val banners = listOf(
        Triple("Weekly Social Stars", "Send gifts to enter the VIP Leaderboard!", "Weekly Event"),
        Triple("PUBG Mobile Masters", "Join Room #101 to register!", "Tournament"),
        Triple("Vibe Master Open Mic", "Sing and win 5000 diamonds!", "Open Mic")
    )
    var activeBannerIndex by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            activeBannerIndex = (activeBannerIndex + 1) % banners.size
        }
    }

    // Room Filtering States
    var selectedCountry by remember { mutableStateOf("All") }
    var selectedLanguage by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("All") } // "All", "Public", "Locked"
    var selectedSort by remember { mutableStateOf("Trending") } // "Trending", "New"

    var showFilterSheet by remember { mutableStateOf(false) }

    val countriesList = listOf("All", "USA", "India", "Germany", "UAE", "Saudi Arabia")
    val languagesList = listOf("All", "English", "Arabic", "Hindi", "Spanish", "Urdu")

    // Apply multiple filters
    val filteredRooms = rooms.filter { r ->
        (selectedCategory == "All" || r.category.equals(selectedCategory, ignoreCase = true)) &&
        (searchFilterText.isBlank() || r.title.contains(searchFilterText, ignoreCase = true) || r.roomId.contains(searchFilterText) || r.hostName.contains(searchFilterText, ignoreCase = true)) &&
        (selectedCountry == "All" || r.language.contains(selectedCountry, ignoreCase = true)) &&
        (selectedLanguage == "All" || r.language.equals(selectedLanguage, ignoreCase = true)) &&
        (selectedStatus == "All" || (selectedStatus == "Public" && r.viewerCount >= 0) || (selectedStatus == "Locked" && r.viewerCount < 0))
    }.sortedByDescending { if (selectedSort == "New") it.createdAt else it.viewerCount.toLong() }

    // Simulated refresh state
    var isRefreshing by remember { mutableStateOf(false) }
    val refreshScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Sliding Hero Banner Slider
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .border(1.dp, PrimaryNeon.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .clickable {
                        Toast.makeText(navController.context, "Registered for ${banners[activeBannerIndex].first}!", Toast.LENGTH_SHORT).show()
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(PrimaryDark, Color(0xFF1E0736))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentGold)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(banners[activeBannerIndex].third, color = CosmicDarkBg, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = banners[activeBannerIndex].first,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = banners[activeBannerIndex].second,
                            color = TextGray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Quick Buttons Grid Panel
            Text(
                text = "QUICK PORTAL",
                color = TextGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick Portal Cards
                PortalQuickCard(icon = Icons.Default.AddBox, title = "Create Room", color = PrimaryNeon) {
                    showCreateRoomDialog = true
                }
                PortalQuickCard(icon = Icons.Default.Login, title = "Join Room", color = AccentGold) {
                    onOpenJoinDialog()
                }
                PortalQuickCard(icon = Icons.Default.Verified, title = "Official", color = NeonBlue) {
                    selectedStatus = "All"
                    viewModel.selectCategory("Chatting")
                }
                PortalQuickCard(icon = Icons.Default.Star, title = "Popular", color = AccentPink) {
                    selectedSort = "Trending"
                }
                PortalQuickCard(icon = Icons.Default.ShareLocation, title = "Nearby", color = Color.Green) {
                    Toast.makeText(navController.context, "Location permission simulation granted", Toast.LENGTH_SHORT).show()
                }
                PortalQuickCard(icon = Icons.Default.NewReleases, title = "New Rooms", color = Color.Cyan) {
                    selectedSort = "New"
                }
            }

            // OFFICIAL EVENT HUB SECTION
            var selectedEventCategory by remember { mutableStateOf("Daily") }
            val eventItems = listOf(
                Triple("Daily Star Streamer", "Accumulate 1000 popularity points today to win the Daily Medal badge!", "Daily"),
                Triple("Weekly Voice Kingdom", "Top agency with most microphone minutes this week gets VIP frame custom reward!", "Weekly"),
                Triple("Monthly PK Legends", "Win 15 PK matches in a single month to win 5000 diamonds directly!", "Monthly"),
                Triple("Holi/Eid Festival Beats 🎨", "Festival special! Send Event gifts inside any room to activate Holi splash animations!", "Festival")
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Text("Official Event Hub 🏆", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Daily", "Weekly", "Monthly", "Festival").forEach { cat ->
                        val isSel = selectedEventCategory == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) PrimaryNeon.copy(alpha = 0.2f) else CosmicDarkCard)
                                .border(1.dp, if (isSel) PrimaryNeon else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable { selectedEventCategory = cat }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat, color = if (isSel) Color.White else TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                val currentEvent = eventItems.find { it.third == selectedEventCategory }
                if (currentEvent != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AccentPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(AccentOrange, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(currentEvent.third.uppercase(), color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(currentEvent.first, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(currentEvent.second, color = TextGray, fontSize = 11.sp)
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    Toast.makeText(navController.context, "Registered for ${currentEvent.first}! Let's stream and win!", Toast.LENGTH_LONG).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                                modifier = Modifier.fillMaxWidth().height(32.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Participate Now 🚀", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Categories horizontal picker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Chatting", "Music", "Gaming", "Ludo", "Friendship").forEach { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PrimaryNeon else CosmicDarkSurface)
                            .border(1.dp, if (isSelected) AccentGold else Color.Transparent, RoundedCornerShape(16.dp))
                            .clickable { viewModel.selectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(cat, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Room Filter trigger bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FilterList, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Filters: $selectedSort • $selectedLanguage • $selectedCountry",
                        color = TextWhite,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "Configure",
                    color = PrimaryNeon,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { showFilterSheet = true }
                        .padding(4.dp)
                )
            }

            // Pull to Refresh indicator
            if (isRefreshing) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryNeon, modifier = Modifier.size(24.dp))
                }
            }

            // Infinite scroll trigger / Rooms List
            if (filteredRooms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No live rooms match the filters", color = TextGray, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = {
                            selectedCountry = "All"
                            selectedLanguage = "All"
                            selectedStatus = "All"
                            selectedSort = "Trending"
                            viewModel.selectCategory("All")
                        }) {
                            Text("Reset Filters", color = PrimaryNeon)
                        }
                    }
                }
            } else {
                // Layout rooms grid list
                val chunkedRooms = filteredRooms.chunked(2)
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    chunkedRooms.forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { r ->
                                Box(modifier = Modifier.weight(1f)) {
                                    RoomGridItem(room = r) {
                                        viewModel.joinRoom(r)
                                        navController.navigate("voice_room/${r.roomId}")
                                    }
                                }
                            }
                            if (pair.size < 2) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Pull-To-Refresh simulate button at bottom
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        refreshScope.launch {
                            isRefreshing = true
                            delay(1200)
                            isRefreshing = false
                            Toast.makeText(navController.context, "Rooms list refreshed!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pull to Refresh", color = Color.White, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }

        // Floating creation button
        FloatingActionButton(
            onClick = { showCreateRoomDialog = true },
            containerColor = PrimaryNeon,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
                .testTag("create_room_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create Room")
        }

        // Filters Bottom Sheet Modal Dialog
        if (showFilterSheet) {
            Dialog(onDismissRequest = { showFilterSheet = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("Filter Voice Rooms", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Country Filter
                        Text("Country", color = TextGray, fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            countriesList.forEach { c ->
                                val isSelected = selectedCountry == c
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryNeon else CosmicDarkCard)
                                        .clickable { selectedCountry = c }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(c, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Language Filter
                        Text("Language", color = TextGray, fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            languagesList.forEach { l ->
                                val isSelected = selectedLanguage == l
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryNeon else CosmicDarkCard)
                                        .clickable { selectedLanguage = l }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(l, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Status Filter
                        Text("Room Accessibility", color = TextGray, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("All", "Public", "Locked").forEach { st ->
                                val isSelected = selectedStatus == st
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryNeon else CosmicDarkCard)
                                        .clickable { selectedStatus = st }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(st, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Sort filter
                        Text("Sort By", color = TextGray, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Trending", "New").forEach { s ->
                                val isSelected = selectedSort == s
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryNeon else CosmicDarkCard)
                                        .clickable { selectedSort = s }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(s, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { showFilterSheet = false },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Apply Filters", color = Color.White)
                        }
                    }
                }
            }
        }

        // Room Creation Dialog Panel
        if (showCreateRoomDialog) {
            var rTitle by remember { mutableStateOf("") }
            var rDesc by remember { mutableStateOf("") }
            var rCat by remember { mutableStateOf("Chatting") }
            var rLang by remember { mutableStateOf("English") }
            var rTags by remember { mutableStateOf("Friendly") }
            var rCover by remember { mutableStateOf("gradient_purple") }
            var rCountry by remember { mutableStateOf("United States") }
            var rIsPublic by remember { mutableStateOf(true) }
            var rPassword by remember { mutableStateOf("") }
            var rIsFriendsOnly by remember { mutableStateOf(false) }
            var rMaxUsers by remember { mutableStateOf(50) }
            var rAllowGifts by remember { mutableStateOf(true) }
            var rAllowBgm by remember { mutableStateOf(true) }

            Dialog(onDismissRequest = { showCreateRoomDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Create Live Voice Room",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = rTitle,
                            onValueChange = { rTitle = it },
                            label = { Text("Room Title", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = rDesc,
                            onValueChange = { rDesc = it },
                            label = { Text("Description", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Category Selection
                        Text("Category", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Chatting", "Music", "Gaming", "Ludo", "Love", "Family").forEach { c ->
                                val isSelected = rCat == c
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryNeon else CosmicDarkCard)
                                        .clickable { rCat = c }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(c, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        // Cover Gradient Selector
                        Text("Room Theme Cover", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val covers = listOf(
                                "gradient_purple" to Brush.linearGradient(listOf(Color(0xFF512DA8), Color(0xFF1A237E))),
                                "gradient_sunset" to Brush.linearGradient(listOf(Color(0xFFD81B60), Color(0xFFFF8F00))),
                                "gradient_ocean" to Brush.linearGradient(listOf(Color(0xFF00ACC1), Color(0xFF0D47A1))),
                                "gradient_neon" to Brush.linearGradient(listOf(Color(0xFF00E676), Color(0xFF00B0FF)))
                            )
                            covers.forEach { (key, brush) ->
                                val isSelected = rCover == key
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(brush)
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) AccentGold else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { rCover = key }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        // Language and Country
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = rLang,
                                onValueChange = { rLang = it },
                                label = { Text("Language", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon,
                                    unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = rCountry,
                                onValueChange = { rCountry = it },
                                label = { Text("Country", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon,
                                    unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        // Max Capacity selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Max Capacity", color = Color.White, fontSize = 13.sp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(10, 20, 50, 100).forEach { cap ->
                                    val isSelected = rMaxUsers == cap
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSelected) PrimaryNeon else CosmicDarkCard)
                                            .clickable { rMaxUsers = cap }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("$cap", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        // Accessibility checkboxes
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CosmicDarkCard)
                                .clickable { rIsPublic = !rIsPublic }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Public Room", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Anyone can join and listen in", color = TextGray, fontSize = 10.sp)
                            }
                            Switch(
                                checked = rIsPublic,
                                onCheckedChange = { rIsPublic = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (!rIsPublic) {
                            OutlinedTextField(
                                value = rPassword,
                                onValueChange = { rPassword = it },
                                label = { Text("Room Password (Required)", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon,
                                    unfocusedBorderColor = TextGray.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CosmicDarkCard)
                                .clickable { rIsFriendsOnly = !rIsFriendsOnly }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Friends Only", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Only friends can enter the room", color = TextGray, fontSize = 10.sp)
                            }
                            Switch(
                                checked = rIsFriendsOnly,
                                onCheckedChange = { rIsFriendsOnly = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        // Extra capabilities (Gifts and BGM)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CosmicDarkCard)
                                    .clickable { rAllowGifts = !rAllowGifts }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Allow Gifts", color = Color.White, fontSize = 11.sp)
                                Switch(
                                    checked = rAllowGifts,
                                    onCheckedChange = { rAllowGifts = it },
                                    modifier = Modifier.scale(0.8f),
                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CosmicDarkCard)
                                    .clickable { rAllowBgm = !rAllowBgm }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Allow BGM", color = Color.White, fontSize = 11.sp)
                                Switch(
                                    checked = rAllowBgm,
                                    onCheckedChange = { rAllowBgm = it },
                                    modifier = Modifier.scale(0.8f),
                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                if (rTitle.isNotBlank()) {
                                    if (!rIsPublic && rPassword.isBlank()) {
                                        Toast.makeText(navController.context, "Password required for private rooms", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.createRoom(
                                            title = rTitle,
                                            category = rCat,
                                            desc = rDesc,
                                            tags = rTags.split(","),
                                            lang = rLang,
                                            coverImage = rCover,
                                            country = rCountry,
                                            isPublic = rIsPublic,
                                            password = rPassword,
                                            isFriendsOnly = rIsFriendsOnly,
                                            maxUsers = rMaxUsers,
                                            allowGifts = rAllowGifts,
                                            allowBgm = rAllowBgm
                                        ) {
                                            showCreateRoomDialog = false
                                            navController.navigate("voice_room/${viewModel.currentJoinedRoom.value?.roomId ?: ""}")
                                        }
                                    }
                                } else {
                                    Toast.makeText(navController.context, "Room title required", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Go Live 🎙️", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortalQuickCard(icon: ImageVector, title: String, color: Color, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
        modifier = Modifier
            .width(100.dp)
            .clickable(onClick = onClick)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
fun RoomGridItem(room: VoiceRoom, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
        modifier = Modifier
            .padding(6.dp)
            .clickable(onClick = onClick)
            .border(1.dp, TextGray.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(PrimaryDark.copy(alpha = 0.3f), Color.Transparent)
                        )
                    )
                    .padding(10.dp)
            ) {
                // Category Tag overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(6.dp))
                        .background(PrimaryNeon)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(room.category, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }

                // VIP Badge Indicator Overlay if viewer is high
                if (room.viewerCount > 5) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(6.dp))
                            .background(AccentGold)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("VIP", color = CosmicDarkBg, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Viewer Count overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = AccentGold, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${room.viewerCount} in room", color = Color.White, fontSize = 8.sp)
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = room.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarImage(avatarId = room.hostPhoto, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.hostName,
                            color = TextGray,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "🎙️ ${room.language} • USA",
                            color = PrimaryNeon,
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// MESSAGES TAB / PAGE (MESSAGES CENTER & CHATS)
// -----------------------------------------------------------------------------
@Composable
fun SocialTab(navController: NavController, viewModel: VoiceChatViewModel) {
    val privateChats by viewModel.privateChats.collectAsState()
    val notificationLogs by viewModel.notificationLogs.collectAsState()
    var selectedFriendUid by remember { mutableStateOf<String?>(null) }
    var selectedFriendName by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }

    // Simulated pending requests
    val friendRequests = remember { mutableStateListOf("LudoStar_X", "Arabic_Prince", "VibeQueen_👑") }

    CosmicGradientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Messages Portal",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { navController.navigate("social_dashboard") },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.People, contentDescription = "Social Hub", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Social Hub", color = Color.White, fontSize = 12.sp)
                }
            }

            if (selectedFriendUid == null) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    // 1. Friend Requests Section
                    if (friendRequests.isNotEmpty()) {
                        item {
                            Text(
                                text = "PENDING FRIEND REQUESTS (${friendRequests.size})",
                                color = AccentGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }
                        items(friendRequests) { req ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 4.dp)
                                    .border(1.dp, AccentGold.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AvatarImage(avatarId = "avatar_female_2", size = 32.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(req, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = {
                                                friendRequests.remove(req)
                                                Toast.makeText(navController.context, "Added $req as Friend!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Accept", fontSize = 10.sp, color = Color.White)
                                        }
                                        Button(
                                            onClick = { friendRequests.remove(req) },
                                            colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkSurface),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Decline", fontSize = 10.sp, color = TextGray)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Chats list
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "CONVERSATIONS",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    val activeChats = privateChats.keys.toList()
                    if (activeChats.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No active chats yet. Go to Search to find friends!", color = TextGray, fontSize = 12.sp)
                            }
                        }
                    }

                    items(activeChats) { friendUid ->
                        val messages = privateChats[friendUid] ?: emptyList()
                        val lastMsg = messages.lastOrNull()
                        val friendName = lastMsg?.senderName ?: "Friend"
                        val friendPhoto = lastMsg?.senderPhoto ?: "avatar_female_1"

                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .clickable {
                                    selectedFriendUid = friendUid
                                    selectedFriendName = friendName
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarImage(avatarId = friendPhoto, size = 44.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(friendName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        lastMsg?.content ?: "Click to open chat panel",
                                        color = TextGray,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(NeonBlue)
                                )
                            }
                        }
                    }

                    // 3. System logs / alerts
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "SYSTEM MESSAGES & ALERTS",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .border(1.dp, PrimaryNeon.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        ) {
                            Row(modifier = Modifier.padding(14.dp)) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Official Security Officer", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Ensure your account is linked to Firebase Authentication to prevent loss of custom coins and user levels.", color = TextGray, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    items(notificationLogs) { log ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp)) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = AccentGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(log, color = TextGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                // Direct private chat composer
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicDarkSurface)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedFriendUid = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        AvatarImage(avatarId = "avatar_female_1", size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(selectedFriendName, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    // Direct message items LazyColumn
                    val messages = privateChats[selectedFriendUid] ?: emptyList()
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages) { msg ->
                            val isMe = msg.senderUid == "me"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                            ) {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isMe) PrimaryNeon else CosmicDarkCard
                                    )
                                ) {
                                    Text(
                                        msg.content,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Message composer bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicDarkSurface)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("Send private message...", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    viewModel.sendPrivateMessage(selectedFriendUid!!, selectedFriendName, chatInput)
                                    chatInput = ""
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PrimaryNeon)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SEARCH TAB / PAGE
// -----------------------------------------------------------------------------
@Composable
fun SearchTab(navController: NavController, viewModel: VoiceChatViewModel) {
    var searchQueryText by remember { mutableStateOf("") }
    val rooms by viewModel.rooms.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()

    val matchedRooms = if (searchQueryText.isBlank()) emptyList() else {
        rooms.filter {
            it.title.contains(searchQueryText, ignoreCase = true) ||
            it.roomId.contains(searchQueryText) ||
            it.hostName.contains(searchQueryText, ignoreCase = true)
        }
    }

    val matchedUsers = if (searchQueryText.isBlank()) emptyList() else {
        allUsers.filter {
            it.uid.contains(searchQueryText) ||
            it.name.contains(searchQueryText, ignoreCase = true) ||
            it.username.contains(searchQueryText, ignoreCase = true)
        }
    }

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Search Directory", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQueryText,
                onValueChange = { searchQueryText = it },
                placeholder = { Text("Search by User ID, Room ID, Name...", color = TextGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = CosmicDarkSurface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Suggestions chips
            Text("POPULAR TOPICS", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Music Live", "Room #102", "Ludo", "Official").forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CosmicDarkSurface)
                            .clickable { searchQueryText = chip }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(chip, color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Display matching suggestions list
            if (searchQueryText.isBlank()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ManageSearch, contentDescription = null, tint = TextGray.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Type above to discover live rooms & creators", color = TextGray, fontSize = 12.sp)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    if (matchedUsers.isNotEmpty()) {
                        item {
                            Text("MATCHED CREATORS", color = AccentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        items(matchedUsers) { user ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        navController.navigate("user_profile/${user.uid}")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AvatarImage(avatarId = user.profilePhoto, size = 36.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(user.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("User ID: ${user.uid} • @${user.username}", color = TextGray, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (matchedRooms.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("MATCHED LIVE ROOMS", color = PrimaryNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        items(matchedRooms) { room ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        viewModel.joinRoom(room)
                                        navController.navigate("voice_room/${room.roomId}")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AvatarImage(avatarId = room.hostPhoto, size = 36.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(room.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Host: ${room.hostName} • ID: ${room.roomId}", color = TextGray, fontSize = 11.sp)
                                        }
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray)
                                }
                            }
                        }
                    }

                    if (matchedUsers.isEmpty() && matchedRooms.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                                Text("No matches found. Try another query!", color = TextGray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// PROFILE / MINE TAB PANEL
// -----------------------------------------------------------------------------
@Composable
fun MeTab(navController: NavController, viewModel: VoiceChatViewModel) {
    val profile by viewModel.currentUserProfile.collectAsState()
    val rooms by viewModel.rooms.collectAsState()

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "My Identity",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Profile info card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PrimaryNeon.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarImage(avatarId = profile?.profilePhoto ?: "avatar_male_1", size = 64.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.name ?: "User Name", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("@${profile?.username ?: "username"}", color = TextGray, fontSize = 12.sp)
                            Text("UID: ${profile?.uid?.take(8) ?: "N/A"}", color = PrimaryNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LevelBadge(level = profile?.level ?: 1)
                                VipBadge(level = profile?.vipLevel ?: 0)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(profile?.bio ?: "No bio added yet.", color = TextWhite, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(14.dp))

                    // Followers Stats Row Clickable
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem("Followers", profile?.followers ?: 0) {
                            Toast.makeText(navController.context, "Loading Followers list...", Toast.LENGTH_SHORT).show()
                        }
                        ProfileStatItem("Following", profile?.following ?: 0) {
                            Toast.makeText(navController.context, "Loading Following list...", Toast.LENGTH_SHORT).show()
                        }
                        ProfileStatItem("Friends", profile?.friends ?: 0) {
                            Toast.makeText(navController.context, "Loading Friends list...", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Coins & Diamond & Beans cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Coins", color = TextGray, fontSize = 10.sp)
                        Text("${profile?.coins ?: 0} 🪙", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Diamonds", color = TextGray, fontSize = 10.sp)
                        Text("${profile?.diamonds ?: 0} 💎", color = NeonBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Beans", color = TextGray, fontSize = 10.sp)
                        Text("${profile?.beans ?: 0} 🫘", color = AccentPink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            // ACHIEVEMENTS, TITLES & MISSION REWARDS CENTER
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentGold.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Achievements & Mission Rewards", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AccentGold.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LEVEL ${profile?.level ?: 1}", color = AccentGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Medals Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("🏅 PK Legend", "Won 10+ PK Matches", Color.Green),
                            Triple("👑 Voice Star", "5+ Hours on Stage", AccentPink),
                            Triple("💎 Elite Giver", "Sent Premium Gift", AccentGold),
                            Triple("🛡️ Shield", "Loyal Agency Member", NeonBlue)
                        ).forEach { (title, desc, color) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CosmicDarkSurface)
                                    .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(desc, fontSize = 8.sp, color = TextGray, textAlign = TextAlign.Center)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Daily Mission Board 🎯", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Missions List
                    listOf(
                        Triple("Daily Attendance Log Check-in", "Reward: +10 Coins", true),
                        Triple("Send any Gift to active room host", "Reward: +50 Diamonds", false),
                        Triple("Speak on Voice Stage for 5 Mins", "Reward: +100 XP (Level up)", false)
                    ).forEach { (task, reward, claimed) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CosmicDarkSurface)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text(reward, color = AccentPink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                            }
                            
                            Button(
                                onClick = {
                                    if (!claimed) {
                                        val user = profile
                                        if (user != null) {
                                            val updatedUser = user.copy(
                                                coins = user.coins + if (reward.contains("Coins")) 10 else 0,
                                                diamonds = user.diamonds + if (reward.contains("Diamonds")) 50 else 0,
                                                level = user.level + if (reward.contains("XP")) 1 else 0
                                            )
                                            viewModel.updateProfile(updatedUser)
                                            Toast.makeText(navController.context, "Reward Claimed! Balance updated! 🎉", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (claimed) Color.Gray.copy(alpha = 0.3f) else PrimaryNeon
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(24.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                enabled = !claimed
                            ) {
                                Text(if (claimed) "Claimed ✓" else "Claim", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation menus
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuRow(icon = Icons.Default.ShoppingCart, title = "VIP Store & Coins Shop") {
                        navController.navigate("shop")
                    }
                    Divider(color = CosmicDarkSurface)
                    ProfileMenuRow(icon = Icons.Default.Edit, title = "Edit Profile Details") {
                        navController.navigate("profile_setup")
                    }
                    Divider(color = CosmicDarkSurface)
                    ProfileMenuRow(icon = Icons.Default.WorkspacePremium, title = "VIP Privilege Center") {
                        navController.navigate("vip_center")
                    }
                    Divider(color = CosmicDarkSurface)
                    ProfileMenuRow(icon = Icons.Default.Backpack, title = "My Backpack Items") {
                        navController.navigate("backpack")
                    }
                    Divider(color = CosmicDarkSurface)
                    ProfileMenuRow(icon = Icons.Default.Business, title = "Agency Portal") {
                        navController.navigate("agency")
                    }
                    Divider(color = CosmicDarkSurface)
                    ProfileMenuRow(icon = Icons.Default.HelpCenter, title = "FAQs & Help Center") {
                        navController.navigate("help_center")
                    }
                    Divider(color = CosmicDarkSurface)
                    ProfileMenuRow(icon = Icons.Default.Settings, title = "Settings") {
                        navController.navigate("settings")
                    }
                    if (profile?.email?.trim()?.lowercase() == "ebadulhoque1234567890@gmail.com") {
                        Divider(color = CosmicDarkSurface)
                        ProfileMenuRow(icon = Icons.Default.Security, title = "Admin Panel", iconColor = AccentGold) {
                            navController.navigate("admin_panel")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // User's Rooms Section
            val userRooms = rooms.filter { it.hostUid == profile?.uid }
            if (userRooms.isNotEmpty()) {
                Text("My Owned Voice Rooms", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                userRooms.forEach { r ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                viewModel.joinRoom(r)
                                navController.navigate("voice_room/${r.roomId}")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(r.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryNeon)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Enter Room", color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.logout()
                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Log Out Account", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ProfileStatItem(label: String, count: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Text(count.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = TextGray, fontSize = 11.sp)
    }
}

@Composable
fun ProfileMenuRow(icon: ImageVector, title: String, iconColor: Color = PrimaryNeon, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp))
    }
}

// -----------------------------------------------------------------------------
// NEW SUB-PAGES (SETTINGS, VIP CENTER, BACKPACK, AGENCY, HELP CENTER)
// -----------------------------------------------------------------------------
@Composable
fun SettingsScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    var selectedLanguage by remember { mutableStateOf("English") }
    var pmToggle by remember { mutableStateOf(true) }
    var roomToggle by remember { mutableStateOf(true) }
    var privacyToggle by remember { mutableStateOf(false) }

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("App Preferences", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Theme Setting
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Dark Display Theme", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Toggles custom neon theme styling", color = TextGray, fontSize = 11.sp)
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.setDarkMode(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                    )
                }
            }

            // Language Selector setting
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("App Language", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Currently: $selectedLanguage", color = TextGray, fontSize = 11.sp)
                    }
                    Row {
                        listOf("English", "Arabic", "Hindi").forEach { lang ->
                            val isSelected = selectedLanguage == lang
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) PrimaryNeon else CosmicDarkSurface)
                                    .clickable { selectedLanguage = lang }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(lang, color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("NOTIFICATIONS", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)

            // Notifications toggles
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Private Messages Alert", color = Color.White, fontSize = 13.sp)
                        Switch(checked = pmToggle, onCheckedChange = { pmToggle = it })
                    }
                    Divider(color = CosmicDarkSurface)
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Room Invitation Alerts", color = Color.White, fontSize = 13.sp)
                        Switch(checked = roomToggle, onCheckedChange = { roomToggle = it })
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("PRIVACY & BLOCKED LIST", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)

            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hide Online Status", color = Color.White, fontSize = 13.sp)
                        Switch(checked = privacyToggle, onCheckedChange = { privacyToggle = it })
                    }
                    Divider(color = CosmicDarkSurface)
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Blocked Users list (0)", color = Color.White, fontSize = 13.sp)
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Secure Cloud Portal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Firebase Services: Connected & Secure\nDatabase Latency: ~24ms (Simulation Active)\nVersion: 1.4.1 (Stable Release)", color = TextGray, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun VipCenterScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    val profile by viewModel.currentUserProfile.collectAsState()

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("VIP Privilege Center", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Current vip level status card
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("MY VIP LEVEL Status", color = TextGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VipBadge(level = profile?.vipLevel ?: 0)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if ((profile?.vipLevel ?: 0) > 0) "All Privileges Active!" else "No Active VIP Privileges",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("EXCLUSIVE VIP PERKS LIST", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)

            // Grid of exclusive perks
            val perks = listOf(
                Pair("Gold Mic Ring", "An exclusive glowing aura around your mic seat in rooms."),
                Pair("Entry Announcer", "Displays a neon floating notification when you join any room."),
                Pair("Chat bubble decoration", "Custom pink neon frame around your text messages."),
                Pair("Special Badge Status", "Displays exclusive Bronze, Silver, Gold badges on profile.")
            )

            perks.forEach { p ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(p.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(p.second, color = TextGray, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navController.navigate("shop") },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Go to Store to Upgrade VIP Level", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BackpackScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    val items = remember {
        mutableStateListOf(
            Triple("Gold Crown Badge", "Equipped on profile display card", true),
            Triple("Neon Entry Aura", "Floating announcement wave upon entering", false),
            Triple("Microphone Glow Frame", "Glowing neon circle on speaker seats", false),
            Triple("Golden Chat Bubble", "Pre-set bubble overlay", false)
        )
    }

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("My Backpack Items", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(items) { index, item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(item.second, color = TextGray, fontSize = 11.sp)
                            }
                            Button(
                                onClick = {
                                    items[index] = item.copy(third = !item.third)
                                    val text = if (!item.third) "Equipped ${item.first}!" else "Unequipped ${item.first}."
                                    Toast.makeText(navController.context, text, Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = if (item.third) PrimaryNeon else CosmicDarkSurface),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (item.third) "Equipped" else "Equip", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Agency Center", "Family System", "Leaderboard", "Admin Panel", "Recharge")
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 56.dp) // Leave space for global app bar
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.testTag("agency_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "Club Hub & Billing",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                // Dark mode toggle in header
                IconButton(onClick = { viewModel.setDarkMode(!isDarkMode) }) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = AccentGold
                    )
                }
            }

            // Scrollable Tab Selector
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = PrimaryNeon,
                edgePadding = 16.dp,
                divider = {},
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = PrimaryNeon
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selectedContentColor = PrimaryNeon,
                        unselectedContentColor = TextGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tab Content Frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> AgencyTabContent(viewModel, navController)
                    1 -> FamilyTabContent(viewModel, navController)
                    2 -> LeaderboardTabContent(viewModel)
                    3 -> AdminTabContent(viewModel)
                    4 -> RechargeTabContent(viewModel)
                }
            }
        }
    }
}

// =============================================================================
// SUB-TAB 1: AGENCY CENTER
// =============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyTabContent(viewModel: VoiceChatViewModel, navController: NavController) {
    val agencies by viewModel.agencies.collectAsState()
    val me by viewModel.currentUserProfile.collectAsState()
    val appNotifications by viewModel.appNotifications.collectAsState()
    val context = navController.context

    val myAgency = agencies.find { it.members.contains(me?.uid ?: "") }

    var showCreateDialog by remember { mutableStateOf(false) }
    var createName by remember { mutableStateOf("") }
    var createDesc by remember { mutableStateOf("") }
    var selectedLogo by remember { mutableStateOf("agency_logo_1") }
    var selectedCover by remember { mutableStateOf("gradient_purple") }

    var showInviteDialog by remember { mutableStateOf(false) }
    var inviteTargetUid by remember { mutableStateOf("") }

    var showQrDialog by remember { mutableStateOf(false) }
    var showAnnounceDialog by remember { mutableStateOf(false) }
    var announceText by remember { mutableStateOf("") }

    var showEventDialog by remember { mutableStateOf(false) }
    var eventTitle by remember { mutableStateOf("") }
    var eventDesc by remember { mutableStateOf("") }
    var eventHoursOffset by remember { mutableStateOf("24") }

    if (myAgency == null) {
        // NOT IN AGENCY VIEW
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(PrimaryNeon.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Business, contentDescription = "Agency", tint = PrimaryNeon, modifier = Modifier.size(45.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Certified Host Agencies", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Join an official Agency to lock in premium streaming benefits, monthly base salaries, and host bonuses!",
                color = TextGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create Agency", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Browse Active Agencies", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text("${agencies.size} Available", color = TextGray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))

            agencies.forEach { agency ->
                val isPending = agency.pendingRequests.contains(me?.uid ?: "")
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(getGradientBrush(agency.coverImage)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                agency.name.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(agency.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(AccentGold.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("Lvl ${agency.level}", color = AccentGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(agency.description, color = TextGray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${agency.members.size} members • Owner: ${agency.ownerName}", color = TextGray.copy(alpha = 0.7f), fontSize = 10.sp)
                        }

                        Button(
                            onClick = {
                                if (!isPending) {
                                    viewModel.joinAgencyRequest(agency.id)
                                    Toast.makeText(context, "Application submitted!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPending) Color.DarkGray else AccentPurple
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isPending) "Pending" else "Apply", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    } else {
        // USER IS IN AGENCY VIEW
        val isOwner = myAgency.ownerUid == me?.uid
        val isManager = myAgency.managers.contains(me?.uid ?: "") || isOwner

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Agency Hero Cover Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(getGradientBrush(myAgency.coverImage))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Agency ID: ${myAgency.id}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { showQrDialog = true },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.QrCode, contentDescription = "QR Code", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(myAgency.name.take(1).uppercase(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(myAgency.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(AccentGold)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("Lvl ${myAgency.level}", color = CosmicDarkBg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("Owner: ${myAgency.ownerName}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            Text(myAgency.description, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Attendance Panel
            val hasCheckedIn = myAgency.attendance.contains(me?.uid ?: "")
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Attendance Check-In", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = if (hasCheckedIn) "Checked in! Earned +50 Coins." else "Check-in daily to support Agency XP and earn +50 Coins!",
                            color = if (hasCheckedIn) Color.Green else TextGray,
                            fontSize = 11.sp
                        )
                    }
                    Button(
                        onClick = {
                            if (!hasCheckedIn) {
                                viewModel.agencyAttendanceCheckIn(myAgency.id)
                                Toast.makeText(context, "Checked in! +50 Coins", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedIn) Color.DarkGray else PrimaryNeon
                        ),
                        enabled = !hasCheckedIn,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (hasCheckedIn) "Done ✓" else "Check In", color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Financial & Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Coins
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Agency Balance", color = TextGray, fontSize = 10.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = AccentGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${myAgency.coins} Coins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
                // Revenue
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Revenue", color = TextGray, fontSize = 10.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Color.Green, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$${String.format("%.2f", myAgency.revenue)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Task Board List
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Agency Daily Tasks", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text("Experience Boosters", color = PrimaryNeon, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            myAgency.tasks.forEach { task ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (task.isCompleted) Color.Green.copy(alpha = 0.15f) else PrimaryNeon.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.Star,
                                contentDescription = null,
                                tint = if (task.isCompleted) Color.Green else PrimaryNeon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                            )
                            Text(task.description, color = TextGray, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("+${task.rewardCoins} Coins", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(if (task.isCompleted) "Completed" else "Active", color = if (task.isCompleted) Color.Green else TextGray, fontSize = 9.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Announcements Box
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = AccentPink, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Agency Announcements", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        if (isManager) {
                            IconButton(onClick = { showAnnounceDialog = true }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Announcement", tint = TextGray, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (myAgency.announcements.isEmpty()) {
                        Text("No active announcements. Owners can post milestones here.", color = TextGray, fontSize = 12.sp)
                    } else {
                        myAgency.announcements.forEachIndexed { i, ann ->
                            if (i > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.DarkGray.copy(alpha = 0.4f))
                            Text("• $ann", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Events Scheduled list
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Scheduled Live Events", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                if (isManager) {
                    TextButton(onClick = { showEventDialog = true }) {
                        Text("+ Create Event", color = PrimaryNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (myAgency.events.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No scheduled events currently.", color = TextGray, fontSize = 12.sp)
                    }
                }
            } else {
                myAgency.events.forEach { event ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AccentPurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Event, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(event.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(event.description, color = TextGray, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Upcoming", color = AccentPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Agency Manager & Member Panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Agency Roster (${myAgency.members.size})", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                if (isManager) {
                    Button(
                        onClick = { showInviteDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("+ Invite Host", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))

            myAgency.members.forEach { mUid ->
                val isItMe = mUid == me?.uid
                val isTargetOwner = myAgency.ownerUid == mUid
                val isTargetManager = myAgency.managers.contains(mUid)
                val mName = if (isItMe) "You" else if (mUid == "mock_user_1") "Farid Al-Saud" else if (mUid == "mock_user_2") "Laila Nour" else if (mUid == "mock_user_3") "Samir J" else "Agency Broadcaster"

                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.DarkGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(mName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(mName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                if (isTargetOwner) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AccentGold)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text("Owner", color = CosmicDarkBg, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isTargetManager) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AccentPurple)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text("Manager", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(if (isTargetOwner) "Chief Executive" else "Authorized Host", color = TextGray, fontSize = 10.sp)
                        }

                        // Owner actions
                        if (isOwner && !isItMe) {
                            var expandedMenu by remember { mutableStateOf(false) }
                            Box {
                                IconButton(onClick = { expandedMenu = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextGray)
                                }
                                DropdownMenu(
                                    expanded = expandedMenu,
                                    onDismissRequest = { expandedMenu = false },
                                    modifier = Modifier.background(CosmicDarkSurface)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(if (isTargetManager) "Demote Manager" else "Promote Manager", color = Color.White) },
                                        onClick = {
                                            viewModel.promoteAgencyManager(myAgency.id, mUid, !isTargetManager)
                                            expandedMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Kick Member", color = Color.Red) },
                                        onClick = {
                                            viewModel.removeAgencyMember(myAgency.id, mUid)
                                            expandedMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Transfer Ownership", color = AccentGold) },
                                        onClick = {
                                            viewModel.transferAgencyOwnership(myAgency.id, mUid)
                                            expandedMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pending Approvals Panel (For Owners/Managers)
            if (isManager && myAgency.pendingRequests.isNotEmpty()) {
                Text("Join Applications", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                myAgency.pendingRequests.forEach { applicantUid ->
                    val applicantName = if (applicantUid == "mock_user_9") "Fatima Saudi" else "New Broadcaster ID: $applicantUid"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(applicantName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.approveAgencyMember(myAgency.id, applicantUid, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(28.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Reject", color = Color.White, fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { viewModel.approveAgencyMember(myAgency.id, applicantUid, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(28.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Approve", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Leave / Disband Agency Button
            Button(
                onClick = {
                    if (isOwner) {
                        viewModel.deleteAgency(myAgency.id)
                        Toast.makeText(context, "Agency Disbanded", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.leaveAgency(myAgency.id)
                        Toast.makeText(context, "Left Agency", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, Color.Red),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isOwner) "Disband Agency Permanently" else "Leave Agency", color = Color.Red, fontWeight = FontWeight.Bold)
            }
        }
    }

    // CREATE AGENCY DIALOG
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = CosmicDarkSurface,
            title = { Text("Establish New Agency", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = createName,
                        onValueChange = { createName = it },
                        label = { Text("Agency Name", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = createDesc,
                        onValueChange = { createDesc = it },
                        label = { Text("Slogan / Description", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Logo Styling", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("agency_logo_1", "agency_logo_2", "agency_logo_3").forEach { logo ->
                            val isSel = selectedLogo == logo
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (logo == "agency_logo_1") AccentPurple else if (logo == "agency_logo_2") AccentGold else AccentPink)
                                    .border(
                                        width = if (isSel) 2.dp else 0.dp,
                                        color = if (isSel) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedLogo = logo }
                            )
                        }
                    }

                    Text("Cover Background Style", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("gradient_purple", "gradient_sunset", "gradient_ocean").forEach { cover ->
                            val isSel = selectedCover == cover
                            Box(
                                modifier = Modifier
                                    .height(30.dp)
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(getGradientBrush(cover))
                                    .border(
                                        width = if (isSel) 2.dp else 0.dp,
                                        color = if (isSel) Color.White else Color.Transparent,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable { selectedCover = cover }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (createName.isNotBlank()) {
                            viewModel.createAgency(createName, createDesc, selectedLogo, selectedCover)
                            showCreateDialog = false
                            createName = ""
                            createDesc = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
                ) {
                    Text("Create", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }

    // QR CODE DISPLAY DIALOG
    if (showQrDialog && myAgency != null) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = CosmicDarkSurface,
            title = { Text(myAgency.name, color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agency Verification QR Code", color = TextGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Drawing simulated high-fidelity QR Code blocks
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val qrSize = size.width
                            val step = qrSize / 10f
                            // Outer corners
                            drawRect(Color.Black, size = androidx.compose.ui.geometry.Size(step * 3, step * 3))
                            drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(step, step), size = androidx.compose.ui.geometry.Size(step, step))

                            drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(qrSize - step * 3, 0f), size = androidx.compose.ui.geometry.Size(step * 3, step * 3))
                            drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(qrSize - step * 2, step), size = androidx.compose.ui.geometry.Size(step, step))

                            drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, qrSize - step * 3), size = androidx.compose.ui.geometry.Size(step * 3, step * 3))
                            drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(step, qrSize - step * 2), size = androidx.compose.ui.geometry.Size(step, step))

                            // Random scatter blocks for QR code representation
                            for (i in 3..7) {
                                for (j in 3..7) {
                                    if ((i + j) % 2 == 0) {
                                        drawRect(
                                            Color.Black,
                                            topLeft = androidx.compose.ui.geometry.Offset(i * step, j * step),
                                            size = androidx.compose.ui.geometry.Size(step, step)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Scan to instantly join or view roster",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Invite Link: infriend.app/agency/${myAgency.id}",
                        color = PrimaryNeon,
                        fontSize = 11.sp,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            Toast.makeText(context, "Link copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showQrDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                ) {
                    Text("Close", color = Color.White)
                }
            }
        )
    }

    // POST ANNOUNCEMENT DIALOG
    if (showAnnounceDialog && myAgency != null) {
        AlertDialog(
            onDismissRequest = { showAnnounceDialog = false },
            containerColor = CosmicDarkSurface,
            title = { Text("Post Announcement", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = announceText,
                    onValueChange = { announceText = it },
                    label = { Text("Write bulletin post...", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (announceText.isNotBlank()) {
                            viewModel.postAgencyAnnouncement(myAgency.id, announceText)
                            showAnnounceDialog = false
                            announceText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
                ) {
                    Text("Publish", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnounceDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }

    // SCHEDULE EVENT DIALOG
    if (showEventDialog && myAgency != null) {
        AlertDialog(
            onDismissRequest = { showEventDialog = false },
            containerColor = CosmicDarkSurface,
            title = { Text("Schedule Roster Event", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = eventTitle,
                        onValueChange = { eventTitle = it },
                        label = { Text("Event Title", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = eventDesc,
                        onValueChange = { eventDesc = it },
                        label = { Text("Description", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = eventHoursOffset,
                        onValueChange = { eventHoursOffset = it },
                        label = { Text("Hours from now to start", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (eventTitle.isNotBlank()) {
                            val hours = eventHoursOffset.toLongOrNull() ?: 24L
                            val start = System.currentTimeMillis() + hours * 3600000L
                            viewModel.createAgencyEvent(myAgency.id, eventTitle, eventDesc, start)
                            showEventDialog = false
                            eventTitle = ""
                            eventDesc = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
                ) {
                    Text("Create", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEventDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }

    // INVITE HOST DIALOG
    if (showInviteDialog && myAgency != null) {
        val users by viewModel.allUsers.collectAsState()
        val filterInvitees = users.filter { !myAgency.members.contains(it.uid) }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            containerColor = CosmicDarkSurface,
            title = { Text("Send Agency Invitation", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Recruit certified influencers immediately to boost your Diamond yield:", color = TextGray, fontSize = 11.sp)
                    OutlinedTextField(
                        value = inviteTargetUid,
                        onValueChange = { inviteTargetUid = it },
                        label = { Text("Search by User ID / UID", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Suggestions:", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.height(110.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        Column {
                            filterInvitees.forEach { u ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { inviteTargetUid = u.uid }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(u.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("(UID: ${u.uid})", color = TextGray, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inviteTargetUid.isNotBlank()) {
                            viewModel.inviteUserToAgency(myAgency.id, inviteTargetUid)
                            showInviteDialog = false
                            inviteTargetUid = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
                ) {
                    Text("Invite", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }
}

// Helper to resolve cover image strings to brush gradients
fun getGradientBrush(cover: String): Brush {
    return when (cover) {
        "gradient_purple" -> Brush.linearGradient(listOf(AccentPurple, PrimaryDark))
        "gradient_sunset" -> Brush.linearGradient(listOf(AccentPink, AccentOrange))
        "gradient_ocean" -> Brush.linearGradient(listOf(Color(0xFF00C6FF), Color(0xFF0072FF)))
        "gradient_neon" -> Brush.linearGradient(listOf(PrimaryNeon, AccentGold))
        else -> Brush.linearGradient(listOf(Color.DarkGray, Color.Black))
    }
}

// =============================================================================
// SUB-TAB 2: FAMILY SYSTEM
// =============================================================================
@Composable
fun FamilyTabContent(viewModel: VoiceChatViewModel, navController: NavController) {
    val families by viewModel.families.collectAsState()
    val me by viewModel.currentUserProfile.collectAsState()
    val context = navController.context

    val myFamily = families.find { it.members.contains(me?.uid ?: "") }

    var showCreateDialog by remember { mutableStateOf(false) }
    var createName by remember { mutableStateOf("") }
    var createDesc by remember { mutableStateOf("") }
    var selectedLogo by remember { mutableStateOf("family_logo_1") }

    var showInviteDialog by remember { mutableStateOf(false) }
    var inviteTargetUid by remember { mutableStateOf("") }

    if (myFamily == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(AccentPink.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Group, contentDescription = "Family", tint = AccentPink, modifier = Modifier.size(45.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Establish Your Family Tree", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Clans and Families are social groups. Gather with friends, level up your family badge, and win family tournament wars!",
                color = TextGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                modifier = Modifier.fillMaxWidth(0.8f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Found Family", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Active Families", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text("${families.size} Clans", color = TextGray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))

            families.forEach { fam ->
                val isPending = fam.pendingRequests.contains(me?.uid ?: "")
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(getGradientBrush(fam.coverImage)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                fam.name.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(fam.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(AccentPink.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("Lvl ${fam.level}", color = AccentPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(fam.description, color = TextGray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${fam.members.size} active • Founder: ${fam.ownerName}", color = TextGray.copy(alpha = 0.7f), fontSize = 10.sp)
                        }

                        Button(
                            onClick = {
                                if (!isPending) {
                                    viewModel.joinFamilyRequest(fam.id)
                                    Toast.makeText(context, "Request to join sent!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPending) Color.DarkGray else AccentPink
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isPending) "Pending" else "Join", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    } else {
        // IN FAMILY PANEL
        val isOwner = myFamily.ownerUid == me?.uid
        val isManager = myFamily.managers.contains(me?.uid ?: "") || isOwner
        val hasCheckedIn = myFamily.attendance.contains(me?.uid ?: "")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Family Card Profile
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(getGradientBrush(myFamily.coverImage)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(myFamily.name.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(myFamily.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(AccentPink)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("Lvl ${myFamily.level}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("Family ID: ${myFamily.id} • Founder: ${myFamily.ownerName}", color = TextGray, fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(myFamily.description, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Check-In card
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Family Daily Attendance", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = if (hasCheckedIn) "Attendance completed! +30 Coins rewarded." else "Tap check-in to boost family clan XP! +30 Coins",
                            color = if (hasCheckedIn) Color.Green else TextGray,
                            fontSize = 11.sp
                        )
                    }
                    Button(
                        onClick = {
                            if (!hasCheckedIn) {
                                viewModel.familyAttendanceCheckIn(myFamily.id)
                                Toast.makeText(context, "Checked-in! +30 Coins", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCheckedIn) Color.DarkGray else AccentPink
                        ),
                        enabled = !hasCheckedIn,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (hasCheckedIn) "Done" else "Sign In", color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tasks & Achievements list
            Text("Family Clan Objectives", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            myFamily.tasks.forEach { t ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (t.isCompleted) Icons.Default.CheckCircle else Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = if (t.isCompleted) Color.Green else AccentPink,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(t.description, color = TextGray, fontSize = 10.sp)
                        }
                        Text("+${t.rewardCoins} Coins", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Family Members
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Family Brotherhood (${myFamily.members.size})", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                if (isManager) {
                    TextButton(onClick = { showInviteDialog = true }) {
                        Text("+ Recruit Member", color = AccentPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            myFamily.members.forEach { mUid ->
                val mName = if (mUid == me?.uid) "You" else if (mUid == "mock_user_4") "Ahmed Cairo" else if (mUid == "mock_user_5") "Zainab Gulf" else "Clan Guardian"
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.DarkGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(mName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(mName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        if (myFamily.ownerUid == mUid) {
                            Text("Founder", color = AccentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Brother", color = TextGray, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Disband / Leave Family
            Button(
                onClick = {
                    if (isOwner) {
                        viewModel.deleteFamily(myFamily.id)
                        Toast.makeText(context, "Family dissolved permanently.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.leaveFamily(myFamily.id)
                        Toast.makeText(context, "You left the Family.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, Color.Red),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isOwner) "Disband Family Permanently" else "Leave Family", color = Color.Red, fontWeight = FontWeight.Bold)
            }
        }
    }

    // CREATE DIALOG
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = CosmicDarkSurface,
            title = { Text("Establish New Family", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = createName,
                        onValueChange = { createName = it },
                        label = { Text("Family Name", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentPink, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = createDesc,
                        onValueChange = { createDesc = it },
                        label = { Text("Family Statement / Slogan", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentPink, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (createName.isNotBlank()) {
                            viewModel.createFamily(createName, createDesc, selectedLogo, "gradient_sunset")
                            showCreateDialog = false
                            createName = ""
                            createDesc = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink)
                ) {
                    Text("Found Clan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }

    // RECRUIT FAMILY DIALOG
    if (showInviteDialog && myFamily != null) {
        val users by viewModel.allUsers.collectAsState()
        val filterInvitees = users.filter { !myFamily.members.contains(it.uid) }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            containerColor = CosmicDarkSurface,
            title = { Text("Invite to Family", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inviteTargetUid,
                        onValueChange = { inviteTargetUid = it },
                        label = { Text("Search User ID", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentPink, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Online Friends:", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.height(110.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        Column {
                            filterInvitees.forEach { u ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { inviteTargetUid = u.uid }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(u.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("(UID: ${u.uid})", color = TextGray, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inviteTargetUid.isNotBlank()) {
                            viewModel.inviteUserToFamily(myFamily.id, inviteTargetUid)
                            showInviteDialog = false
                            inviteTargetUid = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink)
                ) {
                    Text("Invite", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }
}

// =============================================================================
// SUB-TAB 3: LEADERBOARDS (Daily, Weekly, Monthly, All-Time)
// =============================================================================
@Composable
fun LeaderboardTabContent(viewModel: VoiceChatViewModel) {
    var selectedCategory by remember { mutableStateOf(0) }
    val categories = listOf("Top Users", "Rooms", "Hosts", "Agencies", "Families", "Gifters", "VIPs")

    var selectedPeriod by remember { mutableStateOf(0) }
    val periods = listOf("Daily", "Weekly", "Monthly", "All-Time")

    val allUsers by viewModel.allUsers.collectAsState()
    val agencies by viewModel.agencies.collectAsState()
    val families by viewModel.families.collectAsState()
    val rooms by viewModel.rooms.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Categories Horizontal bar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories.size) { index ->
                val isSel = selectedCategory == index
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSel) PrimaryNeon else CosmicDarkCard)
                        .clickable { selectedCategory = index }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        categories[index],
                        color = if (isSel) Color.White else TextGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Time Period selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CosmicDarkCard)
                .padding(3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            periods.forEachIndexed { idx, p ->
                val isSel = selectedPeriod == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSel) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                        .clickable { selectedPeriod = idx }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        p,
                        color = if (isSel) PrimaryNeon else TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sort data based on tab selection
        val rankList = remember(selectedCategory, allUsers, agencies, families, rooms) {
            when (selectedCategory) {
                0 -> allUsers.sortedByDescending { it.level }.map { Pair(it.name, "${it.level} Lvl") }
                1 -> rooms.sortedByDescending { it.viewerCount }.map { Pair(it.title, "${it.viewerCount} viewers") }
                2 -> allUsers.sortedByDescending { it.totalGiftsReceived }.map { Pair(it.name, "${it.totalGiftsReceived} Gained") }
                3 -> agencies.sortedByDescending { it.revenue }.map { Pair(it.name, "$${String.format("%.0f", it.revenue)} Rev") }
                4 -> families.sortedByDescending { it.level }.map { Pair(it.name, "Lvl ${it.level} Clan") }
                5 -> allUsers.sortedByDescending { it.coins }.map { Pair(it.name, "${it.coins} Sent") }
                else -> allUsers.filter { it.vipLevel > 0 }.sortedByDescending { it.vipLevel }.map { Pair(it.name, "VIP ${it.vipLevel}") }
            }
        }

        if (rankList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No data available for this ranking tier.", color = TextGray, fontSize = 13.sp)
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top 3 Visual Podium
                PodiumVisualizer(rankList)

                Spacer(modifier = Modifier.height(16.dp))

                // Positions 4+
                rankList.drop(3).forEachIndexed { index, item ->
                    val actualRank = index + 4
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#$actualRank",
                                color = TextGray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.DarkGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.first.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                item.first,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                item.second,
                                color = AccentGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PodiumVisualizer(rankList: List<Pair<String, String>>) {
    val second = rankList.getOrNull(1)
    val first = rankList.getOrNull(0)
    val third = rankList.getOrNull(2)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        // #2 Podium
        if (second != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFFC0C0C0), CircleShape) // Silver
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(second.first.take(1).uppercase(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(second.first, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(second.second, color = Color(0xFFC0C0C0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("2nd", color = Color(0xFFC0C0C0), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // #1 Podium
        if (first != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1.1f)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .border(3.dp, AccentGold, CircleShape) // Gold
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(first.first.take(1).uppercase(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(first.first, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(first.second, color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(85.dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("1st", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }

        // #3 Podium
        if (third != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFFCD7F32), CircleShape) // Bronze
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(third.first.take(1).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(third.first, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(third.second, color = Color(0xFFCD7F32), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(45.dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("3rd", color = Color(0xFFCD7F32), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

// =============================================================================
// SUB-TAB 4: SYSTEM ADMINISTRATION PANEL (Staff Terminal)
// =============================================================================
@Composable
fun AdminTabContent(viewModel: VoiceChatViewModel) {
    var adminSubTab by remember { mutableStateOf(0) }
    val menu = listOf("Reports Hub", "User Mods", "Broadcasters & Clans", "Billing", "System Alerts")

    val reports by viewModel.reports.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val agencies by viewModel.agencies.collectAsState()
    val families by viewModel.families.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    var targetUserUid by remember { mutableStateOf("") }
    var adjustCoinsAmount by remember { mutableStateOf("10000") }
    var adjustDiamondsAmount by remember { mutableStateOf("1000") }
    var adjustVipLevel by remember { mutableStateOf("3") }

    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }

    var bannerTitle by remember { mutableStateOf("") }
    var bannerGradient by remember { mutableStateOf("gradient_neon") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Horiz scroll sub tabs
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(menu.size) { i ->
                val isSel = adminSubTab == i
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSel) Color.White else Color.White.copy(alpha = 0.05f))
                        .clickable { adminSubTab = i }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(menu[i], color = if (isSel) CosmicDarkBg else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sub Panel Render
        Box(modifier = Modifier.weight(1f)) {
            when (adminSubTab) {
                0 -> {
                    // REPORT CENTER
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("Abuse & Content Infringement Reports", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (reports.isEmpty()) {
                            Text("Excellent! Zero active incident tickets.", color = Color.Green, fontSize = 12.sp)
                        } else {
                            reports.forEach { rep ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Ticket: ${rep.id}", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(if (rep.status == "pending") Color.Red.copy(alpha = 0.15f) else Color.Green.copy(alpha = 0.15f))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text(rep.status.uppercase(), color = if (rep.status == "pending") Color.Red else Color.Green, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Reporter: ${rep.reporterName} (UID: ${rep.reporterUid})", color = Color.White, fontSize = 11.sp)
                                        Text("Target [${rep.targetType.uppercase()}]: ${rep.targetName} (ID: ${rep.targetId})", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("Reason: ${rep.reason}", color = AccentGold, fontSize = 11.sp)

                                        if (rep.status == "pending") {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { viewModel.resolveReport(rep.id, "dismissed") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                                    modifier = Modifier.height(30.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                                ) {
                                                    Text("Dismiss", color = Color.White, fontSize = 11.sp)
                                                }
                                                Button(
                                                    onClick = {
                                                        viewModel.adminBanUser(rep.targetId)
                                                        viewModel.resolveReport(rep.id, "reviewed")
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                                    modifier = Modifier.height(30.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                                ) {
                                                    Text("Approve & Ban Target", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // USER MODERATION
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Real-Time User Wallet & Badges Adjustments", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        OutlinedTextField(
                            value = targetUserUid,
                            onValueChange = { targetUserUid = it },
                            label = { Text("Select User UID", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("User Directory Suggestions (Tap to target):", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            allUsers.take(4).forEach { u ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { targetUserUid = u.uid }
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${u.name} (Lvl ${u.level})", color = Color.White, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("UID: ${u.uid}", color = TextGray, fontSize = 10.sp)
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = adjustCoinsAmount,
                                onValueChange = { adjustCoinsAmount = it },
                                label = { Text("Set Coins", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val coins = adjustCoinsAmount.toIntOrNull() ?: 0
                                    viewModel.adminSetCoins(targetUserUid, coins)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Update", color = Color.White)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = adjustDiamondsAmount,
                                onValueChange = { adjustDiamondsAmount = it },
                                label = { Text("Set Diamonds", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val diamonds = adjustDiamondsAmount.toIntOrNull() ?: 0
                                    viewModel.adminSetDiamonds(targetUserUid, diamonds)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Update", color = Color.White)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = adjustVipLevel,
                                onValueChange = { adjustVipLevel = it },
                                label = { Text("VIP Level (0-5)", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val vip = adjustVipLevel.toIntOrNull() ?: 0
                                    viewModel.adminSetVipLevel(targetUserUid, vip)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Set VIP", color = Color.White)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.adminBanUser(targetUserUid) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Ban Account", color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.adminUnbanUser(targetUserUid) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Unban User", color = Color.White)
                            }
                        }
                    }
                }
                2 -> {
                    // CLANS & BROADCASTERS DIRECTORY
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("Active Agencies", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        agencies.forEach { ag ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ag.name, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("ID: ${ag.id} • Owner: ${ag.ownerName} • Members: ${ag.members.size}", color = TextGray, fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.adminDeleteAgency(ag.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f)),
                                        border = BorderStroke(1.dp, Color.Red),
                                        modifier = Modifier.height(30.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Delete", color = Color.Red, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Active Families", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        families.forEach { fam ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fam.name, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("ID: ${fam.id} • Founder: ${fam.ownerName} • Members: ${fam.members.size}", color = TextGray, fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.adminDeleteFamily(fam.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f)),
                                        border = BorderStroke(1.dp, Color.Red),
                                        modifier = Modifier.height(30.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Delete", color = Color.Red, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    // BILLING & TRANSACTION LOGS
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("System Transactions & Cashouts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        transactions.forEach { tx ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("TX: ${tx.id}", color = TextGray, fontSize = 10.sp)
                                        Text(tx.status.uppercase(), color = if (tx.status == "completed") Color.Green else if (tx.status == "pending") AccentGold else Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("User: ${tx.userName} (ID: ${tx.userUid})", color = Color.White, fontSize = 12.sp)
                                    Text("Action: ${tx.type.uppercase()}", color = Color.White, fontSize = 11.sp)
                                    Text("Value: ${tx.amount} Coins • cashout equivalent: $${String.format("%.2f", tx.currencyAmount)}", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                                    if (tx.status == "pending" && tx.type == "withdraw") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { viewModel.adminApproveWithdrawal(tx.id, false) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text("Reject", color = Color.White, fontSize = 10.sp)
                                            }
                                            Button(
                                                onClick = { viewModel.adminApproveWithdrawal(tx.id, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text("Approve Payout", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    // SYSTEM ALERTS & ADS BANNER MANAGER
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Send Global Broadcast Alert", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        OutlinedTextField(
                            value = alertTitle,
                            onValueChange = { alertTitle = it },
                            label = { Text("Notification Title", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = alertMessage,
                            onValueChange = { alertMessage = it },
                            label = { Text("Broadcast Message Content", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (alertTitle.isNotBlank() && alertMessage.isNotBlank()) {
                                    viewModel.adminSendGlobalNotification(alertTitle, alertMessage)
                                    alertTitle = ""
                                    alertMessage = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Broadcast Globally Now", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Add Marketing Carousel Banner", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        OutlinedTextField(
                            value = bannerTitle,
                            onValueChange = { bannerTitle = it },
                            label = { Text("Banner Title", color = TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("gradient_neon", "gradient_purple", "gradient_sunset").forEach { style ->
                                val isSel = bannerGradient == style
                                Box(
                                    modifier = Modifier
                                        .height(30.dp)
                                        .weight(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(getGradientBrush(style))
                                        .border(if (isSel) 2.dp else 0.dp, Color.White, RoundedCornerShape(4.dp))
                                        .clickable { bannerGradient = style },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(style.replace("gradient_", "").uppercase(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (bannerTitle.isNotBlank()) {
                                    viewModel.adminAddBanner(bannerTitle, bannerGradient)
                                    bannerTitle = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Inject Carousel Banner", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// SUB-TAB 5: RECHARGE STORE
// =============================================================================
@Composable
fun RechargeTabContent(viewModel: VoiceChatViewModel) {
    val me by viewModel.currentUserProfile.collectAsState()
    val packages by viewModel.rechargePackages.collectAsState()
    val context = LocalContext.current

    var selectedPackageForCheckout by remember { mutableStateOf<RechargePackage?>(null) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var selectedPaymentMethod by remember { mutableStateOf("google_play") }
    var simPaymentProgress by remember { mutableStateOf(false) }
    var upiIdInput by remember { mutableStateOf("") }
    var razorpayCardNo by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Gold Wallet Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AccentGold, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Your Wallet Balance", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = AccentGold, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${me?.coins ?: 0}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Coins", color = TextGray, fontSize = 14.sp)
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AccentPurple.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AccentPink, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${me?.diamonds ?: 0} Dia", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { showWithdrawDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = AccentPink, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cashout Diamonds to Bank/UPI 💸", color = AccentPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Select Coin Package", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        // Grid Layout of packages
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            packages.chunked(2).forEach { rowPackages ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowPackages.forEach { pkg ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedPackageForCheckout = pkg }
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = AccentGold, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("${pkg.coins} Coins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(AccentPink.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("+${pkg.bonusDiamonds} Bonus Dia", color = AccentPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(PrimaryNeon)
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$${pkg.priceUsd}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    if (rowPackages.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    // CHECKOUT SIMULATION BOTTOM SHEET / DIALOG WITH ALL PAYMENT CHANNELS
    val coroutineScope = rememberCoroutineScope()
    if (selectedPackageForCheckout != null) {
        val pkg = selectedPackageForCheckout!!
        AlertDialog(
            onDismissRequest = { if (!simPaymentProgress) selectedPackageForCheckout = null },
            containerColor = CosmicDarkSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Green, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Secure Payment Integration", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (simPaymentProgress) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(color = PrimaryNeon, modifier = Modifier.size(36.dp))
                            Text("Processing via ${selectedPaymentMethod.uppercase()}...", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Securing sandbox token...", color = TextGray, fontSize = 10.sp)
                        }
                    } else {
                        Text("Select Payment Gateway", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        
                        // Payment Method Selection Grid
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "upi" to "📱 UPI / NetBanking",
                                "razorpay" to "💳 Razorpay Gateway",
                                "google_play" to "🤖 Google Play Billing",
                                "apple_iap" to "🍏 Apple In-App Purchase"
                            ).forEach { (id, label) ->
                                val isSel = selectedPaymentMethod == id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) PrimaryNeon.copy(alpha = 0.15f) else CosmicDarkCard)
                                        .border(1.dp, if (isSel) PrimaryNeon else Color.DarkGray, RoundedCornerShape(8.dp))
                                        .clickable { selectedPaymentMethod = id }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSel,
                                        onClick = { selectedPaymentMethod = id },
                                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryNeon, unselectedColor = Color.Gray)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(label, color = if (isSel) Color.White else TextGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        HorizontalDivider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 4.dp))

                        // Dynamic Input Fields
                        if (selectedPaymentMethod == "upi") {
                            OutlinedTextField(
                                value = upiIdInput,
                                onValueChange = { upiIdInput = it },
                                label = { Text("Enter UPI ID (e.g. name@paytm)", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (selectedPaymentMethod == "razorpay") {
                            OutlinedTextField(
                                value = razorpayCardNo,
                                onValueChange = { razorpayCardNo = it },
                                label = { Text("Card Number / NetBanking User", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryNeon, unfocusedBorderColor = Color.DarkGray
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Order Summary
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Product:", color = TextGray, fontSize = 11.sp)
                                    Text("${pkg.coins} Gold Coins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Bonus:", color = TextGray, fontSize = 11.sp)
                                    Text("+${pkg.bonusDiamonds} Dia", color = AccentPink, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Amount Due:", color = TextGray, fontSize = 11.sp)
                                    Text("$${pkg.priceUsd} USD", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (!simPaymentProgress) {
                    Button(
                        onClick = {
                            if (selectedPaymentMethod == "upi" && upiIdInput.isBlank()) {
                                Toast.makeText(context, "Please enter your UPI ID", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (selectedPaymentMethod == "razorpay" && razorpayCardNo.isBlank()) {
                                Toast.makeText(context, "Please enter Razorpay card details", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            simPaymentProgress = true
                            coroutineScope.launch {
                                kotlinx.coroutines.delay(1200)
                                viewModel.adminRechargeUser("me", pkg.coins)
                                simPaymentProgress = false
                                selectedPackageForCheckout = null
                                Toast.makeText(context, "Successfully recharged ${pkg.coins} Coins via ${selectedPaymentMethod.uppercase()}! 🎉", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
                    ) {
                        Text("Pay Securely", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                if (!simPaymentProgress) {
                    TextButton(onClick = { selectedPackageForCheckout = null }) {
                        Text("Cancel", color = TextGray)
                    }
                }
            }
        )
    }

    // DIAMOND WITHDRAWAL DIALOG
    if (showWithdrawDialog) {
        var withdrawAmountStr by remember { mutableStateOf("") }
        var withdrawPayoutMethod by remember { mutableStateOf("upi") }
        var withdrawDetails by remember { mutableStateOf("") }
        val eligibleDiamonds = me?.diamonds ?: 0

        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            containerColor = CosmicDarkSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = AccentPink, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Request Diamonds Payout", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Eligible: $eligibleDiamonds Diamonds", color = AccentPink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Rate: 100 Diamonds = $1.00 USD cashout", color = TextGray, fontSize = 10.sp)

                    OutlinedTextField(
                        value = withdrawAmountStr,
                        onValueChange = { withdrawAmountStr = it },
                        label = { Text("Diamonds to Cashout", color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentPink, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Select Payout Method", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("upi" to "📱 UPI", "bank" to "🏦 Bank", "paypal" to "💳 PayPal").forEach { (id, label) ->
                            val isSel = withdrawPayoutMethod == id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) AccentPink.copy(alpha = 0.2f) else CosmicDarkCard)
                                    .border(1.dp, if (isSel) AccentPink else Color.DarkGray, RoundedCornerShape(8.dp))
                                    .clickable { withdrawPayoutMethod = id }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSel) Color.White else TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = withdrawDetails,
                        onValueChange = { withdrawDetails = it },
                        label = {
                            Text(
                                when (withdrawPayoutMethod) {
                                    "upi" -> "Enter UPI ID (e.g. name@okhdfc)"
                                    "bank" -> "Enter Bank Name, A/C No, IFSC"
                                    else -> "Enter PayPal Email Address"
                                },
                                color = TextGray
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentPink, unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = withdrawAmountStr.toIntOrNull() ?: 0
                        if (amt <= 0) {
                            Toast.makeText(context, "Enter a valid amount", Toast.LENGTH_SHORT).show()
                        } else if (amt > eligibleDiamonds) {
                            Toast.makeText(context, "Insufficient diamonds balance", Toast.LENGTH_SHORT).show()
                        } else if (withdrawDetails.isBlank()) {
                            Toast.makeText(context, "Please provide transfer details", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.submitWithdrawal(amt, withdrawPayoutMethod.uppercase(), withdrawDetails)
                            showWithdrawDialog = false
                            Toast.makeText(context, "Withdrawal request of $amt Diamonds submitted! Admin will approve shortly.", Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink)
                ) {
                    Text("Request Withdrawal", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }
}

@Composable
fun HelpCenterScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    var searchQueryHelp by remember { mutableStateOf("") }
    var expandedQuestion by remember { mutableStateOf<Int?>(null) }
    var showSupportChat by remember { mutableStateOf(false) }

    val faqsList = listOf(
        Pair("How to earn diamonds?", "Receive gifts from audiences inside live voice rooms. They are converted directly to diamonds and added to your profile balance."),
        Pair("What are Beans?", "Beans are gained by hosts during active microphone streaming. You can exchange beans for real payouts or store coin packages."),
        Pair("How to report a user?", "Tap on the user's avatar inside any voice room and click on the 'Report Abuse' red icon button in the sheet popup."),
        Pair("Lost coins or rewards?", "The app maintains real-time listeners with Firebase Firestore database. Ensure you are authenticated to secure your coin cache.")
    )

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("FAQ & Help Desk", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = searchQueryHelp,
                onValueChange = { searchQueryHelp = it },
                placeholder = { Text("Search help topics...", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = CosmicDarkSurface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("FREQUENTLY ASKED QUESTIONS", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            faqsList.forEachIndexed { idx, item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedQuestion = if (expandedQuestion == idx) null else idx
                            }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (expandedQuestion == idx) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = PrimaryNeon
                            )
                        }
                        if (expandedQuestion == idx) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.second, color = TextGray, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showSupportChat = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chat with Live Support Desk", color = Color.White, fontWeight = FontWeight.Bold)
            }

            if (showSupportChat) {
                Dialog(onDismissRequest = { showSupportChat = false }) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Live Help Desk Desk", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Agent InFriend Support: Hello! All databases are synced. How can I assist you with your coins or level?", color = TextGray, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { showSupportChat = false },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Close Support Window", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 5. INTERACTIVE VOICE ROOM SCREEN
// -----------------------------------------------------------------------------
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VoiceRoomScreen(roomId: String, navController: NavController, viewModel: VoiceChatViewModel) {
    val room by viewModel.currentJoinedRoom.collectAsState()
    val messages by viewModel.activeRoomMessages.collectAsState()
    val userProfile by viewModel.currentUserProfile.collectAsState()
    var chatMessageText by remember { mutableStateOf("") }
    var showGiftsDrawer by remember { mutableStateOf(false) }
    var activeGiftAnimation by remember { mutableStateOf<String?>(null) }

    // Dialogs/Sheets controls
    var showInfoDialog by remember { mutableStateOf(false) }
    var selectedSeatForAction by remember { mutableStateOf<VoiceSeat?>(null) }
    var showRequestsDialog by remember { mutableStateOf(false) }
    var showHostToolsDialog by remember { mutableStateOf(false) }
    var showRoomProfileDialog by remember { mutableStateOf(false) }
    var showToolsDialog by remember { mutableStateOf(false) }

    // Interactive Emoji & Expression System States
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showExpressionPicker by remember { mutableStateOf(false) }
    val lastExpressionSentTimes = remember { mutableStateMapOf<String, Long>() }
    var showAdminCustomPackDialog by remember { mutableStateOf(false) }

    // BGM System States
    var showMusicCenter by remember { mutableStateOf(false) }

    // Tools - Music substates
    var activeSong by remember { mutableStateOf("No track selected") }
    var isPlayingMusic by remember { mutableStateOf(false) }
    var musicProgress by remember { mutableStateOf(0f) }

    // Tools - Games substates
    var selectedGameTab by remember { mutableStateOf("none") } // "none", "wheel", "dice", "card"
    var isSpinningWheel by remember { mutableStateOf(false) }
    var wheelAngle by remember { mutableStateOf(0f) }
    var wheelResult by remember { mutableStateOf<String?>(null) }

    var isRollingDice by remember { mutableStateOf(false) }
    var diceValue by remember { mutableStateOf(1) }

    var isFlippingCard by remember { mutableStateOf(false) }
    var cardFlipped by remember { mutableStateOf(false) }
    var cardReward by remember { mutableStateOf("") }

    // RTC Audio Settings states
    var isEchoCancellationEnabled by remember { mutableStateOf(true) }
    var isNoiseSuppressionEnabled by remember { mutableStateOf(true) }

    val micPermissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val scope = rememberCoroutineScope()

    // Ensure audio record permission is requested on entering the room
    LaunchedEffect(Unit) {
        if (!micPermissionState.status.isGranted) {
            micPermissionState.launchPermissionRequest()
        }
    }

    // BGM Role and Permission Logic
    val isCurrentUserHost = room?.hostUid == userProfile?.uid
    val isCurrentUserCoHost = room?.coHosts?.contains(userProfile?.uid) == true
    val bgmPermissionMode = room?.bgmPermissionMode ?: "Admins"
    val canUserControlBgm = when (bgmPermissionMode) {
        "Host" -> isCurrentUserHost
        "CoHosts" -> isCurrentUserHost || isCurrentUserCoHost
        "Admins" -> isCurrentUserHost || isCurrentUserCoHost
        else -> isCurrentUserHost
    }

    // Dynamic continuous state synchronization observer
    val syncSongId = room?.bgmSongId ?: ""
    val syncState = room?.bgmPlaybackState ?: "STOPPED"
    val syncPosition = room?.bgmPlaybackPosition ?: 0L
    val syncControllerId = room?.bgmControllerId ?: ""

    LaunchedEffect(syncSongId, syncState, syncPosition) {
        val myUid = userProfile?.uid ?: ""
        if (syncControllerId != myUid && syncSongId.isNotEmpty()) {
            val localSongs = RoomMusicPlayer.allAvailableSongs.value
            val targetSong = localSongs.find { it.id == syncSongId }
                ?: localSongs.find { it.name == room?.bgmSongName }
                ?: LocalMusicManager.getPreloadedSongs().first()

            val currentLocalPlaying = RoomMusicPlayer.currentPlayingSong.value
            val currentLocalState = RoomMusicPlayer.playbackState.value

            if (syncState == "PLAYING") {
                if (currentLocalPlaying?.id != syncSongId || currentLocalState != "PLAYING") {
                    RoomMusicPlayer.playSongDirectly(targetSong, syncPosition)
                } else {
                    val currentPos = RoomMusicPlayer.playbackPosition.value
                    if (Math.abs(currentPos - syncPosition) > 4000) {
                        RoomMusicPlayer.seekTo(syncPosition)
                    }
                }
            } else if (syncState == "PAUSED") {
                if (currentLocalState == "PLAYING") {
                    RoomMusicPlayer.pause()
                }
            } else if (syncState == "STOPPED") {
                if (currentLocalState != "STOPPED") {
                    RoomMusicPlayer.stop()
                }
            }
        } else if (syncSongId.isEmpty()) {
            RoomMusicPlayer.stop()
        }
    }

    LaunchedEffect(room?.bgmPlaylist) {
        val syncedList = room?.bgmPlaylist ?: emptyList()
        if (syncedList.isNotEmpty()) {
            val parsed = RoomMusicPlayer.parseSerializedPlaylist(syncedList)
            if (RoomMusicPlayer.currentPlaylist.value.map { it.id } != parsed.map { it.id }) {
                RoomMusicPlayer.setPlaylistSilently(parsed)
            }
        }
    }

    if (room == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            SimpleLoadingAnimation()
        }
        return
    }

    // Dynamic cover gradient brush
    val backgroundBrush = when (room!!.coverImage) {
        "gradient_sunset" -> Brush.verticalGradient(listOf(Color(0xFF7A1B30), CosmicDarkBg))
        "gradient_ocean" -> Brush.verticalGradient(listOf(Color(0xFF0F395A), CosmicDarkBg))
        "gradient_neon" -> Brush.verticalGradient(listOf(Color(0xFF0D4C2F), CosmicDarkBg))
        else -> Brush.verticalGradient(listOf(Color(0xFF2E0854), CosmicDarkBg))
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.background(backgroundBrush)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Room Layout
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarImage(avatarId = room!!.hostPhoto, size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            modifier = Modifier.clickable { showRoomProfileDialog = true }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    room!!.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(130.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .background(AccentGold, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("ID: ${room!!.roomId.takeLast(4)}", color = CosmicDarkBg, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("Host: ${room!!.hostName} (Lv.12)", color = TextGray, fontSize = 11.sp)
                        }
                    }

                    // Top Action Badges
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryNeon.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "🔥 ${room!!.viewerCount}",
                                color = PrimaryNeon,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Info Button
                        IconButton(
                            onClick = { showInfoDialog = true },
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = "Room Info", tint = Color.White, modifier = Modifier.size(14.dp))
                        }

                        // Share Button
                        IconButton(
                            onClick = {
                                Toast.makeText(navController.context, "Room link copied to clipboard and shared with friends! 🚀", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(14.dp))
                        }

                        // Exit button
                        IconButton(
                            onClick = {
                                viewModel.leaveRoom()
                                navController.popBackStack()
                            },
                            modifier = Modifier
                                .size(28.dp)
                                .background(AccentPink.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Exit", tint = AccentPink, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                // Low Latency Sound Diagnostics bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.15f))
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp).background(Color.Green, CircleShape))
                        Text("RTC Connected • 24ms (Ultra-Low Latency)", color = TextGray, fontSize = 9.sp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "AEC: " + if (isEchoCancellationEnabled) "ON" else "OFF",
                            color = if (isEchoCancellationEnabled) NeonBlue else TextGray,
                            fontSize = 8.sp,
                            modifier = Modifier.clickable { isEchoCancellationEnabled = !isEchoCancellationEnabled }
                        )
                        Text(
                            text = "ANS: " + if (isNoiseSuppressionEnabled) "ON" else "OFF",
                            color = if (isNoiseSuppressionEnabled) NeonBlue else TextGray,
                            fontSize = 8.sp,
                            modifier = Modifier.clickable { isNoiseSuppressionEnabled = !isNoiseSuppressionEnabled }
                        )
                    }
                }

                // Dynamic Seating Grid (up to 20 seats, chunked in rows of 4)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val maxSeatsCount = room!!.maxSeats.coerceIn(8, 20)
                    val activeSeats = room!!.seats.take(maxSeatsCount)
                    val seatRows = activeSeats.chunked(4)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        seatRows.forEachIndexed { rowIndex, rowSeats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowSeats.forEach { seat ->
                                    val i = seat.seatIndex
                                    val isSpeaking = seat.occupantUid != null && !(seat.isMuted) &&
                                            ((System.currentTimeMillis() + i * 1200) % 5000 < 2200)
                                    SeatWidget(
                                        seatIndex = i,
                                        occupantUid = seat.occupantUid,
                                        occupantName = seat.occupantName,
                                        occupantPhoto = seat.occupantPhoto,
                                        isMuted = seat.isMuted,
                                        isLocked = seat.isLocked,
                                        occupantLevel = seat.occupantLevel,
                                        occupantVipLevel = seat.occupantVipLevel,
                                        isSpeaking = isSpeaking,
                                        onClick = { selectedSeatForAction = seat }
                                    )
                                }
                            }
                        }
                    }
                }

                // Room Background Music Mini Player
                RoomBgmMiniPlayer(
                    room = room!!,
                    canUserControlBgm = canUserControlBgm,
                    onExpandClick = { showMusicCenter = true }
                )

                // Chat area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    // Chat message streams
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        reverseLayout = false,
                        verticalArrangement = Arrangement.Bottom,
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(messages) { msg ->
                            when (msg.type) {
                                "system" -> {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Text(
                                            "[SYS] ${msg.senderName}: ${msg.content}",
                                            color = AccentGold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                "gift" -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    brush = Brush.horizontalGradient(
                                                        colors = listOf(AccentPink, PrimaryNeon)
                                                    )
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                "🎁 ${msg.senderName} sent Host a ${msg.giftName}! 🔥",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    // Regular text messages
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        AvatarImage(avatarId = msg.senderPhoto, size = 28.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    msg.senderName,
                                                    color = TextGray,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                )
                                                if (msg.senderVipLevel > 0) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    VipBadge(level = msg.senderVipLevel)
                                                }
                                            }
                                            Card(
                                                shape = RoundedCornerShape(
                                                    topStart = 0.dp,
                                                    topEnd = 12.dp,
                                                    bottomEnd = 12.dp,
                                                    bottomStart = 12.dp
                                                ),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard)
                                            ) {
                                                Text(
                                                    msg.content,
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Floating BGM Music Button (InFriend style)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 16.dp, end = 16.dp)
                    ) {
                        IconButton(
                            onClick = { showMusicCenter = true },
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(PrimaryNeon, NeonBlue)
                                    ),
                                    CircleShape
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Open Music Center",
                                tint = CosmicDarkBg
                            )
                        }
                    }

                    // Floating Quick Expression Button (InFriend style)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 76.dp, end = 16.dp)
                    ) {
                        IconButton(
                            onClick = {
                                showExpressionPicker = !showExpressionPicker
                                showEmojiPicker = false
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(AccentGold, Color(0xFFFF007F))
                                    ),
                                    CircleShape
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddReaction,
                                contentDescription = "Quick Expressions",
                                tint = CosmicDarkBg
                            )
                        }
                    }

                    // Real-time Synchronized Expression Animation Overlay
                    ExpressionAnimationOverlay(
                        room = room!!,
                        messages = messages,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Admin custom emoji pack dialog
                    if (showAdminCustomPackDialog) {
                        AdminEmojiPackDialog(
                            onDismiss = { showAdminCustomPackDialog = false }
                        )
                    }
                }

                // Compact Quick Reaction Row
                if (room!!.allowReactions) {
                    QuickReactionRow(
                        room = room!!,
                        onReactionClick = { exprId ->
                            val lastSent = lastExpressionSentTimes[exprId] ?: 0L
                            val now = System.currentTimeMillis()
                            val cooldown = room!!.spamLimitCooldownMs
                            if (now - lastSent < cooldown) {
                                Toast.makeText(navController.context, "Too fast! Spam limit active ⏱️", Toast.LENGTH_SHORT).show()
                            } else {
                                lastExpressionSentTimes[exprId] = now
                                viewModel.sendRoomExpression(exprId)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                // Message composer & actions tray at bottom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CosmicDarkSurface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val userSeat = room!!.seats.find { it.occupantUid == userProfile?.uid }
                    val isCurrentUserHost = room!!.hostUid == userProfile?.uid
                    val isCurrentUserCoHost = room!!.coHosts.contains(userProfile?.uid)
                    val canCurrentUserManage = isCurrentUserHost || isCurrentUserCoHost

                    // Mic control if seated
                    if (userSeat != null) {
                        IconButton(
                            onClick = { viewModel.toggleMic(userSeat.seatIndex) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (userSeat.isMuted) AccentPink else NeonBlue)
                        ) {
                            Icon(
                                imageVector = if (userSeat.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Mute",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        // Audience Seat Request / Raised Hand button
                        val isRequested = room!!.seatRequests.contains(userProfile?.uid)
                        IconButton(
                            onClick = {
                                if (isRequested) {
                                    viewModel.cancelSeatRequest()
                                    Toast.makeText(navController.context, "Cancelled mic request", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.requestSeat()
                                    Toast.makeText(navController.context, "Seat request sent! Host notified. 🎙️", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isRequested) PrimaryNeon else CosmicDarkCard)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BackHand,
                                contentDescription = "Request Mic",
                                tint = if (isRequested) Color.White else TextGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    // For Host & Co-host, display pending seat requests panel icon
                    if (canCurrentUserManage) {
                        Box {
                            IconButton(
                                onClick = { showRequestsDialog = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CosmicDarkCard)
                            ) {
                                Icon(Icons.Default.People, contentDescription = "Requests List", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            if (room!!.seatRequests.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .background(AccentPink, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))

                        // Room Tools configuration button (Music, games, etc.)
                        IconButton(
                            onClick = { showToolsDialog = true },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CosmicDarkCard)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = "Room Tools", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    OutlinedTextField(
                        value = chatMessageText,
                        onValueChange = { chatMessageText = it },
                        placeholder = { Text("Say something nice...", color = TextGray, fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        showEmojiPicker = !showEmojiPicker
                                        showExpressionPicker = false
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEmotions,
                                        contentDescription = "Toggle Emoji Picker",
                                        tint = if (showEmojiPicker) PrimaryNeon else TextGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        showExpressionPicker = !showExpressionPicker
                                        showEmojiPicker = false
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddReaction,
                                        contentDescription = "Toggle Expression Picker",
                                        tint = if (showExpressionPicker) NeonBlue else TextGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Gifts button
                    IconButton(
                        onClick = { showGiftsDrawer = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AccentGold)
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = "Send Gift", tint = CosmicDarkBg)
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = {
                            if (chatMessageText.isNotBlank()) {
                                viewModel.sendTextMessage(chatMessageText)
                                chatMessageText = ""
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PrimaryNeon)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send Message", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }

                if (showEmojiPicker) {
                    ModernEmojiPicker(
                        onEmojiSelected = { emoji ->
                            chatMessageText += emoji
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (showExpressionPicker) {
                    RoomExpressionPicker(
                        room = room!!,
                        onExpressionTriggered = { exprId ->
                            val lastSent = lastExpressionSentTimes[exprId] ?: 0L
                            val now = System.currentTimeMillis()
                            val cooldown = room!!.spamLimitCooldownMs
                            if (now - lastSent < cooldown) {
                                Toast.makeText(navController.context, "Too fast! Spam limit active ⏱️", Toast.LENGTH_SHORT).show()
                            } else {
                                lastExpressionSentTimes[exprId] = now
                                viewModel.sendRoomExpression(exprId)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Screen Wide Floating Gift Anim Overlay
            activeGiftAnimation?.let { giftIcon ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val scaleAnim = remember { Animatable(0.5f) }

                    LaunchedEffect(giftIcon) {
                        scaleAnim.animateTo(
                            targetValue = 2.5f,
                            animationSpec = tween(1200, easing = EaseOutBack)
                        )
                    }

                    Text(
                        text = giftIcon,
                        fontSize = 72.sp,
                        modifier = Modifier.scale(scaleAnim.value)
                    )

                    // Auto dismiss after 1.5 seconds
                    LaunchedEffect(giftIcon) {
                        delay(1500)
                        activeGiftAnimation = null
                    }
                }
            }

            // Info Dialog Panel
            if (showInfoDialog) {
                Dialog(onDismissRequest = { showInfoDialog = false }) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text("Room Details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(14.dp))

                            Text("Title: ${room!!.title}", color = Color.White, fontSize = 13.sp)
                            Text("Category: ${room!!.category}", color = Color.White, fontSize = 13.sp)
                            Text("Room ID: ${room!!.roomId}", color = TextGray, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            Text("Description:", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(room!!.description.ifBlank { "No description provided." }, color = Color.White, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Divider(color = CosmicDarkCard)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Language: ${room!!.language}", color = Color.White, fontSize = 12.sp)
                            Text("Country: ${room!!.country}", color = Color.White, fontSize = 12.sp)
                            Text("Max Capacity: ${room!!.maxUsers} Users", color = Color.White, fontSize = 12.sp)
                            Text("Status: " + if (room!!.isPublic) "Public Room" else "Private Room", color = Color.White, fontSize = 12.sp)
                            Text("Allow Gifts: " + if (room!!.allowGifts) "Yes" else "No", color = Color.White, fontSize = 12.sp)
                            Text("Allow BGM: " + if (room!!.allowBgm) "Yes" else "No", color = Color.White, fontSize = 12.sp)

                            if (room!!.coHosts.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Co-Hosts: ${room!!.coHosts.size}", color = NeonBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { showInfoDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Close Info", color = Color.White)
                            }
                        }
                    }
                }
            }

            // Seat Request Manager Dialog
            if (showRequestsDialog) {
                Dialog(onDismissRequest = { showRequestsDialog = false }) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Seat Requests (${room!!.seatRequests.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(10.dp))

                            if (room!!.seatRequests.isEmpty()) {
                                Text("No pending requests.", color = TextGray, fontSize = 13.sp)
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .height(220.dp)
                                        .fillMaxWidth()
                                ) {
                                    items(room!!.seatRequests.toList()) { requester ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(CosmicDarkCard)
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                AvatarImage(avatarId = "avatar_male_2", size = 32.dp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = requester.take(12),
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                // Accept button
                                                IconButton(
                                                    onClick = {
                                                        viewModel.handleSeatRequest(
                                                            userUid = requester,
                                                            accept = true,
                                                            occupantName = "User_" + requester.take(4),
                                                            occupantPhoto = "avatar_female_2",
                                                            occupantLevel = 5,
                                                            occupantVipLevel = 1
                                                        )
                                                        showRequestsDialog = false
                                                    },
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .background(PrimaryNeon, CircleShape)
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = "Accept", tint = Color.White, modifier = Modifier.size(14.dp))
                                                }
                                                // Reject button
                                                IconButton(
                                                    onClick = {
                                                        viewModel.handleSeatRequest(
                                                            userUid = requester,
                                                            accept = false,
                                                            occupantName = "",
                                                            occupantPhoto = "",
                                                            occupantLevel = 1,
                                                            occupantVipLevel = 0
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .background(AccentPink, CircleShape)
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = "Reject", tint = Color.White, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Host Special Tools Dialog
            if (showHostToolsDialog) {
                Dialog(onDismissRequest = { showHostToolsDialog = false }) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Host Control Panel 🎙️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(14.dp))

                            // Allow Gifts toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Allow Audience Gifts", color = Color.White, fontSize = 14.sp)
                                Switch(
                                    checked = room!!.allowGifts,
                                    onCheckedChange = {
                                        FirebaseManager.updateRoomSettings(
                                            allowGifts = it,
                                            allowBgm = room!!.allowBgm,
                                            country = room!!.country,
                                            language = room!!.language
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                )
                            }

                            // Allow BGM toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Background Music (BGM)", color = Color.White, fontSize = 14.sp)
                                Switch(
                                    checked = room!!.allowBgm,
                                    onCheckedChange = {
                                        FirebaseManager.updateRoomSettings(
                                            allowGifts = room!!.allowGifts,
                                            allowBgm = it,
                                            country = room!!.country,
                                            language = room!!.language
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val isCurrentUserHost = room!!.hostUid == userProfile?.uid
                            if (isCurrentUserHost) {
                                Button(
                                    onClick = {
                                        viewModel.endVoiceRoom()
                                        showHostToolsDialog = false
                                        navController.popBackStack()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("End Live Room & Close")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        viewModel.leaveRoom()
                                        showHostToolsDialog = false
                                        navController.popBackStack()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Leave Room")
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Seat Operations bottom panel
            selectedSeatForAction?.let { seat ->
                Dialog(onDismissRequest = { selectedSeatForAction = null }) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (seat.occupantUid != null) {
                                AvatarImage(avatarId = seat.occupantPhoto ?: "avatar_male_1", size = 64.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(seat.occupantName ?: "User", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Lv.${seat.occupantLevel} • VIP ${seat.occupantVipLevel}", color = AccentGold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(16.dp))

                                val isMe = seat.occupantUid == userProfile?.uid
                                val isCurrentUserHost = room!!.hostUid == userProfile?.uid
                                val isCurrentUserCoHost = room!!.coHosts.contains(userProfile?.uid)
                                val canManage = isCurrentUserHost || isCurrentUserCoHost

                                if (isMe) {
                                    Button(
                                        onClick = {
                                            viewModel.seatAction(seat.seatIndex)
                                            selectedSeatForAction = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Leave Seat")
                                    }
                                } else {
                                    // Quick gift
                                    Button(
                                        onClick = {
                                            val quickGift = GIFT_ITEMS.firstOrNull { it.cost <= 100 } ?: GIFT_ITEMS[0]
                                            if ((userProfile?.coins ?: 0) >= quickGift.cost) {
                                                viewModel.sendGift(quickGift)
                                                activeGiftAnimation = quickGift.iconRes
                                                Toast.makeText(navController.context, "Quick Gift Sent!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(navController.context, "Insufficient Coins", Toast.LENGTH_SHORT).show()
                                            }
                                            selectedSeatForAction = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Send Quick Gift 🌹")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (canManage) {
                                        // Mute / Unmute
                                        Button(
                                            onClick = {
                                                viewModel.muteSeat(seat.seatIndex, !seat.isMuted)
                                                selectedSeatForAction = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(if (seat.isMuted) "Unmute occupant" else "Mute occupant")
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Remove occupant from seat
                                        Button(
                                            onClick = {
                                                viewModel.removeUserFromSeat(seat.seatIndex)
                                                selectedSeatForAction = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Remove from Seat")
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Move Seat
                                        var showMoveOptions by remember { mutableStateOf(false) }
                                        if (!showMoveOptions) {
                                            Button(
                                                onClick = { showMoveOptions = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Move occupant to empty seat...")
                                            }
                                        } else {
                                            Text("Choose target seat:", color = TextGray, fontSize = 11.sp)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                room!!.seats.forEach { s ->
                                                    if (s.occupantUid == null && !s.isLocked) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(PrimaryNeon)
                                                                .clickable {
                                                                    viewModel.moveUserBetweenSeats(seat.seatIndex, s.seatIndex)
                                                                    selectedSeatForAction = null
                                                                }
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Text("Seat ${s.seatIndex + 1}", color = Color.White, fontSize = 11.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Kick from Room
                                        Button(
                                            onClick = {
                                                viewModel.kickUserFromRoom(seat.occupantUid, seat.occupantName ?: "User")
                                                selectedSeatForAction = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Kick from Room")
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Ban from Room
                                        Button(
                                            onClick = {
                                                viewModel.banUserFromRoom(seat.occupantUid, seat.occupantName ?: "User")
                                                selectedSeatForAction = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Ban User")
                                        }

                                        // Promote/demote to Co-host & Transfer Host (only Host can do this)
                                        if (isCurrentUserHost) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            val isCoHost = room!!.coHosts.contains(seat.occupantUid)
                                            Button(
                                                onClick = {
                                                    viewModel.toggleCoHost(seat.occupantUid, seat.occupantName ?: "User")
                                                    selectedSeatForAction = null
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(if (isCoHost) "Demote from Co-Host" else "Promote to Co-Host")
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Button(
                                                onClick = {
                                                    viewModel.transferHost(seat.occupantUid, seat.occupantName ?: "User", seat.occupantPhoto ?: "avatar_male_1")
                                                    selectedSeatForAction = null
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Transfer Room Ownership", color = CosmicDarkBg)
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Empty Seat Clicked
                                Text("Empty Seat #${seat.seatIndex + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(16.dp))

                                val isCurrentUserHost = room!!.hostUid == userProfile?.uid
                                val isCurrentUserCoHost = room!!.coHosts.contains(userProfile?.uid)
                                val canManage = isCurrentUserHost || isCurrentUserCoHost

                                // Join seat (if unlocked or canManage)
                                val isLocked = seat.isLocked
                                if (!isLocked || canManage) {
                                    Button(
                                        onClick = {
                                            viewModel.seatAction(seat.seatIndex)
                                            selectedSeatForAction = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Take Seat")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                if (canManage) {
                                    Button(
                                        onClick = {
                                            if (seat.isLocked) {
                                                viewModel.unlockSeat(seat.seatIndex)
                                            } else {
                                                viewModel.lockSeat(seat.seatIndex)
                                            }
                                            selectedSeatForAction = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (seat.isLocked) "Unlock Seat" else "Lock Seat")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Gift Drawer Sheet Dialog
            if (showGiftsDrawer) {
                Dialog(onDismissRequest = { showGiftsDrawer = false }) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "Live Room Gifts",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "My Balance: ${userProfile?.coins ?: 0} Coins",
                                color = AccentGold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            // Grid of gifts
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            ) {
                                items(GIFT_ITEMS) { gift ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .clickable {
                                                if ((userProfile?.coins ?: 0) >= gift.cost) {
                                                    viewModel.sendGift(gift)
                                                    activeGiftAnimation = gift.iconRes
                                                    showGiftsDrawer = false
                                                } else {
                                                    Toast
                                                        .makeText(
                                                            navController.context,
                                                            "Insufficient coins!",
                                                            Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                                }
                                            }
                                            .border(1.dp, TextGray.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(gift.iconRes, fontSize = 28.sp)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(gift.name.substringBefore(" "), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text("${gift.cost} Coins", color = AccentGold, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { showGiftsDrawer = false },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Close")
                            }
                        }
                    }
                }
            }

            // Room Profile Dialog
            if (showRoomProfileDialog) {
                var selectedProfileTab by remember { mutableStateOf("Overview") }
                var selectedUserForProfileCard by remember { mutableStateOf<UserProfile?>(null) }
                var showInviteDialog by remember { mutableStateOf(false) }
                var showReportDialog by remember { mutableStateOf(false) }
                var reportReason by remember { mutableStateOf("Spam") }
                var reportComment by remember { mutableStateOf("") }

                // Settings states
                var settingsName by remember { mutableStateOf(room!!.title) }
                var settingsDesc by remember { mutableStateOf(room!!.description) }
                var settingsIsPublic by remember { mutableStateOf(room!!.isPublic) }
                var settingsIsFriendsOnly by remember { mutableStateOf(room!!.isFriendsOnly) }
                var settingsPassword by remember { mutableStateOf(room!!.password) }
                var settingsCategory by remember { mutableStateOf(room!!.category) }
                var settingsCountry by remember { mutableStateOf(room!!.country) }
                var settingsLanguage by remember { mutableStateOf(room!!.language) }
                var settingsCover by remember { mutableStateOf(room!!.coverImage) }
                var settingsMaxSeats by remember { mutableStateOf(room!!.maxSeats) }

                var settingsAllowGifts by remember { mutableStateOf(room!!.allowGifts) }
                var settingsAllowBgm by remember { mutableStateOf(room!!.allowBgm) }
                var settingsMicPermission by remember { mutableStateOf("All") } // "All", "Friends", "Level 5+", "Admins"
                var settingsChatPermission by remember { mutableStateOf(true) }
                var settingsRoomRules by remember { mutableStateOf("1. Respect other room members.\n2. No abusive language.\n3. Keep your microphone clean.\n4. Follow host and moderator rules.") }
                var settingsAnnouncement by remember { mutableStateOf("Welcome to our Cosmic Lounge! Pinned: Tonight is live acoustic and chatting session. Standard rules apply. Grab a seat!") }

                val isHost = room!!.hostUid == userProfile?.uid
                val isCoHost = room!!.coHosts.contains(userProfile?.uid)
                val canManage = isHost || isCoHost

                var hasFollowedRoom by remember { mutableStateOf(false) }
                var hasFavoritedRoom by remember { mutableStateOf(false) }
                var extraFollowerCount by remember { mutableStateOf(0) }

                Dialog(
                    onDismissRequest = { showRoomProfileDialog = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = CosmicDarkBg
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Top Bar of full-screen Room Profile Dialog
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CosmicDarkSurface)
                                    .padding(horizontal = 12.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { showRoomProfileDialog = false }) {
                                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "InFriend Room Profile 💎",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                if (canManage) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(AccentGold.copy(alpha = 0.2f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Host Privileges 👑", color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Tab Selector
                            val tabs = mutableListOf("Overview", "Members & Rank", "Gallery & Events", "Tasks & Stats")
                            if (canManage) {
                                tabs.add("Settings")
                                tabs.add("Analytics")
                            }

                            ScrollableTabRow(
                                selectedTabIndex = tabs.indexOf(selectedProfileTab).coerceAtLeast(0),
                                containerColor = CosmicDarkSurface,
                                contentColor = Color.White,
                                edgePadding = 16.dp,
                                indicator = { tabPositions ->
                                    TabRowDefaults.SecondaryIndicator(
                                        Modifier.tabIndicatorOffset(tabPositions[tabs.indexOf(selectedProfileTab).coerceAtLeast(0)]),
                                        color = PrimaryNeon
                                    )
                                }
                            ) {
                                tabs.forEach { tabName ->
                                    Tab(
                                        selected = selectedProfileTab == tabName,
                                        onClick = { selectedProfileTab = tabName },
                                        text = {
                                            Text(
                                                tabName,
                                                fontWeight = if (selectedProfileTab == tabName) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 13.sp,
                                                color = if (selectedProfileTab == tabName) Color.White else TextGray
                                            )
                                        }
                                    )
                                }
                            }

                            // Content based on selected Tab
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp)
                            ) {
                                when (selectedProfileTab) {
                                    "Overview" -> {
                                        // ==========================================
                                        // ROOM PROFILE HEADER
                                        // ==========================================
                                        val coverGradient = when (settingsCover) {
                                            "gradient_sunset" -> Brush.verticalGradient(listOf(Color(0xFF7A1B30), Color(0xFF3B0E20)))
                                            "gradient_ocean" -> Brush.verticalGradient(listOf(Color(0xFF0F395A), Color(0xFF061B2E)))
                                            "gradient_neon" -> Brush.verticalGradient(listOf(Color(0xFF0D4C2F), Color(0xFF042113)))
                                            else -> Brush.verticalGradient(listOf(Color(0xFF2E0854), Color(0xFF140228)))
                                        }

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp),
                                            shape = RoundedCornerShape(24.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(coverGradient)
                                                    .padding(16.dp)
                                            ) {
                                                Column {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        AvatarImage(
                                                            avatarId = room!!.hostPhoto,
                                                            size = 72.dp,
                                                            frameType = if (room!!.roomLevel >= 10) "vip" else "none"
                                                        )
                                                        Spacer(modifier = Modifier.width(14.dp))
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Text(
                                                                    settingsName,
                                                                    color = Color.White,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 20.sp,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Text(
                                                                    "ID: ${room!!.roomId}",
                                                                    color = Color.White.copy(alpha = 0.8f),
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                                val clipboardManager = LocalClipboardManager.current
                                                                val context = LocalContext.current
                                                                IconButton(
                                                                    onClick = {
                                                                        clipboardManager.setText(AnnotatedString(room!!.roomId))
                                                                        Toast.makeText(context, "Room ID Copied!", Toast.LENGTH_SHORT).show()
                                                                    },
                                                                    modifier = Modifier.size(24.dp)
                                                                ) {
                                                                    Icon(
                                                                        Icons.Default.CopyAll,
                                                                        contentDescription = "Copy ID",
                                                                        tint = AccentGold,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                }
                                                            }
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .background(AccentGold, RoundedCornerShape(4.dp))
                                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text("Room Lv.${room!!.roomLevel}", color = CosmicDarkBg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                                }
                                                                Text("Experience", color = TextGray, fontSize = 10.sp)
                                                            }
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(12.dp))

                                                    // Room Experience Progress Bar
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        val expProgress = 0.65f
                                                        LinearProgressIndicator(
                                                            progress = { expProgress },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(6.dp)
                                                                .clip(CircleShape),
                                                            color = AccentGold,
                                                            trackColor = Color.White.copy(alpha = 0.2f)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("1,300 / 2,000 XP", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }

                                                    Spacer(modifier = Modifier.height(12.dp))

                                                    // Verification and other Badges
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .background(Brush.horizontalGradient(listOf(Color(0xFFFF8C00), Color(0xFFFF4500))), RoundedCornerShape(12.dp))
                                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                        ) {
                                                            Text("Official 👑", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .background(Brush.horizontalGradient(listOf(Color(0xFF00BFFF), Color(0xFF0000FF))), RoundedCornerShape(12.dp))
                                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                        ) {
                                                            Text("Verified ✔️", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .background(Brush.horizontalGradient(listOf(Color(0xFF8A2BE2), Color(0xFF4B0082))), RoundedCornerShape(12.dp))
                                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                        ) {
                                                            Text("Family 🌌", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .background(Brush.horizontalGradient(listOf(Color(0xFF00FF7F), Color(0xFF008080))), RoundedCornerShape(12.dp))
                                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                        ) {
                                                            Text("Agency ⭐", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Room Description & Overview details Card
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp),
                                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Text("About This Room", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    if (settingsDesc.isBlank()) "Welcome to InFriend voice room! Feel free to talk, stream songs, and meet new friends here. Be respectful!" else settingsDesc,
                                                    color = TextGray,
                                                    fontSize = 12.sp
                                                )

                                                Spacer(modifier = Modifier.height(14.dp))
                                                Divider(color = CosmicDarkCard)
                                                Spacer(modifier = Modifier.height(14.dp))

                                                // Core stats & attributes grid
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Popularity Score", color = TextGray, fontSize = 11.sp)
                                                        Text("🔥 ${room!!.viewerCount * 120 + 850}", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Followers Count", color = TextGray, fontSize = 11.sp)
                                                        Text("👥 ${1240 + extraFollowerCount}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Total Visitors", color = TextGray, fontSize = 11.sp)
                                                        Text("👀 3,450", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))

                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Online Users", color = TextGray, fontSize = 11.sp)
                                                        Text("🟢 ${room!!.viewerCount} Active", color = PrimaryNeon, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Country", color = TextGray, fontSize = 11.sp)
                                                        Text("🌐 $settingsCountry", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Language", color = TextGray, fontSize = 11.sp)
                                                        Text("🗣️ $settingsLanguage", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))

                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Category", color = TextGray, fontSize = 11.sp)
                                                        Text("🏷️ $settingsCategory", color = NeonBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Room Status", color = TextGray, fontSize = 11.sp)
                                                        Text(if (settingsIsPublic) "Public 🌐" else "Locked/Private 🔒", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Room Created", color = TextGray, fontSize = 11.sp)
                                                        val df = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
                                                        Text(df.format(java.util.Date(room!!.createdAt)), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    }
                                                }

                                                if (settingsPassword.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(12.dp))
                                                    Text("Password Status", color = TextGray, fontSize = 11.sp)
                                                    Text("🔑 Password-Protected (Lock Active)", color = AccentPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                }
                                            }
                                        }

                                        // ==========================================
                                        // ROOM ACTION BUTTONS
                                        // ==========================================
                                        Text("Quick Actions", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    showRoomProfileDialog = false
                                                    Toast.makeText(navController.context, "Re-joined Room Chatroom! 🎙️", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Join", fontSize = 12.sp)
                                            }

                                            Button(
                                                onClick = {
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, "Join my InFriend Voice Room: $settingsName (ID: ${room!!.roomId})! 🎙️💎")
                                                    }
                                                    navController.context.startActivity(Intent.createChooser(shareIntent, "Share Room"))
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Share", fontSize = 12.sp)
                                            }

                                            Button(
                                                onClick = { showInviteDialog = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Invite", fontSize = 12.sp)
                                            }
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    hasFollowedRoom = !hasFollowedRoom
                                                    extraFollowerCount += if (hasFollowedRoom) 1 else -1
                                                    Toast.makeText(navController.context, if (hasFollowedRoom) "Room followed successfully! 💖" else "Unfollowed room", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = if (hasFollowedRoom) AccentPink else CosmicDarkCard),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(if (hasFollowedRoom) "Followed" else "Follow", fontSize = 12.sp)
                                            }

                                            Button(
                                                onClick = {
                                                    hasFavoritedRoom = !hasFavoritedRoom
                                                    Toast.makeText(navController.context, if (hasFavoritedRoom) "Added room to your Favorites! ⭐" else "Removed from favorites", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = if (hasFavoritedRoom) AccentGold else CosmicDarkCard),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(if (hasFavoritedRoom) "Favorited" else "Favorite", fontSize = 12.sp)
                                            }

                                            Button(
                                                onClick = { showReportDialog = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Report", fontSize = 12.sp, color = AccentPink)
                                            }
                                        }

                                        // ==========================================
                                        // ROOM ANNOUNCEMENT SECTION
                                        // ==========================================
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp),
                                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                                            border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.3f))
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Campaign, contentDescription = "Announcement", tint = PrimaryNeon)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("Pinned Announcement", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(settingsAnnouncement, color = TextGray, fontSize = 12.sp)

                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text("Room Rules", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(settingsRoomRules, color = TextGray, fontSize = 11.sp)

                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text("Welcome Message", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Hello newcomer! Welcome to our stream & audio lounge. Grab a seat or join the text chat! Let's build a warm community.", color = TextGray, fontSize = 11.sp)

                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text("Recent Updates", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Update v3.5: Premium InFriend Profile view launched. Higher audio bitrates activated, HD voice active! 🎙️🚀", color = TextGray, fontSize = 11.sp)
                                            }
                                        }

                                        // ==========================================
                                        // ROOM HOST DETAILS
                                        // ==========================================
                                        Text("Room Owner Host", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp),
                                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    AvatarImage(avatarId = room!!.hostPhoto, size = 56.dp, frameType = "vip")
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(room!!.hostName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                        Text("UID: ${room!!.hostUid}", color = TextGray, fontSize = 11.sp)
                                                        Row(
                                                            modifier = Modifier.padding(top = 4.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(AccentGold, RoundedCornerShape(4.dp))
                                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                                            ) {
                                                                Text("Lv.18 Master", color = CosmicDarkBg, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(PrimaryNeon, RoundedCornerShape(4.dp))
                                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                                            ) {
                                                                Text("VIP Gold 👑", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(NeonBlue, RoundedCornerShape(4.dp))
                                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                                            ) {
                                                                Text("Royal Club Agency", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(14.dp))

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Button(
                                                        onClick = {
                                                            Toast.makeText(navController.context, "Host followed!", Toast.LENGTH_SHORT).show()
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text("Follow Host", fontSize = 11.sp)
                                                    }
                                                    Button(
                                                        onClick = {
                                                            Toast.makeText(navController.context, "Direct messaging not available in offline/mock simulation.", Toast.LENGTH_SHORT).show()
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text("Message Host", fontSize = 11.sp)
                                                    }
                                                    Button(
                                                        onClick = {
                                                            selectedUserForProfileCard = UserProfile(
                                                                uid = room!!.hostUid,
                                                                name = room!!.hostName,
                                                                username = room!!.hostName.lowercase().replace(" ", "_"),
                                                                profilePhoto = room!!.hostPhoto,
                                                                level = 18,
                                                                vipLevel = 3,
                                                                followers = 4500,
                                                                following = 120,
                                                                friends = 80,
                                                                bio = "Welcome to my Cosmic voice streams. Feel free to follow!"
                                                            )
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text("View Profile", fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }

                                        // ==========================================
                                        // ROOM ADMINS & MODERATORS LIST
                                        // ==========================================
                                        Text("Co-Hosts & Admins & Moderators", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                                        val admins = listOf(
                                            UserProfile(uid = "admin_1", name = "Kevin Co-Host", username = "kevin_host", profilePhoto = "avatar_male_2", level = 12, vipLevel = 2, bio = "Room co-host and event organizer."),
                                            UserProfile(uid = "admin_2", name = "Moderator Sarah", username = "sarah_mod", profilePhoto = "avatar_female_2", level = 10, vipLevel = 1, bio = "Moderating with passion. Keep it civil!"),
                                            UserProfile(uid = "admin_3", name = "Mod Alex", username = "alex_mod", profilePhoto = "avatar_male_3", level = 8, vipLevel = 0, bio = "Chat moderator.")
                                        )

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                                            admins.forEach { admin ->
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { selectedUserForProfileCard = admin },
                                                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            AvatarImage(avatarId = admin.profilePhoto, size = 40.dp, frameType = if (admin.vipLevel > 0) "vip" else "none")
                                                            Spacer(modifier = Modifier.width(10.dp))
                                                            Column {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    Text(admin.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                                    Spacer(modifier = Modifier.width(6.dp))
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .background(
                                                                                if (admin.name.contains("Co-Host")) AccentGold else NeonBlue,
                                                                                RoundedCornerShape(4.dp)
                                                                            )
                                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                                    ) {
                                                                        Text(if (admin.name.contains("Co-Host")) "Co-Host" else "Mod", color = CosmicDarkBg, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                                    }
                                                                }
                                                                Text("Level ${admin.level} • @${admin.username}", color = TextGray, fontSize = 11.sp)
                                                            }
                                                        }
                                                        Icon(Icons.Default.ArrowForwardIos, contentDescription = "View Profile", tint = TextGray, modifier = Modifier.size(12.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "Members & Rank" -> {
                                        // ==========================================
                                        // ROOM MEMBERS BY CATEGORY
                                        // ==========================================
                                        Text("Room Members Directory", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

                                        // Categories: Hosts, Mic Users, Audience, Recent Visitors, Top Fans, Top Gifters, Followers
                                        val sections = listOf(
                                            "Hosts 👑" to listOf(
                                                UserProfile(uid = room!!.hostUid, name = room!!.hostName, username = "host", profilePhoto = room!!.hostPhoto, level = 18, vipLevel = 3),
                                                UserProfile(uid = "co_1", name = "Kevin Co-Host", username = "kevin", profilePhoto = "avatar_male_2", level = 12, vipLevel = 2)
                                            ),
                                            "Active Mic Users 🎙️" to room!!.seats.filter { it.occupantUid != null }.map {
                                                UserProfile(uid = it.occupantUid!!, name = it.occupantName ?: "User", username = "seat_${it.seatIndex}", profilePhoto = it.occupantPhoto ?: "avatar_male_1", level = it.occupantLevel, vipLevel = it.occupantVipLevel)
                                            },
                                            "Audience Members 👥" to listOf(
                                                UserProfile(uid = "aud_1", name = "Joy", username = "joy_vibes", profilePhoto = "avatar_female_1", level = 9, vipLevel = 1),
                                                UserProfile(uid = "aud_2", name = "Leo", username = "leo_king", profilePhoto = "avatar_male_3", level = 6, vipLevel = 0),
                                                UserProfile(uid = "aud_3", name = "Zoe", username = "zoe_cute", profilePhoto = "avatar_female_2", level = 11, vipLevel = 2),
                                                UserProfile(uid = "aud_4", name = "Sam", username = "sam_rock", profilePhoto = "avatar_male_1", level = 4, vipLevel = 0)
                                            ),
                                            "Recent Visitors 👀" to listOf(
                                                UserProfile(uid = "vis_1", name = "Liam Hunter", username = "liam", profilePhoto = "avatar_male_2", level = 14, vipLevel = 3),
                                                UserProfile(uid = "vis_2", name = "Emma Sunset", username = "emma", profilePhoto = "avatar_female_3", level = 8, vipLevel = 1)
                                            ),
                                            "Top Fans 🔥 (Activity Rank)" to listOf(
                                                UserProfile(uid = "fan_1", name = "Vibes Lover", username = "vibe_love", profilePhoto = "avatar_female_1", level = 16, vipLevel = 4),
                                                UserProfile(uid = "fan_2", name = "Music Maniac", username = "music_man", profilePhoto = "avatar_male_3", level = 13, vipLevel = 2)
                                            ),
                                            "Top Gifters 💎" to listOf(
                                                UserProfile(uid = "gift_1", name = "Diamond King", username = "d_king", profilePhoto = "avatar_male_1", level = 22, vipLevel = 4),
                                                UserProfile(uid = "gift_2", name = "Whale Gifter", username = "whale", profilePhoto = "avatar_female_2", level = 19, vipLevel = 3)
                                            ),
                                            "Room Followers 💖" to listOf(
                                                UserProfile(uid = "foll_1", name = "Follower Ben", username = "ben_f", profilePhoto = "avatar_male_2", level = 5, vipLevel = 0),
                                                UserProfile(uid = "foll_2", name = "Alice Follows", username = "alice_f", profilePhoto = "avatar_female_3", level = 7, vipLevel = 1)
                                            )
                                        )

                                        sections.forEach { (title, list) ->
                                            Text(title, color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))
                                            if (list.isEmpty()) {
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 8.dp),
                                                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface.copy(alpha = 0.5f))
                                                ) {
                                                    Text("No active users in this section", color = TextGray, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
                                                }
                                            } else {
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                                                    list.forEach { user ->
                                                        Card(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { selectedUserForProfileCard = user },
                                                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(10.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.SpaceBetween
                                                            ) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    AvatarImage(avatarId = user.profilePhoto, size = 32.dp, frameType = if (user.vipLevel > 2) "vip" else "none")
                                                                    Spacer(modifier = Modifier.width(10.dp))
                                                                    Column {
                                                                        Text(user.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                                                        Text("Level ${user.level} • @${user.username}", color = TextGray, fontSize = 10.sp)
                                                                    }
                                                                }
                                                                Icon(Icons.Default.ArrowForwardIos, contentDescription = "View", tint = TextGray, modifier = Modifier.size(10.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider(color = CosmicDarkSurface)
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // ==========================================
                                        // ROOM RANKINGS
                                        // ==========================================
                                        Text("Official Room Rankings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))
                                        val ranks = listOf(
                                            "Daily Rank" to "🏆 #3 Popularity Daily Rank",
                                            "Weekly Rank" to "🌟 #5 Star Weekly Leaderboard",
                                            "Monthly Rank" to "🌍 #12 Global Monthly Voice Rank",
                                            "All Time Rank" to "🏰 #25 Hall of Fame All-Time Rank"
                                        )

                                        ranks.forEach { (rankTitle, rankDesc) ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 6.dp),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Default.EmojiEvents, contentDescription = "Rank", tint = AccentGold)
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column {
                                                        Text(rankTitle, color = TextGray, fontSize = 11.sp)
                                                        Text(rankDesc, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "Gallery & Events" -> {
                                        // ==========================================
                                        // ROOM GALLERY
                                        // ==========================================
                                        Text("Room Photo & Media Gallery", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

                                        val galleryCategories = listOf(
                                            "Room Photos 📸" to listOf("Sunset Live DJ Session", "Cosmic Midnight Chat", "Ludo Friendly Contest"),
                                            "Room Videos 🎬" to listOf("Singing Stream highlight clip", "Gaming tournament finals video", "Official launch ceremony"),
                                            "Event Photos 🎉" to listOf("Group photo July 2026", "Birthday streaming bash", "Agency welcome meet"),
                                            "Pinned Images 📌" to listOf("Official Room Rules poster", "Weekly schedule banner", "Level up achievement poster")
                                        )

                                        galleryCategories.forEach { (catName, items) ->
                                            Text(catName, color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 12.dp)
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                items.forEach { item ->
                                                    Card(
                                                        modifier = Modifier
                                                            .width(150.dp)
                                                            .height(100.dp),
                                                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                  .fillMaxSize()
                                                                  .background(Brush.sweepGradient(listOf(NeonBlue, CosmicDarkCard))),
                                                            contentAlignment = Alignment.BottomStart
                                                        ) {
                                                            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
                                                            Column(modifier = Modifier.padding(8.dp)) {
                                                                if (catName.contains("Videos")) {
                                                                    Icon(Icons.Default.PlayCircle, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(24.dp).padding(bottom = 4.dp))
                                                                }
                                                                Text(item, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider(color = CosmicDarkSurface)
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // ==========================================
                                        // ROOM EVENTS
                                        // ==========================================
                                        Text("Scheduled Events Calendar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))

                                        val events = listOf(
                                            "Upcoming Events 📅" to "Cosmic DJ Night - Tomorrow at 8:00 PM\n• Ludo Tournament - This Friday at 6:00 PM",
                                            "Completed Events ✅" to "Grand Opening Party (340 listeners peak)\n• VIP Welcoming Fest (920 viewers peak)",
                                            "Agency Events 🌟" to "Golden Star Stream Fest - 5th July",
                                            "Festival Events 🎇" to "Summer Neon Soundwaves Carnival - 12th July"
                                        )

                                        events.forEach { (evTitle, evDesc) ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 8.dp),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.Event, contentDescription = "Event", tint = NeonBlue)
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(evTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(evDesc, color = TextGray, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }

                                    "Tasks & Stats" -> {
                                        // ==========================================
                                        // ROOM TASKS
                                        // ==========================================
                                        Text("Daily, Weekly & Monthly Room Tasks", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))

                                        val tasks = listOf(
                                            Triple("Daily: Active Mic Session", "15 / 30 mins active on mic", 15f / 30f),
                                            Triple("Daily: Receive 3 Gifts", "2 / 3 gifts received", 2f / 3f),
                                            Triple("Weekly: Stream Music", "3 / 5 hours of BGM stream", 3f / 5f),
                                            Triple("Weekly: Get Followers", "34 / 50 new room followers", 34f / 50f),
                                            Triple("Monthly: Milestone Level", "Reach Room Level ${room!!.roomLevel + 1}", 0.75f)
                                        )

                                        tasks.forEach { (title, progressText, pct) ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 8.dp),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Text(progressText, color = AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    LinearProgressIndicator(
                                                        progress = { pct },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(6.dp)
                                                            .clip(CircleShape),
                                                        color = AccentGold,
                                                        trackColor = CosmicDarkCard
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                                            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.3f))
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("Active Rewards", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("🎁 Completed tasks unlock custom gold microphone covers, room level multipliers, and premium entrance effects for guests!", color = TextGray, fontSize = 11.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider(color = CosmicDarkSurface)
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // ==========================================
                                        // ROOM STATISTICS
                                        // ==========================================
                                        Text("Complete Room Statistics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))

                                        val stats = listOf(
                                            "Total Room Visits" to "3,450 Visits",
                                            "Today's Active Visitors" to "420 Active",
                                            "Online Members" to "${room!!.viewerCount} Members",
                                            "Voice Chat Duration" to "18h 45m Streamed",
                                            "Total Gifts Received" to "1,240 Gifts 🎁",
                                            "Total Coins Exchanged" to "42,500 Coins 🪙",
                                            "Total Diamonds Gifted" to "12,800 Diamonds 💎",
                                            "Room Popularity" to "9,850 Points",
                                            "Room Activity Level" to "High (92%)"
                                        )

                                        stats.forEach { (label, value) ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 6.dp),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(label, color = TextGray, fontSize = 12.sp)
                                                    Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider(color = CosmicDarkSurface)
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // ==========================================
                                        // ROOM ACHIEVEMENTS
                                        // ==========================================
                                        Text("Room Achievements & Medals", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))

                                        val achievements = listOf(
                                            "Unlocked Badges 🌌" to "Cosmic Pioneer Badge • Stream Hub 500 Badge",
                                            "Unlocked Medals 🎙️" to "Silver Microphone Award • High Traffic Star",
                                            "Unlocked Titles 🏷️" to "Supreme Cosmic Lounge • Elite Conversation Lounge",
                                            "Special Rewards 🎁" to "Unlocks VIP theme background, Golden microphone animations"
                                        )

                                        achievements.forEach { (achTitle, achValue) ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 8.dp),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Text(achTitle, color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(achValue, color = Color.White, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }

                                    "Settings" -> {
                                        if (canManage) {
                                            // ==========================================
                                            // ROOM SETTINGS PANEL (Host/Co-host Only)
                                            // ==========================================
                                            Text("Customize Room Configuration", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

                                            // Edit Room Text Details
                                            Text("Room Title Name", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedTextField(
                                                value = settingsName,
                                                onValueChange = { settingsName = it },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = PrimaryNeon,
                                                    unfocusedBorderColor = CosmicDarkSurface
                                                ),
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text("Room Description", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedTextField(
                                                value = settingsDesc,
                                                onValueChange = { settingsDesc = it },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = PrimaryNeon,
                                                    unfocusedBorderColor = CosmicDarkSurface
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text("Room Password", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedTextField(
                                                value = settingsPassword,
                                                onValueChange = { settingsPassword = it },
                                                placeholder = { Text("Enter blank to remove lock", color = TextGray) },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = PrimaryNeon,
                                                    unfocusedBorderColor = CosmicDarkSurface
                                                ),
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Public / Private switch
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("Public Room Access", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text("If disabled, password or link is required", color = TextGray, fontSize = 10.sp)
                                                }
                                                Switch(
                                                    checked = settingsIsPublic,
                                                    onCheckedChange = { settingsIsPublic = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Friends Only switch
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("Friends Only Seating", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text("Only direct friends of Host can sit on micro", color = TextGray, fontSize = 10.sp)
                                                }
                                                Switch(
                                                    checked = settingsIsFriendsOnly,
                                                    onCheckedChange = { settingsIsFriendsOnly = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Category selector
                                            Text("Room Category", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val cats = listOf("Chatting", "Music", "Gaming", "Friendship", "Ludo")
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                cats.forEach { c ->
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (settingsCategory == c) PrimaryNeon else CosmicDarkSurface)
                                                            .clickable { settingsCategory = c }
                                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(c, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Country and Language fields
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Country", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    OutlinedTextField(
                                                        value = settingsCountry,
                                                        onValueChange = { settingsCountry = it },
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedTextColor = Color.White,
                                                            unfocusedTextColor = Color.White,
                                                            focusedBorderColor = PrimaryNeon,
                                                            unfocusedBorderColor = CosmicDarkSurface
                                                        ),
                                                        modifier = Modifier.fillMaxWidth(),
                                                        singleLine = true
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Language", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    OutlinedTextField(
                                                        value = settingsLanguage,
                                                        onValueChange = { settingsLanguage = it },
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedTextColor = Color.White,
                                                            unfocusedTextColor = Color.White,
                                                            focusedBorderColor = PrimaryNeon,
                                                            unfocusedBorderColor = CosmicDarkSurface
                                                        ),
                                                        modifier = Modifier.fillMaxWidth(),
                                                        singleLine = true
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Change Cover selector
                                            Text("Change Room Cover / Background Theme", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val covers = listOf("gradient_purple", "gradient_sunset", "gradient_ocean", "gradient_neon")
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                covers.forEach { cov ->
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(40.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(
                                                                when (cov) {
                                                                    "gradient_sunset" -> Brush.verticalGradient(listOf(Color(0xFF7A1B30), Color(0xFF3B0E20)))
                                                                    "gradient_ocean" -> Brush.verticalGradient(listOf(Color(0xFF0F395A), Color(0xFF061B2E)))
                                                                    "gradient_neon" -> Brush.verticalGradient(listOf(Color(0xFF0D4C2F), Color(0xFF042113)))
                                                                    else -> Brush.verticalGradient(listOf(Color(0xFF2E0854), Color(0xFF140228)))
                                                                }
                                                            )
                                                            .border(
                                                                width = if (settingsCover == cov) 2.dp else 0.dp,
                                                                color = if (settingsCover == cov) AccentGold else Color.Transparent,
                                                                shape = RoundedCornerShape(8.dp)
                                                            )
                                                            .clickable { settingsCover = cov },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(cov.replace("gradient_", "").capitalize(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Background Music (BGM) selector
                                            Text("Room Soundtrack / Music 🎵", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val songs = listOf("Cosmic Ambient Lofi", "Neon Chill Wave", "Sunset Melodic Acoustic", "Silence")
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                songs.forEach { s ->
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (activeSong == s) AccentGold else CosmicDarkSurface)
                                                            .clickable {
                                                                activeSong = s
                                                                isPlayingMusic = s != "Silence"
                                                            }
                                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(s, color = if (activeSong == s) CosmicDarkBg else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Seat Layout selector
                                            val currentLevel = room!!.roomLevel
                                            val maxAllowed = when {
                                                currentLevel >= 13 -> 20
                                                currentLevel >= 11 -> 18
                                                currentLevel >= 9 -> 16
                                                currentLevel >= 7 -> 14
                                                currentLevel >= 5 -> 12
                                                currentLevel >= 3 -> 10
                                                else -> 8
                                            }
                                            Text("Seat Layout (Max Seats Unlocked: $maxAllowed)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val seatChoices = listOf(8, 10, 12, 14, 16, 18, 20).filter { it <= maxAllowed }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                seatChoices.forEach { sc ->
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (settingsMaxSeats == sc) PrimaryNeon else CosmicDarkSurface)
                                                            .clickable { settingsMaxSeats = sc }
                                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text("$sc Seats", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Mic Permissions Selection
                                            Text("Mic Seating Permission", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val micPerms = listOf("All", "Friends", "Level 5+", "Admins")
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                micPerms.forEach { mp ->
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (settingsMicPermission == mp) PrimaryNeon else CosmicDarkSurface)
                                                            .clickable { settingsMicPermission = mp }
                                                            .padding(vertical = 8.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(mp, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Allow Gifts Switch
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("Gift Permissions", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text("Allow audience to gift on microphones", color = TextGray, fontSize = 10.sp)
                                                }
                                                Switch(
                                                    checked = settingsAllowGifts,
                                                    onCheckedChange = { settingsAllowGifts = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Allow Chat Switch
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("Chat Permissions", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text("Allow room members to type in main chat", color = TextGray, fontSize = 10.sp)
                                                }
                                                Switch(
                                                    checked = settingsChatPermission,
                                                    onCheckedChange = { settingsChatPermission = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Blacklisted Users
                                            Text("Room Blacklist / Banned Users", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            if (room!!.bannedUsers.isEmpty()) {
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                ) {
                                                    Text("No blacklisted users in this room", color = TextGray, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
                                                }
                                            } else {
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    room!!.bannedUsers.forEach { bUid ->
                                                        Card(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(10.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.SpaceBetween
                                                            ) {
                                                                Text("UID: $bUid", color = Color.White, fontSize = 11.sp)
                                                                Button(
                                                                    onClick = {
                                                                        viewModel.banUserFromRoom(bUid, "User")
                                                                        Toast.makeText(navController.context, "User $bUid unbanned!", Toast.LENGTH_SHORT).show()
                                                                    },
                                                                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                                                    modifier = Modifier.height(26.dp)
                                                                ) {
                                                                    Text("Remove Ban", fontSize = 10.sp)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Admins & Co-hosts promotion
                                            Text("Room Co-Hosts Promotion", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            val activeSeated = room!!.seats.filter { it.occupantUid != null && it.occupantUid != room!!.hostUid }
                                            if (activeSeated.isEmpty()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                ) {
                                                    Text("Seat other users on mics to promote them to Co-Host!", color = TextGray, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    activeSeated.forEach { seat ->
                                                        val isAlreadyCoHost = room!!.coHosts.contains(seat.occupantUid)
                                                        Card(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(10.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.SpaceBetween
                                                            ) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    AvatarImage(avatarId = seat.occupantPhoto ?: "avatar_male_1", size = 28.dp)
                                                                    Spacer(modifier = Modifier.width(8.dp))
                                                                    Text(seat.occupantName ?: "User", color = Color.White, fontSize = 12.sp)
                                                                }
                                                                Button(
                                                                    onClick = {
                                                                        viewModel.toggleCoHost(seat.occupantUid!!, seat.occupantName ?: "User")
                                                                    },
                                                                    colors = ButtonDefaults.buttonColors(containerColor = if (isAlreadyCoHost) AccentPink else NeonBlue),
                                                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                                                    modifier = Modifier.height(26.dp)
                                                                ) {
                                                                    Text(if (isAlreadyCoHost) "Revoke" else "Grant Co-Host", fontSize = 10.sp)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text("Customize Room Rules Text", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedTextField(
                                                value = settingsRoomRules,
                                                onValueChange = { settingsRoomRules = it },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = PrimaryNeon,
                                                    unfocusedBorderColor = CosmicDarkSurface
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text("Customize Pinned Announcement", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedTextField(
                                                value = settingsAnnouncement,
                                                onValueChange = { settingsAnnouncement = it },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = PrimaryNeon,
                                                    unfocusedBorderColor = CosmicDarkSurface
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Spacer(modifier = Modifier.height(16.dp))

                                            // Save Button
                                            Button(
                                                onClick = {
                                                    viewModel.hostUpdateRoomDetails(settingsName, settingsIsPublic, settingsMaxSeats, room!!.roomLevel)
                                                    FirebaseManager.updateRoomSettings(settingsAllowGifts, settingsAllowBgm, settingsCountry, settingsLanguage)
                                                    Toast.makeText(navController.context, "Room profile details saved! ⚙️", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Apply & Save All Settings", fontWeight = FontWeight.Bold)
                                            }

                                            Spacer(modifier = Modifier.height(20.dp))
                                            Divider(color = CosmicDarkSurface)
                                            Spacer(modifier = Modifier.height(16.dp))

                                            // Danger Zone
                                            Text("Danger Zone", color = AccentPink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        viewModel.endVoiceRoom()
                                                        showRoomProfileDialog = false
                                                        navController.popBackStack()
                                                        Toast.makeText(navController.context, "Voice Room Ended by Host.", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("End Room 🔴", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = {
                                                        viewModel.adminDeleteRoom(room!!.roomId)
                                                        showRoomProfileDialog = false
                                                        navController.popBackStack()
                                                        Toast.makeText(navController.context, "Voice Room Deleted Completely.", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkSurface),
                                                    border = BorderStroke(1.dp, AccentPink),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Delete Room", fontSize = 11.sp, color = AccentPink)
                                                }
                                            }
                                        }
                                    }

                                    "Analytics" -> {
                                        if (canManage) {
                                            // ==========================================
                                            // ROOM ANALYTICS
                                            // ==========================================
                                            Text("Room Performance Analytics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

                                            val analyticalStats = listOf(
                                                Triple("Daily Active Users", "340 DAU", PrimaryNeon),
                                                Triple("Weekly Active Users", "1,240 WAU", NeonBlue),
                                                Triple("Monthly Active Users", "4,500 MAU", AccentGold),
                                                Triple("Peak Concurrent Online", "84 Users", AccentPink),
                                                Triple("Daily Gift Revenue", "5,420 Diamonds", AccentGold),
                                                Triple("Daily Coin Volume", "12,500 Coins", PrimaryNeon),
                                                Triple("Diamond Balance", "3,200 Diamonds", NeonBlue),
                                                Triple("Total Net Revenue", "$184.00 USD", PrimaryNeon),
                                                Triple("Unique Visitors", "3.4K Unique", TextGray),
                                                Triple("Returning User Rate", "64.2% Return", NeonBlue)
                                            )

                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                                                analyticalStats.forEach { (label, value, color) ->
                                                    Card(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(14.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(label, color = TextGray, fontSize = 12.sp)
                                                            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            // Interactive Custom Analytics Charts using Canvas
                                            Text("Weekly Concurrent Peak Visitor Trend", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .padding(bottom = 16.dp),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                                        // Draw horizontal grid lines
                                                        val gridLines = 4
                                                        for (i in 0..gridLines) {
                                                            val y = size.height * i / gridLines
                                                            drawLine(
                                                                color = Color.White.copy(alpha = 0.1f),
                                                                start = Offset(0f, y),
                                                                end = Offset(size.width, y),
                                                                strokeWidth = 1.dp.toPx()
                                                            )
                                                        }

                                                        // Chart points representing concurrent visitors: Mon, Tue, Wed, Thu, Fri, Sat, Sun
                                                        val points = listOf(14f, 28f, 45f, 32f, 75f, 84f, 62f)
                                                        val maxVal = 100f
                                                        val xStep = size.width / (points.size - 1)

                                                        val path = Path().apply {
                                                            moveTo(0f, size.height - (points[0] / maxVal * size.height))
                                                            for (i in 1 until points.size) {
                                                                lineTo(i * xStep, size.height - (points[i] / maxVal * size.height))
                                                            }
                                                        }

                                                        // Draw gradient line path
                                                        drawPath(
                                                            path = path,
                                                            color = PrimaryNeon,
                                                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                                                        )

                                                        // Draw dots and text
                                                        points.forEachIndexed { idx, value ->
                                                            val cx = idx * xStep
                                                            val cy = size.height - (value / maxVal * size.height)
                                                            drawCircle(
                                                                color = AccentGold,
                                                                radius = 5.dp.toPx(),
                                                                center = Offset(cx, cy)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Text("Hourly Diamond Gift Revenue Distribution", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp),
                                                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface)
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                                        val giftPoints = listOf(15f, 40f, 65f, 80f, 100f, 50f, 70f, 120f)
                                                        val maxGifts = 150f
                                                        val xOffsetStep = size.width / giftPoints.size
                                                        val barWidth = xOffsetStep * 0.6f

                                                        giftPoints.forEachIndexed { i, value ->
                                                            val x = i * xOffsetStep + (xOffsetStep - barWidth) / 2
                                                            val barHeight = value / maxGifts * size.height
                                                            val y = size.height - barHeight

                                                            drawRoundRect(
                                                                brush = Brush.verticalGradient(listOf(AccentPink, NeonBlue)),
                                                                topLeft = Offset(x, y),
                                                                size = Size(barWidth, barHeight),
                                                                cornerRadius = CornerRadius(4.dp.toPx())
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Close profile screen button
                            Button(
                                onClick = { showRoomProfileDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkSurface),
                                shape = RoundedCornerShape(0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                            ) {
                                Text("Back to Chatroom", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // ==========================================
                // SUB-DIALOGS FOR ACTIONS
                // ==========================================

                // 1. Invite Friends Sub-Dialog
                if (showInviteDialog) {
                    val friendsToInvite = listOf(
                        "Alisha Rahman", "Tanvir Ahmed", "Jamil Hossain", "Nusrat Jahan", "Sajid Hasan"
                     )
                    var invitedList by remember { mutableStateOf(setOf<String>()) }

                    Dialog(onDismissRequest = { showInviteDialog = false }) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Invite Friends 📨", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(10.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    friendsToInvite.forEach { fr ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(CosmicDarkCard)
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(fr, color = Color.White, fontSize = 13.sp)
                                            Button(
                                                onClick = {
                                                    invitedList = invitedList + fr
                                                    Toast.makeText(navController.context, "Invite sent to $fr!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (invitedList.contains(fr)) CosmicDarkSurface else PrimaryNeon
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp),
                                                modifier = Modifier.height(28.dp),
                                                enabled = !invitedList.contains(fr)
                                            ) {
                                                Text(if (invitedList.contains(fr)) "Sent" else "Invite", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { showInviteDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Close")
                                }
                            }
                        }
                    }
                }

                // 2. Report Room Sub-Dialog
                if (showReportDialog) {
                    val reasons = listOf("Spam", "Abuse or Harassment", "Inappropriate Content", "Underage User", "Other")
                    Dialog(onDismissRequest = { showReportDialog = false }) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Report Room ⚠️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("We take violations seriously. Help us keep InFriend safe.", color = TextGray, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Reason for Report", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                reasons.forEach { r ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { reportReason = r }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = reportReason == r,
                                            onClick = { reportReason = r },
                                            colors = RadioButtonDefaults.colors(selectedColor = AccentPink)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(r, color = Color.White, fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text("Additional Comments", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = reportComment,
                                    onValueChange = { reportComment = it },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = AccentPink,
                                        unfocusedBorderColor = CosmicDarkSurface
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 3
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { showReportDialog = false },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cancel")
                                    }
                                    Button(
                                        onClick = {
                                            showReportDialog = false
                                            Toast.makeText(navController.context, "Thank you! Your report has been submitted.", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Submit")
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. User Profile Detail Sub-Card overlay
                selectedUserForProfileCard?.let { user ->
                    Dialog(onDismissRequest = { selectedUserForProfileCard = null }) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                            modifier = Modifier.padding(16.dp),
                            border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AvatarImage(avatarId = user.profilePhoto, size = 64.dp, frameType = if (user.vipLevel > 0) "vip" else "none")
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(user.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("@${user.username}", color = TextGray, fontSize = 12.sp)

                                Row(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(AccentGold, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Level ${user.level}", color = CosmicDarkBg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (user.vipLevel > 0) {
                                        Box(
                                            modifier = Modifier
                                                .background(PrimaryNeon, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("VIP ${user.vipLevel}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                if (user.bio.isNotEmpty()) {
                                    Text(user.bio, color = TextGray, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider(color = CosmicDarkCard)
                                Spacer(modifier = Modifier.height(14.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Followers", color = TextGray, fontSize = 11.sp)
                                        Text("${user.followers}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Following", color = TextGray, fontSize = 11.sp)
                                        Text("${user.following}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Friends", color = TextGray, fontSize = 11.sp)
                                        Text("${user.friends}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            Toast.makeText(navController.context, "Followed ${user.name}!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Follow", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = {
                                            selectedUserForProfileCard = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Close", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Room Tools Dialog (Music & Games)
            if (showToolsDialog) {
                var toolsTab by remember { mutableStateOf("music") } // "music", "games", "reactions"

                Dialog(onDismissRequest = { showToolsDialog = false }) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .border(1.dp, PrimaryNeon.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Room Entertainment Tools 🎭", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Play background tracks or try local games", color = TextGray, fontSize = 11.sp)

                            Spacer(modifier = Modifier.height(12.dp))

                            // Tab Selector
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CosmicDarkCard)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (toolsTab == "music") PrimaryNeon else Color.Transparent)
                                        .clickable { toolsTab = "music" }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🎵 Music", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (toolsTab == "games") PrimaryNeon else Color.Transparent)
                                        .clickable { toolsTab = "games" }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🎮 Games", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (toolsTab == "reactions") PrimaryNeon else Color.Transparent)
                                        .clickable { toolsTab = "reactions" }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("😀 Reactions", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (toolsTab == "music") {
                                // Now Playing card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("NOW PLAYING", color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        Text(activeSong, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // Slider representing music progress
                                        Slider(
                                            value = musicProgress,
                                            onValueChange = { musicProgress = it },
                                            colors = SliderDefaults.colors(
                                                thumbColor = PrimaryNeon,
                                                activeTrackColor = PrimaryNeon,
                                                inactiveTrackColor = CosmicDarkSurface
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                if (isPlayingMusic) "Status: Streaming to Room" else "Status: Paused",
                                                color = if (isPlayingMusic) PrimaryNeon else TextGray,
                                                fontSize = 11.sp
                                            )
                                            IconButton(
                                                onClick = {
                                                    isPlayingMusic = !isPlayingMusic
                                                    if (isPlayingMusic && activeSong == "No track selected") {
                                                        activeSong = "Tropical Sunset Beat 🌴"
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp).background(PrimaryNeon, CircleShape)
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlayingMusic) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = "Play Control",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Available Soundtracks", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))

                                val songs = listOf(
                                    "Tropical Sunset Beat 🌴",
                                    "Cosmic Neon Lo-Fi 🌌",
                                    "Future Bass Paradise ⚡",
                                    "Deep Chill Lounge ☕"
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    songs.forEach { song ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (activeSong == song) CosmicDarkCard.copy(alpha = 0.5f) else CosmicDarkCard)
                                                .clickable {
                                                    activeSong = song
                                                    isPlayingMusic = true
                                                    musicProgress = 0.1f
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(song, color = Color.White, fontSize = 12.sp)
                                            if (activeSong == song && isPlayingMusic) {
                                                Text("Playing ⚡", color = PrimaryNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            } else if (toolsTab == "games") {
                                // Games selection
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        Pair("wheel", "🎡 Wheel"),
                                        Pair("dice", "🎲 Dice"),
                                        Pair("card", "🃏 Flip")
                                    ).forEach { (gameKey, label) ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selectedGameTab == gameKey) NeonBlue else CosmicDarkCard)
                                                .clickable { selectedGameTab = gameKey }
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                when (selectedGameTab) {
                                    "wheel" -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Lucky Spin Wheel 🎡", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Box(
                                                modifier = Modifier
                                                    .size(80.dp)
                                                    .clip(CircleShape)
                                                    .background(CosmicDarkCard)
                                                    .border(2.dp, AccentGold, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (isSpinningWheel) "🌀" else "🎁",
                                                    fontSize = 28.sp
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            wheelResult?.let {
                                                Text("Result: $it", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.height(6.dp))
                                            }

                                            Button(
                                                onClick = {
                                                    isSpinningWheel = true
                                                    wheelResult = null
                                                    scope.launch {
                                                        delay(1200)
                                                        isSpinningWheel = false
                                                        val prizes = listOf("+50 Coins 🪙", "VIP 1 Day 🌟", "Try Again 🍀", "+100 Diamonds 💎", "Mystery Box 📦")
                                                        wheelResult = prizes.random()
                                                        Toast.makeText(navController.context, "You won $wheelResult! 🎉", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                                                modifier = Modifier.fillMaxWidth(),
                                                enabled = !isSpinningWheel
                                            ) {
                                                Text(if (isSpinningWheel) "SPINNING..." else "SPIN FOR 10 COINS", color = CosmicDarkBg, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    "dice" -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Roll the Cosmic Dice 🎲", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(8.dp))

                                            val diceFaces = listOf("⚀", "⚁", "⚂", "⚃", "⚄", "⚅")
                                            Text(
                                                text = if (isRollingDice) "🎲" else diceFaces.getOrNull(diceValue - 1) ?: "⚄",
                                                fontSize = 60.sp,
                                                color = NeonBlue
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Button(
                                                onClick = {
                                                    isRollingDice = true
                                                    scope.launch {
                                                        delay(1000)
                                                        isRollingDice = false
                                                        diceValue = (1..6).random()
                                                        Toast.makeText(navController.context, "You rolled a $diceValue! 🎲", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                                                modifier = Modifier.fillMaxWidth(),
                                                enabled = !isRollingDice
                                            ) {
                                                Text(if (isRollingDice) "ROLLING..." else "ROLL DICE", color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    "card" -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Flip a Mystery Card 🃏", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                for (cardIndex in 1..3) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(60.dp, 80.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (cardFlipped) CosmicDarkCard else PrimaryNeon)
                                                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                                            .clickable {
                                                                if (!isFlippingCard && !cardFlipped) {
                                                                    isFlippingCard = true
                                                                    scope.launch {
                                                                        delay(800)
                                                                        isFlippingCard = false
                                                                        cardFlipped = true
                                                                        val rewards = listOf("🌟 VIP 1 Day", "📦 Mystery Gift", "💎 +200 Diamonds", "🪙 +50 Coins")
                                                                        cardReward = rewards.random()
                                                                        Toast.makeText(navController.context, "Flipped Card $cardIndex: $cardReward! 🎉", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (cardFlipped) {
                                                            Text(cardReward.take(4), color = AccentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                        } else {
                                                            Text("❓", color = Color.White, fontSize = 18.sp)
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            if (cardFlipped) {
                                                Button(
                                                    onClick = {
                                                        cardFlipped = false
                                                        cardReward = ""
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("RESET CARDS")
                                                }
                                            } else {
                                                Text("Tap any card to flip and reveal your reward!", color = TextGray, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                    else -> {
                                        Text("Select a game above to get started!", color = TextGray, fontSize = 12.sp, modifier = Modifier.padding(20.dp))
                                    }
                                }
                            } else if (toolsTab == "reactions") {
                                // Reactions tab details
                                ReactionSettingsCard(
                                    room = room!!,
                                    onUpdateSettings = { allowReactions, allowAnimations, spamLimitMs ->
                                        FirebaseManager.updateRoomReactionSettings(allowReactions, allowAnimations, spamLimitMs)
                                    }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Admin custom emoji pack triggers
                                Button(
                                    onClick = { showAdminCustomPackDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF007F)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Upload, contentDescription = "Upload", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ADMIN: Upload Custom Pack", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = { showToolsDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Dismiss Tools")
                            }
                        }
                    }
                }
            }

            // Full Screen Music Center
            if (showMusicCenter) {
                FullMusicCenterScreen(
                    viewModel = viewModel,
                    room = room!!,
                    userProfile = userProfile!!,
                    canUserControlBgm = canUserControlBgm,
                    onDismiss = { showMusicCenter = false }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 6. SHOP SCREEN (VIP + COINS STORE)
// -----------------------------------------------------------------------------
@Composable
fun ShopScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    val userProfile by viewModel.currentUserProfile.collectAsState()
    val context = LocalContext.current

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Coin Shop & VIP Store", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Wallet details
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("My Coins", color = TextGray, fontSize = 12.sp)
                        Text("${userProfile?.coins ?: 0} 🪙", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Divider(modifier = Modifier.height(30.dp).width(1.dp), color = CosmicDarkSurface)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("My Diamonds", color = TextGray, fontSize = 12.sp)
                        Text("${userProfile?.diamonds ?: 0} 💎", color = NeonBlue, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 1. Buy Coins Options
            Text("PURCHASE COINS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))

            val coinPackages = listOf(
                Pair(1000, 0.99),
                Pair(5000, 4.99),
                Pair(12000, 9.99),
                Pair(30000, 24.99)
            )

            coinPackages.forEach { (coins, price) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            viewModel.buyCoins(coins, price)
                            Toast
                                .makeText(context, "Successfully bought $coins coins!", Toast.LENGTH_SHORT)
                                .show()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🪙", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("$coins Coins", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("+${coins / 20} Bonus Diamonds", color = NeonBlue, fontSize = 11.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryNeon)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("$$price", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Buy VIP Status
            Text("VIP PRIVILEGE STORE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))

            val vipPackages = listOf(
                Triple(1, "Bronze VIP Privilege", 500),
                Triple(2, "Silver VIP Privilege", 1500),
                Triple(3, "Gold VIP Privilege", 3000),
                Triple(4, "Platinum VIP Privilege", 8000)
            )

            vipPackages.forEach { (vipLevel, name, cost) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            if ((userProfile?.coins ?: 0) >= cost) {
                                viewModel.purchaseVip(vipLevel, cost)
                                Toast
                                    .makeText(context, "You are now $name!", Toast.LENGTH_SHORT)
                                    .show()
                            } else {
                                Toast
                                    .makeText(context, "Insufficient Coins!", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VipBadge(level = vipLevel)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Get entry announcement banner & gold stars", color = TextGray, fontSize = 10.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentGold)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("$cost 🪙", color = CosmicDarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 7. APP OWNER ADMIN CONTROL PANEL
// -----------------------------------------------------------------------------
@Composable
fun AdminPanelScreen(navController: NavController, viewModel: VoiceChatViewModel) {
    var targetUserUid by remember { mutableStateOf("") }
    var targetAgencyName by remember { mutableStateOf("") }
    var isOfficialChecked by remember { mutableStateOf(true) }

    // Gifting Diamonds Sub-state
    var giftTargetUid by remember { mutableStateOf("") }
    var giftAmountStr by remember { mutableStateOf("1000") }

    val context = LocalContext.current
    val bannedUids by viewModel.bannedUserUids.collectAsState()
    val limitedBannedUids by viewModel.limitedBannedUserUids.collectAsState()

    CosmicGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("App Owner Admin Panel 👑", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text("Logged in as Owner Admin. Complete app override controls active.", color = AccentGold, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(16.dp))

            // Section 1: User Actions Target Configuration
            Text("1. CONFIGURE TARGET USER (UID or USERNAME)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Target User UID / Username", color = TextGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = targetUserUid,
                        onValueChange = { targetUserUid = it },
                        placeholder = { Text("e.g. user_123 or username", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = CosmicDarkSurface
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 2: Badges & Agency
            Text("2. AGENCY & VERIFICATION BADGES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Agency Badge
                    Text("Agency Badge Name", color = TextGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = targetAgencyName,
                        onValueChange = { targetAgencyName = it },
                        placeholder = { Text("e.g. Golden Star, Royal Club", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = CosmicDarkSurface
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (targetUserUid.isBlank()) {
                                Toast.makeText(context, "Please configure target User ID first!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.adminToggleAgency(targetUserUid, targetAgencyName)
                                Toast.makeText(context, "Agency '$targetAgencyName' assigned to $targetUserUid!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Grant Agency Badge")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = CosmicDarkSurface)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Official Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Official Verification Badge", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = isOfficialChecked,
                            onCheckedChange = { isOfficialChecked = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryNeon)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (targetUserUid.isBlank()) {
                                Toast.makeText(context, "Please configure target User ID first!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.adminToggleOfficial(targetUserUid, isOfficialChecked)
                                Toast.makeText(context, "Official badge status updated for $targetUserUid!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Update Official Status")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 3: Diamond Gifting Center (har chiz kor pai mere liye unlimited dimand rehe ga or gift option rakh na)
            Text("3. GIFT DIAMONDS BY USER ID", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Target ID No / Username", color = TextGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = giftTargetUid,
                        onValueChange = { giftTargetUid = it },
                        placeholder = { Text("Enter Target User ID / Username", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = CosmicDarkSurface
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Diamonds Gift Amount", color = TextGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = giftAmountStr,
                        onValueChange = { giftAmountStr = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = CosmicDarkSurface
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val amount = giftAmountStr.toIntOrNull() ?: 0
                            if (giftTargetUid.isBlank() || amount <= 0) {
                                Toast.makeText(context, "Please enter valid Target ID and amount!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.adminGiftDiamondsByUid(giftTargetUid, amount)
                                Toast.makeText(context, "Successfully gifted $amount Diamonds to $giftTargetUid! 💎", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Gift Diamonds 💎", color = CosmicDarkBg, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 4: Moderation Ban / Limit
            Text("4. MODERATION BAN CONTROLS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Permanent Ban Status", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Blocks users from entering or listing any room completely", color = TextGray, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (targetUserUid.isBlank()) {
                                    Toast.makeText(context, "Please configure target User ID first!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.adminPermanentBan(targetUserUid, true)
                                    Toast.makeText(context, "User $targetUserUid permanently banned!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ban User")
                        }
                        Button(
                            onClick = {
                                if (targetUserUid.isBlank()) {
                                    Toast.makeText(context, "Please configure target User ID first!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.adminPermanentBan(targetUserUid, false)
                                    Toast.makeText(context, "User $targetUserUid unbanned!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkSurface),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Unban")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = CosmicDarkSurface)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Limited Ban Status", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Restricts user microphone / seating privileges", color = TextGray, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (targetUserUid.isBlank()) {
                                    Toast.makeText(context, "Please configure target User ID first!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.adminLimitBan(targetUserUid, true)
                                    Toast.makeText(context, "User $targetUserUid limited ban applied!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Apply Limit")
                        }
                        Button(
                            onClick = {
                                if (targetUserUid.isBlank()) {
                                    Toast.makeText(context, "Please configure target User ID first!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.adminLimitBan(targetUserUid, false)
                                    Toast.makeText(context, "User $targetUserUid limited restriction removed!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkSurface),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Remove Limit")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
