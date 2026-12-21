# Telemeowtrics (`net.artkitty.telemeowtrics`)
**Timestamp:** `2026-11-30T16:45:00-08:00`  
**License:** AGPL-3.0

Lightweight, native Android Fused Privacy & Telemetry Bus (`:fragments:telemeowtrics-core`) for `net.artkitty.anymd`. Captures system events across all capture streams once, evaluates privacy impact on the **Pee Chart Scale (`0..5`)**, formats events with pure native Unicode composite glyphs (`${peeEmoji}${subjectEmoji}`), resolves active listening applications with heuristic "Why" explanations, and appends append-only microlog bullets to `YYYY-MM-DD.md` inside user-configurable SAF vault subfolders.

---

## 1. Architectural Capabilities

1. **Stream 1 — Status Bar Notifications & Bidirectional Correlator (`JrnlrNotificationListener.kt`, `NotificationCleanerEngine.kt`, `NotificationCorrelator.kt`, `NotificationRuleSheet.kt`)**:
   - Captures incoming notifications while filtering self-notifications, ongoing foreground services, and per-app muted packages.
   - Evaluates bidirectional sliding-window `correlations:` from `.vaultr/notification_rules.yaml` (e.g., Google Maps arrival + Lorex driveway person within 180s) in either order (Anchor-First OR Absorbed-First), retroactively auto-dismissing the redundant alert from the Android tray and collapsing into one annotated `YYYY-MM-DD.md` line via its `<!-- id:tm_<8hex> -->` anchor.
   - Masks 4–8 digit OTP codes (`[REDACTED-OTP]`) and exposes `dumpActiveTrayNotifications()`.
   - Emits as `😐🔔` (**Pee Tier 2**) or merged correlation glyphs (e.g. `🙂🏡`, **Pee Tier 1**).
2. **Stream 2 — Incoming & Outgoing SMS (`SmsHistoryAndLiveObserver.kt`)**:
   - `ContentObserver` on `content://sms` deduplicated by `_id` with independent Inbox/Sent toggles.
   - `MESSAGE_TYPE_INBOX` -> `🚨🪪` (**Pee Tier 5**, OTP-sanitized); `MESSAGE_TYPE_SENT` -> `🚨📩` (**Pee Tier 4**).
3. **Stream 3 — Background Clipboard (`ClipboardCaptureManager.kt`)**:
   - 1500ms debounced listener guarding against `ClipDescription.EXTRA_IS_SENSITIVE`.
   - Logs clean text/URLs as `😐📋` (**Pee Tier 2**) and saves `image/*` clips into `<Vault>/<attachmentsSubfolder>/<md5>.<ext>` + atomic `.vaultr/zettel_sidecars.zip` sidecars as `😬🖼️` (**Pee Tier 3**).
4. **Stream 4 — Broadcast X-Ray, Receiver "Why" Guesser & Peripherals (`BroadcastXRayService.kt`, `BroadcastAuditor.kt`, `ReceiverReasonGuesser.kt`, `BluetoothBatteryWatcher.kt`, `ScreenshotContentObserver.kt`, `PlacesManager.kt`)**:
   - Uses `QUERY_ALL_PACKAGES` + optional Root/Shizuku dynamic receiver lookup to classify listeners (`System`, `Expected`, `Background Sync`, `Analytics/Ad SDK`, `Safelisted`) with plain-English "Why" guesses.
   - Tracks pinned Bluetooth peripheral battery levels (`😐🔋`), appends last-known battery % on `ACL_DISCONNECTED` to diagnose lost vs. died, and raises an immediate high-priority `🔒 BT Proximity Bypass Disabled` alert when an Unlock Bypass device (e.g. Mi Band) disconnects (auto-clearing on reconnect).
   - Tracks finalized MediaStore screenshots (`😬📸`, `IS_PENDING == 0`) and `.vaultr/places.yaml` Named Geofences (`😖📍`).
5. **3-Section Settings & Privilege Detector (`TelemeowtricsSettingsScreen.kt`, `PrivilegeDetector.kt`, `TelemeowtricsSettingsStore.kt`)**:
   - **Section A**: Non-blocking Root (`uid=0`) & Shizuku (`UID 2000`) probe with 1-tap elevated AppOps grant.
   - **Section B**: Individual toggles, live permission pills with system deep-links, per-app notification mute dialog, `.vaultr/places.yaml` pin manager, and per-sensor **Test Write** buttons.
   - **Section C**: Editable SAF relative subfolders (`dailyLogsSubfolder`, `attachmentsSubfolder`, `vaultrSidecarSubfolder`) with automatic `DocumentFile.createDirectory` creation and live path previews.
6. **Reversible Test Data Rule & Multi-Select Batch Deletion (`BatchEntryCleaner.kt`, `TestDataPurgeManager.kt`, `BroadcastXRayStreamScreen.kt`)**:
   - Every event receives a deterministic short ID (`tm_<8hex>`) stamped as `<!-- id:tm_<8hex> -->` in `YYYY-MM-DD.md`. Test writes and sample backfills additionally stamp `<!-- telemeowtrics:test-entry -->`, `test_<md5>.<ext>`, and `is_test_data: true` in `.vaultr/zettel_sidecars.zip`.
   - Multi-Select Checkboxes (`☑️ Select` chip or card long-press) with **Select All**, **Select Test Only**, **Clear**, sticky bottom **🗑️ Delete Selected** + **🧹 Purge All Test** bar, confirmation dialog, and a 5-second **Undo** Snackbar.

