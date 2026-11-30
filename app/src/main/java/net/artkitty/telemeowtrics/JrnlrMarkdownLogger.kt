package net.artkitty.telemeowtrics

import android.content.Context
import android.util.Log
import net.artkitty.telemeowtrics.ui.KitStickerStudioResolver
import net.artkitty.telemeowtrics.ui.PeeChartRating
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * JrnlrMarkdownLogger — Append-Only Daily Markdown Telemetry Stream
 *
 * Implements the Zero-Mutation Sidecar Invariant:
 * Appends human-readable composite glyph log bullets to [YYYYMMDD]_telemeowtrics.md
 * while persisting full metric dictionaries to [YYYYMMDD]_telemeowtrics.anymd.yaml.
 *
 * Log format:
 * * **HH:mm** — [composite_glyph] `[ACTION_NAME]` (*Tier [N] • [detail]*)
 * Example:
 * * **15:14** — 🤧⌚ `TIME_TICK` (*Tier 0: Innocuous clock tick • 0 trackers notified*)
 * * **15:18** — 😬🎧 `ACL_CONNECTED` (`Soundcore C30i`) (*Tier 3 • Gatekeeper blocked 11 ad SDKs*)
 * * **15:22** — 😖📶 `WIFI_STATE_CHANGE` (*Tier 4 • Quarantined to jrnlr vault*)
 */
object JrnlrMarkdownLogger {

    private const val TAG = "JrnlrLogger"
    private val PST = TimeZone.getTimeZone("America/Los_Angeles")

    fun getPacificDateStamp(date: Date = Date()): String {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.US)
        sdf.timeZone = PST
        return sdf.format(date)
    }

    fun getPacificTimeString(date: Date = Date()): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.US)
        sdf.timeZone = PST
        return sdf.format(date)
    }

    fun getPacificIsoTimestamp(date: Date = Date()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss-08:00", Locale.US)
        sdf.timeZone = PST
        return sdf.format(date)
    }

    /**
     * Resolves target vault directories with graceful fallback:
     * 1. /sdcard/Documents/Vault/telemetry/ (POSIX primary)
     * 2. Context.getExternalFilesDir(null)/device-vault/telemetry/ (App-private fallback)
     */
    fun resolveTelemetryDir(context: Context): File {
        val preferredDir = File("/sdcard/Documents/Vault/telemetry")
        if (preferredDir.exists() && preferredDir.canWrite()) {
            return preferredDir
        }
        val externalFiles = context.getExternalFilesDir(null)
        val fallbackDir = File(externalFiles, "device-vault/telemetry")
        if (!fallbackDir.exists()) fallbackDir.mkdirs()
        return fallbackDir
    }

    /**
     * Appends a telemetry event entry to the daily Markdown journal and paired YAML sidecar.
     */
    fun logBroadcastEvent(
        context: Context,
        action: String,
        extraDetail: String? = null,
        blockedTrackersCount: Int = 0,
        customSubjectEmoji: String? = null
    ) {
        val now = Date()
        val dateStamp = getPacificDateStamp(now)
        val timeString = getPacificTimeString(now)
        val isoTimestamp = getPacificIsoTimestamp(now)

        val rating = PeeChartRating.fromAction(action)
        val subjectEmoji = customSubjectEmoji ?: PeeChartRating.subjectEmojiForAction(action)
        val compositeGlyph = "${rating.emoji}${subjectEmoji}"

        val shortAction = action.substringAfterLast(".")

        // Format bullet description
        val detailSegment = when {
            extraDetail != null && blockedTrackersCount > 0 -> 
                "(`$extraDetail`) (*Tier ${rating.tier} • Gatekeeper blocked $blockedTrackersCount ad SDKs*)"
            extraDetail != null -> 
                "(`$extraDetail`) (*Tier ${rating.tier}: ${rating.label}*)"
            rating.tier == 0 -> 
                "(*Tier 0: Innocuous clock tick • 0 trackers notified*)"
            rating.tier == 4 -> 
                "(*Tier 4 • Quarantined to jrnlr vault*)"
            rating.tier == 5 -> 
                "(*Tier 5: Full Siren • Unprotected implicit intent quarantined*)"
            blockedTrackersCount > 0 -> 
                "(*Tier ${rating.tier} • Gatekeeper blocked $blockedTrackersCount ad SDKs*)"
            else -> 
                "(*Tier ${rating.tier}: ${rating.label}*)"
        }

        // Check if KitStickerStudio has a custom fused PNG badge
        val stickerFile = KitStickerStudioResolver.resolveStickerFile(compositeGlyph)
        val stickerAnnotation = if (stickerFile != null) " <!-- sticker:${stickerFile.name} -->" else ""

        val bulletLine = "* **$timeString** — $compositeGlyph `$shortAction` $detailSegment$stickerAnnotation\n"

        // 1. Append to [YYYYMMDD]_telemeowtrics.md
        val targetDir = resolveTelemetryDir(context)
        val mdFile = File(targetDir, "${dateStamp}_telemeowtrics.md")
        val isNewFile = !mdFile.exists()

        try {
            FileWriter(mdFile, true).use { writer ->
                if (isNewFile) {
                    writer.write("# Telemeowtrics Daily Log — $dateStamp\n\n")
                    writer.write("Zero-Mutation Privacy Radar & Somatic Ingress Stream.\n\n")
                    writer.write("## Telemetry Events\n\n")
                }
                writer.write(bulletLine)
            }
            Log.d(TAG, "Logged to MD: $bulletLine")
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing to ${mdFile.absolutePath}", e)
        }

        // 2. Append structured entry to paired YAML sidecar [YYYYMMDD]_telemeowtrics.anymd.yaml
        val yamlFile = File(targetDir, "${dateStamp}_telemeowtrics.anymd.yaml")
        val isNewYaml = !yamlFile.exists()

        try {
            FileWriter(yamlFile, true).use { writer ->
                if (isNewYaml) {
                    writer.write("---\n")
                    writer.write("date: \"$dateStamp\"\n")
                    writer.write("timezone: \"America/Los_Angeles\"\n")
                    writer.write("events:\n")
                }
                writer.write("  - timestamp: \"$isoTimestamp\"\n")
                writer.write("    action: \"$action\"\n")
                writer.write("    short_action: \"$shortAction\"\n")
                writer.write("    pee_tier: ${rating.tier}\n")
                writer.write("    composite_glyph: \"$compositeGlyph\"\n")
                if (extraDetail != null) {
                    writer.write("    detail: \"$extraDetail\"\n")
                }
                writer.write("    blocked_trackers: $blockedTrackersCount\n")
                if (stickerFile != null) {
                    writer.write("    sticker_badge: \"${stickerFile.absolutePath}\"\n")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing to ${yamlFile.absolutePath}", e)
        }
    }
}
