#!/usr/bin/env bash
# IchthysOS (a52sxq branch) — apply the ROM's custom stack onto a synced AOSP-17 tree
# targeting the Samsung Galaxy A52s 5G (a52sxq / SM7325).
#
#   Usage:  ./apply.sh /path/to/aosp
#
# Prereq: a synced AOSP checkout at tag android-17.0.0_r1. The a52sxq device/kernel/vendor/
# QCOM repos are fetched via manifest/a52sxq.xml (see step 1) -- run `repo sync` after it is
# in place and BEFORE patching. Idempotent-ish: re-running re-copies files and re-applies
# patches (already-applied ones are skipped).
set -euo pipefail
AOSP="${1:-}"
HERE="$(cd "$(dirname "$0")" && pwd)"
CRD_REV="9b9cacc"
[ -n "$AOSP" ] && [ -d "$AOSP/.repo" ] || { echo "Usage: $0 /path/to/aosp (synced repo checkout)" >&2; exit 1; }
say() { printf '\n\033[1;36m==> %s\033[0m\n' "$*"; }

say "1/6  a52sxq local manifest (device/kernel/vendor/QCOM repos)"
mkdir -p "$AOSP/.repo/local_manifests"
cp "$HERE/manifest/a52sxq.xml" "$AOSP/.repo/local_manifests/a52sxq.xml"
echo "  copied. If not yet synced, run:  cd $AOSP && repo sync -c -j8   (then re-run this script)"

say "2/6  lineage-sdk (A17 forward-port; incl. services.core cycle-fix + advanced_reboot)"
rm -rf "$AOSP/lineage-sdk"; cp -r "$HERE/lineage-sdk" "$AOSP/lineage-sdk"

say "3/6  crDroidSettings (crDroid upstream, pinned $CRD_REV)"
if [ ! -d "$AOSP/packages/apps/Settings/crDroidSettings/.git" ]; then
  git clone https://github.com/crdroidandroid/android_packages_apps_crDroidSettings \
      -b 16.0 "$AOSP/packages/apps/Settings/crDroidSettings"
  git -C "$AOSP/packages/apps/Settings/crDroidSettings" checkout -q "$CRD_REV"
else echo "  already present"; fi

say "4/6  IchthysOS new files"
cp -r "$HERE/files/." "$AOSP/"

say "5/6  patches (patch name = project path with '/' -> '_')"
apply_one() {
  local dir="$AOSP/$1" p="$2"
  [ -d "$dir" ] || { echo "  !! $1 not synced yet — skipping $(basename "$p") (repo sync first)"; return; }
  if git -C "$dir" apply --check "$p" 2>/dev/null; then git -C "$dir" apply "$p" && echo "  applied $(basename "$p")"
  elif git -C "$dir" apply --reverse --check "$p" 2>/dev/null; then echo "  $(basename "$p") already applied"
  else echo "  !! $(basename "$p") does NOT apply cleanly to $1 — resolve manually" >&2; fi
}
for p in "$HERE"/patches/*.patch; do
  base="$(basename "$p" .patch)"
  case "$base" in
    crDroidSettings) apply_one packages/apps/Settings/crDroidSettings "$p" ;;
    *) apply_one "$(echo "$base" | tr '_' '/')" "$p" ;;
  esac
done

say "6/6  Done. Now:  source build/envsetup.sh && \\
  export TARGET_PRODUCT=lineage_a52sxq TARGET_RELEASE=trunk_staging TARGET_BUILD_VARIANT=userdebug && m otapackage"
