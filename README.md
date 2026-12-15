# CANBus-Tool

A Kotlin desktop application for Linux: live CAN message viewer, id/type filtering, recording
and CSV export for any CAN adapter the kernel exposes through SocketCAN (`can0`, `vcan0`, …).

## Features

- **Trace** — RX and TX frames interleaved chronologically, filterable by id range, frame kind
  (standard/extended, data/remote) and id/data search.
- **Overview** — live per-id statistics (latest payload, count, cycle time), transmitted (TX) on
  the left and received (RX) on the right.
- **Send** — one-shot or cyclic (periodic) frames via right-click on the TX panel.
- **Record and export** — record a session and export it as CSV.
- **Light and dark theme** — toggle in the connection bar or View menu; the choice is remembered.
- **One-click interface setup** — Help → Set up CAN interface… loads the driver and brings the
  interface up (see below).

## Screenshots

Overview (dark theme): transmitted (TX) messages on the left, received (RX) on the right, per CAN id:

![Overview, dark theme](docs/screenshots/overview.png)

The same view in the light theme (switch themes with the toggle in the top right, or View menu):

![Overview, light theme](docs/screenshots/overview-light.png)

Trace view, with filter panel and recording controls:

![Trace view](docs/screenshots/trace.png)

## Modules

- `core` — platform-independent domain model: `CanMessage`, `CanConnection`, `MessageFilter`,
  `MessageStatsTable`, `RecordingSession`, `CsvExporter`. Pure Kotlin, built with the Kotlin
  Multiplatform plugin (currently targeting `jvm()` only).
- `socketcan` — a Linux SocketCAN backend: raw `AF_CAN` sockets via JNA calls into the OS's own
  libc (`socket`, `bind`, `ioctl`, `read`, `write`). No vendor library or driver is involved.
  Also `CanInterfaceSetup`, which brings an interface up through `pkexec`.
- `app` — the Compose Multiplatform Desktop UI: connection bar, filter panel, recording controls,
  Trace/Overview views and the light/dark theme.

## System requirements to run CANBus-Tool

- **Java: nothing to install.** The packaged app bundles its own jlinked runtime.
- **A CAN interface that is up.** CANBus-Tool uses Linux SocketCAN, so the adapter must appear as
  a network interface such as `can0`. For a PEAK PCAN-USB (or any adapter with a mainline kernel
  driver, `peak_usb` for PEAK) there are three ways to get there:

  1. **Installed from the `.deb`:** nothing to do. The package loads `peak_usb` at boot
     (`/etc/modules-load.d/canbus-tool.conf`) and a udev rule
     (`/etc/udev/rules.d/80-canbus-tool.rules`) starts a PEAK adapter's `can0` at 500 kBit/s when
     it is plugged in. Both are ordinary config files — edit the bitrate in the rule, or delete
     it to manage interfaces yourself.
  2. **From the app:** Help → Set up CAN interface… → *Run setup*. Pick the interface name and
     bitrate; your desktop's own password dialog (`pkexec`/polkit) asks for authorization, and
     CANBus-Tool never sees the password. Works with the AppImage too.
  3. **By hand:**

     ```
     sudo modprobe peak_usb
     sudo ip link set can0 up type can bitrate 500000
     ip -br link show can0
     ```

  The bitrate is set by the system, not while connecting. To test without hardware:

  ```
  sudo modprobe vcan
  sudo ip link add vcan0 type vcan
  sudo ip link set vcan0 up
  ```

- **If `can0` never appears**, check for a leftover `/etc/modprobe.d/blacklist-peak.conf`. PEAK's
  out-of-tree `pcan` driver installs it to keep the mainline `peak_usb` away, which also stops the
  automatic loading that way 1 relies on. Remove it (and the `pcan` driver, which conflicts with
  `peak_usb`) if you want to use SocketCAN. Loading by name (`modprobe peak_usb`, as in ways 2
  and 3) works even while it is present.

## Running

```
./gradlew run
```

## Building installers

```
./scripts/build-deb.sh       # Linux .deb, including the driver-loading and udev config
./scripts/build-appimage.sh  # Linux AppImage (portable, no install needed)
./scripts/build-all.sh       # build + test everything, then the AppImage and the .deb
```

The AppImage isn't a Gradle task because Compose Multiplatform's packaging only wraps whatever
jpackage itself supports (deb/rpm/msi/dmg), and AppImage isn't one of those. The script instead
wraps `:app:createDistributable`'s output (which it runs first if needed) in the AppDir layout
`appimagetool` expects, fetching that tool on first run. Output lands at
`app/build/compose/binaries/main/appimage/CANBus-Tool-x86_64.AppImage`.

`build-deb.sh` runs Compose's `:app:packageDeb` and then adds the system integration jpackage
can't express (the files under [`packaging/linux`](packaging/linux), installed as conffiles).
Running `./gradlew :app:packageDeb` alone produces a `.deb` without them. The scripts pick a JDK
that works with Gradle 8.12 (`~/.jdks/*` first); set `JAVA_HOME` yourself to override.

## Tests

```
./gradlew test
```

Hardware tests for the SocketCAN backend are skipped unless an interface is named, so a plain
build needs no adapter. To run them against a live (or `vcan`) interface:

```
CAN_TEST_IFACE=can0 CAN_TEST_SEND=1 ./gradlew :socketcan:cleanTest :socketcan:test --tests '*Hardware*'
```

`CAN_TEST_SEND=1` also **transmits test frames** onto the bus, so use it on a real bus only if
that is safe for the devices connected to it.

## Scope

Classic CAN (11/29-bit, up to 8 data bytes) only — no CAN FD. Filtering happens in software
(`MessageFilter`, applied to both the live view and recording).

## License

This software is licensed under the [MIT License](LICENSE).