7. **Biometric & Proximity Lockdown (`BiometricLockdownManager.kt`, `AnyMdLockAdminReceiver.kt`, `PanicGestureDetector.kt`, `PanicLockTileService.kt`)**:
   - Minimal `<force-lock />` Device Admin (`res/xml/device_admin_lock.xml` — zero wipe permissions) invoking `DevicePolicyManager.lockNow()` to force strong PIN/password auth and disable fingerprint, face, and Mi Band Extend Unlock bypasses (`🚨🔒`, Pee Tier 5).
   - Supports Sensitive / Law Enforcement Zone geofences (`risk_zone: true`, `radius_meters: 250`, GeoJSON/Overpass POI import), Headset Triple-Tap panic (`MediaSession`), Mi Band Find Phone / rapid disconnect panic, and the OxygenOS **`🔒 Panic Lock`** Quick Settings Tile.
8. **IoT Appliance State & Chore Chaining (`IoTStateEngine.kt`, `TaskTriggerHookBus.kt`, `IoTStatusStrip.kt`)**:
   - Declarative device registry (`.vaultr/iot_devices.yaml`) & live state ledger (`.vaultr/iot_state.yaml`) capturing live notification `PendingIntent` + `app_uri` links.
   - Spawns `[ ] [YYYYMMDD-HHMM]` tasks + `<md5>.yaml` sidecars when appliances enter `NEEDS_ATTENTION` (e.g., Washer done -> `Swap laundry to dryer`) and auto-completes chained chores (`[ ]` -> `[x]`, `status: completed`) when the next appliance enters `RUNNING` (e.g., Dryer started).
   - Compact horizontal **🏠 IoT Status Strip** with 1-tap Open App, 💤 Snooze, and ✅ Done pills, plus **"🏠 Register as IoT Appliance"** inside `NotificationRuleSheet`.

---

## 2. Six-Tier Pee Chart & Pure Unicode Composite Glyphs

* `0` 🤧 **Sneeze** — Innocuous OS clock & configuration heartbeats (`🤧⌚`, `🤧📐`).
* `1` 🙂 **Sip of Water** — Low concern audio routes and display wake cycles (`🙂🎧`, `🙂📱`).
* `2` 😐 **Raised Eyebrow** — Battery, power connection, storage, notifications & clipboard (`😐🔋`, `😐💾`, `😐🔔`, `😐📋`).
* `3` 😬 **Crossed Legs** — Bluetooth peripheral links, image clips & screenshots (`😬🎧`, `😬🖼️`, `😬📸`).
* `4` 😖 **Hard Squinch** — Wi-Fi state, BSSID scans, geofences & sent SMS (`😖📶`, `😖📍`, `🚨📩`).
* `5` 🚨 **Full Siren** — Incoming SMS tokens & sensitive implicit broadcasts (`🚨🪪`).

---

## 3. Mandatory FOSS Attribution & License Compliance

In accordance with open-source licensing standards and project instructions, Telemeowtrics incorporates or interoperates with the following libraries:

* **[SnakeYAML](https://bitbucket.org/snakeyaml/snakeyaml) (Apache-2.0)**:
  - YAML parsing for `broadcast_catalog.yaml` and `.vaultr/places.yaml`.
* **[AndroidX DocumentFile](https://developer.android.com/jetpack/androidx/releases/documentfile) (Apache-2.0)**:
  - SAF directory resolution, subfolder creation, and atomic file streaming.
* **[AndroidX DataStore](https://developer.android.com/topic/libraries/architecture/datastore) (Apache-2.0)**:
  - Asynchronous typed persistence for sensor toggles, Health Connect change tokens, and vault subfolder paths.
* **[AndroidX Health Connect Client](https://developer.android.com/jetpack/androidx/releases/health-connect) (Apache-2.0)**:
  - Official on-device wearable and vitals sync (sleep sessions, deduplicated step aggregates, heart rate roll-ups, and workouts).
* **[AndroidX WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) (Apache-2.0)**:
  - Battery-friendly 30-minute background periodic Health Connect sync scheduling.
* **[Shizuku-API](https://github.com/RikkaApps/Shizuku-API) (Apache-2.0)**:
  - Non-root ADB shell (`UID 2000`) binder discovery and privileged AppOps integration.

## Pay It Forward (For Forks & Future Maintainers)

If you fork this repo, make it your own! A few small favors help whoever picks it up next:

- **Keep the context:** Leave `AGENTS.md` and `docs/decisions.md` intact, and append your own settled choices (`YYYY-MM-DD · Decision · Why · Rejected`) so future contributors—human or tooling—know what changed and why.
- **Keep the credit:** Preserve existing `LICENSE` notices and FOSS attributions when rebranding or remixing.
- **Share back if you can:** If you fix a bug, smooth out onboarding, or find a cleaner pattern, feel free to open a PR or drop a quick note upstream—even a small fix helps the next person who forks it.
