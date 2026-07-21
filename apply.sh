#!/usr/bin/env bash
# IchthysOS — apply the ROM's custom stack onto a synced AOSP tree.
#
#   Usage:  ./apply.sh /path/to/aosp
#
# Prereq: the target must be a synced AOSP checkout for aosp_cf_x86_64_phone at
# tag android-17.0.0_r1 (see README). This script is idempotent-ish: re-running
# will re-copy files and try to re-apply patches (already-applied patches are skipped).
set -euo pipefail

AOSP="${1:-}"
HERE="$(cd "$(dirname "$0")" && pwd)"
CRD_REV="9b9cacc"

if [ -z "$AOSP" ] || [ ! -d "$AOSP/.repo" ]; then
  echo "Usage: $0 /path/to/aosp   (must be a synced AOSP repo checkout)" >&2
  exit 1
fi

say() { printf '\n\033[1;36m==> %s\033[0m\n' "$*"; }

say "1/4  lineage-sdk (A17 forward-port)"
rm -rf "$AOSP/lineage-sdk"
cp -r "$HERE/lineage-sdk" "$AOSP/lineage-sdk"

say "2/4  crDroidSettings (from crDroid upstream, pinned $CRD_REV)"
if [ ! -d "$AOSP/packages/apps/Settings/crDroidSettings/.git" ]; then
  git clone https://github.com/crdroidandroid/android_packages_apps_crDroidSettings \
      -b 16.0 "$AOSP/packages/apps/Settings/crDroidSettings"
  git -C "$AOSP/packages/apps/Settings/crDroidSettings" checkout -q "$CRD_REV"
else
  echo "  already present, leaving as-is"
fi

say "3/4  IchthysOS new files"
cp -rv "$HERE/files/." "$AOSP/" | tail -5

say "4/4  patches"
apply_patch() {  # $1=subdir  $2=patch
  local dir="$AOSP/$1" p="$HERE/patches/$2"
  if git -C "$dir" apply --check "$p" 2>/dev/null; then
    git -C "$dir" apply "$p" && echo "  applied $2"
  elif git -C "$dir" apply --reverse --check "$p" 2>/dev/null; then
    echo "  $2 already applied, skipping"
  else
    echo "  !! $2 does NOT apply cleanly to $1 — resolve manually" >&2
  fi
}
apply_patch frameworks/base                       frameworks_base.patch
apply_patch packages/apps/Settings                packages_apps_Settings.patch
apply_patch device/google/cuttlefish              device_google_cuttlefish.patch
apply_patch vendor/lineage                        vendor_lineage.patch
apply_patch packages/apps/Settings/crDroidSettings crDroidSettings.patch

say "Done. Now:  source build/envsetup.sh && lunch aosp_cf_x86_64_phone && m"
