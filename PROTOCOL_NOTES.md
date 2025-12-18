# Protocol Notes: OBDX Pro VT v2 monitor flow

The VT v2 command sequence is intentionally isolated in `app/src/main/java/com/example/sniffer/protocol/VtV2Protocol.kt`.

- **initReadOnly()**: add safe wake/baud/config commands needed before entering monitor mode. Keep to read-only directives only.
- **startMonitor()**: add the passive listen/monitor command for VPW. This is the only routine that should emit continuous bus frames.
- **stopMonitor()**: send whatever the adapter expects to exit monitor mode (if anything). Default is a placeholder.
- **parseLine()**: adjust parsing to match the adapter’s RX format. The default assumes `ID DATA...` tokens separated by spaces. Update `arbitrationId`, `dataBytes`, and `length` rules to match VT v2 output.

## Safety expectations
- Do **not** paste any flash/program/actuator/security-related commands here.
- If uncertain, leave the list empty; the UI and transport stack will still connect and show RX/TX in the console for discovery.
- Keep the diagnostic console enabled while experimenting so you can see raw TX/RX.

## TX/RX visibility
The ViewModel emits human-readable TX/RX strings via `messages` Flow. Surface these in UI when refining the command sequence.
