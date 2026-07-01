package com.example.data

import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

object FirebaseManager {
    private const val TAG = "FirebaseManager"
    
    private var isFirebaseAvailable = false
    private var auth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null
    private var storage: FirebaseStorage? = null
    private var messaging: FirebaseMessaging? = null

    // State flows for real-time reactivity
    private val _currentUserProfile = MutableStateFlow<UserProfile?>(null)
    val currentUserProfile: StateFlow<UserProfile?> = _currentUserProfile

    private val _rooms = MutableStateFlow<List<VoiceRoom>>(emptyList())
    val rooms: StateFlow<List<VoiceRoom>> = _rooms

    private val _activeRoomMessages = MutableStateFlow<List<RoomMessage>>(emptyList())
    val activeRoomMessages: StateFlow<List<RoomMessage>> = _activeRoomMessages

    private val _currentJoinedRoom = MutableStateFlow<VoiceRoom?>(null)
    val currentJoinedRoom: StateFlow<VoiceRoom?> = _currentJoinedRoom

    private val _activePk = MutableStateFlow<VoiceRoomPk?>(null)
    val activePk: StateFlow<VoiceRoomPk?> = _activePk

    private val _isMockMode = MutableStateFlow(true)
    val isMockMode: StateFlow<Boolean> = _isMockMode

    // System notifications status
    private val _notificationLogs = MutableStateFlow<List<String>>(emptyList())
    val notificationLogs: StateFlow<List<String>> = _notificationLogs

    // SOCIAL SYSTEM STATE
    private val _allUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val allUsers: StateFlow<List<UserProfile>> = _allUsers

    private val _friendRequests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val friendRequests: StateFlow<List<FriendRequest>> = _friendRequests

    private val _followersMap = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val followersMap: StateFlow<Map<String, List<String>>> = _followersMap

    private val _followingMap = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val followingMap: StateFlow<Map<String, List<String>>> = _followingMap

    private val _friendsMap = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val friendsMap: StateFlow<Map<String, List<String>>> = _friendsMap

    private val _blockedMap = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val blockedMap: StateFlow<Map<String, List<String>>> = _blockedMap

    private val _conversations = MutableStateFlow<List<ChatConversation>>(emptyList())
    val conversations: StateFlow<List<ChatConversation>> = _conversations

    private val _privateMessages = MutableStateFlow<Map<String, List<PrivateMessage>>>(emptyMap())
    val privateMessages: StateFlow<Map<String, List<PrivateMessage>>> = _privateMessages

    // NEW SYSTEMS: AGENCY, FAMILY, REPORTS, NOTIFICATIONS, ADMIN
    private val _agencies = MutableStateFlow<List<Agency>>(emptyList())
    val agencies: StateFlow<List<Agency>> = _agencies

    private val _families = MutableStateFlow<List<Family>>(emptyList())
    val families: StateFlow<List<Family>> = _families

    private val _reports = MutableStateFlow<List<Report>>(emptyList())
    val reports: StateFlow<List<Report>> = _reports

    private val _appNotifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val appNotifications: StateFlow<List<AppNotification>> = _appNotifications

    private val _transactions = MutableStateFlow<List<SystemTransaction>>(emptyList())
    val transactions: StateFlow<List<SystemTransaction>> = _transactions

    private val _banners = MutableStateFlow<List<AppBanner>>(emptyList())
    val banners: StateFlow<List<AppBanner>> = _banners

    private val _rechargePackages = MutableStateFlow<List<RechargePackage>>(emptyList())
    val rechargePackages: StateFlow<List<RechargePackage>> = _rechargePackages

    init {
        try {
            // Attempt to initialize or check Firebase
            auth = FirebaseAuth.getInstance()
            firestore = FirebaseFirestore.getInstance()
            storage = FirebaseStorage.getInstance()
            messaging = FirebaseMessaging.getInstance()
            isFirebaseAvailable = true
            _isMockMode.value = false
            Log.d(TAG, "Firebase successfully initialized and connected!")
        } catch (e: Exception) {
            isFirebaseAvailable = false
            _isMockMode.value = true
            Log.w(TAG, "Firebase not initialized. Falling back to Simulated High-Fidelity Local Engine: ${e.message}")
        }
        
        // Populate initial mock rooms for immediate beautiful interactive display
        setupInitialMockData()
    }

