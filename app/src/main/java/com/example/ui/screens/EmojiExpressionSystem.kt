package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.FirebaseManager
import com.example.data.RoomMessage
import com.example.data.VoiceRoom
import com.example.viewmodel.VoiceChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin

// ==========================================
// MODELS & SOUNDS
// ==========================================

data class RoomExpression(
    val id: String,
    val emoji: String,
    val label: String,
    val type: String, // "Normal", "VIP", "Event", "Agency", "Festival", "Custom"
    val isPremium: Boolean = false,
    val soundTone: Int = ToneGenerator.TONE_PROP_BEEP
)

object ExpressionRegistry {
    val normalExpressions = listOf(
        RoomExpression("happy", "😀", "Happy", "Normal"),
        RoomExpression("laugh", "😂", "Laugh", "Normal"),
        RoomExpression("roll_laugh", "🤣", "Rolling Laugh", "Normal"),
        RoomExpression("love", "😍", "Love", "Normal"),
        RoomExpression("kiss", "😘", "Kiss", "Normal"),
        RoomExpression("heart_face", "🥰", "Heart", "Normal"),
        RoomExpression("cry", "😭", "Cry", "Normal"),
        RoomExpression("sad", "😢", "Sad", "Normal"),
        RoomExpression("angry", "😡", "Angry", "Normal"),
        RoomExpression("cool", "😎", "Cool", "Normal"),
        RoomExpression("sleep", "😴", "Sleep", "Normal"),
        RoomExpression("thinking", "🤔", "Thinking", "Normal"),
        RoomExpression("shock", "😱", "Shock", "Normal"),
        RoomExpression("party", "🥳", "Party", "Normal"),
        RoomExpression("clap", "👏", "Clap", "Normal"),
        RoomExpression("thumbs_up", "👍", "Thumbs Up", "Normal"),
        RoomExpression("thumbs_down", "👎", "Thumbs Down", "Normal"),
        RoomExpression("thanks", "🙏", "Thanks", "Normal"),
        RoomExpression("wave", "👋", "Wave", "Normal"),
        RoomExpression("victory", "✌", "Victory", "Normal"),
        RoomExpression("handshake", "🤝", "Handshake", "Normal"),
        RoomExpression("heart", "❤️", "Heart", "Normal"),
        RoomExpression("broken_heart", "💔", "Broken Heart", "Normal"),
        RoomExpression("fire", "🔥", "Fire", "Normal"),
        RoomExpression("star", "⭐", "Star", "Normal"),
        RoomExpression("celebration", "🎉", "Celebration", "Normal"),
        RoomExpression("birthday", "🎂", "Birthday", "Normal"),
        RoomExpression("excellent", "💯", "Excellent", "Normal"),
        RoomExpression("shy", "🙈", "Shy", "Normal"),
        RoomExpression("hug", "🤗", "Hug", "Normal"),
        RoomExpression("angel", "😇", "Angel", "Normal"),
        RoomExpression("devil", "😈", "Devil", "Normal"),
        RoomExpression("cold", "🥶", "Cold", "Normal"),
        RoomExpression("hot", "🥵", "Hot", "Normal"),
        RoomExpression("mind_blown", "🤯", "Mind Blown", "Normal"),
        RoomExpression("dizzy", "😵", "Dizzy", "Normal"),
        RoomExpression("silent", "🤐", "Silent", "Normal"),
        RoomExpression("sick", "🤮", "Sick", "Normal"),
        RoomExpression("sneeze", "🤧", "Sneeze", "Normal"),
        RoomExpression("salute", "🫡", "Salute", "Normal"),
        RoomExpression("strong", "💪", "Strong", "Normal"),
        RoomExpression("ok", "👌", "OK", "Normal"),
        RoomExpression("luck", "🤞", "Good Luck", "Normal"),
        RoomExpression("please", "🥺", "Please", "Normal"),
        RoomExpression("singing", "🎤", "Singing", "Normal"),
        RoomExpression("music", "🎵", "Music", "Normal"),
        RoomExpression("dance_f", "💃", "Dance", "Normal"),
        RoomExpression("dance_m", "🕺", "Dance", "Normal"),
        RoomExpression("cheers", "🍻", "Cheers", "Normal"),
        RoomExpression("gift_reaction", "🎁", "Gift Rx", "Normal"),
        RoomExpression("festival_celebrate", "🎊", "Festival", "Normal")
    )

    val vipExpressions = listOf(
        RoomExpression("vip_crown", "👑", "Golden Crown", "VIP", true, ToneGenerator.TONE_SUP_CONFIRM),
        RoomExpression("vip_diamond", "💎", "Royal Diamond", "VIP", true, ToneGenerator.TONE_SUP_CONFIRM),
        RoomExpression("vip_castle", "🏰", "Empress Castle", "VIP", true, ToneGenerator.TONE_SUP_CONFIRM),
        RoomExpression("vip_car", "🏎️", "Hypercar Speed", "VIP", true, ToneGenerator.TONE_SUP_CONFIRM),
        RoomExpression("vip_lion", "🦁", "Imperial Lion", "VIP", true, ToneGenerator.TONE_SUP_CONFIRM),
        RoomExpression("vip_jet", "✈️", "Private Jet", "VIP", true, ToneGenerator.TONE_SUP_CONFIRM),
        RoomExpression("vip_ring", "💍", "Platinum Ring", "VIP", true, ToneGenerator.TONE_SUP_CONFIRM)
    )

