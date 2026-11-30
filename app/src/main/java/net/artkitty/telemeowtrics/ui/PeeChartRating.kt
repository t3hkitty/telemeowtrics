package net.artkitty.telemeowtrics.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import android.graphics.BitmapFactory

/**
 * PeeChartRating — 6-Tier Privacy Rating Scale (pee_tier: 0..5)
 *
 * Tier 0: 🤧 Sneeze (Innocuous OS heartbeats / benign state)
 * Tier 1: 🙂 Sip of Water (Low concern / peripheral state or audio routes)
 * Tier 2: 😐 Raised Eyebrow (Moderate / power, battery, storage, dock state)
 * Tier 3: 😬 Crossed Legs (Personal / Bluetooth ACL, file scanner, screen unlock)
 * Tier 4: 😖 Hard Squinch (Baseline: "GMaps knows you're peeing" - Wi-Fi/Cell scan, outgoing call, location providers)
 * Tier 5: 🚨 Full Siren (Critical leak - sensitive unprotected implicit broadcasts)
 */
enum class PeeChartRating(
    val tier: Int,
    val emoji: String,
    val label: String,
    val badgeColor: Color,
    val description: String
) {
    SNEEZE(
        tier = 0,
        emoji = "🤧",
        label = "Sneeze",
        badgeColor = Color(0xFF10B981), // Mint / Emerald
        description = "Innocuous OS heartbeat. Benign clock or configuration changes."
    ),
    SIP_OF_WATER(
        tier = 1,
        emoji = "🙂",
        label = "Sip of Water",
        badgeColor = Color(0xFF14B8A6), // Teal
        description = "Low concern. Peripheral route changes, screen wake/sleep cycles."
    ),
    RAISED_EYEBROW(
        tier = 2,
        emoji = "😐",
        label = "Raised Eyebrow",
        badgeColor = Color(0xFFF59E0B), // Lavender-Yellow / Amber
        description = "Moderate. Battery level, power connection, storage capacity."
    ),
    CROSSED_LEGS(
        tier = 3,
        emoji = "😬",
        label = "Crossed Legs",
        badgeColor = Color(0xFFF97316), // Orange
        description = "Personal. Bluetooth peripheral pairing, screen unlock, file scans."
    ),
    HARD_SQUINCH(
        tier = 4,
        emoji = "😖",
        label = "Hard Squinch",
        badgeColor = Color(0xFFEF4444), // Coral / Red
        description = "High concern. Baseline: 'GMaps knows you're peeing' (Wi-Fi scans, calls, location)."
    ),
    FULL_SIREN(
        tier = 5,
        emoji = "🚨",
        label = "Full Siren",
        badgeColor = Color(0xFF991B1B), // Deep Crimson
        description = "Critical leak. Unprotected implicit broadcasts carrying sensitive extras."
    );

    companion object {
        fun fromTier(tier: Int): PeeChartRating {
            return entries.firstOrNull { it.tier == tier } ?: SNEEZE
        }

        fun fromAction(action: String): PeeChartRating {
            return when {
                action.contains("TIME_TICK") || 
                action.contains("TIME_SET") || 
                action.contains("CONFIGURATION_CHANGED") || 
                action.contains("CLOSE_SYSTEM_DIALOGS") || 
                action.contains("LOCALE_CHANGED") ||
                action.contains("TIMEZONE_CHANGED") -> SNEEZE

                action.contains("HEADSET_PLUG") || 
                action.contains("AUDIO_BECOMING_NOISY") || 
                action.contains("SCREEN_ON") || 
                action.contains("SCREEN_OFF") -> SIP_OF_WATER

                action.contains("BATTERY_CHANGED") || 
                action.contains("ACTION_POWER_CONNECTED") || 
                action.contains("ACTION_POWER_DISCONNECTED") || 
                action.contains("DEVICE_STORAGE_LOW") -> RAISED_EYEBROW

                action.contains("ACL_CONNECTED") || 
                action.contains("ACL_DISCONNECTED") || 
                action.contains("MEDIA_SCANNER_SCAN_FILE") || 
                action.contains("USER_PRESENT") -> CROSSED_LEGS

                action.contains("WIFI_STATE_CHANGED") || 
                action.contains("SCAN_RESULTS") || 
                action.contains("NEW_OUTGOING_CALL") || 
                action.contains("PROVIDERS_CHANGED") -> HARD_SQUINCH

                action.contains("UNPROTECTED_LEAK") || 
                action.contains("SMS_RECEIVED") -> FULL_SIREN

                else -> SNEEZE
            }
        }

        fun subjectEmojiForAction(action: String): String {
            return when {
                action.contains("TIME_TICK") || action.contains("TIME_SET") || action.contains("TIMEZONE_CHANGED") -> "⌚"
                action.contains("CONFIGURATION_CHANGED") -> "📐"
                action.contains("CLOSE_SYSTEM_DIALOGS") -> "🚪"
                action.contains("LOCALE_CHANGED") -> "🌐"
                action.contains("HEADSET_PLUG") || action.contains("AUDIO_BECOMING_NOISY") || action.contains("ACL_CONNECTED") || action.contains("ACL_DISCONNECTED") -> "🎧"
                action.contains("SCREEN_ON") || action.contains("SCREEN_OFF") -> "📱"
                action.contains("BATTERY_CHANGED") || action.contains("ACTION_POWER_CONNECTED") || action.contains("ACTION_POWER_DISCONNECTED") -> "🔋"
                action.contains("DEVICE_STORAGE_LOW") -> "💾"
                action.contains("MEDIA_SCANNER_SCAN_FILE") -> "📸"
                action.contains("USER_PRESENT") -> "🔓"
                action.contains("WIFI_STATE_CHANGED") || action.contains("SCAN_RESULTS") -> "📶"
                action.contains("NEW_OUTGOING_CALL") -> "📞"
                action.contains("PROVIDERS_CHANGED") -> "📍"
                action.contains("UNPROTECTED_LEAK") || action.contains("SMS_RECEIVED") -> "🪪"
                else -> "📡"
            }
        }

        fun resolveCompositeGlyph(action: String): String {
            val rating = fromAction(action)
            val subject = subjectEmojiForAction(action)
            return "${rating.emoji}${subject}"
        }
    }
}