    private fun setupInitialMockData() {
        val mockRooms = listOf(
            VoiceRoom(
                roomId = "room_1",
                title = "🎉 Global Friendly Meetup 🎉",
                description = "Come make friends, chill, share songs and vibe! Welcome everyone!",
                category = "Chatting",
                hostUid = "user_host_1",
                hostName = "Yasmine_VIP",
                hostPhoto = "avatar_female_1",
                viewerCount = 142,
                tags = listOf("Chat", "Vibe", "VIP"),
                language = "Arabic / English",
                seats = listOf(
                    VoiceSeat(0, "user_host_1", "Yasmine_VIP", "avatar_female_1", isMuted = false),
                    VoiceSeat(1, "mock_user_1", "King_Farid 👑", "avatar_male_1", isMuted = false),
                    VoiceSeat(2, "mock_user_2", "Laila_N", "avatar_female_2", isMuted = true),
                    VoiceSeat(3, null, null, null, isMuted = false),
                    VoiceSeat(4, "mock_user_3", "DJ_Samir 🎵", "avatar_male_2", isMuted = false),
                    VoiceSeat(5, null, null, null, isMuted = false),
                    VoiceSeat(6, "mock_user_4", "Amira ✨", "avatar_female_3", isMuted = false),
                    VoiceSeat(7, null, null, null, isMuted = false)
                )
            ),
            VoiceRoom(
                roomId = "room_2",
                title = "🎸 Live Music & Accoustic Session 🎸",
                description = "Singer/songwriter sharing acoustic covers. Open mic later!",
                category = "Music",
                hostUid = "user_host_2",
                hostName = "MelodyMaker",
                hostPhoto = "avatar_male_3",
                viewerCount = 89,
                tags = listOf("Singing", "Guitars", "Talent"),
                language = "English",
                seats = listOf(
                    VoiceSeat(0, "user_host_2", "MelodyMaker", "avatar_male_3", isMuted = false),
                    VoiceSeat(1, "mock_user_5", "Rose_Singer 🎤", "avatar_female_4", isMuted = false),
                    VoiceSeat(2, null, null, null, isMuted = false),
                    VoiceSeat(3, null, null, null, isMuted = false),
                    VoiceSeat(4, "mock_user_6", "JackGuitar", "avatar_male_4", isMuted = true),
                    VoiceSeat(5, null, null, null, isMuted = false),
                    VoiceSeat(6, null, null, null, isMuted = false),
                    VoiceSeat(7, null, null, null, isMuted = false)
                )
            ),
            VoiceRoom(
                roomId = "room_3",
                title = "🎮 Pubg Mobile Squad Chat 🎮",
                description = "Custom rooms starting soon! Join voice to get password.",
                category = "Gaming",
                hostUid = "user_host_3",
                hostName = "GamerX",
                hostPhoto = "avatar_male_5",
                viewerCount = 205,
                tags = listOf("Gaming", "PUBG", "Squad"),
                language = "English / Arabic",
                seats = List(8) { idx ->
                    if (idx < 6) {
                        VoiceSeat(idx, "player_$idx", "SquadMember_$idx", "avatar_male_${(idx % 5) + 1}", isMuted = idx % 3 == 0)
                    } else {
                        VoiceSeat(idx)
                    }
                }
            ),
            VoiceRoom(
                roomId = "room_4",
                title = "🎲 Ludo Masters Championship 🎲",
                description = "Standard 4-player tournament. Winner gets 200 Coins!",
                category = "Ludo",
                hostUid = "user_host_4",
                hostName = "LudoKing",
                hostPhoto = "avatar_female_5",
                viewerCount = 67,
                tags = listOf("Ludo", "Tournament", "Fun"),
                language = "Spanish / English",
                seats = listOf(
                    VoiceSeat(0, "user_host_4", "LudoKing", "avatar_female_5", isMuted = false),
                    VoiceSeat(1, "p2", "Dancer_Juan", "avatar_male_1", isMuted = false),
                    VoiceSeat(2, "p3", "Bella", "avatar_female_1", isMuted = false),
                    VoiceSeat(3, "p4", "Carlos_99", "avatar_male_3", isMuted = false),
                    VoiceSeat(4, null, null, null, isMuted = false),
                    VoiceSeat(5, null, null, null, isMuted = false),
                    VoiceSeat(6, null, null, null, isMuted = false),
                    VoiceSeat(7, null, null, null, isMuted = false)
                )
            )
        )
        _rooms.value = mockRooms

        // Pre-populate a rich directory of diverse social user profiles
        val mockUsers = listOf(
            UserProfile(
                uid = "mock_user_1",
                name = "Farid Al-Saud",
                username = "King_Farid",
                profilePhoto = "avatar_male_1",
                gender = "Male",
                country = "Saudi Arabia",
                language = "Arabic",
                bio = "Vibing in Riyadh. Always down for chat and Ludo! 👑",
                level = 25,
                vipLevel = 3,
                coins = 24000,
                diamonds = 1200,
                followers = 1580,
                following = 120,
                friends = 430,
                coverPhoto = "gradient_sunset",
                agencyBadge = "Elite VIP",
                verificationBadge = "Pro Gamer",
                totalGiftsReceived = 15000,
                totalRoomVisits = 320,
                createdDate = System.currentTimeMillis() - 120 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_2",
                name = "Laila Nour",
                username = "Laila_N",
                profilePhoto = "avatar_female_2",
                gender = "Female",
                country = "UAE",
                language = "Arabic",
                bio = "Singer, traveler, dreamer. 🎙️ Join my live sessions!",
                level = 18,
                vipLevel = 2,
                coins = 9800,
                diamonds = 450,
                followers = 2890,
                following = 340,
                friends = 612,
                coverPhoto = "gradient_purple",
                agencyBadge = "Rising Star",
                verificationBadge = "Official Host",
                totalGiftsReceived = 32000,
                totalRoomVisits = 190,
                createdDate = System.currentTimeMillis() - 90 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_3",
                name = "Samir J",
                username = "DJ_Samir",
                profilePhoto = "avatar_male_2",
                gender = "Male",
                country = "United States",
                language = "English",
                bio = "Mixing house, lounge & trap. Requests welcome! 🎵",
                level = 30,
                vipLevel = 4,
                coins = 52000,
                diamonds = 3100,
                followers = 12400,
                following = 190,
                friends = 880,
                coverPhoto = "gradient_neon",
                agencyBadge = "Music Kings",
                verificationBadge = "Official DJ",
                totalGiftsReceived = 98000,
                totalRoomVisits = 1420,
                createdDate = System.currentTimeMillis() - 365 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_4",
                name = "Amira Salem",
                username = "Amira",
                profilePhoto = "avatar_female_3",
                gender = "Female",
                country = "Saudi Arabia",
                language = "Arabic",
                bio = "Chatting and enjoying great vibes. Ask me for a follow! ✨",
                level = 14,
                vipLevel = 1,
                coins = 3100,
                diamonds = 80,
                followers = 450,
                following = 210,
                friends = 180,
                coverPhoto = "gradient_ocean",
                agencyBadge = "",
                verificationBadge = "",
                totalGiftsReceived = 2400,
                totalRoomVisits = 85,
                createdDate = System.currentTimeMillis() - 30 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_5",
                name = "Rose Singer",
                username = "Rose_Singer",
                profilePhoto = "avatar_female_4",
                gender = "Female",
                country = "Germany",
                language = "English",
                bio = "Acoustic covers & love songs. Let's sing together! 🎸",
                level = 22,
                vipLevel = 3,
                coins = 14200,
                diamonds = 820,
                followers = 4900,
                following = 180,
                friends = 410,
                coverPhoto = "gradient_sunset",
                agencyBadge = "Star Vocals",
                verificationBadge = "Verified Artist",
                totalGiftsReceived = 18500,
                totalRoomVisits = 410,
                createdDate = System.currentTimeMillis() - 150 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_6",
                name = "Jack Guitar",
                username = "JackGuitar",
                profilePhoto = "avatar_male_4",
                gender = "Male",
                country = "United States",
                language = "English",
                bio = "Guitarist & coffee lover. Jam with me!",
                level = 9,
                vipLevel = 0,
                coins = 1500,
                diamonds = 20,
                followers = 180,
                following = 120,
                friends = 95,
                coverPhoto = "gradient_purple",
                agencyBadge = "",
                verificationBadge = "",
                totalGiftsReceived = 300,
                totalRoomVisits = 45,
                createdDate = System.currentTimeMillis() - 15 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_7",
                name = "Rayan Gold",
                username = "Rayan_Gold",
                profilePhoto = "avatar_male_3",
                gender = "Male",
                country = "UAE",
                language = "English",
                bio = "Agency owner & VIP diamond collector. Send gifts to join! 💎",
                level = 40,
                vipLevel = 4,
                coins = 128000,
                diamonds = 14500,
                followers = 24500,
                following = 450,
                friends = 1980,
                coverPhoto = "gradient_neon",
                agencyBadge = "Alpha Boss",
                verificationBadge = "Verified Patron",
                totalGiftsReceived = 240000,
                totalRoomVisits = 2800,
                createdDate = System.currentTimeMillis() - 500 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_8",
                name = "Sophia Vibes",
                username = "Sophia_Vibes",
                profilePhoto = "avatar_female_5",
                gender = "Female",
                country = "Germany",
                language = "English",
                bio = "Just chilling, listening to good acoustic music.",
                level = 12,
                vipLevel = 0,
                coins = 2400,
                diamonds = 40,
                followers = 320,
                following = 140,
                friends = 110,
                coverPhoto = "gradient_ocean",
                agencyBadge = "",
                verificationBadge = "",
                totalGiftsReceived = 900,
                totalRoomVisits = 72,
                createdDate = System.currentTimeMillis() - 22 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_9",
                name = "Fatima Saudi",
                username = "Fatima_Saudi",
                profilePhoto = "avatar_female_1",
                gender = "Female",
                country = "Saudi Arabia",
                language = "Arabic",
                bio = "Let's speak Arabic! Love making friends.",
                level = 16,
                vipLevel = 1,
                coins = 4800,
                diamonds = 120,
                followers = 890,
                following = 340,
                friends = 220,
                coverPhoto = "gradient_sunset",
                agencyBadge = "Kingdom Hosts",
                verificationBadge = "",
                totalGiftsReceived = 3800,
                totalRoomVisits = 112,
                createdDate = System.currentTimeMillis() - 45 * 24 * 3600 * 1000L
            ),
            UserProfile(
                uid = "mock_user_10",
                name = "Ludo Master",
                username = "LudoStar_X",
                profilePhoto = "avatar_male_5",
                gender = "Male",
                country = "UAE",
                language = "English",
                bio = "Ludo Master of Dubai. Challenge me at your own risk! 🎲",
                level = 28,
                vipLevel = 2,
                coins = 18500,
                diamonds = 650,
                followers = 3120,
                following = 220,
                friends = 540,
                coverPhoto = "gradient_neon",
                agencyBadge = "Board Kings",
                verificationBadge = "Verified Ludo Champion",
                totalGiftsReceived = 14200,
                totalRoomVisits = 610,
                createdDate = System.currentTimeMillis() - 110 * 24 * 3600 * 1000L
            )
        )
        _allUsers.value = mockUsers

        // Populate mock relations and requests
        val initialRequests = listOf(
            FriendRequest(
                id = "req_1",
                senderUid = "mock_user_10",
                senderName = "Ludo Master",
                senderPhoto = "avatar_male_5",
                senderLevel = 28,
                senderVipLevel = 2,
                senderCountry = "UAE",
                receiverUid = "me",
                status = "pending",
                timestamp = System.currentTimeMillis() - 3600 * 1000
            ),
            FriendRequest(
                id = "req_2",
                senderUid = "mock_user_9",
                senderName = "Fatima Saudi",
                senderPhoto = "avatar_female_1",
                senderLevel = 16,
                senderVipLevel = 1,
                senderCountry = "Saudi Arabia",
                receiverUid = "me",
                status = "pending",
                timestamp = System.currentTimeMillis() - 1800 * 1000
            ),
            FriendRequest(
                id = "req_3",
                senderUid = "mock_user_2",
                senderName = "Laila Nour",
                senderPhoto = "avatar_female_2",
                senderLevel = 18,
                senderVipLevel = 2,
                senderCountry = "UAE",
                receiverUid = "me",
                status = "pending",
                timestamp = System.currentTimeMillis() - 600 * 1000
            )
        )
        _friendRequests.value = initialRequests

        // Prepopulate some chats to make the messages tab look beautiful right off the bat!
        val greetingMsg1 = PrivateMessage(
            messageId = "msg_init_1",
            senderUid = "mock_user_1",
            senderName = "Farid Al-Saud",
            senderPhoto = "avatar_male_1",
            recipientUid = "me",
            content = "Hey buddy, are you joining the Ludo room tonight?",
            timestamp = System.currentTimeMillis() - 7200 * 1000,
            status = "read"
        )
        val greetingMsg2 = PrivateMessage(
            messageId = "msg_init_2",
            senderUid = "mock_user_3",
            senderName = "Samir J",
            senderPhoto = "avatar_male_2",
            recipientUid = "me",
            content = "Hello! Love the energy in the live room. We should do a joint stream soon. 🎙️",
            timestamp = System.currentTimeMillis() - 3600 * 1000,
            status = "read"
        )

        _privateMessages.value = mapOf(
            "mock_user_1" to listOf(greetingMsg1),
            "mock_user_3" to listOf(greetingMsg2)
        )

        updateConversationWithLastMessage("mock_user_1", greetingMsg1)
        updateConversationWithLastMessage("mock_user_3", greetingMsg2)

        // Initialize Mock Agencies
        val agencyTasks1 = listOf(
            AgencyTask("t1", "Conduct a 4-Hour Stream", "Have any manager or owner stream for 4 hours total today.", 500, false),
            AgencyTask("t2", "Collect 10,000 Diamonds", "Collect 10k diamonds from room gifts across all rooms.", 2000, false),
            AgencyTask("t3", "Recruit 2 New Hosts", "Add two verified hosts to the agency roster.", 1000, true, listOf("mock_user_3"))
        )
        val agencyTasks2 = listOf(
            AgencyTask("t4", "Host a Talent Night Event", "Organize and host a vocal/talent event in the agency voice room.", 800, false),
            AgencyTask("t5", "Daily Attendance Check-In", "Have at least 5 members tap 'Attendance' inside Agency panel.", 300, false)
        )
        
        val mockAgencies = listOf(
            Agency(
                id = "agency_1",
                name = "Elite Stars",
                logo = "agency_logo_1",
                coverImage = "gradient_purple",
                description = "The premier VIP agency for top broadcasters & hosts. Join us to elevate your content! ⭐",
                ownerUid = "mock_user_3",
                ownerName = "Samir J",
                managers = listOf("mock_user_1", "mock_user_2"),
                members = listOf("mock_user_3", "mock_user_1", "mock_user_2", "mock_user_4", "mock_user_5"),
                level = 5,
                experience = 12000,
                ranking = 1,
                coins = 50000,
                diamonds = 2500,
                revenue = 3450.00,
                announcements = listOf(
                    "Elite Stars weekly meeting on Friday 8 PM! ⭐️",
                    "All managers keep hosts active! Great progress on our target!"
                ),
                events = listOf(
                    AgencyEvent("e1", "Karaoke Night", "Elite karaoke contest with 10k coins prize!", System.currentTimeMillis() + 86400000 * 2, "mock_user_3"),
                    AgencyEvent("e2", "New Host Auditions", "Auditions for upcoming stream series", System.currentTimeMillis() + 86400000 * 4, "mock_user_1")
                ),
                tasks = agencyTasks1,
                attendance = listOf("mock_user_3", "mock_user_1")
            ),
            Agency(
                id = "agency_2",
                name = "Vibe Masters",
                logo = "agency_logo_2",
                coverImage = "gradient_sunset",
                description = "Relaxed social streaming, gaming vibes, and fun chat shows. Everyone welcome! 🎧",
                ownerUid = "mock_user_10",
                ownerName = "Ludo Master",
                managers = listOf("mock_user_7"),
                members = listOf("mock_user_10", "mock_user_7", "mock_user_8", "mock_user_9"),
                level = 3,
                experience = 4500,
                ranking = 2,
                coins = 20000,
                diamonds = 1100,
                revenue = 1200.00,
                announcements = listOf(
                    "Welcome to our new hosts! Let's hit the level 4 milestone!"
                ),
                events = listOf(
                    AgencyEvent("e3", "Ludo Tournament Main", "Show down of the ultimate Ludo Master!", System.currentTimeMillis() + 86400000 * 1, "mock_user_10")
                ),
                tasks = agencyTasks2,
                attendance = listOf("mock_user_10")
            )
        )
        _agencies.value = mockAgencies

        // Initialize Mock Families
        val familyTasks1 = listOf(
            FamilyTask("ft1", "Vibe in Voice Room", "Spend 30 minutes in the family voice room.", 100, false),
            FamilyTask("ft2", "Send 5 Gifts to Family Member", "Show family love by gifting active hosts.", 250, true, listOf("mock_user_2"))
        )
        val familyTasks2 = listOf(
            FamilyTask("ft3", "Invite a new member", "Grow the family tree!", 150, false)
        )

        val mockFamilies = listOf(
            Family(
                id = "family_1",
                name = "Royal Crown",
                logo = "family_logo_1",
                coverImage = "gradient_sunset",
                description = "A brotherhood of premium gamers and VIP hosts. We stand strong and win together! 👑",
                ownerUid = "mock_user_2",
                ownerName = "Laila Nour",
                managers = listOf("mock_user_4"),
                members = listOf("mock_user_2", "mock_user_4", "mock_user_5", "mock_user_6"),
                level = 6,
                experience = 8900,
                ranking = 1,
                announcements = listOf(
                    "Let's win the Family war this week! Show your support! 👑",
                    "Daily attendance is mandatory to level up!"
                ),
                tasks = familyTasks1,
                attendance = listOf("mock_user_2", "mock_user_4"),
                events = listOf(
                    FamilyEvent("fe1", "Family Hangout", "Weekly catch up in Royal Crown room", System.currentTimeMillis() + 3600000 * 5, "mock_user_2")
                )
            ),
            Family(
                id = "family_2",
                name = "Desert Knights",
                logo = "family_logo_2",
                coverImage = "gradient_ocean",
                description = "Traditional Arabian values meets modern live social vibes. Friendly and helpful group.",
                ownerUid = "mock_user_9",
                ownerName = "Fatima Saudi",
                managers = listOf("mock_user_10"),
                members = listOf("mock_user_9", "mock_user_10", "mock_user_7"),
                level = 4,
                experience = 3400,
                ranking = 2,
                announcements = listOf(
                    "Always be respectful and welcoming to newcomers! 🌟"
                ),
                tasks = familyTasks2,
                attendance = listOf("mock_user_9"),
                events = emptyList()
            )
        )
        _families.value = mockFamilies

        // Initialize Mock Reports
        val mockReports = listOf(
            Report("rep_1", "mock_user_6", "Yasmin Arab", "user", "mock_user_10", "Ludo Master", "Inappropriate language in public room chat", System.currentTimeMillis() - 7200000, "pending"),
            Report("rep_2", "mock_user_4", "Ahmed Cairo", "room", "room_1", "🎉 Global Friendly Meetup 🎉", "Playing unauthorized copy-written material continuously", System.currentTimeMillis() - 3600000, "pending"),
            Report("rep_3", "mock_user_5", "Zainab Gulf", "message", "msg_init_1", "Farid Al-Saud Msg", "Spamming unrelated ads in DM", System.currentTimeMillis() - 1800000, "pending")
        )
        _reports.value = mockReports

        // Initialize Mock Notifications
        val mockNotifs = listOf(
            AppNotification("not_1", "me", "Agency Invitation", "Samir J invited you to join 'Elite Stars' Agency!", "agency_invite", System.currentTimeMillis() - 3600000, false, "agency_1"),
            AppNotification("not_2", "me", "Family Invitation", "Laila Nour invited you to join 'Royal Crown' Family!", "family_invite", System.currentTimeMillis() - 1800000, false, "family_1"),
            AppNotification("not_3", "me", "Event Starting Soon", "Agency Event 'Karaoke Night' is starting in 30 minutes!", "new_event", System.currentTimeMillis() - 600000, false, "agency_1")
        )
        _appNotifications.value = mockNotifs

        // Initialize Mock Transactions (Admin dashboard)
        val mockTransactions = listOf(
            SystemTransaction("tx_1", "mock_user_1", "Farid Al-Saud", "recharge", 50000, 4000, 49.99, System.currentTimeMillis() - 86400000 * 2),
            SystemTransaction("tx_2", "mock_user_2", "Laila Nour", "recharge", 100000, 10000, 99.99, System.currentTimeMillis() - 86400000 * 1),
            SystemTransaction("tx_3", "mock_user_4", "Ahmed Cairo", "withdraw", 5000, 0, 50.00, System.currentTimeMillis() - 3600000, "pending"),
            SystemTransaction("tx_4", "mock_user_3", "Samir J", "gift_purchase", 1000, 0, 0.0, System.currentTimeMillis() - 1800000)
        )
        _transactions.value = mockTransactions

        // Initialize Mock Banners
        val mockBanners = listOf(
            AppBanner("b1", "gradient_neon", "Eid Mubarak Gifting Special", "eid_gifting"),
            AppBanner("b2", "gradient_purple", "Agency Masters League 2026", "agency_league"),
            AppBanner("b3", "gradient_sunset", "VIP Exclusive Recharge Rebates", "vip_rebates")
        )
        _banners.value = mockBanners

        // Initialize Mock Recharge Packages
        val mockPackages = listOf(
            RechargePackage("p1", 1000, 0.99, 50),
            RechargePackage("p2", 5000, 4.99, 300),
            RechargePackage("p3", 10000, 9.99, 700),
            RechargePackage("p4", 50000, 49.99, 4000),
            RechargePackage("p5", 100000, 99.99, 10000)
        )
        _rechargePackages.value = mockPackages

        // Initialize Firebase cloud messaging logging
        addNotificationLog("Social Voice Chat active. FCM Service listening for incoming invitations.")
    }

