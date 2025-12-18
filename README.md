# VPW Sniffer (OBDX Pro VT v2 skeleton)

This Android app scaffolds a read-only logger for a GM P59 PCM (J1850 VPW) using an OBDX Pro VT v2 adapter. It focuses on capturing passive monitor data and exporting it for reverse engineering.

## Android Studio setup
1. Open the project in Android Studio Ladybug or newer.
2. Let Gradle sync; the project uses Kotlin + Jetpack Compose (minSdk 26, targetSdk 34).
3. Connect a device running Android 8.0+ with Bluetooth or USB host capabilities.

## Permissions
- `BLUETOOTH`, `BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN`, `ACCESS_FINE_LOCATION` (for classic discovery on new Android versions).
- Optional USB host feature.
- Storage access is limited to app-private files; sharing uses Android's share sheet (no broad storage permissions requested).

## Pair / connect
1. Set placeholders in the Connect screen:
   - `CONNECTION_TYPE`: choose Bluetooth SPP or USB Serial.
   - If Bluetooth: set `BT_DEVICE` name/MAC.
   - If USB: set `USB_VID` and `USB_PID` if filtering is needed.
2. Check the **I UNDERSTAND** box to confirm read-only intent.
3. Press **Connect**.

## Start/stop logging
1. Navigate to **Live**.
2. Apply optional ID/text filters.
3. Tap **Start logging** (monitor commands are sent in read-only mode).
4. Tap **Bookmark** while logging to mark events.
5. Tap **Stop logging** when done or use the Logs tab.
6. Watch the Live screen status row for connection state plus bytes/sec, frames/sec, and dropped frame counters.

## Files and export
- Logs are written to `files/logs/` inside the app sandbox.
- Each session saves `.log` (raw text) and `.csv` (timestamp + parsed columns).
- Use the **Logs** tab to view generated files; sharing is wired via Android's share sheet placeholder (extend as needed for your workflow).

## Safety guardrails
- Protocol commands live in `app/src/main/java/com/example/sniffer/protocol/VtV2Protocol.kt`.
- Only passive monitor commands should be added. Do **not** add flash/program/actuator/security commands.
- The Connect screen requires explicit acknowledgment before enabling Connect.

## Building
```bash
./gradlew assembleDebug
```

## Testing
```bash
./gradlew test
```

## Next steps for real hardware
- Replace `StubBluetoothTransport`/`StubUsbTransport` with actual SPP/USB serial implementations.
- Paste the verified VT v2 init + monitor commands into `VtV2Protocol`.
- Wire the diagnostic console (messages flow) into a UI surface to observe TX/RX.
