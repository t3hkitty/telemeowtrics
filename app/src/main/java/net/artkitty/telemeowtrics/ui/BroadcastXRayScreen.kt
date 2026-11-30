package net.artkitty.telemeowtrics.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Data model for a cataloged system broadcast with composite glyph annotation.
 */
data class BroadcastCatalogItem(
    val action: String,
    val peeRating: PeeChartRating,
    val subjectEmoji: String,
    val compositeGlyph: String,
    val plainTrigger: String,
    val legitimateUse: String,
    val monetizationAngle: String,
    val isAudhdNoise: Boolean = false
)

/**
 * Default sample items mirroring assets/broadcast_catalog.yaml for immediate Compose rendering.
 */
val DEFAULT_BROADCAST_ITEMS = listOf(
    // Tier 0
    BroadcastCatalogItem(
        action = "android.intent.action.TIME_TICK",
        peeRating = PeeChartRating.SNEEZE,
        subjectEmoji = "⌚",
        compositeGlyph = "🤧⌚",
        plainTrigger = "The system clock ticked forward by one minute.",
        legitimateUse = "Alarm clocks, system widgets, lockscreen clock rendering updates.",
        monetizationAngle = "Very low. Used by ad SDKs as a heartbeat keeper to wake up telemetry collection routines.",
        isAudhdNoise = true
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.CONFIGURATION_CHANGED",
        peeRating = PeeChartRating.SNEEZE,
        subjectEmoji = "📐",
        compositeGlyph = "🤧📐",
        plainTrigger = "Device orientation flipped or font scale / display density changed.",
        legitimateUse = "Apps adjusting responsive layout constraints and column counts.",
        monetizationAngle = "Negligible. Combined with screen dimensions for browser/canvas fingerprinting.",
        isAudhdNoise = true
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.CLOSE_SYSTEM_DIALOGS",
        peeRating = PeeChartRating.SNEEZE,
        subjectEmoji = "🚪",
        compositeGlyph = "🤧🚪",
        plainTrigger = "User pressed Home or opened Recent Apps.",
        legitimateUse = "Dismissing transient modal dropdowns, tooltips, or popups.",
        monetizationAngle = "Tracks session pause timestamps to gauge app switching habits.",
        isAudhdNoise = true
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.LOCALE_CHANGED",
        peeRating = PeeChartRating.SNEEZE,
        subjectEmoji = "🌐",
        compositeGlyph = "🤧🌐",
        plainTrigger = "User switched device language or regional formatting.",
        legitimateUse = "Reloading localized string resources and RTL layouts.",
        monetizationAngle = "Infers country and primary language for localized ad targeting.",
        isAudhdNoise = true
    ),
    // Tier 1
    BroadcastCatalogItem(
        action = "android.intent.action.HEADSET_PLUG",
        peeRating = PeeChartRating.SIP_OF_WATER,
        subjectEmoji = "🎧",
        compositeGlyph = "🙂🎧",
        plainTrigger = "Wired headphones or AUX cable plugged in or unplugged.",
        legitimateUse = "Audio players pausing playback or redirecting output channel.",
        monetizationAngle = "Infers commuting state, private listening sessions, or workstation docking.",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.media.AUDIO_BECOMING_NOISY",
        peeRating = PeeChartRating.SIP_OF_WATER,
        subjectEmoji = "🎧",
        compositeGlyph = "🙂🎧",
        plainTrigger = "Audio route disconnected while playing music.",
        legitimateUse = "Mandatory standard compliance: pausing audio playback to avoid blasting speakers.",
        monetizationAngle = "Detects environmental transitions (office to commute).",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.SCREEN_ON",
        peeRating = PeeChartRating.SIP_OF_WATER,
        subjectEmoji = "📱",
        compositeGlyph = "🙂📱",
        plainTrigger = "Display turned on (power button pressed or ambient lift-to-wake).",
        legitimateUse = "Resuming lightweight rendering, checking notification alerts.",
        monetizationAngle = "Tracks daily phone pickup frequency, sleep latency, and screen wake cycles.",
        isAudhdNoise = false
    ),
    // Tier 2
    BroadcastCatalogItem(
        action = "android.intent.action.BATTERY_CHANGED",
        peeRating = PeeChartRating.RAISED_EYEBROW,
        subjectEmoji = "🔋",
        compositeGlyph = "😐🔋",
        plainTrigger = "Battery percentage, charging status, temperature, or voltage changed.",
        legitimateUse = "Battery status monitors, deferring heavy sync until plugged in.",
        monetizationAngle = "Ride-hailing dynamic surge pricing (charging higher rates when battery is under 5%), battery health fingerprinting.",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.ACTION_POWER_CONNECTED",
        peeRating = PeeChartRating.RAISED_EYEBROW,
        subjectEmoji = "🔋",
        compositeGlyph = "😐🔋",
        plainTrigger = "Phone connected to charger (USB cable or wireless charging pad).",
        legitimateUse = "Triggering background backup, indexing, photo synchronization.",
        monetizationAngle = "Infers nighttime sleep routines, car dock commutes, or desk arrival.",
        isAudhdNoise = false
    ),
    // Tier 3
    BroadcastCatalogItem(
        action = "android.bluetooth.device.action.ACL_CONNECTED",
        peeRating = PeeChartRating.CROSSED_LEGS,
        subjectEmoji = "🎧",
        compositeGlyph = "😬🎧",
        plainTrigger = "Bluetooth low-level link established with an external peripheral.",
        legitimateUse = "Smartwatch, earbuds (e.g. Soundcore C30i), hearing aid, or car infotainment sync.",
        monetizationAngle = "Infers high-value hardware ownership (AirPods, Tesla, Garmin) and car presence.",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.MEDIA_SCANNER_SCAN_FILE",
        peeRating = PeeChartRating.CROSSED_LEGS,
        subjectEmoji = "📸",
        compositeGlyph = "😬📸",
        plainTrigger = "A new media file (photo, video, screenshot, or download) was written to disk.",
        legitimateUse = "Gallery apps indexing new camera photos.",
        monetizationAngle = "Signals camera usage, receipt downloads, or screenshots of competitor apps.",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.USER_PRESENT",
        peeRating = PeeChartRating.CROSSED_LEGS,
        subjectEmoji = "🔓",
        compositeGlyph = "😬🔓",
        plainTrigger = "User unlocked the device via fingerprint, PIN, pattern, or face unlock.",
        legitimateUse = "Triggering deferred push notifications and foreground tasks.",
        monetizationAngle = "Measures exact attentive eyeball sessions and immediate intent.",
        isAudhdNoise = false
    ),
    // Tier 4
    BroadcastCatalogItem(
        action = "android.net.wifi.SCAN_RESULTS",
        peeRating = PeeChartRating.HARD_SQUINCH,
        subjectEmoji = "📶",
        compositeGlyph = "😖📶",
        plainTrigger = "Wi-Fi scan completed; visible BSSIDs and signal strengths updated.",
        legitimateUse = "Selecting the best Wi-Fi access point or enterprise network handoff.",
        monetizationAngle = "Fine indoor triangulation: pinpoints which aisle in a store, conference booth, or restroom stall you are in without GPS.",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.intent.action.NEW_OUTGOING_CALL",
        peeRating = PeeChartRating.HARD_SQUINCH,
        subjectEmoji = "📞",
        compositeGlyph = "😖📞",
        plainTrigger = "A phone call is being dialed out.",
        legitimateUse = "VoIP dialer rerouting, enterprise call management.",
        monetizationAngle = "Competitor intelligence, financial/insurance broker interception, call telemetry.",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.location.PROVIDERS_CHANGED",
        peeRating = PeeChartRating.HARD_SQUINCH,
        subjectEmoji = "📍",
        compositeGlyph = "😖📍",
        plainTrigger = "GPS or network location provider was toggled on or off.",
        legitimateUse = "Navigation apps warning the user that location services are disabled.",
        monetizationAngle = "Detects location evasive behaviors and privacy-seeking states.",
        isAudhdNoise = false
    ),
    // Tier 5
    BroadcastCatalogItem(
        action = "net.artkitty.telemeowtrics.UNPROTECTED_LEAK",
        peeRating = PeeChartRating.FULL_SIREN,
        subjectEmoji = "🪪",
        compositeGlyph = "🚨🪪",
        plainTrigger = "Implicit intent with no component restriction carrying sensitive extras.",
        legitimateUse = "None. Malformed or dangerous architectural anti-pattern.",
        monetizationAngle = "Cross-app snooping, session token hijacking, credential scraping.",
        isAudhdNoise = false
    ),
    BroadcastCatalogItem(
        action = "android.provider.Telephony.SMS_RECEIVED",
        peeRating = PeeChartRating.FULL_SIREN,
        subjectEmoji = "🪪",
        compositeGlyph = "🚨🪪",
        plainTrigger = "Incoming SMS message received.",
        legitimateUse = "Default SMS app, 2FA autofill verification.",
        monetizationAngle = "2FA code interception, personal message scraping, financial transaction detection.",
        isAudhdNoise = false
    )
)

