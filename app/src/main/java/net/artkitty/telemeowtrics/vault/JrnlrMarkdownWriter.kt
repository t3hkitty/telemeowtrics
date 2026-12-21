package net.artkitty.telemeowtrics.vault

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * JrnlrMarkdownWriter — Storage Access Framework (SAF) Vault Append Writer
 *
 * Atomically creates or appends to `YYYY-MM-DD.md` in the user's selected AnyMD vault directory.
 * Bullet format:
 * - **HH:mm** — <composite_glyph> **<plain_title>** (`<action>`) • *Pee Tier <pee_tier> • <listener_count> apps listening*
 *
 * Maintains a collapsible daily roll-up section:
 * ## [YYYYMMDD-2359] Daily Context Roll-Up
 */
object JrnlrMarkdownWriter {

    private const val TAG = "JrnlrWriter"
    private const val PREFS_NAME = "telemeowtrics_prefs"
    private const val KEY_VAULT_URI = "vault_tree_uri"
    private val PST = TimeZone.getTimeZone("America/Los_Angeles")

    fun getVaultUri(context: Context): Uri? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val uriStr = prefs.getString(KEY_VAULT_URI, null) ?: return null
        return Uri.parse(uriStr)
    }

    fun saveVaultUri(context: Context, uri: Uri) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_VAULT_URI, uri.toString()).apply()
    }

    fun getPacificDate(date: Date = Date()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = PST
        return sdf.format(date)
    }

    fun getPacificZettelDate(date: Date = Date()): String {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.US)
        sdf.timeZone = PST
        return sdf.format(date)
    }

    fun getPacificTime(date: Date = Date()): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.US)
        sdf.timeZone = PST
        return sdf.format(date)
    }

    /**
     * Appends a single broadcast microlog bullet to YYYY-MM-DD.md
     */
    fun appendEvent(
        context: Context,
        compositeGlyph: String,
        plainTitle: String,
        action: String,
        peeTier: Int,
        listenerCount: Int,
        samplePackage: String? = null
    ) {
        val treeUri = getVaultUri(context)
        if (treeUri == null) {
            Log.w(TAG, "No vault tree URI configured via SAF. Microlog deferred.")
            return
        }

        val now = Date()
        val fileName = "${getPacificDate(now)}.md"
        val timeString = getPacificTime(now)
        val zettelDate = getPacificZettelDate(now)

        val detailSegment = if (samplePackage != null) " (e.g. `$samplePackage`)" else ""
        val bullet = "- **$timeString** — $compositeGlyph **$plainTitle** (`$action`) • *Pee Tier $peeTier • $listenerCount apps listening*$detailSegment\n"

        try {
            val rootDir = DocumentFile.fromTreeUri(context, treeUri) ?: return
            var file = rootDir.findFile(fileName)
            val isNew = (file == null)

            if (isNew) {
                file = rootDir.createFile("text/markdown", fileName) ?: return
            }

            file?.uri?.let { fileUri ->
                context.contentResolver.openOutputStream(fileUri, "wa")?.use { os ->
                    OutputStreamWriter(os, Charsets.UTF_8).use { writer ->
                        if (isNew) {
                            writer.write("# AnyMD Daily Log — ${getPacificDate(now)}\n\n")
                            writer.write("tags: telemeowtrics, privacy-radar, broadcast-xray\n\n")
                            writer.write("## [$zettelDate-0000] Ingress Stream\n\n")
                        }
                        writer.write(bullet)
                    }
                }
            }
            Log.d(TAG, "Successfully logged: $bullet")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to write microlog to SAF vault", e)
        }
    }

    /**
     * Updates or creates the daily collapsible summary section
     */
    fun updateDailyRollUp(context: Context, summaryMarkdown: String) {
        val treeUri = getVaultUri(context) ?: return
        val now = Date()
        val fileName = "${getPacificDate(now)}.md"
        val zettelDate = getPacificZettelDate(now)

        try {
            val rootDir = DocumentFile.fromTreeUri(context, treeUri) ?: return
            val file = rootDir.findFile(fileName) ?: return

            val rollUpBlock = "\n\n<details>\n<summary>## [${zettelDate}-2359] Daily Context Roll-Up</summary>\n\n$summaryMarkdown\n\n</details>\n"

            context.contentResolver.openOutputStream(file.uri, "wa")?.use { os ->
                OutputStreamWriter(os, Charsets.UTF_8).use { writer ->
                    writer.write(rollUpBlock)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed updating roll-up", e)
        }
    }
}