    val eventExpressions = listOf(
        RoomExpression("event_trophy", "🏆", "Grand Champion", "Event", true, ToneGenerator.TONE_CDMA_CONFIRM),
        RoomExpression("event_medal", "🏅", "Gold Medalist", "Event", true, ToneGenerator.TONE_CDMA_CONFIRM),
        RoomExpression("event_boxing", "🥊", "Arena Fight", "Event", true, ToneGenerator.TONE_CDMA_CONFIRM),
        RoomExpression("event_swords", "⚔️", "Guild War", "Event", true, ToneGenerator.TONE_CDMA_CONFIRM),
        RoomExpression("event_comet", "☄️", "Cosmic Event", "Event", true, ToneGenerator.TONE_CDMA_CONFIRM),
        RoomExpression("event_guitar", "🎸", "Rockstar Live", "Event", true, ToneGenerator.TONE_CDMA_CONFIRM)
    )

    val agencyExpressions = listOf(
        RoomExpression("agency_shield", "🛡️", "Agency Aegis", "Agency", true, ToneGenerator.TONE_CDMA_HIGH_PBX_L),
        RoomExpression("agency_boss", "💼", "Director Executive", "Agency", true, ToneGenerator.TONE_CDMA_HIGH_PBX_L),
        RoomExpression("agency_chief", "🎖️", "Guild Chief", "Agency", true, ToneGenerator.TONE_CDMA_HIGH_PBX_L),
        RoomExpression("agency_target", "🎯", "Top Target", "Agency", true, ToneGenerator.TONE_CDMA_HIGH_PBX_L),
        RoomExpression("agency_globe", "🌐", "Global HQ", "Agency", true, ToneGenerator.TONE_CDMA_HIGH_PBX_L)
    )

    val festivalExpressions = listOf(
        RoomExpression("fest_fireworks", "🎆", "Fireworks Boom", "Festival", true, ToneGenerator.TONE_PROP_PROMPT),
        RoomExpression("fest_pumpkin", "🎃", "Spooky Pumpkin", "Festival", true, ToneGenerator.TONE_PROP_PROMPT),
        RoomExpression("fest_snowflake", "❄️", "Magic Snowflake", "Festival", true, ToneGenerator.TONE_PROP_PROMPT),
        RoomExpression("fest_lantern", "🏮", "Lunar Lantern", "Festival", true, ToneGenerator.TONE_PROP_PROMPT),
        RoomExpression("fest_dragon", "🐲", "Imperial Dragon", "Festival", true, ToneGenerator.TONE_PROP_PROMPT),
        RoomExpression("fest_tree", "🎄", "Holiday Spruce", "Festival", true, ToneGenerator.TONE_PROP_PROMPT)
    )

    // InFriend Custom emoji packs simulated state
    var customPacksList = mutableStateListOf(
        RoomExpression("cyber_robot", "🤖", "Cyber Android", "Custom", false, ToneGenerator.TONE_PROP_BEEP),
        RoomExpression("cyber_shades", "🕶️", "Netrunner", "Custom", false, ToneGenerator.TONE_PROP_BEEP),
        RoomExpression("cyber_lightning", "⚡", "Plasma Strike", "Custom", false, ToneGenerator.TONE_PROP_BEEP),
        RoomExpression("cyber_hand", "🦾", "Nanotech Arm", "Custom", false, ToneGenerator.TONE_PROP_BEEP),
        RoomExpression("cute_cherry", "🌸", "Sakura Petals", "Custom", false, ToneGenerator.TONE_PROP_BEEP),
        RoomExpression("cute_neko", "🐱", "Chibi Neko", "Custom", false, ToneGenerator.TONE_PROP_BEEP),
        RoomExpression("cute_dango", "🍡", "Hanami Dango", "Custom", false, ToneGenerator.TONE_PROP_BEEP),
        RoomExpression("cute_tea", "🍵", "Matcha Ceremonial", "Custom", false, ToneGenerator.TONE_PROP_BEEP)
    )

    fun getAllExpressions(): List<RoomExpression> {
        return normalExpressions + vipExpressions + eventExpressions + agencyExpressions + festivalExpressions + customPacksList
    }

    fun findExpression(id: String): RoomExpression? {
        return getAllExpressions().find { it.id == id }
    }
}

object SoundSynthesizer {
    private var toneGen: ToneGenerator? = null

    init {
        try {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
        } catch (e: Exception) {
            // Ignore failure
        }
    }

    fun playTone(toneType: Int) {
        try {
            toneGen?.startTone(toneType, 120)
        } catch (e: Exception) {
            // Ignore
        }
    }
}

// ==========================================
// STATIC EMOJI DATA WITH SKIN TONES
// ==========================================

