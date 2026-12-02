#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-or-later
# Makes meta-web888/recipes-kernel/linux/linux-xlnx/linux-<STABLE>-stable.patch.xz:
# the Linux stable updates merged into Xilinx's kernel, as one commit.
#
#   scripts/kernel-stable.sh XILINX_TAG STABLE_TAG WORKDIR
#   e.g. scripts/kernel-stable.sh xlnx_rebase_v6.18_LTS_2026.2 v6.18.63 /data/kt
#
# Xilinx's tag must contain an earlier stable release (Xilinx merges them
# in). Files where Xilinx carries its own version and the merge conflicts
# keep Xilinx's version; they are listed in the patch's message, and
# CVEs fixed only in them want a CVE_STATUS in the recipe. Files in
# STABLE_HUNKS (space-separated; the default below) are merged instead,
# each conflicting hunk taking the stable side: for a file the board
# uses, where keeping Xilinx's whole file would drop stable fixes and can
# break the build (6.18.66: macb_main.c against stable's macb.h). Build
# the result before using it. WORKDIR wants a few GB; an existing
# linux-xlnx clone can lend its objects through REFERENCE=<path to its
# objects dir>.
set -eu
[ $# -eq 3 ] || { sed -n '3,20p' "$0"; exit 2; }
xtag=$1 stag=$2 work=$3
out=$(cd "$(dirname "$0")/.." && pwd)/meta-web888/recipes-kernel/linux/linux-xlnx
ver=${stag#v}
# the Zynq-7000 GEM Ethernet driver
stable_hunks=${STABLE_HUNKS-drivers/net/ethernet/cadence/macb_main.c}
g() { git -c user.name=web888-ng -c user.email=web888-ng@users.noreply.github.com "$@"; }

[ -d "$work/.git" ] || git init -q "$work"
cd "$work"
[ -z "${REFERENCE:-}" ] || echo "$REFERENCE" > .git/objects/info/alternates
git fetch -q https://github.com/Xilinx/linux-xlnx "refs/tags/$xtag:refs/tags/$xtag"
# kernel.org's stable tree (its GitHub mirror answers the fetch better)
git fetch -q https://github.com/gregkh/linux "refs/tags/$stag:refs/tags/$stag"

g checkout -q -B web888-merge "$xtag"
if ! g merge -q --no-edit "$stag"; then
	conflicts= merged=
	for f in $(git diff --name-only --diff-filter=U); do
		case " $stable_hunks " in
		*" $f "*)
			git show ":1:$f" > .web888-base
			git show ":3:$f" > .web888-theirs
			git show ":2:$f" > "$f"
			git merge-file --theirs "$f" .web888-base .web888-theirs
			rm -f .web888-base .web888-theirs
			merged="$merged $f" ;;
		*)
			git checkout --ours -- "$f"
			conflicts="$conflicts $f" ;;
		esac
		git add -- "$f"
	done
	g commit -q --no-edit
else
	conflicts= merged=
fi

g checkout -q -B web888-stable "$xtag"
git diff "$xtag" web888-merge | git apply --index
{
	echo "Linux $ver: the stable updates since Xilinx's $xtag"
	echo
	echo "Xilinx linux-xlnx $xtag merged with stable $stag."
	echo "Where Xilinx carries its own version of a file and the merge"
	echo "conflicted, Xilinx's file is kept as it is (the stable changes to"
	echo "it are left out):"
	echo
	for f in $conflicts; do echo "  $f"; done
	echo
	if [ -n "$merged" ]; then
		echo "These conflicted too and are merged, each conflicting hunk"
		echo "taking the stable side:"
		echo
		for f in $merged; do echo "  $f"; done
		echo
	fi
	echo "Made by os scripts/kernel-stable.sh."
	echo
	echo "Upstream-Status: Backport [stable $stag, merged into Xilinx's $xtag]"
} | g commit -q -F -
git diff --quiet web888-stable web888-merge

rm -f 0001-*.patch
git format-patch -q -1 --no-signature web888-stable
mkdir -p "$out"
xz -9 -T0 -c 0001-*.patch > "$out/linux-$ver-stable.patch.xz"
rm -f 0001-*.patch
echo "$out/linux-$ver-stable.patch.xz"
