#!/bin/sh
# Builds the Linux .deb installer: Compose's :app:packageDeb, then adds the system integration
# jpackage can't express — loading the peak_usb driver at boot and bringing a PEAK adapter's CAN
# interface up on plug-in (files under packaging/linux, installed as editable conffiles).
#
# Requires dpkg-deb. Usage: ./scripts/build-deb.sh

set -eu

ROOT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
. "$(dirname -- "$0")/_jdk.sh"

(cd "$ROOT_DIR" && ./gradlew :app:packageDeb --console=plain)

DEB="$(find "$ROOT_DIR/app/build/compose/binaries/main/deb" -name '*.deb' | head -n 1)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

dpkg-deb -R "$DEB" "$WORK/pkg"
cp -r "$ROOT_DIR/packaging/linux/etc" "$WORK/pkg/"
find "$WORK/pkg/etc" -type d -exec chmod 755 {} +
find "$WORK/pkg/etc" -type f -exec chmod 644 {} +

# Mark the configs as conffiles so upgrades keep user edits (e.g. a changed bitrate).
(cd "$WORK/pkg" && find etc -type f | sed 's|^|/|') >> "$WORK/pkg/DEBIAN/conffiles"

# Apply the integration right after install, not only on the next boot / plug-in.
sed -i '$ i udevadm control --reload-rules >/dev/null 2>\&1 || true\nmodprobe peak_usb >/dev/null 2>\&1 || true\n' "$WORK/pkg/DEBIAN/postinst"

# pkexec powers the in-app "Run setup" button; iproute2 provides `ip`.
sed -i 's/^Depends: \(.*\)$/Depends: \1\nRecommends: pkexec | policykit-1, iproute2/' "$WORK/pkg/DEBIAN/control"

dpkg-deb --root-owner-group -b "$WORK/pkg" "$DEB" >/dev/null

echo "Deb written to:"
echo "$DEB"