object EmojiRepository {
    val skinTones = listOf(
        "" to Color(0xFFFFD600),       // Standard Yellow
        "🏻" to Color(0xFFF9DEC9),     // Light
        "🏼" to Color(0xFFE4B590),     // Medium-Light
        "🏽" to Color(0xFFC68E65),     // Medium
        "🏾" to Color(0xFF9E653F),     // Medium-Dark
        "🏿" to Color(0xFF5A3E2B)      // Dark
    )

    val smileys = listOf(
        "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣", "🥲", "😊", "😇", "🙂", "🙃", "😉", "😌", "😍", "🥰", "😘", "😗", "😙", "😚", "😋", "😛", "😝", "😜", "🤪", "🤨", "🧐", "🤓", "😎", "🥸", "🤩", "🥳", "😏", "😒", "😞", "😔", "😟", "😕", "🙁", "☹️", "😣", "😖", "😫", "😩", "🥺", "😢", "😭", "😤", "😠", "😡", "🤬", "🤯", "😳", "🥵", "🥶", "😱", "😨", "😰", "😥", "😓", "🤗", "🤔", "🫣", "🤭", "🫢", "🫡", "🤫", "🫠", "😐", "😑", "😬", "🙄", "😯", "😦", "😧", "😮", "😲", "🥱", "😴", "🤤", "😪", "😵", "😵‍💫", "🫨", "🤐", "🥴", "🤢", "🤮", "🤧", "😷", "🤒", "🤕", "🤑", "🤠", "😈", "👿", "👹", "👺", "🤡", "💩", "👻", "💀", "👽", "👾", "🤖", "🎃"
    )

    // Base emojis supporting skin tone modifiers
    val people = listOf(
        "👶", "👧", "👦", "👩", "👨", "👱‍♀️", "👱‍♂️", "👵", "👴", "👮‍♀️", "👮‍♂️", "👷‍♀️", "👷‍♂️", "💂‍♀️", "💂‍♂️", "👩‍⚕️", "👨‍⚕️", "👩‍🌾", "👨‍🌾", "👩‍🍳", "👨‍🍳", "👩‍🎓", "👨‍🎓", "👩‍🎤", "👨‍🎤", "👩‍🏫", "👨‍🏫", "👩‍💻", "👨‍💻", "👩‍🚒", "👨‍🚒", "👩‍🚀", "👨‍🚀", "👸", "🤴", "🦸‍♀️", "🦸‍♂️", "🦹‍♀️", "🦹‍♂️", "🧙‍♀️", "🧙‍♂️", "🧚‍♀️", "🧚‍♂️", "🧛‍♀️", "🧛‍♂️", "🧜‍♀️", "🧜‍♂️", "👼", "🙇‍♀️", "🙇‍♂️", "💁‍♀️", "💁‍♂️", "🙅‍♀️", "🙅‍♂️", "🙆‍♀️", "🙆‍♂️", "🙋‍♀️", "🙋‍♂️", "🤦‍♀️", "🤦‍♂️", "🤷‍♀️", "🤷‍♂️", "✍️", "💅", "🤳", "💃", "🕺", "🤺", "🏇", "⛷️", "🏂", "🏌️‍♀️", "🏌️‍♂️", "🏄‍♀️", "🏄‍♂️", "🏊‍♀️", "🏊‍♂️", "🏋️‍♀️", "🏋️‍♂️", "🚴‍♀️", "🚴‍♂️", "🤸‍♀️", "🤸‍♂️", "🧘‍♀️", "🧘‍♂️", "👍", "👎", "👏", "🙌", "👐", "🤲", "🤝", "🙏", "✊", "👊", "🤛", "🤜", "🤞", "🤟", "🤘", "👌", "👈", "👉", "👆", "👇", "☝️"
    )

    val animals = listOf(
        "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🙈", "🙉", "🙊", "🐒", "🐔", "🐧", "🐦", "🐤", "🦆", "🦅", "🦉", "🦇", "🐺", "🐗", "🐴", "🦄", "🐝", "🐛", "🦋", "🐌", "🐞", "🐜", "🕷", "🐢", "🐍", "🦎", "🐙", "🦑", "🦞", "🦀", "🐡", "🐠", "🐟", "🐬", "🐳", "🦈", "🐊", "🐅", "🐆", "🦓", "gorilla", "🐘", "🦛", "🦏", "🐪", "🐫", "🦒", "🦘", "🐃", "🐂", "🐄", "🐎", "🐖", "🐏", "🐑", "🐐", "deer", "🐕", "🐩", "🐈", "🐓", "🦃", "🦚", "parrot", "swan", "flamingo", "dove", "rabbit", "raccoon", "badger", "otter", "sloth", "squirrel", "hedgehog", "paw", "dragon", "dinosaur"
    )

    val food = listOf(
        "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🍒", "🍑", "🥭", "🍍", "🥥", "🥝", "🍅", "🍆", "🥑", "🥦", "🥬", "🥒", "🌶", "🫑", "🌽", "🥕", "🧄", "🧅", "🥔", "🍠", "🥐", "🥯", "🍞", "🥖", "🥨", "🧀", "🥚", "🍳", "🧈", "🥞", "🧇", "🥓", "🥩", "🍗", "🍖", "🌭", "🍔", "🍟", "🍕", "🥪", "🥙", "🌮", "🌯", "🥗", "🥘", "🍲", "🍿", "🧂", "🥫", "🍱", "🍘", "🍙", "🍚", "🍛", "🍜", "🍝", "🍢", "🍣", "🍤", "🍥", "🍡", "🥟", "🥠", "🥡", "🍦", "🍧", "🍨", "🍩", "🍪", "🎂", "🍰", "🧁", "🥧", "🍫", "🍬", "🍭", "🍮", "🍯", "🥛", "☕️", "🍵", "🍶", "🍾", "🍷", "🍸", "🍹", "🍺", "🍻", "🥂", "🥃", "🥤", "🧋"
    )