    fun addNotificationLog(log: String) {
        _notificationLogs.value = listOf(log) + _notificationLogs.value
    }

    // ----------------------------------------------------
    // AUTHENTICATION FLOWS (Real + Simulation Fallback)
    // ----------------------------------------------------

    fun performEmailLogin(email: String, name: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        if (_isMockMode.value) {
            CoroutineScope(Dispatchers.Main).launch {
                delay(1200) // Simulated delay
                val mockUid = "email_" + UUID.randomUUID().toString().take(8)
                val isOwner = email.trim().lowercase() == "ebadulhoque1234567890@gmail.com"
                val newProfile = UserProfile(
                    uid = mockUid,
                    email = email.trim(),
                    name = if (isOwner) "Owner Admin" else (name.ifEmpty { email.substringBefore("@") }),
                    username = email.substringBefore("@"),
                    profilePhoto = "avatar_male_1",
                    onlineStatus = "Online",
                    coins = if (isOwner) 999999 else 1200,
                    diamonds = if (isOwner) 9999999 else 60
                )
                _currentUserProfile.value = newProfile
                onSuccess()
            }
        } else {
            // Real Firebase Email signup/login
            auth?.signInWithEmailAndPassword(email, "default_safe_password_123")
                ?.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = auth?.currentUser
                        if (firebaseUser != null) {
                            fetchOrCreateUserProfile(firebaseUser.uid, name.ifEmpty { firebaseUser.displayName ?: "User" }, onSuccess, onFailure)
                        }
                    } else {
                        // Attempt to create user if does not exist
                        auth?.createUserWithEmailAndPassword(email, "default_safe_password_123")
                            ?.addOnCompleteListener { signupTask ->
                                if (signupTask.isSuccessful) {
                                    val firebaseUser = auth?.currentUser
                                    if (firebaseUser != null) {
                                        fetchOrCreateUserProfile(firebaseUser.uid, name.ifEmpty { firebaseUser.displayName ?: "User" }, onSuccess, onFailure)
                                    }
                                } else {
                                    onFailure(signupTask.exception?.message ?: "Login failed")
                                }
                            }
                    }
                }
        }
    }

    fun performGoogleLogin(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)
            val mockUid = "google_" + UUID.randomUUID().toString().take(8)
            val profile = UserProfile(
                uid = mockUid,
                name = "Alex GoogleUser",
                username = "alex_g",
                profilePhoto = "avatar_male_2",
                coins = 1500,
                diamonds = 100
            )
            _currentUserProfile.value = profile
            onSuccess()
        }
    }

    fun performFacebookLogin(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)
            val mockUid = "fb_" + UUID.randomUUID().toString().take(8)
            val profile = UserProfile(
                uid = mockUid,
                name = "Sarah FacebookUser",
                username = "sarah_fb",
                profilePhoto = "avatar_female_3",
                coins = 1500,
                diamonds = 100
            )
            _currentUserProfile.value = profile
            onSuccess()
        }
    }

    fun performPhoneLogin(phoneNumber: String, onSuccessOtpSent: (String) -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            delay(1000)
            // Generate mock OTP
            val simulatedOtp = (100000..999999).random().toString()
            onSuccessOtpSent(simulatedOtp)
            addNotificationLog("SMS Verification sent to $phoneNumber. Simulated OTP Code: $simulatedOtp")
        }
    }

    fun verifyPhoneOtp(phoneNumber: String, otpCode: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            delay(1000)
            val mockUid = "phone_" + UUID.randomUUID().toString().take(8)
            val profile = UserProfile(
                uid = mockUid,
                name = "Phone User",
                username = "user_" + phoneNumber.takeLast(4),
                profilePhoto = "avatar_male_4",
                coins = 1000,
                diamonds = 50
            )
            _currentUserProfile.value = profile
            onSuccess()
        }
    }

    fun performGuestLogin(onSuccess: () -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            delay(800)
            val mockUid = "guest_" + UUID.randomUUID().toString().take(6)
            val profile = UserProfile(
                uid = mockUid,
                name = "Guest_$mockUid",
                username = "guest_$mockUid",
                profilePhoto = "avatar_male_5",
                coins = 500,
                diamonds = 10
            )
            _currentUserProfile.value = profile
            onSuccess()
        }
    }

    fun logout() {
        if (!_isMockMode.value) {
            auth?.signOut()
        }
        _currentUserProfile.value = null
        _currentJoinedRoom.value = null
    }

    private fun fetchOrCreateUserProfile(uid: String, fallbackName: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        if (_isMockMode.value) {
            onSuccess()
            return
        }

        val db = firestore ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val profile = UserProfile.fromDocument(doc)
                    if (profile != null) {
                        _currentUserProfile.value = profile
                        onSuccess()
                    } else {
                        createNewUserProfile(uid, fallbackName, onSuccess, onFailure)
                    }
                } else {
                    createNewUserProfile(uid, fallbackName, onSuccess, onFailure)
                }
            }
            .addOnFailureListener {
                createNewUserProfile(uid, fallbackName, onSuccess, onFailure)
            }
    }

    fun createNewUserProfile(uid: String, name: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        val emailStr = auth?.currentUser?.email ?: ""
        val isOwner = emailStr.trim().lowercase() == "ebadulhoque1234567890@gmail.com"
        val newProfile = UserProfile(
            uid = uid,
            email = emailStr,
            name = if (isOwner) "Owner Admin" else name,
            username = name.lowercase().replace(" ", "_") + "_" + (1000..9999).random(),
            profilePhoto = "avatar_male_1",
            onlineStatus = "Online",
            coins = if (isOwner) 999999 else 1000,
            diamonds = if (isOwner) 9999999 else 50
        )
        
        if (_isMockMode.value) {
            _currentUserProfile.value = newProfile
            onSuccess()
            return
        }

        firestore?.collection("users")?.document(uid)?.set(newProfile.toMap())
            ?.addOnSuccessListener {
                _currentUserProfile.value = newProfile
                onSuccess()
            }
            ?.addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to create user profile")
            }
    }

    fun updateUserProfile(profile: UserProfile, onSuccess: () -> Unit = {}, onFailure: (String) -> Unit = {}) {
        _currentUserProfile.value = profile
        if (!_isMockMode.value) {
            firestore?.collection("users")?.document(profile.uid)?.set(profile.toMap())
                ?.addOnSuccessListener { onSuccess() }
                ?.addOnFailureListener { e -> onFailure(e.message ?: "Update failed") }
        } else {
            onSuccess()
        }
    }

    // ----------------------------------------------------
    // ROOM FLOWS (Real + Simulation Fallback)
    // ----------------------------------------------------

    fun createVoiceRoom(
        title: String,
        category: String,
        description: String,
        tags: List<String>,
        language: String,
        coverImage: String = "gradient_purple",
        country: String = "United States",
        isPublic: Boolean = true,
        password: String = "",
        isFriendsOnly: Boolean = false,
        maxUsers: Int = 50,
        allowGifts: Boolean = true,
        allowBgm: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        val host = _currentUserProfile.value ?: return
        val newRoom = VoiceRoom(
            roomId = "room_" + UUID.randomUUID().toString().take(8),
            title = title,
            category = category,
            description = description,
            hostUid = host.uid,
            hostName = host.name,
            hostPhoto = host.profilePhoto,
            viewerCount = 1,
            tags = tags,
            language = language,
            seats = List(8) { idx ->
                if (idx == 0) {
                    VoiceSeat(idx, host.uid, host.name, host.profilePhoto, isMuted = false, occupantLevel = host.level, occupantVipLevel = host.vipLevel)
                } else {
                    VoiceSeat(idx)
                }
            },
            coverImage = coverImage,
            country = country,
            isPublic = isPublic,
            password = password,
            isFriendsOnly = isFriendsOnly,
            maxUsers = maxUsers,
            allowGifts = allowGifts,
            allowBgm = allowBgm
        )

        _rooms.value = _rooms.value + newRoom
        _currentJoinedRoom.value = newRoom

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(newRoom.roomId)?.set(newRoom.toMap())
                ?.addOnSuccessListener { onSuccess() }
        } else {
            onSuccess()
        }

        // Send a system welcome message inside the room
        sendRoomMessage("Welcome to ${newRoom.title}! Respect other co-hosts, stay polite, and have fun chatting!", type = "system")
    }

    fun joinVoiceRoom(room: VoiceRoom) {
        val user = _currentUserProfile.value ?: return
        
        if (room.bannedUsers.contains(user.uid)) {
            addNotificationLog("Cannot join: You have been banned from this room.")
            return
        }

        // Check if already in this room
        if (_currentJoinedRoom.value?.roomId == room.roomId) {
            return
        }

        // Increase viewer count
        val updatedRoom = room.copy(viewerCount = room.viewerCount + 1)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.update("viewerCount", updatedRoom.viewerCount)
        }

        // Initialize messages for this room
        _activeRoomMessages.value = emptyList()

        sendRoomMessage("joined the room!", type = "system")

        // Periodically trigger mock message simulations to make the chat feel extremely alive!
        startRoomSimulation(room.roomId)
    }

    fun leaveVoiceRoom() {
        val room = _currentJoinedRoom.value ?: return
        val user = _currentUserProfile.value ?: return

        sendRoomMessage("left the room.", type = "system")

        // Decrease viewer count
        var newSeats = room.seats
        // If user was in any seat, vacate it
        newSeats = room.seats.map {
            if (it.occupantUid == user.uid) {
                VoiceSeat(it.seatIndex)
            } else {
                it
            }
        }

        val updatedRoom = room.copy(
            viewerCount = (room.viewerCount - 1).coerceAtLeast(0),
            seats = newSeats
        )

        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }
        _currentJoinedRoom.value = null
        _activeRoomMessages.value = emptyList()

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }
    }

    fun changeRoomBackground(coverImage: String) {
        val room = _currentJoinedRoom.value ?: return
        val updatedRoom = room.copy(coverImage = coverImage)
        
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }
        _currentJoinedRoom.value = updatedRoom
        
        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.update("coverImage", coverImage)
        }
        
        val cleanName = coverImage.substringAfter("_").replaceFirstChar { it.uppercase() }
        sendRoomMessage("changed the room theme/wallpaper to $cleanName!", type = "system")
    }

    private var pkJob: kotlinx.coroutines.Job? = null

    fun startPk(challengerName: String = "DJ Royal 🎧") {
        pkJob?.cancel()
        _activePk.value = VoiceRoomPk(
            isPkActive = true,
            challengerName = challengerName,
            challengerPhoto = "avatar_female_2",
            leftScore = 0,
            rightScore = 0,
            timeLeftSeconds = 120,
            pkWinner = null,
            rewards = "500 Diamonds + Victory Frame"
        )
        sendRoomMessage("started a LIVE PK Battle with $challengerName! Send gifts to support!", type = "system")
        
        pkJob = CoroutineScope(Dispatchers.Main).launch {
            while (_activePk.value?.isPkActive == true) {
                kotlinx.coroutines.delay(1000)
                val current = _activePk.value ?: break
                if (current.timeLeftSeconds > 1) {
                    val opponentPoints = if ((1..10).random() > 7) (10..50).random() else 0
                    _activePk.value = current.copy(
                        timeLeftSeconds = current.timeLeftSeconds - 1,
                        rightScore = current.rightScore + opponentPoints
                    )
                } else {
                    val finalLeft = current.leftScore
                    val finalRight = current.rightScore
                    val winner = when {
                        finalLeft > finalRight -> _currentUserProfile.value?.name ?: "Host"
                        finalLeft < finalRight -> current.challengerName
                        else -> "Draw"
                    }
                    _activePk.value = current.copy(
                        timeLeftSeconds = 0,
                        isPkActive = false,
                        pkWinner = winner
                    )
                    
                    if (winner == "Draw") {
                        sendRoomMessage("PK Battle ended in a Draw! Both hosts performed amazingly!", type = "system")
                    } else {
                        sendRoomMessage("PK Battle ended! Winner is $winner! 🎉 Congratulations!", type = "system")
                        if (winner == _currentUserProfile.value?.name) {
                            val user = _currentUserProfile.value
                            if (user != null) {
                                val updatedUser = user.copy(
                                    diamonds = user.diamonds + 500,
                                    level = user.level + 5
                                )
                                updateUserProfile(updatedUser)
                                addNotificationLog("Won the PK Match! Gained 500 Diamonds.")
                            }
                        }
                    }
                    break
                }
            }
        }
    }

    fun addPkPoints(isLeft: Boolean, points: Int) {
        val current = _activePk.value ?: return
        if (isLeft) {
            _activePk.value = current.copy(leftScore = current.leftScore + points)
        } else {
            _activePk.value = current.copy(rightScore = current.rightScore + points)
        }
    }

    fun endPk() {
        pkJob?.cancel()
        _activePk.value = null
        sendRoomMessage("LIVE PK Battle was ended by the host.", type = "system")
    }

    fun joinSeat(seatIndex: Int) {
        val user = _currentUserProfile.value ?: return
        val room = _currentJoinedRoom.value ?: return

        val targetSeat = room.seats.getOrNull(seatIndex)
        if (targetSeat?.isLocked == true) {
            addNotificationLog("Cannot join: Seat #${seatIndex + 1} is locked.")
            return
        }

        // Check if user is already in another seat, vacate first
        val cleanSeats = room.seats.map {
            if (it.occupantUid == user.uid) {
                VoiceSeat(it.seatIndex)
            } else {
                it
            }
        }

        val finalSeats = cleanSeats.map {
            if (it.seatIndex == seatIndex) {
                VoiceSeat(seatIndex, user.uid, user.name, user.profilePhoto, isMuted = false, occupantLevel = user.level, occupantVipLevel = user.vipLevel)
            } else {
                it
            }
        }

        val updatedRoom = room.copy(seats = finalSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("took seat #${seatIndex + 1}!", type = "system")
    }

    fun leaveSeat(seatIndex: Int) {
        val room = _currentJoinedRoom.value ?: return
        val user = _currentUserProfile.value ?: return

        val finalSeats = room.seats.map {
            if (it.seatIndex == seatIndex && it.occupantUid == user.uid) {
                VoiceSeat(seatIndex)
            } else {
                it
            }
        }

        val updatedRoom = room.copy(seats = finalSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("left seat #${seatIndex + 1}.", type = "system")
    }

    fun toggleSeatMic(seatIndex: Int) {
        val room = _currentJoinedRoom.value ?: return
        val user = _currentUserProfile.value ?: return

        val finalSeats = room.seats.map {
            if (it.seatIndex == seatIndex && it.occupantUid == user.uid) {
                it.copy(isMuted = !it.isMuted)
            } else {
                it
            }
        }

        val updatedRoom = room.copy(seats = finalSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }
    }

    fun requestSeat() {
        val user = _currentUserProfile.value ?: return
        val room = _currentJoinedRoom.value ?: return
        if (room.seatRequests.contains(user.uid)) return

        val updatedRequests = room.seatRequests + user.uid
        val updatedRoom = room.copy(seatRequests = updatedRequests)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.update("seatRequests", updatedRequests)
        }
        sendRoomMessage("requested a mic seat! 🙋‍♂️", type = "system")
    }

    fun cancelSeatRequest() {
        val user = _currentUserProfile.value ?: return
        val room = _currentJoinedRoom.value ?: return
        if (!room.seatRequests.contains(user.uid)) return

        val updatedRequests = room.seatRequests - user.uid
        val updatedRoom = room.copy(seatRequests = updatedRequests)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.update("seatRequests", updatedRequests)
        }
    }

    fun handleSeatRequest(userUid: String, accept: Boolean, occupantName: String, occupantPhoto: String, occupantLevel: Int, occupantVipLevel: Int) {
        val room = _currentJoinedRoom.value ?: return
        if (!room.seatRequests.contains(userUid)) return

        val updatedRequests = room.seatRequests - userUid
        var finalSeats = room.seats

        if (accept) {
            val emptyIdx = room.seats.indexOfFirst { it.occupantUid == null && !it.isLocked }
            if (emptyIdx != -1) {
                // Check if user is in another seat, vacate first
                val cleanSeats = room.seats.map {
                    if (it.occupantUid == userUid) VoiceSeat(it.seatIndex) else it
                }
                finalSeats = cleanSeats.map {
                    if (it.seatIndex == emptyIdx) {
                        VoiceSeat(emptyIdx, userUid, occupantName, occupantPhoto, isMuted = false, occupantLevel = occupantLevel, occupantVipLevel = occupantVipLevel)
                    } else {
                        it
                    }
                }
                sendRoomMessage("accepted seat request for $occupantName on seat #${emptyIdx + 1}!", type = "system")
            } else {
                addNotificationLog("No empty seats available to accept request!")
            }
        } else {
            sendRoomMessage("declined seat request for $occupantName.", type = "system")
        }

        val updatedRoom = room.copy(seatRequests = updatedRequests, seats = finalSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }
    }

    fun toggleCoHost(userUid: String, userName: String) {
        val room = _currentJoinedRoom.value ?: return
        val isCoHost = room.coHosts.contains(userUid)
        val updatedCoHosts = if (isCoHost) room.coHosts - userUid else room.coHosts + userUid

        val updatedRoom = room.copy(coHosts = updatedCoHosts)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.update("coHosts", updatedCoHosts)
        }

        sendRoomMessage(if (isCoHost) "demoted $userName from Co-Host." else "promoted $userName to Co-Host! 👑", type = "system")
    }

    fun transferHost(userUid: String, newHostName: String, newHostPhoto: String) {
        val room = _currentJoinedRoom.value ?: return

        val updatedRoom = room.copy(
            hostUid = userUid,
            hostName = newHostName,
            hostPhoto = newHostPhoto
        )
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("transferred host ownership to $newHostName!", type = "system")
    }

    fun kickUserFromRoom(userUid: String, userName: String) {
        val room = _currentJoinedRoom.value ?: return
        sendRoomMessage("kicked $userName from the room.", type = "system")

        // Vacate seat if occupied
        val updatedSeats = room.seats.map {
            if (it.occupantUid == userUid) VoiceSeat(it.seatIndex) else it
        }

        val updatedRoom = room.copy(seats = updatedSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }
    }

    fun banUserFromRoom(userUid: String, userName: String) {
        val room = _currentJoinedRoom.value ?: return
        if (room.bannedUsers.contains(userUid)) return

        val updatedBans = room.bannedUsers + userUid
        val updatedSeats = room.seats.map {
            if (it.occupantUid == userUid) VoiceSeat(it.seatIndex) else it
        }

        val updatedRoom = room.copy(seats = updatedSeats, bannedUsers = updatedBans)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("banned $userName from this room permanently.", type = "system")
    }

    fun lockSeat(seatIndex: Int) {
        val room = _currentJoinedRoom.value ?: return
        val updatedSeats = room.seats.map {
            if (it.seatIndex == seatIndex) it.copy(isLocked = true, occupantUid = null, occupantName = null, occupantPhoto = null) else it
        }

        val updatedRoom = room.copy(seats = updatedSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("locked seat #${seatIndex + 1}.", type = "system")
    }

    fun unlockSeat(seatIndex: Int) {
        val room = _currentJoinedRoom.value ?: return
        val updatedSeats = room.seats.map {
            if (it.seatIndex == seatIndex) it.copy(isLocked = false) else it
        }

        val updatedRoom = room.copy(seats = updatedSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("unlocked seat #${seatIndex + 1}.", type = "system")
    }

    fun muteSeat(seatIndex: Int, isMuted: Boolean) {
        val room = _currentJoinedRoom.value ?: return
        val updatedSeats = room.seats.map {
            if (it.seatIndex == seatIndex) it.copy(isMuted = isMuted) else it
        }

        val updatedRoom = room.copy(seats = updatedSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage(if (isMuted) "muted seat #${seatIndex + 1}." else "unmuted seat #${seatIndex + 1}.", type = "system")
    }

    fun removeUserFromSeat(seatIndex: Int) {
        val room = _currentJoinedRoom.value ?: return
        val seat = room.seats.getOrNull(seatIndex) ?: return
        if (seat.occupantUid == null) return

        val userName = seat.occupantName ?: "User"
        val updatedSeats = room.seats.map {
            if (it.seatIndex == seatIndex) VoiceSeat(seatIndex) else it
        }

        val updatedRoom = room.copy(seats = updatedSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("removed $userName from seat #${seatIndex + 1}.", type = "system")
    }

    fun moveUserBetweenSeats(fromIndex: Int, toIndex: Int) {
        val room = _currentJoinedRoom.value ?: return
        val fromSeat = room.seats.getOrNull(fromIndex) ?: return
        val toSeat = room.seats.getOrNull(toIndex) ?: return
        if (fromSeat.occupantUid == null || toSeat.occupantUid != null || toSeat.isLocked) return

        val occupantUid = fromSeat.occupantUid
        val occupantName = fromSeat.occupantName
        val occupantPhoto = fromSeat.occupantPhoto
        val occupantLevel = fromSeat.occupantLevel
        val occupantVip = fromSeat.occupantVipLevel

        val updatedSeats = room.seats.map {
            when (it.seatIndex) {
                fromIndex -> VoiceSeat(fromIndex)
                toIndex -> VoiceSeat(toIndex, occupantUid, occupantName, occupantPhoto, isMuted = fromSeat.isMuted, occupantLevel = occupantLevel, occupantVipLevel = occupantVip)
                else -> it
            }
        }

        val updatedRoom = room.copy(seats = updatedSeats)
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("moved $occupantName from seat #${fromIndex + 1} to seat #${toIndex + 1}.", type = "system")
    }

    fun endVoiceRoom() {
        val room = _currentJoinedRoom.value ?: return
        sendRoomMessage("Host ended the room.", type = "system")

        val updatedRoom = room.copy(isLive = false, seats = List(8) { VoiceSeat(seatIndex = it) }, viewerCount = 0)
        _rooms.value = _rooms.value.filter { it.roomId != room.roomId }
        _currentJoinedRoom.value = null
        _activeRoomMessages.value = emptyList()

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.delete()
        }
    }

    fun updateRoomSettings(allowGifts: Boolean, allowBgm: Boolean, country: String, language: String) {
        val room = _currentJoinedRoom.value ?: return
        val updatedRoom = room.copy(
            allowGifts = allowGifts,
            allowBgm = allowBgm,
            country = country,
            language = language
        )
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("Host updated the room settings.", type = "system")
    }

    fun updateRoomReactionSettings(allowReactions: Boolean, allowAnimations: Boolean, spamLimitCooldownMs: Long) {
        val room = _currentJoinedRoom.value ?: return
        val updatedRoom = room.copy(
            allowReactions = allowReactions,
            allowAnimations = allowAnimations,
            spamLimitCooldownMs = spamLimitCooldownMs
        )
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("Host updated the room reaction and animation settings.", type = "system")
    }

    // ----------------------------------------------------
    // MESSAGING & GIFTS FLOWS
    // ----------------------------------------------------

    fun sendRoomMessage(content: String, type: String = "text") {
        val user = _currentUserProfile.value ?: return
        val room = _currentJoinedRoom.value ?: return

        val newMessage = RoomMessage(
            messageId = UUID.randomUUID().toString(),
            senderUid = user.uid,
            senderName = user.name,
            senderPhoto = user.profilePhoto,
            senderVipLevel = user.vipLevel,
            content = content,
            timestamp = System.currentTimeMillis(),
            type = type
        )

        _activeRoomMessages.value = _activeRoomMessages.value + newMessage

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)
                ?.collection("messages")?.document(newMessage.messageId)?.set(newMessage.toMap())
        }
    }

    fun sendGiftToHost(gift: Gift) {
        val user = _currentUserProfile.value ?: return
        val room = _currentJoinedRoom.value ?: return

        if (user.coins < gift.cost) {
            sendRoomMessage("tried to send ${gift.name} but does not have enough coins!", type = "system")
            return
        }

        // Deduct coins, increase VIP progress or level
        val updatedUser = user.copy(
            coins = user.coins - gift.cost,
            level = user.level + (gift.cost / 10).coerceAtLeast(1)
        )
        updateUserProfile(updatedUser)

        val giftMessage = RoomMessage(
            messageId = UUID.randomUUID().toString(),
            senderUid = user.uid,
            senderName = user.name,
            senderPhoto = user.profilePhoto,
            senderVipLevel = user.vipLevel,
            content = "sent a ${gift.name} to the Host!",
            timestamp = System.currentTimeMillis(),
            type = "gift",
            giftName = gift.name,
            giftIcon = gift.iconRes,
            giftCount = 1
        )

        _activeRoomMessages.value = _activeRoomMessages.value + giftMessage

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)
                ?.collection("messages")?.document(giftMessage.messageId)?.set(giftMessage.toMap())
            
            // Increment beans of host
            firestore?.collection("users")?.document(room.hostUid)
                ?.get()?.addOnSuccessListener { doc ->
                    val hostProfile = UserProfile.fromDocument(doc)
                    if (hostProfile != null) {
                        val updatedHost = hostProfile.copy(
                            beans = hostProfile.beans + gift.cost,
                            diamonds = hostProfile.diamonds + (gift.cost / 10)
                        )
                        firestore?.collection("users")?.document(room.hostUid)?.set(updatedHost.toMap())
                    }
                }
        }
    }

    // ----------------------------------------------------
    // SIMULATION SERVICE (Drives live chat room feeling)
    // ----------------------------------------------------
    private var activeRoomSimId: String? = null

    private fun startRoomSimulation(roomId: String) {
        activeRoomSimId = roomId
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            val userMessages = listOf(
                "Wow, love this room's music! 🎶",
                "Hello everyone! Nice to meet you.",
                "Anyone up for Ludo later? 🎲",
                "Host can you hear me clearly?",
                "This app is so clean and smooth. Love M3!",
                "Hello from United Kingdom!",
                "Happy weekend, people! 🌟",
                "Let's play squad matching!",
                "Who sent that awesome sports car? 🔥"
            )
            val mockNames = listOf("King_Farid", "Laila_N", "Samir_DJ", "Amira", "GamerX", "Zara_Sky", "Rayan_Gold")
            val mockRes = listOf("avatar_male_1", "avatar_female_2", "avatar_male_2", "avatar_female_3", "avatar_male_5")

            while (activeRoomSimId == roomId) {
                delay((3000..8000).random().toLong())
                if (activeRoomSimId != roomId) break

                // Randomly post a message, send a system note, or send a room expression
                val action = (0..4).random()
                if (action <= 2) {
                    val randomSender = mockNames.random()
                    val randomMsg = userMessages.random()
                    val simMessage = RoomMessage(
                        messageId = UUID.randomUUID().toString(),
                        senderUid = "mock_sim_${randomSender}",
                        senderName = randomSender,
                        senderPhoto = mockRes.random(),
                        senderVipLevel = (0..3).random(),
                        content = randomMsg,
                        timestamp = System.currentTimeMillis(),
                        type = "text"
                    )
                    _activeRoomMessages.value = _activeRoomMessages.value + simMessage
                } else if (action == 3) {
                    // Sim a system welcome message or a user taking seat
                    val randomSender = mockNames.random()
                    val joinMsg = RoomMessage(
                        messageId = UUID.randomUUID().toString(),
                        senderUid = "mock_sim_${randomSender}",
                        senderName = randomSender,
                        senderPhoto = mockRes.random(),
                        senderVipLevel = (0..4).random(),
                        content = "joined the room with VIP flair!",
                        timestamp = System.currentTimeMillis(),
                        type = "system"
                    )
                    _activeRoomMessages.value = _activeRoomMessages.value + joinMsg
                } else {
                    // Sim an expression message
                    val randomSender = mockNames.random()
                    val expressionsList = listOf("happy", "laugh", "love", "kiss", "heart", "cry", "angry", "cool", "clap", "thumbs_up", "fire", "celebration", "singing", "dance")
                    val expr = expressionsList.random()
                    val exprMsg = RoomMessage(
                        messageId = UUID.randomUUID().toString(),
                        senderUid = "mock_sim_${randomSender}",
                        senderName = randomSender,
                        senderPhoto = mockRes.random(),
                        senderVipLevel = (0..3).random(),
                        content = expr,
                        timestamp = System.currentTimeMillis(),
                        type = "expression"
                    )
                    _activeRoomMessages.value = _activeRoomMessages.value + exprMsg
                }
            }
        }
    }

    // ----------------------------------------------------
    // SOCIAL SYSTEM & CHAT ENGINE APIs
    // ----------------------------------------------------
    fun sendFriendRequest(targetUid: String) {
        val me = _currentUserProfile.value ?: return
        val target = _allUsers.value.find { it.uid == targetUid } ?: return

        // Check if blocked
        if (isUserBlocked(me.uid, targetUid) || isUserBlocked(targetUid, me.uid)) {
            addNotificationLog("Cannot send request: User is blocked.")
            return
        }

        // Create request
        val reqId = "req_" + UUID.randomUUID().toString().take(8)
        val newReq = FriendRequest(
            id = reqId,
            senderUid = me.uid,
            senderName = me.name,
            senderPhoto = me.profilePhoto,
            senderLevel = me.level,
            senderVipLevel = me.vipLevel,
            senderCountry = me.country,
            receiverUid = targetUid,
            status = "pending",
            timestamp = System.currentTimeMillis()
        )

        _friendRequests.value = _friendRequests.value + newReq
        addNotificationLog("Sent friend request to ${target.name}.")

        // Simulate auto-accepting in mock mode for certain users to make it feel super responsive!
        if (_isMockMode.value) {
            CoroutineScope(Dispatchers.Main).launch {
                delay(4000)
                acceptFriendRequest(reqId)
                addNotificationLog("${target.name} accepted your friend request! 🎉")
            }
        }
    }

    fun acceptFriendRequest(requestId: String) {
        val req = _friendRequests.value.find { it.id == requestId } ?: return
        val updatedReq = req.copy(status = "accepted")
        _friendRequests.value = _friendRequests.value.filter { it.id != requestId }

        val u1 = req.senderUid
        val u2 = req.receiverUid

        // Add to friends map for both
        val f1 = _friendsMap.value[u1] ?: emptyList()
        val f2 = _friendsMap.value[u2] ?: emptyList()
        _friendsMap.value = _friendsMap.value + (u1 to (f1 + u2).distinct()) + (u2 to (f2 + u1).distinct())

        // Also make them follow each other
        followUserDirect(u1, u2)
        followUserDirect(u2, u1)

        // Update statistics for me and friend
        updateStatsOnFriendship(u1, u2)

        addNotificationLog("You are now friends with ${req.senderName}!")
    }

    fun rejectFriendRequest(requestId: String) {
        val req = _friendRequests.value.find { it.id == requestId } ?: return
        _friendRequests.value = _friendRequests.value.filter { it.id != requestId }
        addNotificationLog("Rejected friend request from ${req.senderName}.")
    }

    fun cancelFriendRequest(requestId: String) {
        val req = _friendRequests.value.find { it.id == requestId } ?: return
        _friendRequests.value = _friendRequests.value.filter { it.id != requestId }
        addNotificationLog("Cancelled friend request.")
    }

    fun removeFriend(friendUid: String) {
        val me = _currentUserProfile.value ?: return
        val f1 = _friendsMap.value[me.uid] ?: emptyList()
        val f2 = _friendsMap.value[friendUid] ?: emptyList()

        _friendsMap.value = _friendsMap.value + (me.uid to f1.filter { it != friendUid }) + (friendUid to f2.filter { it != me.uid })

        // Deduct friends count
        val meProfile = _currentUserProfile.value
        if (meProfile != null) {
            _currentUserProfile.value = meProfile.copy(friends = (meProfile.friends - 1).coerceAtLeast(0))
        }
        addNotificationLog("Removed friend.")
    }

    fun blockUser(targetUid: String) {
        val me = _currentUserProfile.value ?: return
        val blockedList = _blockedMap.value[me.uid] ?: emptyList()
        _blockedMap.value = _blockedMap.value + (me.uid to (blockedList + targetUid).distinct())

        // If they were friends, remove friendship
        removeFriend(targetUid)
        // If following, unfollow
        unfollowUser(targetUid)

        addNotificationLog("User blocked.")
    }

    fun unblockUser(targetUid: String) {
        val me = _currentUserProfile.value ?: return
        val blockedList = _blockedMap.value[me.uid] ?: emptyList()
        _blockedMap.value = _blockedMap.value + (me.uid to blockedList.filter { it != targetUid })
        addNotificationLog("User unblocked.")
    }

    fun followUser(targetUid: String) {
        val me = _currentUserProfile.value ?: return
        followUserDirect(me.uid, targetUid)
        addNotificationLog("Followed user.")

        // Auto-simulate follow back in mock mode!
        if (_isMockMode.value) {
            CoroutineScope(Dispatchers.Main).launch {
                delay(3000)
                followUserDirect(targetUid, me.uid)
                addNotificationLog("User followed you back!")
            }
        }
    }

    fun unfollowUser(targetUid: String) {
        val me = _currentUserProfile.value ?: return
        val following = _followingMap.value[me.uid] ?: emptyList()
        _followingMap.value = _followingMap.value + (me.uid to following.filter { it != targetUid })

        val followers = _followersMap.value[targetUid] ?: emptyList()
        _followersMap.value = _followersMap.value + (targetUid to followers.filter { it != me.uid })

        // Update counts
        val meProfile = _currentUserProfile.value
        if (meProfile != null) {
            _currentUserProfile.value = meProfile.copy(following = (meProfile.following - 1).coerceAtLeast(0))
        }
        val targetUser = _allUsers.value.find { it.uid == targetUid }
        if (targetUser != null) {
            _allUsers.value = _allUsers.value.map {
                if (it.uid == targetUid) it.copy(followers = (it.followers - 1).coerceAtLeast(0)) else it
            }
        }
        addNotificationLog("Unfollowed user.")
    }

    private fun followUserDirect(followerUid: String, followedUid: String) {
        val following = _followingMap.value[followerUid] ?: emptyList()
        _followingMap.value = _followingMap.value + (followerUid to (following + followedUid).distinct())

        val followers = _followersMap.value[followedUid] ?: emptyList()
        _followersMap.value = _followersMap.value + (followedUid to (followers + followerUid).distinct())

        // Update counts in cached user profiles
        if (followerUid == _currentUserProfile.value?.uid) {
            val me = _currentUserProfile.value
            if (me != null) {
                _currentUserProfile.value = me.copy(following = (following + followedUid).distinct().size)
            }
        }

        _allUsers.value = _allUsers.value.map { u ->
            when (u.uid) {
                followerUid -> u.copy(following = (_followingMap.value[followerUid] ?: emptyList()).size)
                followedUid -> u.copy(followers = (_followersMap.value[followedUid] ?: emptyList()).size)
                else -> u
            }
        }
    }

    private fun updateStatsOnFriendship(u1: String, u2: String) {
        val friends1 = (_friendsMap.value[u1] ?: emptyList()).size
        val friends2 = (_friendsMap.value[u2] ?: emptyList()).size

        if (u1 == _currentUserProfile.value?.uid) {
            val me = _currentUserProfile.value
            if (me != null) {
                _currentUserProfile.value = me.copy(friends = friends1)
            }
        }
        if (u2 == _currentUserProfile.value?.uid) {
            val me = _currentUserProfile.value
            if (me != null) {
                _currentUserProfile.value = me.copy(friends = friends2)
            }
        }

        _allUsers.value = _allUsers.value.map { u ->
            when (u.uid) {
                u1 -> u.copy(friends = friends1)
                u2 -> u.copy(friends = friends2)
                else -> u
            }
        }
    }

    fun isUserBlocked(userUid: String, targetUid: String): Boolean {
        return (_blockedMap.value[userUid] ?: emptyList()).contains(targetUid)
    }

    fun isFriend(u1: String, u2: String): Boolean {
        return (_friendsMap.value[u1] ?: emptyList()).contains(u2)
    }

    fun sendPrivateMessageExtended(
        recipientUid: String,
        content: String,
        type: String = "text",
        mediaUrl: String = "",
        mediaDuration: Int = 0,
        fileName: String = "",
        fileSize: String = "",
        replyToId: String = "",
        replyToSender: String = "",
        replyToText: String = ""
    ) {
        val me = _currentUserProfile.value ?: return

        // Check if messages allowed based on privacy
        val targetUser = _allUsers.value.find { it.uid == recipientUid }
        if (targetUser != null) {
            if (targetUser.allowMessagesFrom == "Nobody" ||
                (targetUser.allowMessagesFrom == "Friends Only" && !isFriend(me.uid, recipientUid))) {
                addNotificationLog("Cannot send message: This user's privacy settings only allow messages from their friends.")
                return
            }
        }

        val msgId = "msg_" + UUID.randomUUID().toString().take(8)
        val newMsg = PrivateMessage(
            messageId = msgId,
            senderUid = me.uid,
            senderName = me.name,
            senderPhoto = me.profilePhoto,
            recipientUid = recipientUid,
            content = content,
            timestamp = System.currentTimeMillis(),
            type = type,
            mediaUrl = mediaUrl,
            mediaDuration = mediaDuration,
            fileName = fileName,
            fileSize = fileSize,
            replyToId = replyToId,
            replyToSender = replyToSender,
            replyToText = replyToText,
            status = "sent"
        )

        // Append message
        val currentMsgs = _privateMessages.value[recipientUid] ?: emptyList()
        _privateMessages.value = _privateMessages.value + (recipientUid to (currentMsgs + newMsg))

        // Create or update conversation
        updateConversationWithLastMessage(recipientUid, newMsg)

        // Firestore sync if not in mock mode
        if (!_isMockMode.value) {
            firestore?.collection("chats")?.document(getChatChannelId(me.uid, recipientUid))
                ?.collection("messages")?.document(msgId)?.set(newMsg.toMap())
        }

        // Simulate Delivered and Read Status
        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)
            updateMessageStatus(recipientUid, msgId, "delivered")
            delay(1500)
            updateMessageStatus(recipientUid, msgId, "read")
        }

        // Sim response based on content!
        if (_isMockMode.value) {
            simulateAutoReply(recipientUid, targetUser?.name ?: "Friend", content, type)
        }
    }

    private fun getChatChannelId(uid1: String, uid2: String): String {
        return if (uid1 < uid2) "${uid1}_${uid2}" else "${uid2}_${uid1}"
    }

    private fun updateConversationWithLastMessage(peerUid: String, msg: PrivateMessage) {
        val peer = _allUsers.value.find { it.uid == peerUid }
        val currentConvs = _conversations.value
        val existing = currentConvs.find { it.peerUid == peerUid }

        val updatedConv = if (existing != null) {
            existing.copy(
                lastMessage = msg,
                unreadCount = if (msg.senderUid == peerUid) existing.unreadCount + 1 else existing.unreadCount
            )
        } else {
            ChatConversation(
                peerUid = peerUid,
                peerName = peer?.name ?: "Friend",
                peerPhoto = peer?.profilePhoto ?: "avatar_female_1",
                lastMessage = msg,
                unreadCount = if (msg.senderUid == peerUid) 1 else 0
            )
        }

        _conversations.value = (listOf(updatedConv) + currentConvs.filter { it.peerUid != peerUid })
            .sortedByDescending { it.isPinned }
    }

    fun toggleChatConversationPin(peerUid: String) {
        _conversations.value = _conversations.value.map {
            if (it.peerUid == peerUid) it.copy(isPinned = !it.isPinned) else it
        }.sortedByDescending { it.isPinned }
    }

    fun toggleChatConversationArchive(peerUid: String) {
        _conversations.value = _conversations.value.map {
            if (it.peerUid == peerUid) it.copy(isArchived = !it.isArchived) else it
        }
    }

    fun toggleChatConversationMute(peerUid: String) {
        _conversations.value = _conversations.value.map {
            if (it.peerUid == peerUid) it.copy(isMuted = !it.isMuted) else it
        }
    }

    fun deleteChatConversation(peerUid: String) {
        _conversations.value = _conversations.value.filter { it.peerUid != peerUid }
        _privateMessages.value = _privateMessages.value - peerUid
    }

    fun editPrivateMessage(recipientUid: String, messageId: String, newContent: String) {
        val currentMsgs = _privateMessages.value[recipientUid] ?: return
        _privateMessages.value = _privateMessages.value + (recipientUid to currentMsgs.map {
            if (it.messageId == messageId) it.copy(content = newContent, isEdited = true) else it
        })
    }

    fun starPrivateMessage(recipientUid: String, messageId: String, isStarred: Boolean) {
        val currentMsgs = _privateMessages.value[recipientUid] ?: return
        _privateMessages.value = _privateMessages.value + (recipientUid to currentMsgs.map {
            if (it.messageId == messageId) it.copy(isStarred = isStarred) else it
        })
    }

    fun deletePrivateMessageForMe(recipientUid: String, messageId: String) {
        val me = _currentUserProfile.value ?: return
        val currentMsgs = _privateMessages.value[recipientUid] ?: return
        _privateMessages.value = _privateMessages.value + (recipientUid to currentMsgs.map {
            if (it.messageId == messageId) it.copy(deletedForUids = (it.deletedForUids + me.uid).distinct()) else it
        })
    }

    fun deletePrivateMessageForEveryone(recipientUid: String, messageId: String) {
        val currentMsgs = _privateMessages.value[recipientUid] ?: return
        _privateMessages.value = _privateMessages.value + (recipientUid to currentMsgs.map {
            if (it.messageId == messageId) it.copy(content = "Message deleted for everyone", type = "text", isEdited = true) else it
        })
    }

    fun updateMessageStatus(recipientUid: String, messageId: String, status: String) {
        val currentMsgs = _privateMessages.value[recipientUid] ?: return
        _privateMessages.value = _privateMessages.value + (recipientUid to currentMsgs.map {
            if (it.messageId == messageId) it.copy(status = status) else it
        })
    }

    fun setTypingIndicator(peerUid: String, isTyping: Boolean) {
        _conversations.value = _conversations.value.map {
            if (it.peerUid == peerUid) it.copy(isTyping = isTyping) else it
        }
    }

    fun clearUnreadCounter(peerUid: String) {
        _conversations.value = _conversations.value.map {
            if (it.peerUid == peerUid) it.copy(unreadCount = 0) else it
        }
    }

    private fun simulateAutoReply(peerUid: String, peerName: String, userMsg: String, type: String) {
        CoroutineScope(Dispatchers.Main).launch {
            delay((2000..4000).random().toLong())
            setTypingIndicator(peerUid, true)
            delay((1500..3000).random().toLong())
            setTypingIndicator(peerUid, false)

            val replyContent: String
            var replyType = "text"
            var mediaUrl = ""
            var mediaDuration = 0
            var fileName = ""
            var fileSize = ""

            when {
                type == "voice" -> {
                    replyContent = "Wow, your voice sounds so crisp and clear! Here is my song note. 🎙️"
                    replyType = "voice"
                    mediaUrl = "audio_mock_file"
                    mediaDuration = 4
                }
                type == "image" -> {
                    replyContent = "Wow, beautiful capture! 📸 Check this one out from my gallery."
                    replyType = "image"
                    mediaUrl = "avatar_female_2"
                }
                type == "sticker" -> {
                    replyContent = "Haha love that sticker! Here is one from my favorites."
                    replyType = "sticker"
                    mediaUrl = "sticker_cool"
                }
                type == "gif" -> {
                    replyContent = "A perfect meme! 😆 Check this out!"
                    replyType = "gif"
                    mediaUrl = "https://media.giphy.com/media/l0ExdPQgssZO14PCg/giphy.gif"
                }
                type == "file" -> {
                    replyContent = "Thanks for the document! I have saved it to my downloads."
                    replyType = "text"
                }
                userMsg.contains("hello", ignoreCase = true) || userMsg.contains("hi", ignoreCase = true) -> {
                    replyContent = "Hey there! Welcome to my profile. How are you doing today? 😊"
                }
                userMsg.contains("ludo", ignoreCase = true) -> {
                    replyContent = "Oh! I am always ready for Ludo! Let's start a room and challenge everyone! 🎲"
                }
                userMsg.contains("voice", ignoreCase = true) || userMsg.contains("mic", ignoreCase = true) -> {
                    replyContent = "Join my live Voice chat room! We have people singing and vibing."
                }
                userMsg.contains("vip", ignoreCase = true) -> {
                    replyContent = "Being VIP is awesome, you get special entry effects, gold badges and private seats!"
                }
                else -> {
                    val fallbackReplies = listOf(
                        "That's so interesting! Tell me more. ✨",
                        "Haha completely agree with you! 💯",
                        "Are you joining the party room tonight? 🎙️",
                        "Awesome! Let's follow each other to stay in touch.",
                        "I am chilling listening to some great acoustic songs right now.",
                        "Let's play gaming squads! What are you playing?",
                        "Cool! Don't forget to check out the VIP store for gorgeous profile themes! 💎"
                    )
                    replyContent = fallbackReplies.random()
                }
            }

            val replyMsgId = "msg_sim_" + UUID.randomUUID().toString().take(8)
            val incomingMsg = PrivateMessage(
                messageId = replyMsgId,
                senderUid = peerUid,
                senderName = peerName,
                senderPhoto = _allUsers.value.find { it.uid == peerUid }?.profilePhoto ?: "avatar_female_2",
                recipientUid = _currentUserProfile.value?.uid ?: "me",
                content = replyContent,
                timestamp = System.currentTimeMillis(),
                type = replyType,
                mediaUrl = mediaUrl,
                mediaDuration = mediaDuration,
                fileName = fileName,
                fileSize = fileSize,
                status = "read"
            )

            val currentMsgs = _privateMessages.value[peerUid] ?: emptyList()
            _privateMessages.value = _privateMessages.value + (peerUid to (currentMsgs + incomingMsg))
            updateConversationWithLastMessage(peerUid, incomingMsg)
            addNotificationLog("New private message from $peerName: $replyContent")
        }
    }

    // ==========================================
    // AGENCY SYSTEM METHODS
    // ==========================================

    fun createAgency(name: String, description: String, logo: String, coverImage: String) {
        val me = _currentUserProfile.value ?: return
        val agencyId = "ag_" + (100000..999999).random().toString()
        val newAgency = Agency(
            id = agencyId,
            name = name,
            description = description,
            logo = logo,
            coverImage = coverImage,
            ownerUid = me.uid,
            ownerName = me.name,
            members = listOf(me.uid),
            level = 1,
            experience = 0,
            coins = 0,
            diamonds = 0,
            revenue = 0.0
        )
        _agencies.value = _agencies.value + newAgency
        addNotificationLog("Agency '$name' successfully created! Agency ID: $agencyId")
    }

    fun updateAgency(id: String, name: String, description: String, logo: String, coverImage: String) {
        _agencies.value = _agencies.value.map {
            if (it.id == id) {
                it.copy(name = name, description = description, logo = logo, coverImage = coverImage)
            } else it
        }
        addNotificationLog("Agency updated successfully.")
    }

    fun deleteAgency(id: String) {
        val agency = _agencies.value.find { it.id == id } ?: return
        _agencies.value = _agencies.value.filter { it.id != id }
        addNotificationLog("Agency '${agency.name}' deleted permanently.")
    }

    fun joinAgencyRequest(agencyId: String) {
        val me = _currentUserProfile.value ?: return
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                if (!it.pendingRequests.contains(me.uid)) {
                    it.copy(pendingRequests = it.pendingRequests + me.uid)
                } else it
            } else it
        }
        addNotificationLog("Applied to join Agency!")
    }

    fun leaveAgency(agencyId: String) {
        val me = _currentUserProfile.value ?: return
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                val newMembers = it.members.filter { m -> m != me.uid }
                val newManagers = it.managers.filter { m -> m != me.uid }
                it.copy(members = newMembers, managers = newManagers)
            } else it
        }
        addNotificationLog("You left the Agency.")
    }

    fun inviteUserToAgency(agencyId: String, targetUid: String) {
        val agency = _agencies.value.find { it.id == agencyId } ?: return
        val target = _allUsers.value.find { it.uid == targetUid } ?: return
        
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                if (!it.invitations.contains(targetUid)) {
                    it.copy(invitations = it.invitations + targetUid)
                } else it
            } else it
        }

        val notifId = "notif_" + UUID.randomUUID().toString().take(8)
        val newNotif = AppNotification(
            id = notifId,
            recipientUid = targetUid,
            title = "Agency Invitation",
            content = "You have been invited to join the Agency '${agency.name}'!",
            type = "agency_invite",
            relatedId = agencyId
        )
        _appNotifications.value = listOf(newNotif) + _appNotifications.value
        addNotificationLog("Invitation sent to ${target.name}.")
    }

    fun approveAgencyMember(agencyId: String, targetUid: String, approve: Boolean) {
        val agency = _agencies.value.find { it.id == agencyId } ?: return
        val target = _allUsers.value.find { it.uid == targetUid } ?: return
        
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                val newPending = it.pendingRequests.filter { u -> u != targetUid }
                val newMembers = if (approve) (it.members + targetUid).distinct() else it.members
                it.copy(pendingRequests = newPending, members = newMembers)
            } else it
        }

        val notifId = "notif_" + UUID.randomUUID().toString().take(8)
        val newNotif = AppNotification(
            id = notifId,
            recipientUid = targetUid,
            title = if (approve) "Agency Approved" else "Agency Request Declined",
            content = if (approve) "Your request to join '${agency.name}' was approved!" else "Your request to join '${agency.name}' was declined.",
            type = "agency_approval",
            relatedId = agencyId
        )
        _appNotifications.value = listOf(newNotif) + _appNotifications.value
        addNotificationLog(if (approve) "Approved ${target.name} into Agency!" else "Declined request from ${target.name}.")
    }

    fun removeAgencyMember(agencyId: String, targetUid: String) {
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                it.copy(
                    members = it.members.filter { m -> m != targetUid },
                    managers = it.managers.filter { m -> m != targetUid }
                )
            } else it
        }
        addNotificationLog("Member removed from Agency.")
    }

    fun promoteAgencyManager(agencyId: String, targetUid: String, promote: Boolean) {
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                val newManagers = if (promote) {
                    (it.managers + targetUid).distinct()
                } else {
                    it.managers.filter { m -> m != targetUid }
                }
                it.copy(managers = newManagers)
            } else it
        }
        addNotificationLog(if (promote) "Promoted member to Manager" else "Demoted Manager")
    }

    fun transferAgencyOwnership(agencyId: String, targetUid: String) {
        val target = _allUsers.value.find { it.uid == targetUid } ?: return
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                it.copy(ownerUid = targetUid, ownerName = target.name, members = (it.members + targetUid).distinct())
            } else it
        }
        addNotificationLog("Agency ownership transferred to ${target.name}!")
    }

    fun toggleAgencyBanUser(agencyId: String, targetUid: String) {
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                val isBanned = it.bannedUids.contains(targetUid)
                val newBanned = if (isBanned) it.bannedUids.filter { u -> u != targetUid } else (it.bannedUids + targetUid).distinct()
                val newMembers = if (!isBanned) it.members.filter { m -> m != targetUid } else it.members
                it.copy(bannedUids = newBanned, members = newMembers)
            } else it
        }
        addNotificationLog("Agency ban toggled.")
    }

    fun toggleAgencyMuteUser(agencyId: String, targetUid: String) {
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                val isMuted = it.mutedUids.contains(targetUid)
                val newMuted = if (isMuted) it.mutedUids.filter { u -> u != targetUid } else (it.mutedUids + targetUid).distinct()
                it.copy(mutedUids = newMuted)
            } else it
        }
        addNotificationLog("Agency mute toggled.")
    }

    fun postAgencyAnnouncement(agencyId: String, text: String) {
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                it.copy(announcements = listOf(text) + it.announcements)
            } else it
        }
        addNotificationLog("New agency announcement posted!")
    }

    fun agencyAttendanceCheckIn(agencyId: String) {
        val me = _currentUserProfile.value ?: return
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                if (!it.attendance.contains(me.uid)) {
                    val updatedMe = me.copy(coins = me.coins + 50)
                    _currentUserProfile.value = updatedMe
                    it.copy(attendance = it.attendance + me.uid, experience = it.experience + 100)
                } else it
            } else it
        }
        addNotificationLog("Successfully checked-in today! +50 Coins earned!")
    }

    fun createAgencyEvent(agencyId: String, title: String, description: String, startTime: Long) {
        val me = _currentUserProfile.value ?: return
        val eventId = "ev_" + UUID.randomUUID().toString().take(6)
        val newEvent = AgencyEvent(eventId, title, description, startTime, me.uid)
        _agencies.value = _agencies.value.map {
            if (it.id == agencyId) {
                it.copy(events = it.events + newEvent)
            } else it
        }
        
        val agency = _agencies.value.find { it.id == agencyId }
        agency?.members?.forEach { memberUid ->
            if (memberUid != me.uid) {
                val notifId = "notif_" + UUID.randomUUID().toString().take(8)
                val n = AppNotification(
                    id = notifId,
                    recipientUid = memberUid,
                    title = "New Agency Event!",
                    content = "Agency '${agency.name}' scheduled: $title!",
                    type = "new_event",
                    relatedId = agencyId
                )
                _appNotifications.value = listOf(n) + _appNotifications.value
            }
        }
        addNotificationLog("Successfully created event: $title!")
    }

    // ==========================================
    // FAMILY SYSTEM METHODS
    // ==========================================

    fun createFamily(name: String, description: String, logo: String, coverImage: String) {
        val me = _currentUserProfile.value ?: return
        val familyId = "fam_" + (100000..999999).random().toString()
        val newFamily = Family(
            id = familyId,
            name = name,
            description = description,
            logo = logo,
            coverImage = coverImage,
            ownerUid = me.uid,
            ownerName = me.name,
            members = listOf(me.uid),
            level = 1,
            experience = 0
        )
        _families.value = _families.value + newFamily
        addNotificationLog("Family '$name' successfully founded! Family ID: $familyId")
    }

    fun deleteFamily(id: String) {
        val family = _families.value.find { it.id == id } ?: return
        _families.value = _families.value.filter { it.id != id }
        addNotificationLog("Family '${family.name}' disbanded permanently.")
    }

    fun joinFamilyRequest(familyId: String) {
        val me = _currentUserProfile.value ?: return
        _families.value = _families.value.map {
            if (it.id == familyId) {
                if (!it.pendingRequests.contains(me.uid)) {
                    it.copy(pendingRequests = it.pendingRequests + me.uid)
                } else it
            } else it
        }
        addNotificationLog("Sent application to join Family!")
    }

    fun leaveFamily(familyId: String) {
        val me = _currentUserProfile.value ?: return
        _families.value = _families.value.map {
            if (it.id == familyId) {
                it.copy(
                    members = it.members.filter { m -> m != me.uid },
                    managers = it.managers.filter { m -> m != me.uid }
                )
            } else it
        }
        addNotificationLog("You left the Family.")
    }

    fun inviteUserToFamily(familyId: String, targetUid: String) {
        val family = _families.value.find { it.id == familyId } ?: return
        val target = _allUsers.value.find { it.uid == targetUid } ?: return
        
        _families.value = _families.value.map {
            if (it.id == familyId) {
                if (!it.invitations.contains(targetUid)) {
                    it.copy(invitations = it.invitations + targetUid)
                } else it
            } else it
        }

        val notifId = "notif_" + UUID.randomUUID().toString().take(8)
        val newNotif = AppNotification(
            id = notifId,
            recipientUid = targetUid,
            title = "Family Invitation",
            content = "You have been invited to join the Family '${family.name}'!",
            type = "family_invite",
            relatedId = familyId
        )
        _appNotifications.value = listOf(newNotif) + _appNotifications.value
        addNotificationLog("Family invitation sent to ${target.name}.")
    }

    fun approveFamilyMember(familyId: String, targetUid: String, approve: Boolean) {
        val family = _families.value.find { it.id == familyId } ?: return
        val target = _allUsers.value.find { it.uid == targetUid } ?: return
        
        _families.value = _families.value.map {
            if (it.id == familyId) {
                val newPending = it.pendingRequests.filter { u -> u != targetUid }
                val newMembers = if (approve) (it.members + targetUid).distinct() else it.members
                it.copy(pendingRequests = newPending, members = newMembers)
            } else it
        }

        val notifId = "notif_" + UUID.randomUUID().toString().take(8)
        val newNotif = AppNotification(
            id = notifId,
            recipientUid = targetUid,
            title = if (approve) "Family Approved" else "Family Request Declined",
            content = if (approve) "Your request to join '${family.name}' was approved!" else "Your request to join '${family.name}' was declined.",
            type = "family_approval",
            relatedId = familyId
        )
        _appNotifications.value = listOf(newNotif) + _appNotifications.value
        addNotificationLog(if (approve) "Approved ${target.name} into Family!" else "Declined request from ${target.name}.")
    }

    fun removeFamilyMember(familyId: String, targetUid: String) {
        _families.value = _families.value.map {
            if (it.id == familyId) {
                it.copy(
                    members = it.members.filter { m -> m != targetUid },
                    managers = it.managers.filter { m -> m != targetUid }
                )
            } else it
        }
        addNotificationLog("Member removed from Family.")
    }

    fun promoteFamilyManager(familyId: String, targetUid: String, promote: Boolean) {
        _families.value = _families.value.map {
            if (it.id == familyId) {
                val newManagers = if (promote) {
                    (it.managers + targetUid).distinct()
                } else {
                    it.managers.filter { m -> m != targetUid }
                }
                it.copy(managers = newManagers)
            } else it
        }
        addNotificationLog(if (promote) "Promoted member to Family Manager" else "Demoted Family Manager")
    }

    fun postFamilyAnnouncement(familyId: String, text: String) {
        _families.value = _families.value.map {
            if (it.id == familyId) {
                it.copy(announcements = listOf(text) + it.announcements)
            } else it
        }
        addNotificationLog("New family announcement posted!")
    }

    fun familyAttendanceCheckIn(familyId: String) {
        val me = _currentUserProfile.value ?: return
        _families.value = _families.value.map {
            if (it.id == familyId) {
                if (!it.attendance.contains(me.uid)) {
                    val updatedMe = me.copy(coins = me.coins + 30)
                    _currentUserProfile.value = updatedMe
                    it.copy(attendance = it.attendance + me.uid, experience = it.experience + 50)
                } else it
            } else it
        }
        addNotificationLog("Checked-in to Family today! +30 Coins earned!")
    }

    fun createFamilyEvent(familyId: String, title: String, description: String, startTime: Long) {
        val me = _currentUserProfile.value ?: return
        val eventId = "fev_" + UUID.randomUUID().toString().take(6)
        val newEvent = FamilyEvent(eventId, title, description, startTime, me.uid)
        _families.value = _families.value.map {
            if (it.id == familyId) {
                it.copy(events = it.events + newEvent)
            } else it
        }
        
        val family = _families.value.find { it.id == familyId }
        family?.members?.forEach { memberUid ->
            if (memberUid != me.uid) {
                val notifId = "notif_" + UUID.randomUUID().toString().take(8)
                val n = AppNotification(
                    id = notifId,
                    recipientUid = memberUid,
                    title = "New Family Event!",
                    content = "Family '${family.name}' scheduled: $title!",
                    type = "new_event",
                    relatedId = familyId
                )
                _appNotifications.value = listOf(n) + _appNotifications.value
            }
        }
        addNotificationLog("Created family event: $title!")
    }

    // ==========================================
    // NOTIFICATION & REPORT SYSTEM METHODS
    // ==========================================

    fun dismissNotification(id: String) {
        _appNotifications.value = _appNotifications.value.filter { it.id != id }
    }

    fun submitReport(targetType: String, targetId: String, targetName: String, reason: String) {
        val me = _currentUserProfile.value ?: return
        val reportId = "rep_" + UUID.randomUUID().toString().take(6)
        val newReport = Report(
            id = reportId,
            reporterUid = me.uid,
            reporterName = me.name,
            targetType = targetType,
            targetId = targetId,
            targetName = targetName,
            reason = reason,
            timestamp = System.currentTimeMillis(),
            status = "pending"
        )
        _reports.value = listOf(newReport) + _reports.value
        addNotificationLog("Thank you. Report filed successfully against '$targetName'. Admins will review.")
    }

    fun resolveReport(reportId: String, status: String) {
        _reports.value = _reports.value.map {
            if (it.id == reportId) it.copy(status = status) else it
        }
        addNotificationLog("Report marked as $status.")
    }

    // ==========================================
    // ADMIN SYSTEM OPERATIONS
    // ==========================================

    fun adminSetCoins(userUid: String, amount: Int) {
        if (userUid == "me" || userUid == _currentUserProfile.value?.uid) {
            _currentUserProfile.value = _currentUserProfile.value?.copy(coins = amount)
        }
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid) it.copy(coins = amount) else it
        }
        addNotificationLog("[ADMIN] Coins set to $amount for user ID $userUid.")
    }

    fun adminSetDiamonds(userUid: String, amount: Int) {
        if (userUid == "me" || userUid == _currentUserProfile.value?.uid) {
            _currentUserProfile.value = _currentUserProfile.value?.copy(diamonds = amount)
        }
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid) it.copy(diamonds = amount) else it
        }
        addNotificationLog("[ADMIN] Diamonds set to $amount for user ID $userUid.")
    }

    fun adminSetVipLevel(userUid: String, level: Int) {
        if (userUid == "me" || userUid == _currentUserProfile.value?.uid) {
            _currentUserProfile.value = _currentUserProfile.value?.copy(vipLevel = level)
        }
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid) it.copy(vipLevel = level) else it
        }
        addNotificationLog("[ADMIN] VIP level set to $level for user ID $userUid.")
    }

    fun adminBanUser(userUid: String) {
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid) it.copy(onlineStatus = "Banned") else it
        }
        addNotificationLog("[ADMIN] Banned user ID $userUid.")
    }

    fun adminUnbanUser(userUid: String) {
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid) it.copy(onlineStatus = "Online") else it
        }
        addNotificationLog("[ADMIN] Unbanned user ID $userUid.")
    }

    fun adminDeleteAccount(userUid: String) {
        _allUsers.value = _allUsers.value.filter { it.uid != userUid }
        addNotificationLog("[ADMIN] Deleted account for user ID $userUid.")
    }

    fun adminDeleteRoom(roomId: String) {
        _rooms.value = _rooms.value.filter { it.roomId != roomId }
        addNotificationLog("[ADMIN] Deleted voice room ID $roomId.")
    }

    fun adminDeleteAgency(agencyId: String) {
        _agencies.value = _agencies.value.filter { it.id != agencyId }
        addNotificationLog("[ADMIN] Deleted Agency ID $agencyId.")
    }

    fun adminDeleteFamily(familyId: String) {
        _families.value = _families.value.filter { it.id != familyId }
        addNotificationLog("[ADMIN] Deleted Family ID $familyId.")
    }

    fun adminApproveWithdrawal(transactionId: String, approve: Boolean) {
        _transactions.value = _transactions.value.map {
            if (it.id == transactionId) {
                it.copy(status = if (approve) "completed" else "rejected")
            } else it
        }
        addNotificationLog("[ADMIN] Withdrawal transaction '$transactionId' is ${if (approve) "Approved" else "Rejected"}.")
    }

    fun submitWithdrawal(diamondsAmount: Int, payoutMethod: String, payoutDetails: String) {
        val user = _currentUserProfile.value ?: return
        if (user.diamonds < diamondsAmount) return
        
        val updatedUser = user.copy(diamonds = (user.diamonds - diamondsAmount).coerceAtLeast(0))
        updateUserProfile(updatedUser)
        
        val txId = "tx_wd_" + System.currentTimeMillis().toString().takeLast(6)
        val usdValue = diamondsAmount.toDouble() / 100.0
        val newTx = SystemTransaction(
            id = txId,
            userUid = user.uid,
            userName = user.name,
            type = "withdraw",
            amount = diamondsAmount,
            diamonds = diamondsAmount,
            currencyAmount = usdValue,
            timestamp = System.currentTimeMillis(),
            status = "pending"
        )
        
        _transactions.value = listOf(newTx) + _transactions.value
        addNotificationLog("Submitted withdrawal request of $diamondsAmount Diamonds ($$usdValue) via $payoutMethod.")
    }

    fun adminSendGlobalNotification(title: String, message: String) {
        val users = _allUsers.value
        val me = _currentUserProfile.value
        val notifsList = mutableListOf<AppNotification>()
        users.forEach { user ->
            val notifId = "notif_global_" + UUID.randomUUID().toString().take(6)
            notifsList.add(
                AppNotification(
                    id = notifId,
                    recipientUid = user.uid,
                    title = "[GLOBAL] $title",
                    content = message,
                    type = "ranking_update"
                )
            )
        }
        if (me != null && !users.any { it.uid == me.uid }) {
            notifsList.add(
                AppNotification(
                    id = "notif_global_me_" + UUID.randomUUID().toString().take(6),
                    recipientUid = me.uid,
                    title = "[GLOBAL] $title",
                    content = message,
                    type = "ranking_update"
                )
            )
        }
        _appNotifications.value = notifsList + _appNotifications.value
        addNotificationLog("[ADMIN] Sent Global Broadcast: $title")
    }

    fun adminAddBanner(title: String, imageGradient: String) {
        val bannerId = "b_" + UUID.randomUUID().toString().take(4)
        val newBanner = AppBanner(bannerId, imageGradient, title, "link_url_admin")
        _banners.value = _banners.value + newBanner
        addNotificationLog("[ADMIN] Banner '$title' added.")
    }

    fun adminDeleteBanner(bannerId: String) {
        _banners.value = _banners.value.filter { it.id != bannerId }
        addNotificationLog("[ADMIN] Banner deleted.")
    }

    fun adminRechargeUser(userUid: String, amountCoins: Int) {
        val transactionId = "tx_" + UUID.randomUUID().toString().take(8)
        val targetUser = _allUsers.value.find { it.uid == userUid } ?: _currentUserProfile.value
        val targetName = targetUser?.name ?: "User"
        
        val newTx = SystemTransaction(
            id = transactionId,
            userUid = userUid,
            userName = targetName,
            type = "recharge",
            amount = amountCoins,
            diamonds = amountCoins / 10,
            currencyAmount = when (amountCoins) {
                1000 -> 0.99
                5000 -> 4.99
                10000 -> 9.99
                50000 -> 49.99
                100000 -> 99.99
                else -> amountCoins * 0.001
            },
            status = "completed"
        )
        _transactions.value = listOf(newTx) + _transactions.value
        
        if (userUid == "me" || userUid == _currentUserProfile.value?.uid) {
            val oldProfile = _currentUserProfile.value
            if (oldProfile != null) {
                _currentUserProfile.value = oldProfile.copy(
                    coins = oldProfile.coins + amountCoins,
                    diamonds = oldProfile.diamonds + (amountCoins / 10)
                )
            }
        }
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid) {
                it.copy(
                    coins = it.coins + amountCoins,
                    diamonds = it.diamonds + (amountCoins / 10)
                )
            } else it
        }
        addNotificationLog("[ADMIN] Recharged +$amountCoins Coins for user $targetName.")
    }

    private val _bannedUserUids = MutableStateFlow<Set<String>>(emptySet())
    val bannedUserUids: StateFlow<Set<String>> = _bannedUserUids

    private val _limitedBannedUserUids = MutableStateFlow<Set<String>>(emptySet())
    val limitedBannedUserUids: StateFlow<Set<String>> = _limitedBannedUserUids

    fun adminToggleAgency(userUid: String, agencyName: String) {
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid || it.username == userUid) {
                it.copy(agencyBadge = agencyName)
            } else it
        }
        val curr = _currentUserProfile.value
        if (curr != null && (curr.uid == userUid || curr.username == userUid)) {
            _currentUserProfile.value = curr.copy(agencyBadge = agencyName)
        }
        addNotificationLog("[ADMIN] Assigned agency '$agencyName' to user $userUid.")
    }

    fun adminToggleOfficial(userUid: String, isOfficial: Boolean) {
        val badge = if (isOfficial) "Official" else ""
        _allUsers.value = _allUsers.value.map {
            if (it.uid == userUid || it.username == userUid) {
                it.copy(verificationBadge = badge)
            } else it
        }
        val curr = _currentUserProfile.value
        if (curr != null && (curr.uid == userUid || curr.username == userUid)) {
            _currentUserProfile.value = curr.copy(verificationBadge = badge)
        }
        addNotificationLog("[ADMIN] Set Official status for user $userUid to $isOfficial.")
    }

    fun adminPermanentBan(userUid: String, ban: Boolean) {
        val currentBanned = _bannedUserUids.value.toMutableSet()
        if (ban) currentBanned.add(userUid) else currentBanned.remove(userUid)
        _bannedUserUids.value = currentBanned
        addNotificationLog("[ADMIN] Permanent ban status for $userUid set to $ban.")
    }

    fun adminLimitBan(userUid: String, ban: Boolean) {
        val currentBanned = _limitedBannedUserUids.value.toMutableSet()
        if (ban) currentBanned.add(userUid) else currentBanned.remove(userUid)
        _limitedBannedUserUids.value = currentBanned
        addNotificationLog("[ADMIN] Limited ban status for $userUid set to $ban.")
    }

    fun adminGiftDiamondsByUid(targetUid: String, amount: Int) {
        val curr = _currentUserProfile.value
        if (curr != null && (curr.uid == targetUid || curr.username == targetUid || targetUid == "me")) {
            _currentUserProfile.value = curr.copy(
                diamonds = curr.diamonds + amount
            )
        }
        _allUsers.value = _allUsers.value.map {
            if (it.uid == targetUid || it.username == targetUid) {
                it.copy(diamonds = it.diamonds + amount)
            } else it
        }
        addNotificationLog("[ADMIN] Gifted $amount Diamonds to ID: $targetUid.")
    }

    fun hostUpdateRoomDetails(title: String, isPublic: Boolean, maxSeats: Int, roomLevel: Int) {
        val room = _currentJoinedRoom.value ?: return
        val updatedRoom = room.copy(
            title = title,
            isPublic = isPublic,
            maxSeats = maxSeats,
            roomLevel = roomLevel
        )
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }

        sendRoomMessage("Host updated the room details (Title: $title, Lock: ${if (isPublic) "Locked" else "Unlocked"}, Seats: $maxSeats, Level: $roomLevel).", type = "system")
    }

    fun updateRoomBgmState(
        songId: String,
        songName: String,
        songArtist: String,
        songCover: String,
        songDuration: Long,
        position: Long,
        state: String,
        controllerId: String,
        controllerName: String
    ) {
        val room = _currentJoinedRoom.value ?: return
        val updatedRoom = room.copy(
            bgmSongId = songId,
            bgmSongName = songName,
            bgmSongArtist = songArtist,
            bgmSongCover = songCover,
            bgmSongDuration = songDuration,
            bgmPlaybackPosition = position,
            bgmPlaybackState = state,
            bgmControllerId = controllerId,
            bgmControllerName = controllerName
        )
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }
    }

    fun updateRoomBgmPlaylist(playlist: List<String>) {
        val room = _currentJoinedRoom.value ?: return
        val updatedRoom = room.copy(
            bgmPlaylist = playlist
        )
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.update("bgmPlaylist", playlist)
        }
    }

    fun updateRoomBgmSettings(permissionMode: String, shuffleEnabled: Boolean, repeatMode: String) {
        val room = _currentJoinedRoom.value ?: return
        val updatedRoom = room.copy(
            bgmPermissionMode = permissionMode,
            bgmShuffleEnabled = shuffleEnabled,
            bgmRepeatMode = repeatMode
        )
        _currentJoinedRoom.value = updatedRoom
        _rooms.value = _rooms.value.map { if (it.roomId == room.roomId) updatedRoom else it }

        if (!_isMockMode.value) {
            firestore?.collection("rooms")?.document(room.roomId)?.set(updatedRoom.toMap())
        }
    }
}
