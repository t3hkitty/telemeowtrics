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
 * Data model for a Better-If automation condition.
 */
data class BetterIfRule(
    val id: String,
    val targetBroadcastAction: String,
    val peeRating: PeeChartRating,
    val subjectEmoji: String,
    val compositeGlyph: String,
    val conditionLabel: String,
    val reactionAction: String,
    var isEnabled: Boolean = true
)

/**
 * Better-Ifs Screen
 * Automation trigger builder allowing users to bind high-concern broadcasts (or suppress benign noise)
 * to local actions like mock sensor spoofing, vibration alerts, or immediate vault log entries.
 */
@Composable
fun BetterIfsScreen(
    onBack: () -> Unit,
    initialTargetAction: String? = null
) {
    var hideSneezeBroadcasts by remember { mutableStateOf(true) }
    var selectedAction by remember { mutableStateOf(initialTargetAction ?: "android.net.wifi.SCAN_RESULTS") }

    val rules = remember {
        mutableStateListOf(
            BetterIfRule(
                id = "rule-1",
                targetBroadcastAction = "android.net.wifi.SCAN_RESULTS",
                peeRating = PeeChartRating.HARD_SQUINCH,
                subjectEmoji = "📶",
                compositeGlyph = "😖📶",
                conditionLabel = "IF WiFi scan detects commercial BSSID",
                reactionAction = "THEN Spoof random MAC & fire #restroom somatic alert",
                isEnabled = true
            ),
            BetterIfRule(
                id = "rule-2",
                targetBroadcastAction = "android.bluetooth.device.action.ACL_DISCONNECTED",
                peeRating = PeeChartRating.CROSSED_LEGS,
                subjectEmoji = "🎧",
                compositeGlyph = "😬🎧",
                conditionLabel = "IF Car Bluetooth disconnects",
                reactionAction = "THEN Auto-log parking timestamp & start sensory calm timer",
                isEnabled = true
            ),
            BetterIfRule(
                id = "rule-3",
                targetBroadcastAction = "android.intent.action.BATTERY_CHANGED",
                peeRating = PeeChartRating.RAISED_EYEBROW,
                subjectEmoji = "🔋",
                compositeGlyph = "😐🔋",
                conditionLabel = "IF Battery drops below 5%",
                reactionAction = "THEN Mask battery percentage from ride-hailing apps",
                isEnabled = false
            ),
            BetterIfRule(
                id = "rule-4",
                targetBroadcastAction = "android.intent.action.TIME_TICK",
                peeRating = PeeChartRating.SNEEZE,
                subjectEmoji = "⌚",
                compositeGlyph = "🤧⌚",
                conditionLabel = "IF Minute tick occurs while in Deep Work",
                reactionAction = "THEN Discard telemetry & suppress CPU wake lock",
                isEnabled = true
            )
        )
    }

    val visibleRules = remember(hideSneezeBroadcasts, rules) {
        rules.filter { rule ->
            if (hideSneezeBroadcasts && rule.peeRating.tier == 0) false else true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0A1C))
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
                    text = "⚡ Better-Ifs Picker",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Composite Glyph Event Triggers & Privacy Interceptors",
                    fontSize = 12.sp,
                    color = Color(0xFFC4B5FD)
                )
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28235C))
            ) {
                Text("Back", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AuDHD Noise Filter Chip
        FilterChip(
            selected = hideSneezeBroadcasts,
            onClick = { hideSneezeBroadcasts = !hideSneezeBroadcasts },
            label = {
                Text(
                    text = if (hideSneezeBroadcasts) "🤧 Hiding Sneeze Rules (Tier 0)" else "🤧 Showing Sneeze Rules (Tier 0)",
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

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Active Interceptor Rules:",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Rule List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleRules) { rule ->
                BetterIfRuleCard(
                    rule = rule,
                    onToggle = { rule.isEnabled = !rule.isEnabled }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Rule Creator Box
        val resolvedSubject = PeeChartRating.subjectEmojiForAction(selectedAction)
        val resolvedGlyph = PeeChartRating.resolveCompositeGlyph(selectedAction)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF18132E), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = resolvedGlyph, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Quick Interceptor: ${selectedAction.substringAfterLast('.')}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            PeeChartBadge(
                rating = PeeChartRating.fromAction(selectedAction),
                subjectEmoji = resolvedSubject,
                compact = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    rules.add(
                        BetterIfRule(
                            id = "rule-${System.currentTimeMillis()}",
                            targetBroadcastAction = selectedAction,
                            peeRating = PeeChartRating.fromAction(selectedAction),
                            subjectEmoji = resolvedSubject,
                            compositeGlyph = resolvedGlyph,
                            conditionLabel = "IF ${selectedAction.substringAfterLast('.')}",
                            reactionAction = "THEN Log to daily [YYYYMMDD]_telemeowtrics.md & vibrate",
                            isEnabled = true
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
            ) {
                Text("Arm Interceptor Rule ($resolvedGlyph)", fontSize = 12.sp, color = Color.White)
            }
        }
    }
}

@Composable
fun BetterIfRuleCard(
    rule: BetterIfRule,
    onToggle: () -> Unit
) {
    var isChecked by remember { mutableStateOf(rule.isEnabled) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF18132E), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF2E2654), RoundedCornerShape(16.dp))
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
                    text = rule.compositeGlyph,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = rule.targetBroadcastAction.substringAfterLast("."),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            PeeChartBadge(
                rating = rule.peeRating,
                subjectEmoji = rule.subjectEmoji,
                compact = true
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = rule.conditionLabel,
            color = Color(0xFFC4B5FD),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = rule.reactionAction,
            color = Color(0xFFD1D5DB),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isChecked) "● Rule Armed & Listening" else "○ Rule Inactive",
                color = if (isChecked) Color(0xFF10B981) else Color(0xFF6B7280),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Switch(
                checked = isChecked,
                onCheckedChange = {
                    isChecked = it
                    onToggle()
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF8B5CF6),
                    checkedTrackColor = Color(0xFF8B5CF6).copy(alpha = 0.5f)
                )
            )
        }
    }
}