    val activities = listOf(
        "🎃", "🎄", "🎆", "🎇", "🧨", "✨", "🎈", "🎉", "🎊", "🎂", "🎏", "🎐", "🧧", "🎀", "🎁", "🎗", "🎟", "🎫", "🎖", "🏆", "🏅", "🥇", "🥈", "🥉", "⚽️", "⚾️", "🥎", "🏀", "🏐", "🏈", "🏉", "🎾", "🏸", "🥍", "🏏", "🏑", "🏒", "🥌", "🎿", " skating", "🛷", "🎚", "🎛", "🎤", "🎧", "🎼", "🎵", "🎶", "🎹", "🥁", "🎷", "🎺", "🎸", "🎻", "🪕", "🎮", "🕹", "🎯", "🏹", "🪁", "🛹", "🛼", "fishing", "diving", "🎨", "🎬", "🧵", "yarn", "puzzle", "chess", "bowling"
    )

    val travel = listOf(
        "🚗", "🚕", "🚙", "🚌", "🚎", "🏎", "🚓", "🚑", "🚒", "🚐", "🛻", "🚚", "🚛", "🚜", "🛵", "🏍", "🛺", "🚲", "🛴", "🚏", "🛣", "🛤", "⛽️", "🚨", "🚥", "🚦", "🛑", "🚧", "⚓️", "⛵️", "🛶", "🚤", "🛳", " ferry", "🛥", "🚢", "✈️", "🛩", "🛫", "🛬", "🪂", "💺", "helicopter", "rocket", "ufo", "luggage", "hourglass", "watch", "clock", "compass", "map", "mountain", "volcano", "mount_fuji", "camping", "tent", "house", "villa", "office", "hospital", "bank", "hotel", "school", "castle", "church", "mosque", "synagogue", "shinto_shrine", "kaaba", "fountain", "night_sky", "city_sunrise", "bridge", "carousel", "ferris_wheel", "roller_coaster"
    )

    val objects = listOf(
        "📱", "💻", "⌨️", "🖱", "🖨", "🖥", "💿", "📀", "📸", "📹", "🎥", "📽", "📞", "☎️", "📠", "📺", "📻", "🎙", "🧭", "🔋", "🔌", "💡", "flashlight", "candle", "diya", "fire_extinguisher", "moneybag", "dollar", "credit_card", "gem", "balance_scale", "ladder", "wrench", "hammer", "screwdriver", "nut", "gear", "brick", "chain", "magnet", "gun", "bomb", "axe", "knife", "shield", "coffin", "urn", "crystal_ball", "amulet", "prayer_beads", "microscope", "telescope", "syringe", "pill", "stethoscope", "key", "door", "mirror", "bed", "couch", "chair", "toilet", "shower", "bathtub", "broom", "basket", "toilet_paper", "soap", "sponge", "toothbrush", "ribbon", "balloon", "gift", "trophy", "crown", "backpack", "purse", "briefcase", "spectacles", "sunglasses"
    )

    val symbols = listOf(
        "💘", "💝", "💖", "💗", "💓", "💞", "💕", "💟", "❣️", "💔", "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💤", "💢", "💬", "💭", "💮", "♨️", "🛑", "⚠️", "⛔️", "🚫", "🔞", "☢️", "☣️", "⬆️", "↗️", "➡️", "↘️", "⬇️", "↙️", "⬅️", "↖️", "↕️", "↔️", "↩️", "↪️", "🔃", "🔄", "🔙", "🔚", "ON", "🔜", "TOP", "🛐", "atom", "om", "star_of_david", "wheel_of_dharma", "yin_yang", "latin_cross", "star_and_crescent", "peace_symbol", "menorah", "six_pointed_star", "aries", "taurus", "gemini", "cancer", "leo", "virgo", "libra", "scorpio", "sagittarius", "capricorn", "aquarius", "pisces", "ophiuchus", "shuffle", "repeat", "mute", "speaker", "mega", "bell", "no_bell", "music_note", "notes", "atm", "wc", "wheelchair", "man_symbol", "woman_symbol", "transgender", "infinity", "heavy_multiplication", "plus", "minus", "division", "question", "exclamation", "wavy_dash", "currency_exchange", "heavy_dollar", "recycle", "fleur_de_lis", "trident", "beginner", "hollow_red_circle", "check_mark", "cross_mark", "cool_symbol", "free", "new_symbol", "ok_symbol", "sos", "up_symbol", "vs"
    )

