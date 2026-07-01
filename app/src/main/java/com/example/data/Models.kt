package com.example.data

import com.google.firebase.firestore.DocumentSnapshot

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val username: String = "",
    val profilePhoto: String = "",
    val gender: String = "Male",
    val country: String = "United States",
    val language: String = "English",
    val bio: String = "",
    val level: Int = 1,
    val vipLevel: Int = 0, // 0: None, 1: Bronze, 2: Silver, 3: Gold, 4: Platinum
    val coins: Int = 1000,
    val diamonds: Int = 50,
    val beans: Int = 0,
    val followers: Int = 0,
    val following: Int = 0,
    val friends: Int = 0,
    val lastOnline: Long = System.currentTimeMillis(),
    val onlineStatus: String = "Online", // "Online", "Offline", "Away"
    val createdDate: Long = System.currentTimeMillis(),
    val coverPhoto: String = "gradient_sunset",
    val agencyBadge: String = "",
    val verificationBadge: String = "",
    val totalGiftsReceived: Int = 0,
    val totalRoomVisits: Int = 0,
    val hideLastSeen: Boolean = false,
    val hideOnlineStatus: Boolean = false,
    val disableFriendRequests: Boolean = false,
    val disableFollowRequests: Boolean = false,
    val allowMessagesFrom: String = "Everyone", // "Everyone", "Friends Only", "Nobody"
    val profileFrame: String = "none", // "none", "vip", "agency", "event", "achievement"
    val entranceEffect: String = "none", // "none", "vip", "agency", "event", "custom"
    val chatBubble: String = "default" // "default", "neon", "royal", "cosmic_sunset"
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "uid" to uid,
            "email" to email,
            "name" to name,
            "username" to username,
            "profilePhoto" to profilePhoto,
            "gender" to gender,
            "country" to country,
            "language" to language,
            "bio" to bio,
            "level" to level,
            "vipLevel" to vipLevel,
            "coins" to coins,
            "diamonds" to diamonds,
            "beans" to beans,
            "followers" to followers,
            "following" to following,
            "friends" to friends,
            "lastOnline" to lastOnline,
            "onlineStatus" to onlineStatus,
            "createdDate" to createdDate,
            "coverPhoto" to coverPhoto,
            "agencyBadge" to agencyBadge,
            "verificationBadge" to verificationBadge,
            "totalGiftsReceived" to totalGiftsReceived,
            "totalRoomVisits" to totalRoomVisits,
            "hideLastSeen" to hideLastSeen,
            "hideOnlineStatus" to hideOnlineStatus,
            "disableFriendRequests" to disableFriendRequests,
            "disableFollowRequests" to disableFollowRequests,
            "allowMessagesFrom" to allowMessagesFrom,
            "profileFrame" to profileFrame,
            "entranceEffect" to entranceEffect,
            "chatBubble" to chatBubble
        )
    }

    companion object {
        fun fromDocument(doc: DocumentSnapshot): UserProfile? {
            return try {
                UserProfile(
                    uid = doc.getString("uid") ?: "",
                    email = doc.getString("email") ?: "",
                    name = doc.getString("name") ?: "",
                    username = doc.getString("username") ?: "",
                    profilePhoto = doc.getString("profilePhoto") ?: "",
                    gender = doc.getString("gender") ?: "Male",
                    country = doc.getString("country") ?: "United States",
                    language = doc.getString("language") ?: "English",
                    bio = doc.getString("bio") ?: "",
                    level = doc.getLong("level")?.toInt() ?: 1,
                    vipLevel = doc.getLong("vipLevel")?.toInt() ?: 0,
                    coins = doc.getLong("coins")?.toInt() ?: 1000,
                    diamonds = doc.getLong("diamonds")?.toInt() ?: 50,
                    beans = doc.getLong("beans")?.toInt() ?: 0,
                    followers = doc.getLong("followers")?.toInt() ?: 0,
                    following = doc.getLong("following")?.toInt() ?: 0,
                    friends = doc.getLong("friends")?.toInt() ?: 0,
                    lastOnline = doc.getLong("lastOnline") ?: System.currentTimeMillis(),
                    onlineStatus = doc.getString("onlineStatus") ?: "Online",
                    createdDate = doc.getLong("createdDate") ?: System.currentTimeMillis(),
                    coverPhoto = doc.getString("coverPhoto") ?: "gradient_sunset",
                    agencyBadge = doc.getString("agencyBadge") ?: "",
                    verificationBadge = doc.getString("verificationBadge") ?: "",
                    totalGiftsReceived = doc.getLong("totalGiftsReceived")?.toInt() ?: 0,
                    totalRoomVisits = doc.getLong("totalRoomVisits")?.toInt() ?: 0,
                    hideLastSeen = doc.getBoolean("hideLastSeen") ?: false,
                    hideOnlineStatus = doc.getBoolean("hideOnlineStatus") ?: false,
                    disableFriendRequests = doc.getBoolean("disableFriendRequests") ?: false,
                    disableFollowRequests = doc.getBoolean("disableFollowRequests") ?: false,
                    allowMessagesFrom = doc.getString("allowMessagesFrom") ?: "Everyone",
                    profileFrame = doc.getString("profileFrame") ?: "none",
                    entranceEffect = doc.getString("entranceEffect") ?: "none",
                    chatBubble = doc.getString("chatBubble") ?: "default"
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}

data class VoiceSeat(
    val seatIndex: Int = 0,
    val occupantUid: String? = null,
    val occupantName: String? = null,
    val occupantPhoto: String? = null,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val occupantLevel: Int = 1,
    val occupantVipLevel: Int = 0
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "seatIndex" to seatIndex,
            "occupantUid" to occupantUid,
            "occupantName" to occupantName,
            "occupantPhoto" to occupantPhoto,
            "isMuted" to isMuted,
            "isLocked" to isLocked,
            "occupantLevel" to occupantLevel,
            "occupantVipLevel" to occupantVipLevel
        )
    }
}

data class VoiceRoom(
    val roomId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Chatting", // "Chatting", "Music", "Gaming", "Friendship", "Ludo"
    val hostUid: String = "",
    val hostName: String = "",
    val hostPhoto: String = "",
    val viewerCount: Int = 0,
    val tags: List<String> = emptyList(),
    val language: String = "English",
    val createdAt: Long = System.currentTimeMillis(),
    val isLive: Boolean = true,
    val seats: List<VoiceSeat> = List(20) { VoiceSeat(seatIndex = it) },
    val coverImage: String = "gradient_purple", // e.g. "gradient_purple", "gradient_sunset", "gradient_ocean", "gradient_neon"
    val country: String = "United States",
    val isPublic: Boolean = true,
    val password: String = "",
    val isFriendsOnly: Boolean = false,
    val maxUsers: Int = 50,
    val allowGifts: Boolean = true,
    val allowBgm: Boolean = true,
    val allowReactions: Boolean = true,
    val allowAnimations: Boolean = true,
    val spamLimitCooldownMs: Long = 1500L,
    val coHosts: List<String> = emptyList(),
    val bannedUsers: List<String> = emptyList(),
    val seatRequests: List<String> = emptyList(),
    val maxSeats: Int = 8,
    val roomLevel: Int = 1,
    val bgmSongId: String = "",
    val bgmSongName: String = "",
    val bgmSongArtist: String = "",
    val bgmSongCover: String = "",
    val bgmSongDuration: Long = 0L,
    val bgmPlaybackPosition: Long = 0L,
    val bgmPlaybackState: String = "STOPPED", // "PLAYING", "PAUSED", "STOPPED"
    val bgmPlaylist: List<String> = emptyList(), // JSON or simple identifier strings
    val bgmControllerId: String = "",
    val bgmControllerName: String = "",
    val bgmPermissionMode: String = "Admins", // "Admins", "CoHosts", "Host"
    val bgmShuffleEnabled: Boolean = false,
    val bgmRepeatMode: String = "ALL" // "NONE", "ONE", "ALL"
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "roomId" to roomId,
            "title" to title,
            "description" to description,
            "category" to category,
            "hostUid" to hostUid,
            "hostName" to hostName,
            "hostPhoto" to hostPhoto,
            "viewerCount" to viewerCount,
            "tags" to tags,
            "language" to language,
            "createdAt" to createdAt,
            "isLive" to isLive,
            "seats" to seats.map { it.toMap() },
            "coverImage" to coverImage,
            "country" to country,
            "isPublic" to isPublic,
            "password" to password,
            "isFriendsOnly" to isFriendsOnly,
            "maxUsers" to maxUsers,
            "allowGifts" to allowGifts,
            "allowBgm" to allowBgm,
            "allowReactions" to allowReactions,
            "allowAnimations" to allowAnimations,
            "spamLimitCooldownMs" to spamLimitCooldownMs,
            "coHosts" to coHosts,
            "bannedUsers" to bannedUsers,
            "seatRequests" to seatRequests,
            "maxSeats" to maxSeats,
            "roomLevel" to roomLevel,
            "bgmSongId" to bgmSongId,
            "bgmSongName" to bgmSongName,
            "bgmSongArtist" to bgmSongArtist,
            "bgmSongCover" to bgmSongCover,
            "bgmSongDuration" to bgmSongDuration,
            "bgmPlaybackPosition" to bgmPlaybackPosition,
            "bgmPlaybackState" to bgmPlaybackState,
            "bgmPlaylist" to bgmPlaylist,
            "bgmControllerId" to bgmControllerId,
            "bgmControllerName" to bgmControllerName,
            "bgmPermissionMode" to bgmPermissionMode,
            "bgmShuffleEnabled" to bgmShuffleEnabled,
            "bgmRepeatMode" to bgmRepeatMode
        )
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromDocument(doc: DocumentSnapshot): VoiceRoom? {
            return try {
                val seatMaps = doc.get("seats") as? List<Map<String, Any?>> ?: emptyList()
                val parsedSeats = List(20) { idx ->
                    val sMap = seatMaps.find { (it["seatIndex"] as? Long)?.toInt() == idx }
                    if (sMap != null) {
                        VoiceSeat(
                            seatIndex = idx,
                            occupantUid = sMap["occupantUid"] as? String,
                            occupantName = sMap["occupantName"] as? String,
                            occupantPhoto = sMap["occupantPhoto"] as? String,
                            isMuted = sMap["isMuted"] as? Boolean ?: false,
                            isLocked = sMap["isLocked"] as? Boolean ?: false,
                            occupantLevel = (sMap["occupantLevel"] as? Long)?.toInt() ?: 1,
                            occupantVipLevel = (sMap["occupantVipLevel"] as? Long)?.toInt() ?: 0
                        )
                    } else {
                        VoiceSeat(seatIndex = idx)
                    }
                }

                VoiceRoom(
                    roomId = doc.getString("roomId") ?: "",
                    title = doc.getString("title") ?: "",
                    description = doc.getString("description") ?: "",
                    category = doc.getString("category") ?: "Chatting",
                    hostUid = doc.getString("hostUid") ?: "",
                    hostName = doc.getString("hostName") ?: "",
                    hostPhoto = doc.getString("hostPhoto") ?: "",
                    viewerCount = doc.getLong("viewerCount")?.toInt() ?: 0,
                    tags = doc.get("tags") as? List<String> ?: emptyList(),
                    language = doc.getString("language") ?: "English",
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                    isLive = doc.getBoolean("isLive") ?: true,
                    seats = parsedSeats,
                    coverImage = doc.getString("coverImage") ?: "gradient_purple",
                    country = doc.getString("country") ?: "United States",
                    isPublic = doc.getBoolean("isPublic") ?: true,
                    password = doc.getString("password") ?: "",
                    isFriendsOnly = doc.getBoolean("isFriendsOnly") ?: false,
                    maxUsers = doc.getLong("maxUsers")?.toInt() ?: 50,
                    allowGifts = doc.getBoolean("allowGifts") ?: true,
                    allowBgm = doc.getBoolean("allowBgm") ?: true,
                    allowReactions = doc.getBoolean("allowReactions") ?: true,
                    allowAnimations = doc.getBoolean("allowAnimations") ?: true,
                    spamLimitCooldownMs = doc.getLong("spamLimitCooldownMs") ?: 1500L,
                    coHosts = doc.get("coHosts") as? List<String> ?: emptyList(),
                    bannedUsers = doc.get("bannedUsers") as? List<String> ?: emptyList(),
                    seatRequests = doc.get("seatRequests") as? List<String> ?: emptyList(),
                    maxSeats = doc.getLong("maxSeats")?.toInt() ?: 8,
                    roomLevel = doc.getLong("roomLevel")?.toInt() ?: 1,
                    bgmSongId = doc.getString("bgmSongId") ?: "",
                    bgmSongName = doc.getString("bgmSongName") ?: "",
                    bgmSongArtist = doc.getString("bgmSongArtist") ?: "",
                    bgmSongCover = doc.getString("bgmSongCover") ?: "",
                    bgmSongDuration = doc.getLong("bgmSongDuration") ?: 0L,
                    bgmPlaybackPosition = doc.getLong("bgmPlaybackPosition") ?: 0L,
                    bgmPlaybackState = doc.getString("bgmPlaybackState") ?: "STOPPED",
                    bgmPlaylist = doc.get("bgmPlaylist") as? List<String> ?: emptyList(),
                    bgmControllerId = doc.getString("bgmControllerId") ?: "",
                    bgmControllerName = doc.getString("bgmControllerName") ?: "",
                    bgmPermissionMode = doc.getString("bgmPermissionMode") ?: "Admins",
                    bgmShuffleEnabled = doc.getBoolean("bgmShuffleEnabled") ?: false,
                    bgmRepeatMode = doc.getString("bgmRepeatMode") ?: "ALL"
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}

data class RoomMessage(
    val messageId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderPhoto: String = "",
    val senderVipLevel: Int = 0,
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "text", // "text", "gift", "system"
    val giftName: String? = null,
    val giftIcon: String? = null,
    val giftCount: Int? = null
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "messageId" to messageId,
            "senderUid" to senderUid,
            "senderName" to senderName,
            "senderPhoto" to senderPhoto,
            "senderVipLevel" to senderVipLevel,
            "content" to content,
            "timestamp" to timestamp,
            "type" to type,
            "giftName" to giftName,
            "giftIcon" to giftIcon,
            "giftCount" to giftCount
        )
    }

    companion object {
        fun fromDocument(doc: DocumentSnapshot): RoomMessage? {
            return try {
                RoomMessage(
                    messageId = doc.getString("messageId") ?: "",
                    senderUid = doc.getString("senderUid") ?: "",
                    senderName = doc.getString("senderName") ?: "",
                    senderPhoto = doc.getString("senderPhoto") ?: "",
                    senderVipLevel = doc.getLong("senderVipLevel")?.toInt() ?: 0,
                    content = doc.getString("content") ?: "",
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                    type = doc.getString("type") ?: "text",
                    giftName = doc.getString("giftName"),
                    giftIcon = doc.getString("giftIcon"),
                    giftCount = doc.getLong("giftCount")?.toInt()
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}

data class Gift(
    val name: String,
    val cost: Int,
    val iconRes: String,
    val animType: String, // "sparkle", "car", "yacht", "firework", "magic"
    val id: String = "",
    val diamondPrice: Int = 0,
    val category: String = "Static", // "Static", "Animated", "Premium", "VIP Exclusive", "Lucky", "Combo", "Event"
    val popularityPoints: Int = 0,
    val isVipOnly: Boolean = false,
    val vipLevelRequired: Int = 0
)

data class FriendRequest(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderPhoto: String = "",
    val senderLevel: Int = 1,
    val senderVipLevel: Int = 0,
    val senderCountry: String = "United States",
    val receiverUid: String = "",
    val status: String = "pending", // "pending", "accepted", "rejected"
    val timestamp: Long = System.currentTimeMillis()
)

data class PrivateMessage(
    val messageId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderPhoto: String = "",
    val recipientUid: String = "",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "text", // "text", "sticker", "image", "voice", "file", "gif", "reply", "forward"
    val mediaUrl: String = "",
    val mediaDuration: Int = 0,
    val fileName: String = "",
    val fileSize: String = "",
    val isEdited: Boolean = false,
    val isStarred: Boolean = false,
    val replyToId: String = "",
    val replyToSender: String = "",
    val replyToText: String = "",
    val status: String = "sent", // "sent", "delivered", "read"
    val deletedForUids: List<String> = emptyList()
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "messageId" to messageId,
            "senderUid" to senderUid,
            "senderName" to senderName,
            "senderPhoto" to senderPhoto,
            "recipientUid" to recipientUid,
            "content" to content,
            "timestamp" to timestamp,
            "type" to type,
            "mediaUrl" to mediaUrl,
            "mediaDuration" to mediaDuration,
            "fileName" to fileName,
            "fileSize" to fileSize,
            "isEdited" to isEdited,
            "isStarred" to isStarred,
            "replyToId" to replyToId,
            "replyToSender" to replyToSender,
            "replyToText" to replyToText,
            "status" to status,
            "deletedForUids" to deletedForUids
        )
    }
}

data class ChatConversation(
    val peerUid: String = "",
    val peerName: String = "",
    val peerPhoto: String = "",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isMuted: Boolean = false,
    val unreadCount: Int = 0,
    val isTyping: Boolean = false,
    val lastMessage: PrivateMessage? = null
)

data class AgencyEvent(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val startTime: Long = System.currentTimeMillis(),
    val creatorUid: String = ""
)

data class AgencyTask(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val rewardCoins: Int = 100,
    val isCompleted: Boolean = false,
    val completedBy: List<String> = emptyList()
)

data class Agency(
    val id: String = "",
    val name: String = "",
    val logo: String = "agency_logo_1",
    val coverImage: String = "gradient_purple",
    val description: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val managers: List<String> = emptyList(),
    val members: List<String> = emptyList(),
    val level: Int = 1,
    val experience: Int = 0,
    val ranking: Int = 0,
    val coins: Int = 10000,
    val diamonds: Int = 500,
    val revenue: Double = 0.0,
    val announcements: List<String> = emptyList(),
    val events: List<AgencyEvent> = emptyList(),
    val tasks: List<AgencyTask> = emptyList(),
    val attendance: List<String> = emptyList(),
    val bannedUids: List<String> = emptyList(),
    val mutedUids: List<String> = emptyList(),
    val pendingRequests: List<String> = emptyList(),
    val invitations: List<String> = emptyList(),
    val chatRoomId: String = "",
    val voiceRoomId: String = ""
)

data class FamilyEvent(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val startTime: Long = System.currentTimeMillis(),
    val creatorUid: String = ""
)

data class FamilyTask(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val rewardCoins: Int = 50,
    val isCompleted: Boolean = false,
    val completedBy: List<String> = emptyList()
)

data class Family(
    val id: String = "",
    val name: String = "",
    val logo: String = "family_logo_1",
    val coverImage: String = "gradient_sunset",
    val description: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val managers: List<String> = emptyList(),
    val members: List<String> = emptyList(),
    val level: Int = 1,
    val experience: Int = 0,
    val ranking: Int = 0,
    val announcements: List<String> = emptyList(),
    val tasks: List<FamilyTask> = emptyList(),
    val attendance: List<String> = emptyList(),
    val events: List<FamilyEvent> = emptyList(),
    val pendingRequests: List<String> = emptyList(),
    val invitations: List<String> = emptyList()
)

data class Report(
    val id: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val targetType: String = "", // "user", "room", "agency", "family", "message"
    val targetId: String = "",
    val targetName: String = "",
    val reason: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "pending" // "pending", "reviewed", "dismissed"
)

data class AppNotification(
    val id: String = "",
    val recipientUid: String = "",
    val title: String = "",
    val content: String = "",
    val type: String = "", // "agency_invite", "family_invite", "agency_approval", "family_approval", "new_event", "reward", "ranking_update"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val relatedId: String = ""
)

data class SystemTransaction(
    val id: String = "",
    val userUid: String = "",
    val userName: String = "",
    val type: String = "", // "recharge", "withdraw", "gift_purchase"
    val amount: Int = 0,
    val diamonds: Int = 0,
    val currencyAmount: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "completed" // "completed", "pending", "rejected"
)

data class AppBanner(
    val id: String = "",
    val imageUrl: String = "",
    val title: String = "",
    val linkUrl: String = ""
)

data class RechargePackage(
    val id: String = "",
    val coins: Int = 0,
    val priceUsd: Double = 0.0,
    val bonusDiamonds: Int = 0
)

data class VoiceRoomPk(
    val isPkActive: Boolean = false,
    val challengerName: String = "DJ Royal 🎧",
    val challengerPhoto: String = "avatar_female_2",
    val leftScore: Int = 1200,
    val rightScore: Int = 950,
    val timeLeftSeconds: Int = 180,
    val pkWinner: String? = null,
    val rewards: String = "500 Diamonds + Victory Frame",
    val id: String = "pk_01"
)
