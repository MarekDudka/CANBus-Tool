# Changelog

All notable changes to CANBus-Tool are documented here.

## Unreleased

- New look: flat Fluent/WPF-style panels with a soft accent glow, switchable dark and light themes
  (toggle in the connection bar, View menu; choice is remembered).
- Overview shows TX and RX side by side instead of stacked.
- Help → Set up CAN interface… can now run the setup itself through `pkexec` (interface and bitrate
  fields, no password ever seen by the app).
- `.deb` installs a modules-load.d entry for `peak_usb` and a udev rule that starts a PEAK adapter's
  CAN interface on plug-in (editable conffiles); `scripts/build-deb.sh` adds them.
- Hardware tests for send and loopback receive, gated on `CAN_TEST_IFACE`.

## 1.0.0

- Linux desktop app (Kotlin, Compose Multiplatform) for CAN adapters via SocketCAN (`can0`,
  `vcan0`, …): live message viewer, id/type filtering, recording and CSV export.
- `socketcan` module: raw `AF_CAN` sockets through the OS's own libc, no vendor library or driver.
- Unified Trace view: RX and TX messages interleaved chronologically in one table with a Dir
  column, filterable by id range and frame kind. Filter and recording controls only shown while
  the Trace tab is active.
- Overview tab: live per-id stats (latest payload, count, cycle time) for RX and TX separately.
- Send a message manually or configure cyclic (periodic) TX messages via right-click on the TX
  area, each independently switchable on/off.
- CSV export of a recorded session (Start/Stop/Clear/Export).
- Help → Set up CAN interface…: the commands to bring up a PEAK PCAN-USB as `can0`.
- Packaging: `.deb` via Compose Desktop's Gradle plugin, plus an `.AppImage` via
  `scripts/build-appimage.sh`.