    val flags = listOf(
        "🏁", "🚩", "🎌", "🏴", "🏳️", "🏳️‍🌈", "🏳️‍⚧️", "🇺🇳", "🇺🇸", "🇬🇧", "🇨🇦", "🇦🇺", "🇯🇵", "🇩🇪", "🇫🇷", "🇮🇹", "🇷🇺", "🇨🇳", "🇮🇳", "🇧🇷", "🇿🇦", "🇪🇸", "🇲🇽", "🇸🇬", "🇲🇾", "🇮🇩", "🇹🇭", "🇻🇳", "🇵🇭", "🇰🇷", "🇹🇷", "🇸🇦", "🇦🇪", "🇪🇬", "🇳🇬", "🇰🇪", "🇺🇦", "🇵🇱", "🇳🇱", "🇸🇪", "🇨🇭", "🇧🇪", "🇦🇹", "🇳🇿", "🇮🇪", "🇩🇰", "🇫🇮", "🇳🇴", "🇵🇹", "🇬🇷", "🇮🇱", "🇦🇷", "🇨🇱", "🇨🇴", "🇵🇪", "🇻🇪", "🇵🇰", "🇧🇩", "🇱🇰", "🇳🇵"
    )

    fun getCategoryEmojis(category: String, tone: String): List<String> {
        val baseList = when (category) {
            "Smileys" -> smileys
            "People" -> people
            "Animals" -> animals
            "Food" -> food
            "Activities" -> activities
            "Travel" -> travel
            "Objects" -> objects
            "Symbols" -> symbols
            "Flags" -> flags
            else -> smileys
        }

        if (tone.isEmpty() || category != "People") {
            return baseList
        }

        // Apply skin tone modifier to people/hand emojis
        return baseList.map { emoji ->
            if (emoji.length == 2 && !emoji.endsWith("️")) {
                emoji + tone
            } else {
                emoji
            }
        }
    }
}

// ==========================================
// CORE FLOATING PARTICLE & GLOW ENGINE
// ==========================================

data class FloatingAnimationState(
    val id: String,
    val senderUid: String,
    val senderName: String,
    val senderPhoto: String,
    val expression: RoomExpression,
    val seatIndex: Int?, // null if host or free floating
    val launchTime: Long = System.currentTimeMillis()
)

class ParticleState(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var rotation: Float,
    var rotationSpeed: Float,
    var alpha: Float,
    var scale: Float,
    val maxAge: Int,
    var age: Int = 0
)

// Global observable state for showing floating expression animations
object LiveExpressionManager {
    val activeAnimations = mutableStateListOf<FloatingAnimationState>()

    // Local trigger for adding animations
    fun triggerAnimation(senderUid: String, senderName: String, senderPhoto: String, exprId: String, room: VoiceRoom) {
        val expr = ExpressionRegistry.findExpression(exprId) ?: return

        // 1. Check if seat index can be mapped
        val seatIdx = room.seats.find { it.occupantUid == senderUid }?.seatIndex

        val newAnim = FloatingAnimationState(
            id = UUID.randomUUID().toString(),
            senderUid = senderUid,
            senderName = senderName,
            senderPhoto = senderPhoto,
            expression = expr,
            seatIndex = seatIdx
        )

        // Trim list if too long to prevent overhead
        if (activeAnimations.size > 15) {
            activeAnimations.removeAt(0)
        }
        activeAnimations.add(newAnim)

        // 2. Play sound effect if enabled
        if (room.allowAnimations) {
            SoundSynthesizer.playTone(expr.soundTone)
        }
    }
}

// ==========================================
// COMPOSABLE COMPONENT: ANIMATION OVERLAY
// ==========================================

@Composable
fun ExpressionAnimationOverlay(
    room: VoiceRoom,
    messages: List<RoomMessage>,
    modifier: Modifier = Modifier
) {
    // Sync incoming messages of type "expression" to the trigger engine in real time
    val processedMessageIds = remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(messages) {
        val recentExpressions = messages.filter {
            it.type == "expression" &&
                    (System.currentTimeMillis() - it.timestamp) < 5000L &&
                    !processedMessageIds.value.contains(it.messageId)
        }

        recentExpressions.forEach { msg ->
            processedMessageIds.value = processedMessageIds.value + msg.messageId
            LiveExpressionManager.triggerAnimation(
                senderUid = msg.senderUid,
                senderName = msg.senderName,
                senderPhoto = msg.senderPhoto,
                exprId = msg.content,
                room = room
            )
        }
    }

    // Capture and render all active animations
    Box(modifier = modifier.fillMaxSize()) {
        LiveExpressionManager.activeAnimations.forEach { anim ->
            key(anim.id) {
                IndividualExpressionAnimation(
                    anim = anim,
                    allowAnimation = room.allowAnimations,
                    onFinished = {
                        LiveExpressionManager.activeAnimations.remove(anim)
                    }
                )
            }
        }
    }
}

