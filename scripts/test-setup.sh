#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Tests of web888-setup and web888-boot-ok without a unit or an image:
#
#   podman run --rm --network none --tmpfs /small:size=16k,mode=755 \
#     -v "$PWD:/os:ro" docker.io/library/debian:stable-slim /os/scripts/test-setup.sh
#
# (any image with a POSIX shell, grep and sed). The scripts' paths go to
# a temporary directory, and systemctl, rauc, fw_printenv/fw_setenv,
# dropbearkey and web888d are stand-ins that write down what was asked.
# /small, a file system of a few pages, is the full configuration
# partition. The emulator's checks (web888-ng-hw emu/tests) run the real
# things.
F=$(cd "$(dirname "$0")/../meta-web888/recipes-core/web888-setup/files" && pwd)
T=$(mktemp -d)
trap 'rm -rf "${T:?}"' EXIT
fails=0 n=0
check() { # check DESCRIPTION COMMAND...
	d=$1
	shift
	n=$((n + 1))
	if "$@"; then echo "ok:   $d"; else
		echo "FAIL: $d"
		fails=$((fails + 1))
	fi
}
has() { grep -q -- "$1" "$2"; }
lacks() { [ -e "$2" ] && ! has "$1" "$2"; }

mkdir "$T/bin"
stub() { # stub NAME, its script on stdin
	{ echo '#!/bin/sh'; cat; } > "$T/bin/$1"
	chmod +x "$T/bin/$1"
}
export T PATH="$T/bin:$PATH"
stub fw_printenv <<'E'
cat "$T/env.$2" 2> /dev/null
E
stub fw_setenv <<'E'
echo "$2" > "$T/env.$1"
E
stub rauc <<'E'
[ -e "$T/no-rauc" ] && exit 1
echo "rauc $*" >> "$T/did"
E
# systemctl: "show" gives $T/web888d (or web888d.2 from the second time
# on, if there is one), "reboot" is written down
stub systemctl <<'E'
case $1 in
show)
	if [ -e "$T/shown" ] && [ -e "$T/web888d.2" ]; then cat "$T/web888d.2"; else cat "$T/web888d"; fi
	: > "$T/shown"
	;;