/**
 * Broadcast X-Ray Screen
 * Displays real-time and cataloged system broadcasts, annotated with Composite Pee Chart badges,
 * trigger explanations, and monetization threat breakdowns.
 */
@Composable
fun BroadcastXRayScreen(
    onBack: () -> Unit,
    onNavigateToBetterIfs: (BroadcastCatalogItem) -> Unit = {}
) {
    // AuDHD Noise Filter: default-ON to hide 🤧 Sneeze broadcasts
    var hideSneezeBroadcasts by remember { mutableStateOf(true) }
    var selectedTierFilter by remember { mutableStateOf<Int?>(null) }

    val filteredItems = remember(hideSneezeBroadcasts, selectedTierFilter) {
        DEFAULT_BROADCAST_ITEMS.filter { item ->
            if (hideSneezeBroadcasts && item.peeRating.tier == 0) {
                false
            } else if (selectedTierFilter != null) {
                item.peeRating.tier == selectedTierFilter
            } else {
                true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0A1C)) // Deep Kawaiian Dark
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "📡 Broadcast X-Ray",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Composite Glyph Privacy Scale & Leak Radar",
                    fontSize = 12.sp,
                    color = Color(0xFFC4B5FD)
                )
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28235C))
            ) {
                Text("Close", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AuDHD Noise Filter Chip (Default ON: Hide 🤧 Sneeze Tier 0)
        FilterChip(
            selected = hideSneezeBroadcasts,
            onClick = { hideSneezeBroadcasts = !hideSneezeBroadcasts },
            label = {
                Text(
                    text = if (hideSneezeBroadcasts) "🤧 Hiding Sneeze Heartbeats (Tier 0)" else "🤧 Showing Sneeze Heartbeats (Tier 0)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF10B981).copy(alpha = 0.25f),
                selectedLabelColor = Color(0xFF10B981),
                containerColor = Color(0xFF1E1B4B),
                labelColor = Color.LightGray
            ),
            border = FilterChipDefaults.filterChipBorder(
                borderColor = Color(0xFF10B981).copy(alpha = 0.6f),
                selectedBorderColor = Color(0xFF10B981)
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Tier Filter Chips with sample composite glyphs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PeeChartRating.entries.forEach { rating ->
                val isSelected = selectedTierFilter == rating.tier
                val sampleSubject = when (rating) {
                    PeeChartRating.SNEEZE -> "⌚"
                    PeeChartRating.SIP_OF_WATER -> "🎧"
                    PeeChartRating.RAISED_EYEBROW -> "🔋"
                    PeeChartRating.CROSSED_LEGS -> "🎧"
                    PeeChartRating.HARD_SQUINCH -> "📶"
                    PeeChartRating.FULL_SIREN -> "🪪"
                }
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isSelected) rating.badgeColor.copy(alpha = 0.35f) else Color(0xFF1E1B4B),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) rating.badgeColor else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            selectedTierFilter = if (isSelected) null else rating.tier
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${rating.emoji}$sampleSubject T${rating.tier}",
                        fontSize = 11.sp,
                        color = if (isSelected) rating.badgeColor else Color.LightGray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Broadcast List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredItems) { item ->
                BroadcastXRayCard(
                    item = item,
                    onClickBetterIf = { onNavigateToBetterIfs(item) }
                )
            }
        }
    }
}

