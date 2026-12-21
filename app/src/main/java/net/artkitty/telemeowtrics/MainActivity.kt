package net.artkitty.telemeowtrics

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.artkitty.telemeowtrics.service.BroadcastEvent
import net.artkitty.telemeowtrics.service.BroadcastXRayService
import net.artkitty.telemeowtrics.vault.JrnlrMarkdownWriter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TelemeowtricsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F0A1C) // Deep Kawaiian Dark
                ) {
                    TelemeowtricsMainScreen()
                }
            }
        }
    }
}

@Composable
fun TelemeowtricsTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = Color(0xFF8B5CF6),
        secondary = Color(0xFFC4B5FD),
        background = Color(0xFF0F0A1C),
        surface = Color(0xFF18132E),
        onPrimary = Color.White,
        onSecondary = Color(0xFF1E1B4B)
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@Composable
fun TelemeowtricsMainScreen() {
    val context = LocalContext.current
    val isRunning by BroadcastXRayService.isRunning.collectAsState()
    val eventFeed by BroadcastXRayService.eventFeed.collectAsState()

    var vaultUri by remember { mutableStateOf(JrnlrMarkdownWriter.getVaultUri(context)) }
    var hideSneeze by remember { mutableStateOf(true) }

    // SAF Directory Picker Contract
    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            JrnlrMarkdownWriter.saveVaultUri(context, uri)
            vaultUri = uri
            Toast.makeText(context, "AnyMD Vault Folder Mounted! 🐱", Toast.LENGTH_SHORT).show()
        }
    }

    val displayedEvents = remember(eventFeed, hideSneeze) {
        if (hideSneeze) {
            eventFeed.filter { it.peeTier > 0 }
        } else {
            eventFeed
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Bar: Vault Selector & Service Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📡 Telemeowtrics",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (vaultUri != null) "Vault: Mounted" else "Vault: Not Selected",
                    color = if (vaultUri != null) Color(0xFF10B981) else Color(0xFFEF4444),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Button(
                onClick = { folderPicker.launch(null) },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28235C))
            ) {
                Text(if (vaultUri != null) "Change Vault" else "Mount Vault", fontSize = 11.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Radar Service Toggle Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF18132E), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF2E2654), RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isRunning) "🟢 Radar Active & Intercepting" else "⚪ Radar Idle",
                    color = if (isRunning) Color(0xFF10B981) else Color.LightGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "Monitors OS broadcasts & logs to YYYY-MM-DD.md",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }
            Switch(
                checked = isRunning,
                onCheckedChange = { start ->
                    if (start) {
                        BroadcastXRayService.start(context)
                    } else {
                        BroadcastXRayService.stop(context)
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF8B5CF6),
                    checkedTrackColor = Color(0xFF8B5CF6).copy(alpha = 0.5f)
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // AuDHD Noise Filter Chip
        FilterChip(
            selected = hideSneeze,
            onClick = { hideSneeze = !hideSneeze },
            label = {
                Text(
                    text = if (hideSneeze) "🤧 Hiding Sneeze (Tier 0)" else "🤧 Showing Sneeze (Tier 0)",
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
                enabled = true,
                selected = hideSneeze,
                borderColor = Color(0xFF10B981).copy(alpha = 0.6f),
                selectedBorderColor = Color(0xFF10B981)
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Live Feed Header
        Text(
            text = "Live Broadcast X-Ray Stream (${displayedEvents.size} events):",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Event List
        if (displayedEvents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF150A24), RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Listening for broadcasts...\nToggle Wi-Fi, Bluetooth, or plug in charger to see events.",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayedEvents, key = { it.id }) { event ->
                    BroadcastEventCard(event = event)
                }
            }
        }
    }
}

@Composable
fun BroadcastEventCard(event: BroadcastEvent) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val tierColor = when (event.peeTier) {
        0 -> Color(0xFF10B981)
        1 -> Color(0xFF14B8A6)
        2 -> Color(0xFFF59E0B)
        3 -> Color(0xFFF97316)
        4 -> Color(0xFFEF4444)
        else -> Color(0xFF991B1B)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF18132E), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF2E2654), RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded }
            .padding(12.dp)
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
                // Pure Unicode Composite Glyph Pill
                Box(
                    modifier = Modifier
                        .background(tierColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .border(1.dp, tierColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = event.compositeGlyph,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = event.plainTitle,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "${event.timeFormatted} • ${event.action.substringAfterLast('.')}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            val totalListeners = event.systemListeners.size + event.thirdPartyListeners.size
            Text(
                text = "$totalListeners apps",
                color = if (event.thirdPartyListeners.isNotEmpty()) Color(0xFFF97316) else Color(0xFF10B981),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = event.commonTriggers,
            color = Color(0xFFD1D5DB),
            fontSize = 11.sp
        )

        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color(0xFF28235C))
            Spacer(modifier = Modifier.height(8.dp))

            // Legitimate vs. Commercial Monetization Drawer
            Text(
                text = "✅ Legitimate Use:",
                color = Color(0xFF10B981),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = event.legitimateUseCases,
                color = Color(0xFFE5E7EB),
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "💰 Monetization & Surveillance Threat:",
                color = Color(0xFFEF4444),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = event.commercialMonetizationVectors,
                color = Color(0xFFFCA5A5),
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Listening Package List
            Text(
                text = "📦 Active Listening Apps (${event.thirdPartyListeners.size} 3rd-party, ${event.systemListeners.size} system):",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            if (event.thirdPartyListeners.isNotEmpty()) {
                Text(
                    text = event.thirdPartyListeners.joinToString(", "),
                    color = Color(0xFFFBBF24),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            if (event.systemListeners.isNotEmpty()) {
                Text(
                    text = "System: " + event.systemListeners.take(5).joinToString(", ") + if (event.systemListeners.size > 5) "..." else "",
                    color = Color(0xFF6B7280),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Recommended Actions Checkboxes
            Text(
                text = "⚡ Recommended Actions:",
                color = Color(0xFFC4B5FD),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            val availableActions = listOf(
                "log_jrnlr_md" to "Log to daily YYYY-MM-DD.md",
                "index_zettel_zip" to "Index in .vaultr/zettel_sidecars.zip",
                "ifw_block_trackers" to "IFW: Block non-essential tracker packages",
                "ifw_smart_allowlist" to "IFW: Allowlist legitimate media players"
            )

            availableActions.forEach { (actionKey, actionLabel) ->
                var isChecked by remember { mutableStateOf(event.selectedActions.contains(actionKey)) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isChecked = !isChecked
                            if (isChecked) event.selectedActions.add(actionKey) else event.selectedActions.remove(actionKey)
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = {
                            isChecked = it
                            if (isChecked) event.selectedActions.add(actionKey) else event.selectedActions.remove(actionKey)
                        },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF8B5CF6))
                    )
                    Text(actionLabel, color = Color.White, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "Approved ${event.selectedActions.size} actions for ${event.compositeGlyph}!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
            ) {
                Text("Approve ${event.selectedActions.size} Actions", fontSize = 12.sp, color = Color.White)
            }
        }
    }
}
