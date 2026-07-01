package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VoiceChatViewModel(application: Application) : AndroidViewModel(application) {

    // Proxy the singleton managers state flows
    val currentUserProfile: StateFlow<UserProfile?> = FirebaseManager.currentUserProfile
    val rooms: StateFlow<List<VoiceRoom>> = FirebaseManager.rooms
    val activeRoomMessages: StateFlow<List<RoomMessage>> = FirebaseManager.activeRoomMessages
    val currentJoinedRoom: StateFlow<VoiceRoom?> = FirebaseManager.currentJoinedRoom
    val activePk: StateFlow<VoiceRoomPk?> = FirebaseManager.activePk
    val isMockMode: StateFlow<Boolean> = FirebaseManager.isMockMode
    val notificationLogs: StateFlow<List<String>> = FirebaseManager.notificationLogs

    // New Social state proxies
    val allUsers: StateFlow<List<UserProfile>> = FirebaseManager.allUsers
    val friendRequests: StateFlow<List<FriendRequest>> = FirebaseManager.friendRequests
    val conversations: StateFlow<List<ChatConversation>> = FirebaseManager.conversations
    val privateMessages: StateFlow<Map<String, List<PrivateMessage>>> = FirebaseManager.privateMessages
    val friendsMap: StateFlow<Map<String, List<String>>> = FirebaseManager.friendsMap
    val followersMap: StateFlow<Map<String, List<String>>> = FirebaseManager.followersMap
    val followingMap: StateFlow<Map<String, List<String>>> = FirebaseManager.followingMap
    val blockedMap: StateFlow<Map<String, List<String>>> = FirebaseManager.blockedMap

    // NEW SYSTEMS: AGENCY, FAMILY, REPORTS, NOTIFICATIONS, ADMIN
    val agencies: StateFlow<List<Agency>> = FirebaseManager.agencies
    val families: StateFlow<List<Family>> = FirebaseManager.families
    val reports: StateFlow<List<Report>> = FirebaseManager.reports
    val appNotifications: StateFlow<List<AppNotification>> = FirebaseManager.appNotifications
    val transactions: StateFlow<List<SystemTransaction>> = FirebaseManager.transactions
    val banners: StateFlow<List<AppBanner>> = FirebaseManager.banners
    val rechargePackages: StateFlow<List<RechargePackage>> = FirebaseManager.rechargePackages
    val bannedUserUids: StateFlow<Set<String>> = FirebaseManager.bannedUserUids
    val limitedBannedUserUids: StateFlow<Set<String>> = FirebaseManager.limitedBannedUserUids

    // Local Chat state
    private val _privateChats = MutableStateFlow<Map<String, List<RoomMessage>>>(emptyMap())
    val privateChats: StateFlow<Map<String, List<RoomMessage>>> = _privateChats

    // Dark Mode state
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    // Selected category for filtering rooms
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    // UI flags
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    init {
        // Pre-populate some private messages for a gorgeous conversation tab
        setupMockConversations()
        // Initialize RoomMusicPlayer
        RoomMusicPlayer.init(application)
    }

    private fun setupMockConversations() {
        _privateChats.value = mapOf(
            "user_host_1" to listOf(
                RoomMessage("p1", "user_host_1", "Yasmine_VIP", "avatar_female_1", 2, "Hey there! Thanks for joining my voice room today!"),
                RoomMessage("p2", "me", "Me", "avatar_male_1", 0, "Thanks for hosting! The audio was super clear.", timestamp = System.currentTimeMillis() - 5000)
            ),
            "mock_user_1" to listOf(
                RoomMessage("p3", "mock_user_1", "King_Farid 👑", "avatar_male_1", 3, "Bro, we are matching for PUBG at 9 PM. Be ready!")
            )
        )
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Auth actions
    fun loginWithEmail(email: String, name: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirebaseManager.performEmailLogin(email, name, onSuccess, onFailure)
    }

    fun loginWithGoogle(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirebaseManager.performGoogleLogin(onSuccess, onFailure)
    }

    fun loginWithFacebook(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirebaseManager.performFacebookLogin(onSuccess, onFailure)
    }

    fun loginWithPhone(phone: String, onSuccessOtpSent: (String) -> Unit, onFailure: (String) -> Unit) {
        FirebaseManager.performPhoneLogin(phone, onSuccessOtpSent, onFailure)
    }

    fun verifyPhoneOtp(phone: String, otp: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirebaseManager.verifyPhoneOtp(phone, otp, onSuccess, onFailure)
    }

    fun loginAsGuest(onSuccess: () -> Unit) {
        FirebaseManager.performGuestLogin(onSuccess)
    }

    fun logout() {
        FirebaseManager.logout()
    }

    fun updateProfile(profile: UserProfile, onSuccess: () -> Unit = {}) {
        FirebaseManager.updateUserProfile(profile, onSuccess)
    }

    fun hostUpdateRoomDetails(title: String, isPublic: Boolean, maxSeats: Int, roomLevel: Int) {
        FirebaseManager.hostUpdateRoomDetails(title, isPublic, maxSeats, roomLevel)
    }

    fun adminToggleAgency(userUid: String, agencyName: String) {
        FirebaseManager.adminToggleAgency(userUid, agencyName)
    }

    fun adminToggleOfficial(userUid: String, isOfficial: Boolean) {
        FirebaseManager.adminToggleOfficial(userUid, isOfficial)
    }

    fun adminPermanentBan(userUid: String, ban: Boolean) {
        FirebaseManager.adminPermanentBan(userUid, ban)
    }

    fun adminLimitBan(userUid: String, ban: Boolean) {
        FirebaseManager.adminLimitBan(userUid, ban)
    }

    fun adminGiftDiamondsByUid(targetUid: String, amount: Int) {
        FirebaseManager.adminGiftDiamondsByUid(targetUid, amount)
    }

    // Room actions
    fun createRoom(
        title: String,
        category: String,
        desc: String,
        tags: List<String>,
        lang: String,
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
        FirebaseManager.createVoiceRoom(
            title = title,
            category = category,
            description = desc,
            tags = tags,
            language = lang,
            coverImage = coverImage,
            country = country,
            isPublic = isPublic,
            password = password,
            isFriendsOnly = isFriendsOnly,
            maxUsers = maxUsers,
            allowGifts = allowGifts,
            allowBgm = allowBgm,
            onSuccess = onSuccess
        )
    }

    fun joinRoom(room: VoiceRoom) {
        FirebaseManager.joinVoiceRoom(room)
    }

    fun leaveRoom() {
        FirebaseManager.leaveVoiceRoom()
    }

    fun changeRoomBackground(coverImage: String) {
        FirebaseManager.changeRoomBackground(coverImage)
    }

    fun startPk(challengerName: String = "DJ Royal 🎧") {
        FirebaseManager.startPk(challengerName)
    }

    fun addPkPoints(isLeft: Boolean, points: Int) {
        FirebaseManager.addPkPoints(isLeft, points)
    }

    fun endPk() {
        FirebaseManager.endPk()
    }

    fun seatAction(seatIndex: Int) {
        val user = currentUserProfile.value ?: return
        val room = currentJoinedRoom.value ?: return
        val seat = room.seats.getOrNull(seatIndex) ?: return

        if (seat.occupantUid == null) {
            // Take seat if not locked
            if (!seat.isLocked) {
                FirebaseManager.joinSeat(seatIndex)
            }
        } else if (seat.occupantUid == user.uid) {
            // Leave seat
            FirebaseManager.leaveSeat(seatIndex)
        }
    }

    fun toggleMic(seatIndex: Int) {
        FirebaseManager.toggleSeatMic(seatIndex)
    }

    fun requestSeat() {
        FirebaseManager.requestSeat()
    }

    fun cancelSeatRequest() {
        FirebaseManager.cancelSeatRequest()
    }

    fun handleSeatRequest(userUid: String, accept: Boolean, occupantName: String, occupantPhoto: String, occupantLevel: Int, occupantVipLevel: Int) {
        FirebaseManager.handleSeatRequest(userUid, accept, occupantName, occupantPhoto, occupantLevel, occupantVipLevel)
    }

    fun toggleCoHost(userUid: String, userName: String) {
        FirebaseManager.toggleCoHost(userUid, userName)
    }

    fun transferHost(userUid: String, newHostName: String, newHostPhoto: String) {
        FirebaseManager.transferHost(userUid, newHostName, newHostPhoto)
    }

    fun kickUserFromRoom(userUid: String, userName: String) {
        FirebaseManager.kickUserFromRoom(userUid, userName)
    }

    fun banUserFromRoom(userUid: String, userName: String) {
        FirebaseManager.banUserFromRoom(userUid, userName)
    }

    fun lockSeat(seatIndex: Int) {
        FirebaseManager.lockSeat(seatIndex)
    }

    fun unlockSeat(seatIndex: Int) {
        FirebaseManager.unlockSeat(seatIndex)
    }

    fun muteSeat(seatIndex: Int, isMuted: Boolean) {
        FirebaseManager.muteSeat(seatIndex, isMuted)
    }

    fun removeUserFromSeat(seatIndex: Int) {
        FirebaseManager.removeUserFromSeat(seatIndex)
    }

    fun moveUserBetweenSeats(fromIndex: Int, toIndex: Int) {
        FirebaseManager.moveUserBetweenSeats(fromIndex, toIndex)
    }

    fun endVoiceRoom() {
        FirebaseManager.endVoiceRoom()
    }

    fun sendTextMessage(content: String) {
        if (content.isNotBlank()) {
            FirebaseManager.sendRoomMessage(content, type = "text")
        }
    }

    fun sendRoomExpression(content: String) {
        if (content.isNotBlank()) {
            FirebaseManager.sendRoomMessage(content, type = "expression")
        }
    }

    fun sendGift(gift: Gift) {
        FirebaseManager.sendGiftToHost(gift)
    }

    // Purchase Actions
    fun claimDailyReward(coins: Int, day: Int) {
        val user = currentUserProfile.value ?: return
        val updatedUser = user.copy(
            coins = user.coins + coins
        )
        updateProfile(updatedUser)
        FirebaseManager.addNotificationLog("Checked-In Day $day! Claimed $coins free coins.")
    }

    fun buyCoins(amount: Int, costDollars: Double) {
        val user = currentUserProfile.value ?: return
        val updatedUser = user.copy(
            coins = user.coins + amount,
            diamonds = user.diamonds + (amount / 20)
        )
        updateProfile(updatedUser)
        FirebaseManager.addNotificationLog("Successfully purchased $amount Coins! +${amount / 20} Bonus Diamonds added.")
    }

    fun purchaseVip(vipLevel: Int, costCoins: Int) {
        val user = currentUserProfile.value ?: return
        if (user.coins < costCoins) {
            FirebaseManager.addNotificationLog("Insufficient coins to purchase VIP Level $vipLevel")
            return
        }
        val updatedUser = user.copy(
            coins = user.coins - costCoins,
            vipLevel = vipLevel,
            level = user.level + (vipLevel * 5)
        )
        updateProfile(updatedUser)
        FirebaseManager.addNotificationLog("Congratulations! You are now VIP Level $vipLevel!")
    }

    fun sendPrivateMessage(recipientUid: String, recipientName: String, content: String) {
        val user = currentUserProfile.value ?: return
        val newMsg = RoomMessage(
            messageId = java.util.UUID.randomUUID().toString(),
            senderUid = user.uid,
            senderName = user.name,
            senderPhoto = user.profilePhoto,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        val currentMsgs = _privateChats.value[recipientUid] ?: emptyList()
        _privateChats.value = _privateChats.value + (recipientUid to (currentMsgs + newMsg))
    }

    // Advanced Social System Proxy Methods
    fun sendFriendRequest(targetUid: String) {
        FirebaseManager.sendFriendRequest(targetUid)
    }

    fun acceptFriendRequest(requestId: String) {
        FirebaseManager.acceptFriendRequest(requestId)
    }

    fun rejectFriendRequest(requestId: String) {
        FirebaseManager.rejectFriendRequest(requestId)
    }

    fun cancelFriendRequest(requestId: String) {
        FirebaseManager.cancelFriendRequest(requestId)
    }

    fun removeFriend(friendUid: String) {
        FirebaseManager.removeFriend(friendUid)
    }

    fun blockUser(targetUid: String) {
        FirebaseManager.blockUser(targetUid)
    }

    fun unblockUser(targetUid: String) {
        FirebaseManager.unblockUser(targetUid)
    }

    fun followUser(targetUid: String) {
        FirebaseManager.followUser(targetUid)
    }

    fun unfollowUser(targetUid: String) {
        FirebaseManager.unfollowUser(targetUid)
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
        FirebaseManager.sendPrivateMessageExtended(
            recipientUid = recipientUid,
            content = content,
            type = type,
            mediaUrl = mediaUrl,
            mediaDuration = mediaDuration,
            fileName = fileName,
            fileSize = fileSize,
            replyToId = replyToId,
            replyToSender = replyToSender,
            replyToText = replyToText
        )
    }

    fun editPrivateMessage(recipientUid: String, messageId: String, newContent: String) {
        FirebaseManager.editPrivateMessage(recipientUid, messageId, newContent)
    }

    fun starPrivateMessage(recipientUid: String, messageId: String, isStarred: Boolean) {
        FirebaseManager.starPrivateMessage(recipientUid, messageId, isStarred)
    }

    fun deletePrivateMessageForMe(recipientUid: String, messageId: String) {
        FirebaseManager.deletePrivateMessageForMe(recipientUid, messageId)
    }

    fun deletePrivateMessageForEveryone(recipientUid: String, messageId: String) {
        FirebaseManager.deletePrivateMessageForEveryone(recipientUid, messageId)
    }

    fun toggleChatConversationPin(peerUid: String) {
        FirebaseManager.toggleChatConversationPin(peerUid)
    }

    fun toggleChatConversationArchive(peerUid: String) {
        FirebaseManager.toggleChatConversationArchive(peerUid)
    }

    fun toggleChatConversationMute(peerUid: String) {
        FirebaseManager.toggleChatConversationMute(peerUid)
    }

    fun deleteChatConversation(peerUid: String) {
        FirebaseManager.deleteChatConversation(peerUid)
    }

    fun clearUnreadCounter(peerUid: String) {
        FirebaseManager.clearUnreadCounter(peerUid)
    }

    fun setTypingIndicator(peerUid: String, isTyping: Boolean) {
        FirebaseManager.setTypingIndicator(peerUid, isTyping)
    }

    // ==========================================
    // AGENCY SYSTEM METHODS
    // ==========================================

    fun createAgency(name: String, description: String, logo: String, coverImage: String) {
        FirebaseManager.createAgency(name, description, logo, coverImage)
    }

    fun updateAgency(id: String, name: String, description: String, logo: String, coverImage: String) {
        FirebaseManager.updateAgency(id, name, description, logo, coverImage)
    }

    fun deleteAgency(id: String) {
        FirebaseManager.deleteAgency(id)
    }

    fun joinAgencyRequest(agencyId: String) {
        FirebaseManager.joinAgencyRequest(agencyId)
    }

    fun leaveAgency(agencyId: String) {
        FirebaseManager.leaveAgency(agencyId)
    }

    fun inviteUserToAgency(agencyId: String, targetUid: String) {
        FirebaseManager.inviteUserToAgency(agencyId, targetUid)
    }

    fun approveAgencyMember(agencyId: String, targetUid: String, approve: Boolean) {
        FirebaseManager.approveAgencyMember(agencyId, targetUid, approve)
    }

    fun removeAgencyMember(agencyId: String, targetUid: String) {
        FirebaseManager.removeAgencyMember(agencyId, targetUid)
    }

    fun promoteAgencyManager(agencyId: String, targetUid: String, promote: Boolean) {
        FirebaseManager.promoteAgencyManager(agencyId, targetUid, promote)
    }

    fun transferAgencyOwnership(agencyId: String, targetUid: String) {
        FirebaseManager.transferAgencyOwnership(agencyId, targetUid)
    }

    fun toggleAgencyBanUser(agencyId: String, targetUid: String) {
        FirebaseManager.toggleAgencyBanUser(agencyId, targetUid)
    }

    fun toggleAgencyMuteUser(agencyId: String, targetUid: String) {
        FirebaseManager.toggleAgencyMuteUser(agencyId, targetUid)
    }

    fun postAgencyAnnouncement(agencyId: String, text: String) {
        FirebaseManager.postAgencyAnnouncement(agencyId, text)
    }

    fun agencyAttendanceCheckIn(agencyId: String) {
        FirebaseManager.agencyAttendanceCheckIn(agencyId)
    }

    fun createAgencyEvent(agencyId: String, title: String, description: String, startTime: Long) {
        FirebaseManager.createAgencyEvent(agencyId, title, description, startTime)
    }

    // ==========================================
    // FAMILY SYSTEM METHODS
    // ==========================================

    fun createFamily(name: String, description: String, logo: String, coverImage: String) {
        FirebaseManager.createFamily(name, description, logo, coverImage)
    }

    fun deleteFamily(id: String) {
        FirebaseManager.deleteFamily(id)
    }

    fun joinFamilyRequest(familyId: String) {
        FirebaseManager.joinFamilyRequest(familyId)
    }

    fun leaveFamily(familyId: String) {
        FirebaseManager.leaveFamily(familyId)
    }

    fun inviteUserToFamily(familyId: String, targetUid: String) {
        FirebaseManager.inviteUserToFamily(familyId, targetUid)
    }

    fun approveFamilyMember(familyId: String, targetUid: String, approve: Boolean) {
        FirebaseManager.approveFamilyMember(familyId, targetUid, approve)
    }

    fun removeFamilyMember(familyId: String, targetUid: String) {
        FirebaseManager.removeFamilyMember(familyId, targetUid)
    }

    fun promoteFamilyManager(familyId: String, targetUid: String, promote: Boolean) {
        FirebaseManager.promoteFamilyManager(familyId, targetUid, promote)
    }

    fun postFamilyAnnouncement(familyId: String, text: String) {
        FirebaseManager.postFamilyAnnouncement(familyId, text)
    }

    fun familyAttendanceCheckIn(familyId: String) {
        FirebaseManager.familyAttendanceCheckIn(familyId)
    }

    fun createFamilyEvent(familyId: String, title: String, description: String, startTime: Long) {
        FirebaseManager.createFamilyEvent(familyId, title, description, startTime)
    }

    // ==========================================
    // NOTIFICATION & REPORT SYSTEM METHODS
    // ==========================================

    fun dismissNotification(id: String) {
        FirebaseManager.dismissNotification(id)
    }

    fun submitReport(targetType: String, targetId: String, targetName: String, reason: String) {
        FirebaseManager.submitReport(targetType, targetId, targetName, reason)
    }

    fun resolveReport(reportId: String, status: String) {
        FirebaseManager.resolveReport(reportId, status)
    }

    // ==========================================
    // ADMIN SYSTEM OPERATIONS
    // ==========================================

    fun adminSetCoins(userUid: String, amount: Int) {
        FirebaseManager.adminSetCoins(userUid, amount)
    }

    fun adminSetDiamonds(userUid: String, amount: Int) {
        FirebaseManager.adminSetDiamonds(userUid, amount)
    }

    fun adminSetVipLevel(userUid: String, level: Int) {
        FirebaseManager.adminSetVipLevel(userUid, level)
    }

    fun adminBanUser(userUid: String) {
        FirebaseManager.adminBanUser(userUid)
    }

    fun adminUnbanUser(userUid: String) {
        FirebaseManager.adminUnbanUser(userUid)
    }

    fun adminDeleteAccount(userUid: String) {
        FirebaseManager.adminDeleteAccount(userUid)
    }

    fun adminDeleteRoom(roomId: String) {
        FirebaseManager.adminDeleteRoom(roomId)
    }

    fun adminDeleteAgency(agencyId: String) {
        FirebaseManager.adminDeleteAgency(agencyId)
    }

    fun adminDeleteFamily(familyId: String) {
        FirebaseManager.adminDeleteFamily(familyId)
    }

    fun adminApproveWithdrawal(transactionId: String, approve: Boolean) {
        FirebaseManager.adminApproveWithdrawal(transactionId, approve)
    }

    fun submitWithdrawal(diamondsAmount: Int, payoutMethod: String, payoutDetails: String) {
        FirebaseManager.submitWithdrawal(diamondsAmount, payoutMethod, payoutDetails)
    }

    fun adminSendGlobalNotification(title: String, message: String) {
        FirebaseManager.adminSendGlobalNotification(title, message)
    }

    fun adminAddBanner(title: String, imageGradient: String) {
        FirebaseManager.adminAddBanner(title, imageGradient)
    }

    fun adminDeleteBanner(bannerId: String) {
        FirebaseManager.adminDeleteBanner(bannerId)
    }

    fun adminRechargeUser(userUid: String, amountCoins: Int) {
        FirebaseManager.adminRechargeUser(userUid, amountCoins)
    }

    // Room BGM system getters/actions
    val allAvailableSongs = RoomMusicPlayer.allAvailableSongs
    val currentPlaylist = RoomMusicPlayer.currentPlaylist
    val savedPlaylists = RoomMusicPlayer.savedPlaylists
    val localMusicVolume = RoomMusicPlayer.localMusicVolume
    val localVoiceChatVolume = RoomMusicPlayer.localVoiceChatVolume
    val localMicrophoneVolume = RoomMusicPlayer.localMicrophoneVolume
    val isMusicMuted = RoomMusicPlayer.isMusicMuted
    val currentPlayingSong = RoomMusicPlayer.currentPlayingSong
    val playbackState = RoomMusicPlayer.playbackState
    val playbackPosition = RoomMusicPlayer.playbackPosition

    fun updateRoomBgmSettings(permissionMode: String, shuffleEnabled: Boolean, repeatMode: String) {
        FirebaseManager.updateRoomBgmSettings(permissionMode, shuffleEnabled, repeatMode)
    }

    fun scanLocalSongs() {
        RoomMusicPlayer.init(getApplication())
    }
}