/**
 * Individual Broadcast X-Ray Card with expandable leak analysis and prominent composite glyph.
 */
@Composable
fun BroadcastXRayCard(
    item: BroadcastCatalogItem,
    onClickBetterIf: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF18132E), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF2E2654), RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.compositeGlyph,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.action.substringAfterLast("."),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            PeeChartBadge(
                rating = item.peeRating,
                subjectEmoji = item.subjectEmoji,
                compact = true
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = item.action,
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = item.plainTrigger,
            color = Color(0xFFE5E7EB),
            fontSize = 12.sp
        )

        if (expanded) {
            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color(0xFF28235C))
            Spacer(modifier = Modifier.height(10.dp))

            // Legitimate Use
            Text(
                text = "✅ Legitimate OS/App Purpose:",
                color = Color(0xFF10B981),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.legitimateUse,
                color = Color(0xFFD1D5DB),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Monetization Angle
            Text(
                text = "💰 Ad-Tech & Surveillance Angle:",
                color = Color(0xFFEF4444),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.monetizationAngle,
                color = Color(0xFFFCA5A5),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Better-Ifs Trigger Button
            Button(
                onClick = onClickBetterIf,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
            ) {
                Text("⚡ Create Better-If Interceptor Rule", fontSize = 12.sp, color = Color.White)
            }
        }
    }
}