/**
 * KitStickerStudio Badge Hook Resolver
 * Resolves local fused sticker PNGs from the vault (.vaultr/stickers/<glyph>.png or KitStickerStudio exports)
 */
object KitStickerStudioResolver {
    private val stickerCacheDirs = listOf(
        "/sdcard/Documents/Vault/.vaultr/stickers",
        "/sdcard/Documents/KitStickerStudio/badges",
        "M:/meow-vault/.vaultr/stickers"
    )

    fun resolveStickerFile(compositeGlyph: String): File? {
        val safeName = compositeGlyph.replace(Regex("[^a-zA-Z0-9_\\-\\u0080-\\uFFFF]"), "_")
        for (dir in stickerCacheDirs) {
            val candidate = File(dir, "$safeName.png")
            if (candidate.exists() && candidate.canRead()) {
                return candidate
            }
        }
        return null
    }
}

/**
 * Visual Composite Pee Chart Badge Component
 * Renders the "${peeEmoji}${subjectEmoji}" composite glyph (or fused KitStickerStudio PNG if available).
 */
@Composable
fun PeeChartBadge(
    rating: PeeChartRating,
    modifier: Modifier = Modifier,
    subjectEmoji: String? = null,
    compact: Boolean = false
) {
    val composite = remember(rating, subjectEmoji) {
        if (subjectEmoji != null) "${rating.emoji}$subjectEmoji" else rating.emoji
    }

    val stickerFile = remember(composite) {
        KitStickerStudioResolver.resolveStickerFile(composite)
    }

    Row(
        modifier = modifier
            .background(
                color = rating.badgeColor.copy(alpha = 0.18f),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = rating.badgeColor.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (stickerFile != null) {
            val bitmap = remember(stickerFile) {
                BitmapFactory.decodeFile(stickerFile.absolutePath)?.asImageBitmap()
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = composite,
                    modifier = Modifier.size(if (compact) 16.dp else 20.dp)
                )
            } else {
                Text(
                    text = composite,
                    fontSize = if (compact) 12.sp else 14.sp
                )
            }
        } else {
            Text(
                text = composite,
                fontSize = if (compact) 12.sp else 14.sp
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "T${rating.tier}: ${rating.label}",
            color = rating.badgeColor,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}
