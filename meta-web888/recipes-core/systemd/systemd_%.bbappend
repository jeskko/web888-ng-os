# SPDX-License-Identifier: GPL-3.0-or-later
# No containers or VMs on the unit: systemd-machined isn't wanted (and
# CVE-2026-40224, a privilege escalation through it, then doesn't apply)
PACKAGECONFIG:remove = "machined nss-mymachines"
CVE_STATUS[CVE-2026-40224] = "not-applicable-config: systemd-machined is not built (PACKAGECONFIG:remove above)"
# The clock is chrony's (recipes-connectivity/chrony): no timesyncd
PACKAGECONFIG:remove = "timesyncd"
# OE-Core wrynose (fd286fa, 2026-11-11) makes udev pull in iproute2's devlink
# for 81-net-bridge.rules; the image installs no bridge module, so that
# rule never runs here: keep iproute2 out
RDEPENDS:udev:remove = "iproute2-devlink"
