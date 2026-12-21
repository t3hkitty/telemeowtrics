package net.artkitty.telemeowtrics.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.artkitty.telemeowtrics.MainActivity
import net.artkitty.telemeowtrics.vault.JrnlrMarkdownWriter
import org.yaml.snakeyaml.Yaml
import java.io.InputStreamReader

/**
 * Broadcast event state emitted to the Compose UI.
 */
data class BroadcastEvent(
    val id: String = System.currentTimeMillis().toString(),
    val action: String,
    val plainTitle: String,
    val peeTier: Int,
    val peeEmoji: String,
    val subjectEmoji: String,
    val compositeGlyph: String,
    val timestamp: Long = System.currentTimeMillis(),
    val timeFormatted: String,
    val commonTriggers: String,
    val legitimateUseCases: String,
    val commercialMonetizationVectors: String,
    val systemListeners: List<String> = emptyList(),
    val thirdPartyListeners: List<String> = emptyList(),
    val defaultSelectedActions: List<String> = emptyList(),
    var selectedActions: MutableList<String> = mutableListOf()
)

/**
 * Catalog entry schema parsed from broadcast_catalog.yaml
 */
data class CatalogEntry(
    val action: String,
    val plainTitle: String,
    val peeTier: Int,
    val peeEmoji: String,
    val subjectEmoji: String,
    val compositeGlyph: String,
    val cooldownMinutes: Int,
    val commonTriggers: String,
    val legitimateUseCases: String,
    val commercialMonetizationVectors: String,
    val defaultSelectedActions: List<String>
)

/**
 * BroadcastXRayService — Foreground Broadcast Interceptor & Listener Inspector
 */
class BroadcastXRayService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private val catalog = mutableMapOf<String, CatalogEntry>()
    private val lastLoggedTimestamps = mutableMapOf<String, Long>()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action ?: return
            handleBroadcast(action, intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        loadCatalog()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildForegroundNotification("Radar Active & Listening"))
        registerDynamicReceivers()
        _isRunning.value = true
        Log.i(TAG, "BroadcastXRayService created and listening on ${catalog.size} broadcasts.")
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(receiver)
        } catch (e: Exception) {
            Log.e(TAG, "Error unregistering receiver", e)
        }
        _isRunning.value = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun loadCatalog() {
        try {
            assets.open("broadcast_catalog.yaml").use { stream ->
                val yaml = Yaml()
                val data = yaml.load<Map<String, Any>>(InputStreamReader(stream))
                val broadcastsList = data["broadcasts"] as? List<Map<String, Any>> ?: return
                for (b in broadcastsList) {
                    val action = b["action"] as String
                    val entry = CatalogEntry(
                        action = action,
                        plainTitle = b["plain_title"] as? String ?: action.substringAfterLast("."),
                        peeTier = (b["pee_tier"] as? Number)?.toInt() ?: 0,
                        peeEmoji = b["pee_emoji"] as? String ?: "🤧",
                        subjectEmoji = b["subject_emoji"] as? String ?: "⌚",
                        compositeGlyph = b["composite_glyph"] as? String ?: "🤧⌚",
                        cooldownMinutes = (b["cooldown_minutes"] as? Number)?.toInt() ?: 0,
                        commonTriggers = b["common_triggers"] as? String ?: "",
                        legitimateUseCases = b["legitimate_use_cases"] as? String ?: "",
                        commercialMonetizationVectors = b["commercial_monetization_vectors"] as? String ?: "",
                        defaultSelectedActions = (b["default_selected_actions"] as? List<*>)?.map { it.toString() } ?: emptyList()
                    )
                    catalog[action] = entry
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading broadcast_catalog.yaml", e)
        }
    }

    private fun registerDynamicReceivers() {
        val filter = IntentFilter()
        for (action in catalog.keys) {
            filter.addAction(action)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
    }

    private fun handleBroadcast(action: String, intent: Intent) {
        val entry = catalog[action] ?: return
        val now = System.currentTimeMillis()

        // Check cooldown / Better-If debounce
        val lastLogged = lastLoggedTimestamps[action] ?: 0L
        val cooldownMillis = entry.cooldownMinutes * 60 * 1000L
        if (cooldownMillis > 0 && (now - lastLogged) < cooldownMillis) {
            Log.d(TAG, "Debounced broadcast $action (cooldown ${entry.cooldownMinutes}m)")
            return
        }
        lastLoggedTimestamps[action] = now

        serviceScope.launch {
            // Query installed listening apps via PackageManager
            val queryIntent = Intent(action)
            val flags = PackageManager.MATCH_DEFAULT_ONLY
            val resolveInfos = packageManager.queryBroadcastReceivers(queryIntent, flags)

            val systemList = mutableListOf<String>()
            val thirdPartyList = mutableListOf<String>()

            for (info in resolveInfos) {
                val pkgName = info.activityInfo?.packageName ?: continue
                try {
                    val appInfo = packageManager.getApplicationInfo(pkgName, 0)
                    val isSystem = (appInfo.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
                    if (isSystem) {
                        systemList.add(pkgName)
                    } else {
                        thirdPartyList.add(pkgName)
                    }
                } catch (e: Exception) {
                    thirdPartyList.add(pkgName)
                }
            }

            val totalListeners = systemList.size + thirdPartyList.size
            val event = BroadcastEvent(
                action = action,
                plainTitle = entry.plainTitle,
                peeTier = entry.peeTier,
                peeEmoji = entry.peeEmoji,
                subjectEmoji = entry.subjectEmoji,
                compositeGlyph = entry.compositeGlyph,
                timeFormatted = JrnlrMarkdownWriter.getPacificTime(),
                commonTriggers = entry.commonTriggers,
                legitimateUseCases = entry.legitimateUseCases,
                commercialMonetizationVectors = entry.commercialMonetizationVectors,
                systemListeners = systemList.distinct(),
                thirdPartyListeners = thirdPartyList.distinct(),
                defaultSelectedActions = entry.defaultSelectedActions,
                selectedActions = entry.defaultSelectedActions.toMutableList()
            )

            // Emit to StateFlow (keep latest 50 events)
            val currentList = _eventFeed.value.toMutableList()
            currentList.add(0, event)
            if (currentList.size > 50) currentList.removeAt(currentList.lastIndex)
            _eventFeed.value = currentList

            // Forward to JrnlrMarkdownWriter if configured
            val samplePkg = thirdPartyList.firstOrNull() ?: systemList.firstOrNull()
            JrnlrMarkdownWriter.appendEvent(
                context = applicationContext,
                compositeGlyph = entry.compositeGlyph,
                plainTitle = entry.plainTitle,
                action = action,
                peeTier = entry.peeTier,
                listenerCount = totalListeners,
                samplePackage = samplePkg
            )
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Broadcast X-Ray Radar",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors system broadcasts and resolves listener packages."
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(contentText: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, launchIntent, PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("📡 Telemeowtrics X-Ray")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "telemeowtrics_xray_channel"
        const val NOTIFICATION_ID = 20261

        private const val TAG = "BroadcastXRayService"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        private val _eventFeed = MutableStateFlow<List<BroadcastEvent>>(emptyList())
        val eventFeed: StateFlow<List<BroadcastEvent>> = _eventFeed.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, BroadcastXRayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, BroadcastXRayService::class.java))
        }
    }
}