@Composable
fun IndividualExpressionAnimation(
    anim: FloatingAnimationState,
    allowAnimation: Boolean,
    onFinished: () -> Unit
) {
    var isVisible by remember { mutableStateOf(true) }
    val isHost = anim.senderUid == "host_uid_placeholder" // Map or fallback if is host

    // Let the animation live for 3.5 seconds
    LaunchedEffect(Unit) {
        delay(3200)
        isVisible = false
        delay(300)
        onFinished()
    }

    if (!allowAnimation) return

    val infiniteTransition = rememberInfiniteTransition(label = "expressionGlow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    // Particle Burst list
    val particles = remember { mutableStateListOf<ParticleState>() }

    // Init burst particles
    LaunchedEffect(Unit) {
        val baseEmoji = anim.expression.emoji
        repeat(12) {
            val angle = (0..359).random() * (Math.PI / 180.0)
            val speed = (2..6).random().toFloat()
            particles.add(
                ParticleState(
                    text = if (it % 2 == 0) baseEmoji else listOf("✨", "⭐", "❤️", "🔥", "🎉").random(),
                    x = 0f,
                    y = 0f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat() - 1f, // upward bias
                    size = (12..22).random().toFloat(),
                    rotation = (0..359).random().toFloat(),
                    rotationSpeed = (-8..8).random().toFloat(),
                    alpha = 1f,
                    scale = 0.5f,
                    maxAge = (35..60).random()
                )
            )
        }

        // Particle update loop
        while (isActive && isVisible) {
            delay(16) // ~60fps
            for (i in particles.indices.reversed()) {
                val p = particles[i]
                p.age++
                if (p.age >= p.maxAge) {
                    particles.removeAt(i)
                } else {
                    p.x += p.vx
                    p.y += p.vy
                    p.vy += 0.05f // gravity pull
                    p.rotation += p.rotationSpeed
                    p.alpha = 1f - (p.age.toFloat() / p.maxAge.toFloat())
                    p.scale = 0.5f + 0.8f * (p.age.toFloat() / p.maxAge.toFloat())
                }
            }
        }
    }

    // Determine target offset on the screen based on whether user is on seat or host
    // Since we cannot easily compute precise screen coordinates dynamically for variable layouts,
    // we use absolute overlay positions with offset animations depending on seat indexes,
    // giving a highly responsive and custom styled floating feedback experience.
    val verticalOffset = remember { Animatable(0f) }
    val horizontalWobble = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            verticalOffset.animateTo(
                targetValue = -120f,
                animationSpec = tween(3000, easing = EaseOutQuad)
            )
        }
        launch {
            // Sine-wave side-to-side drift simulation
            var time = 0.0
            while (isActive) {
                delay(16)
                time += 0.05
                horizontalWobble.snapTo((sin(time) * 20.0).toFloat())
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("expression_container_${anim.id}"),
        contentAlignment = Alignment.Center
    ) {
        // Seat layout offset calculation helpers
        val finalOffsetModifier = when {
            anim.seatIndex != null -> {
                // Map based on seat index spacing. Rows of 4.
                val row = anim.seatIndex / 4
                val col = anim.seatIndex % 4
                val xOffset = (col - 1.5f) * 85.dp.value
                val yOffset = -150f + (row * 100.dp.value)
                Modifier.offset(
                    x = (xOffset + horizontalWobble.value).dp,
                    y = (yOffset + verticalOffset.value).dp
                )
            }
            isHost -> {
                // Host position top header area
                Modifier.offset(
                    x = (-80f + horizontalWobble.value).dp,
                    y = (-300f + verticalOffset.value).dp
                )
            }
            else -> {
                // Viewer or free floating (centered)
                Modifier.offset(
                    x = horizontalWobble.value.dp,
                    y = (-50f + verticalOffset.value).dp
                )
            }
        }

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(tween(150)) + scaleIn(spring(dampingRatio = 0.6f)),
            exit = fadeOut(tween(250)) + scaleOut(tween(200)),
            modifier = finalOffsetModifier
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(130.dp)
            ) {
                // Glowing Aura
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .scale(glowScale)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xFFFF007F).copy(alpha = 0.45f),
                                    Color(0xFF00F0FF).copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )

                // Render Burst Particles
                particles.forEach { p ->
                    Box(
                        modifier = Modifier
                            .offset(x = p.x.dp, y = p.y.dp)
                            .scale(p.scale)
                            .alpha(p.alpha)
                    ) {
                        Text(
                            text = p.text,
                            fontSize = p.size.sp,
                            modifier = Modifier.scale(p.scale)
                        )
                    }
                }

                // Core Main Large Expression Emoji
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .shadow(12.dp, CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1F1235), Color(0xFF0F081D))
                            ),
                            CircleShape
                        )
                        .border(
                            BorderStroke(
                                1.5.dp,
                                Brush.linearGradient(
                                    listOf(Color(0xFFFF007F), Color(0xFF00F0FF))
                                )
                            ),
                            CircleShape
                        )
                        .padding(14.dp)
                ) {
                    Text(
                        text = anim.expression.emoji,
                        fontSize = 32.sp,
                        modifier = Modifier.scale(1.1f)
                    )
                }

                // Small Sender Pill
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 12.dp)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .border(0.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = anim.senderName,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 60.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: MODERN EMOJI PICKER UI
// ==========================================

@Composable
fun ModernEmojiPicker(
    onEmojiSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Smileys") }
    var selectedTone by remember { mutableStateOf("") } // "" is yellow, then 1..5 modifiers

    val categories = listOf("Smileys", "People", "Animals", "Food", "Activities", "Travel", "Objects", "Symbols", "Flags")

    // Local cached Frequently & Recent Emojis simulated flow
    val recentEmojis = remember {
        mutableStateListOf("❤️", "🔥", "😂", "✨", "😍", "👍", "🙌", "🎉", "👑", "⭐")
    }

    val filteredEmojis = remember(selectedCategory, selectedTone, searchQuery) {
        val fullList = EmojiRepository.getCategoryEmojis(selectedCategory, selectedTone)
        if (searchQuery.isBlank()) {
            fullList
        } else {
            // Fallback filtering
            fullList.filter { it.contains(searchQuery) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0F081D))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(12.dp)
    ) {
        // Search & Skin Tone Selection Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            // Modern Search Text Field
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .background(Color(0xFF1F1235), RoundedCornerShape(8.dp))
                    .border(0.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text("Search emojis...", color = Color.Gray, fontSize = 12.sp)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFF00F0FF)),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Skin Tone Selectors
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0xFF1F1235), RoundedCornerShape(8.dp))
                    .padding(4.dp)
            ) {
                EmojiRepository.skinTones.forEach { (modifierValue, color) ->
                    val isSelected = selectedTone == modifierValue
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedTone = modifierValue }
                    )
                }
            }
        }

        // Recent / Frequently Used row
        if (searchQuery.isEmpty()) {
            Column(modifier = Modifier.padding(bottom = 6.dp)) {
                Text(
                    text = "Frequently & Recently Used",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    recentEmojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 24.sp,
                            modifier = Modifier
                                .clickable {
                                    onEmojiSelected(emoji)
                                    // Move to top of recent list
                                    recentEmojis.remove(emoji)
                                    recentEmojis.add(0, emoji)
                                }
                                .padding(2.dp)
                        )
                    }
                }
            }
        }

        // Category Scroll Tab Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) Color(0xFFFF007F) else Color(0xFF1F1235))
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Divider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 8.dp))

        // Emoji Selections Grid
        Box(modifier = Modifier.height(180.dp)) {
            if (filteredEmojis.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No matching emojis found", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(36.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredEmojis) { emoji ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable {
                                    onEmojiSelected(emoji)
                                    if (!recentEmojis.contains(emoji)) {
                                        recentEmojis.add(0, emoji)
                                    }
                                }
                        ) {
                            Text(text = emoji, fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: ROOM EXPRESSION PICKER
// ==========================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoomExpressionPicker(
    room: VoiceRoom,
    onExpressionTriggered: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("Normal") }
    val tabs = listOf("Normal", "VIP", "Events", "Agency", "Festivals", "Custom")

    val expressions = when (selectedTab) {
        "Normal" -> ExpressionRegistry.normalExpressions
        "VIP" -> ExpressionRegistry.vipExpressions
        "Events" -> ExpressionRegistry.eventExpressions
        "Agency" -> ExpressionRegistry.agencyExpressions
        "Festivals" -> ExpressionRegistry.festivalExpressions
        "Custom" -> ExpressionRegistry.customPacksList
        else -> ExpressionRegistry.normalExpressions
    }

    val favorites = remember { mutableStateListOf("happy", "laugh", "love", "fire") }
    val recentlyUsed = remember { mutableStateListOf("happy", "love", "clap", "star") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0F081D))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(12.dp)
    ) {
        // Top Cooldown / Co-host info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "InFriend Live Room Expressions",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Box(
                modifier = Modifier
                    .background(Color(0xFFFF007F).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    "Anti-Spam Cooldown: ${room.spamLimitCooldownMs}ms",
                    color = Color(0xFFFF007F),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Favorites and Recents quick rows
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Recently Used", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentlyUsed.take(5).forEach { exprId ->
                        val expr = ExpressionRegistry.findExpression(exprId)
                        if (expr != null) {
                            Text(
                                text = expr.emoji,
                                fontSize = 20.sp,
                                modifier = Modifier
                                    .clickable { onExpressionTriggered(exprId) }
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Favorites ❤️", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    favorites.take(5).forEach { exprId ->
                        val expr = ExpressionRegistry.findExpression(exprId)
                        if (expr != null) {
                            Text(
                                text = expr.emoji,
                                fontSize = 20.sp,
                                modifier = Modifier
                                    .clickable { onExpressionTriggered(exprId) }
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Category Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab
                val bgBrush = if (isSelected) {
                    Brush.horizontalGradient(listOf(Color(0xFFFF007F), Color(0xFF00F0FF)))
                } else {
                    SolidColor(Color(0xFF1F1235))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bgBrush)
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tab,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Divider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))

        // Expressions Grid
        Box(modifier = Modifier.height(180.dp)) {
            if (!room.allowReactions) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Reactions are disabled by Host.", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(expressions) { expr ->
                        val isFav = favorites.contains(expr.id)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1F1235))
                                .clickable {
                                    onExpressionTriggered(expr.id)
                                    // update recently used
                                    recentlyUsed.remove(expr.id)
                                    recentlyUsed.add(0, expr.id)
                                }
                                .combinedClickable(
                                    onLongClick = {
                                        if (isFav) favorites.remove(expr.id) else favorites.add(expr.id)
                                    },
                                    onClick = {
                                        onExpressionTriggered(expr.id)
                                        recentlyUsed.remove(expr.id)
                                        recentlyUsed.add(0, expr.id)
                                    }
                                )
                                .padding(6.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Text(text = expr.emoji, fontSize = 28.sp)
                                if (expr.isPremium) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFFFD600), RoundedCornerShape(2.dp))
                                            .padding(horizontal = 2.dp, vertical = 0.5.dp)
                                    ) {
                                        Text("PRO", color = Color.Black, fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = expr.label,
                                color = if (expr.isPremium) Color(0xFFFFD600) else Color.White,
                                fontSize = 8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: QUICK REACTION ROW (ONE TAP SENDS INSTANTLY)
// ==========================================

@Composable
fun QuickReactionRow(
    room: VoiceRoom,
    onReactionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!room.allowReactions) return

    val quickList = listOf(
        "happy" to "😀",
        "laugh" to "😂",
        "love" to "😍",
        "kiss" to "😘",
        "heart" to "❤️",
        "fire" to "🔥",
        "clap" to "👏",
        "thumbs_up" to "👍",
        "singing" to "🎤",
        "celebration" to "🎉"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        quickList.forEach { (id, emoji) ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1F1235))
                    .clickable { onReactionClick(id) }
            ) {
                Text(text = emoji, fontSize = 18.sp)
            }
        }
    }
}