*) echo "$1" >> "$T/did" ;;
esac
E
stub sleep <<'E'
# a second here is a step of the clock
read -r t rest < "$T/uptime"
echo "$((${t%.*} + $1)).00 0" > "$T/uptime"
E
stub dropbearkey <<'E'
while [ $# -gt 0 ]; do [ "$1" = -f ] && f=$2; shift; done
echo key > "$f"
E
stub web888d <<'E'
cat > /dev/null
[ "$1" = passwd ] && [ "$2" = --config ] && printf '[admin]\nadmin_hash = "x"\n' >> "$3"
E
stub sync <<'E'
exit 0
E

echo "== web888-boot-ok"
# props STATE RESTARTS STARTED_US ACTIVE_US
props() {
	printf 'NRestarts=%s\nExecMainStartTimestampMonotonic=%s\nActiveState=%s\nActiveEnterTimestampMonotonic=%s\n' \
		"$2" "$3" "$1" "$4"
}
boot_ok() {
	echo "console=x rauc.slot=${slot:-B} quiet" > "$T/cmdline"
	rm -f "$T/did" "$T/shown"
	: > "$T/did"
	echo "30.00 10.00" > "$T/uptime"
	WEB888_SAFE=$T/safe WEB888_CMDLINE=$T/cmdline WEB888_UPTIME=$T/uptime \
		sh "$F/web888-boot-ok" > "$T/out" 2>&1
}
reset_env() { rm -f "$T"/env.* "$T"/web888d* "$T/safe" "$T/no-rauc"; echo 2 > "$T/env.BOOT_B_LEFT"; }

reset_env
props active 0 20000000 20000000 > "$T/web888d"
boot_ok
check "running: marked good" has "mark-good" "$T/did"
check "running: no reboot" lacks reboot "$T/did"
check "running: only after a minute" test "$(cut -d. -f1 "$T/uptime")" -ge 80

touch "$T/no-rauc"
boot_ok
check "running, RAUC can't: the tries back" test "$(cat "$T/env.BOOT_B_LEFT")" = 3

reset_env
props activating 9 29000000 28000000 > "$T/web888d"
boot_ok
check "keeps ending: reboots" has reboot "$T/did"
check "keeps ending: not marked good" lacks mark-good "$T/did"
check "keeps ending: says why" has "activating, 9 restarts" "$T/out"

reset_env
props inactive 0 0 0 > "$T/web888d"
boot_ok
check "never started: reboots" has reboot "$T/did"
check "never started: says so" has "never started" "$T/out"

reset_env
props activating 1 29000000 28000000 > "$T/web888d"
props active 1 40000000 40000000 > "$T/web888d.2"
boot_ok
check "settles after a restart: marked good" has mark-good "$T/did"
check "settles after a restart: no reboot" lacks reboot "$T/did"

reset_env
props active 0 20000000 20000000 > "$T/web888d"
props inactive 0 20000000 20000000 > "$T/web888d.2"
boot_ok
check "stopped by hand: no reboot" lacks reboot "$T/did"
check "stopped by hand: not marked good" lacks mark-good "$T/did"

reset_env
props inactive 1 20000000 20000000 > "$T/web888d"
props active 1 31000000 31000000 > "$T/web888d.2"
boot_ok
check "down for a moment: marked good" has mark-good "$T/did"

reset_env
echo "safe = yes in web888.txt" > "$T/safe"
boot_ok
check "safe mode asked for: the try back" test "$(cat "$T/env.BOOT_B_LEFT")" = 3
boot_ok
check "safe mode asked for: never over 3" test "$(cat "$T/env.BOOT_B_LEFT")" = 3
echo 0 > "$T/env.BOOT_B_LEFT"
echo "no root slot has tries left" > "$T/safe"
boot_ok
check "safe mode, no tries: stays" test "$(cat "$T/env.BOOT_B_LEFT")" = 0
check "safe mode: nothing done" test ! -s "$T/did"

echo "== web888-setup"
# setup NAME: web888.txt from $T/in, in $T/NAME; $CONF: another /config
setup() {
	D=$T/$1
	mkdir -p "$D/boot" "$D/config" "$D/run" "$D/sys/class/net/eth0"
	cp "$T/in" "$D/boot/web888.txt"
	echo 02:00:5e:00:53:01 > "$D/sys/class/net/eth0/address"
	echo 0 > "$D/sys/class/net/eth0/addr_assign_type"
	echo "rauc.slot=A" > "$D/cmdline"
	LOG=$D/boot/web888-setup.log
	WEB888_BOOT=$D/boot WEB888_CONFIG=${CONF:-$D/config} WEB888_RUN=$D/run WEB888_SYS=$D/sys \
		WEB888_CMDLINE=$D/cmdline WEB888_FW_PRINTENV=false sh "$F/web888-setup" > "$D/out" 2>&1
}
KEY="ssh-ed25519 AAAA test"

echo "network = static
address = 192.168.1.50/24
gateway = 192.168.1.1" > "$T/in"
setup static
check "static address" has '^Address=192.168.1.50/24' "$D/run/systemd/network/10-web888.network"
for a in 192.168.001.050/24 192.168.1.50/024 192.168.1.256/24 192.168.1/24; do
	echo "network = static
address = $a" > "$T/in"
	setup zeros
	check "address $a: a problem, and DHCP" has '^DHCP=ipv4' "$D/run/systemd/network/10-web888.network"
	check "address $a: in the log" has PROBLEM "$LOG"
done

printf '\357\273\277admin_password = secret-word-1\r\nhostname = abc\r\n' > "$T/in"
setup bom
check "BOM: the password isn't left in the file" lacks secret-word "$D/boot/web888.txt"
check "BOM: marked as taken" has 'admin_password = (set)' "$D/boot/web888.txt"

TUNNEL="chisel_server = https://vps.example.org
chisel_auth = user:pass
chisel_remote_port = 8073"
tunnel() { # tunnel NAME TOML (as printf takes it)
	mkdir -p "$T/$1/config"
	printf "$2" > "$T/$1/config/web888d.toml"
	chmod 600 "$T/$1/config/web888d.toml"
	echo "$TUNNEL" > "$T/in"
	setup "$1"
	TOML=$D/config/web888d.toml
}
tables() { test "$(grep -c '^ *\[ *web *\]' "$TOML")" = 1; }
tunnel none '[radio]\nbins = 8\n'
check "no [web] table: one added" tables
check "no [web] table: 127.0.0.1 trusted" has '^trusted_proxies = \["127.0.0.1"\]' "$TOML"
check "still only root's" test "$(stat -c %a "$TOML")" = 600
tunnel comment '[web] # the pages\nport = 80\n'
check "[web] with a comment: no second table" tables
check "[web] with a comment: 127.0.0.1 trusted" has '^trusted_proxies = \["127.0.0.1"\]' "$TOML"
check "the default port" has ':127.0.0.1:8073' "$D/run/web888/chisel.env"
check "the default port in the log" has 'web888.local:8073' "$LOG"
tunnel port '[hpsdr]\nlisten = "0.0.0.0:1024"\n[web] # pages\nlisten = "0.0.0.0:8080"\n[x]\nlisten = "0.0.0.0:99"\n'
check "another web port: the tunnel goes there" has ':127.0.0.1:8080' "$D/run/web888/chisel.env"
check "another web port in the log" has 'web888.local:8080' "$LOG"
tunnel port6 "[web]\n  listen='[::]:81' # all\n"
check "an IPv6 address: its port" has ':127.0.0.1:81' "$D/run/web888/chisel.env"
tunnel list '[web]\ntrusted_proxies = ["10.0.0.1"]\n'
check "a list: 127.0.0.1 too" has '"10.0.0.1", "127.0.0.1"' "$TOML"
tunnel lines '[web]\ntrusted_proxies = [\n"10.0.0.1"]\n'
check "a list on more lines: left alone, a problem" has 'PROBLEM: tunnel' "$LOG"

if [ -d /small ] && [ -w /small ]; then
	# fill all but what the old configuration needs
	{ echo '[admin]'; echo 'admin_hash = "x"'; i=0; while [ $i -lt 80 ]; do echo "# a line of the owner's, number $i"; i=$((i + 1)); done; } > /small/web888d.toml
	cp /small/web888d.toml "$T/before.toml"
	mkdir -p /small/web888-setup && echo user:pass > /small/web888-setup/chisel-auth
	dd if=/dev/zero of=/small/fill bs=1k 2> /dev/null
	echo "$TUNNEL
chisel_auth = (set)
ssh_key = $KEY" > "$T/in"
	check "full partition: it is full" test "$(df -k /small | awk 'NR == 2 { print $4 }')" = 0
	CONF=/small setup full
	check "full partition: the configuration as it was" cmp -s "$T/before.toml" /small/web888d.toml
	check "full partition: said" has "PROBLEM: tunnel" "$LOG"
	check "full partition: nothing left over" test ! -e /small/web888d.toml.new
else
	echo "skipped: the full partition (no /small)"
fi

echo "ssh_key = $KEY" > "$T/in"
setup ssh
check "SSH host key on the configuration partition" test -s "$D/config/ssh/dropbear_ecdsa_host_key"
CONF=/proc/nothing setup nossh
check "no configuration partition: a host key for this boot" test -s "$D/run/web888/ssh-host/dropbear_ecdsa_host_key"
check "no configuration partition: dropbear gets it" has "ssh-host/dropbear_ecdsa_host_key" "$D/run/web888/dropbear.env"
check "no configuration partition: said" has "for this boot only" "$LOG"

echo
if [ $fails = 0 ]; then
	echo "all $n checks passed"
else
	echo "$fails of $n checks failed"
	exit 1
fi