// ==========================================
// COMPOSABLE: REACTION & ANIMATION SETTINGS
// ==========================================

@Composable
fun ReactionSettingsCard(
    room: VoiceRoom,
    onUpdateSettings: (allowReactions: Boolean, allowAnimations: Boolean, spamLimitMs: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var reactionsEnabled by remember { mutableStateOf(room.allowReactions) }
    var animationsEnabled by remember { mutableStateOf(room.allowAnimations) }
    var spamLimit by remember { mutableStateOf(room.spamLimitCooldownMs) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1235)),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Live Reactions & Expressions Control",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Switch: Enable reactions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Enable Room Reactions", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Allow members to send interactive expressions", color = Color.Gray, fontSize = 9.sp)
                }
                Switch(
                    checked = reactionsEnabled,
                    onCheckedChange = {
                        reactionsEnabled = it
                        onUpdateSettings(it, animationsEnabled, spamLimit)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF00F0FF),
                        checkedTrackColor = Color(0xFFFF007F).copy(alpha = 0.5f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Switch: Enable animations
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Play Sound & Glow Effects", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Show glowing frames, bursts, and chimes", color = Color.Gray, fontSize = 9.sp)
                }
                Switch(
                    checked = animationsEnabled,
                    onCheckedChange = {
                        animationsEnabled = it
                        onUpdateSettings(reactionsEnabled, it, spamLimit)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF00F0FF),
                        checkedTrackColor = Color(0xFFFF007F).copy(alpha = 0.5f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Spam Limit select slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Spam Cooldown Limit", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("${spamLimit}ms", color = Color(0xFF00F0FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = spamLimit.toFloat(),
                    onValueChange = {
                        spamLimit = it.toLong().coerceIn(500L, 5000L)
                    },
                    onValueChangeFinished = {
                        onUpdateSettings(reactionsEnabled, animationsEnabled, spamLimit)
                    },
                    valueRange = 500f..5000f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFF007F),
                        activeTrackColor = Color(0xFF00F0FF)
                    )
                )
            }
        }
    }
}

// ==========================================
// COMPOSABLE: ADMIN CUSTOM PACK UPLOAD
// ==========================================

@Composable
fun AdminEmojiPackDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var emojiInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var soundTone by remember { mutableStateOf(ToneGenerator.TONE_PROP_BEEP) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F081D)),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Upload Custom InFriend Emoji Pack",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Name input
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Pack Expression Name", fontSize = 11.sp) },
                    textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00F0FF),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Emoji input
                OutlinedTextField(
                    value = emojiInput,
                    onValueChange = { emojiInput = it.take(2) }, // Limit to 1 emoji character
                    label = { Text("Pack Emoji (Single Emoji character)", fontSize = 11.sp) },
                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFF007F),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Synthesizer Tone Selection
                Text("Sound Synthesizer Pitch", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.align(Alignment.Start))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val tones = listOf(
                        "Beep" to ToneGenerator.TONE_PROP_BEEP,
                        "Alarm" to ToneGenerator.TONE_CDMA_HIGH_PBX_L,
                        "Notify" to ToneGenerator.TONE_SUP_CONFIRM
                    )
                    tones.forEach { (label, value) ->
                        val isSelected = soundTone == value
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(0xFFFF007F) else Color(0xFF1F1235))
                                .clickable {
                                    soundTone = value
                                    SoundSynthesizer.playTone(value)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = Color.Gray, fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            if (emojiInput.isNotEmpty() && nameInput.isNotEmpty()) {
                                ExpressionRegistry.customPacksList.add(
                                    RoomExpression(
                                        id = "custom_" + nameInput.lowercase().replace(" ", "_"),
                                        emoji = emojiInput,
                                        label = nameInput,
                                        type = "Custom",
                                        isPremium = true,
                                        soundTone = soundTone
                                    )
                                )
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F0FF)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add to Packs", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
