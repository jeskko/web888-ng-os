# SPDX-License-Identifier: GPL-3.0-or-later
# The image takes only openssh-sftp-server from this recipe (recommended
# by packagegroup-core-ssh-dropbear, so that scp from current OpenSSH
# clients, which speaks SFTP, works); the server is dropbear. These are
# flaws in OpenSSH's other programs, none of which is installed (ssh and
# scp are dropbear's).
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_OPENSSH"
CVE_STATUS_WEB888_OPENSSH = "CVE-2026-106553 CVE-2026-106555 CVE-2026-106583 \
    CVE-2026-106552 CVE-2026-106582 CVE-2026-106584 CVE-2026-106585 CVE-2026-106586 CVE-2026-106587 \
    CVE-2026-106588 CVE-2026-106589"
CVE_STATUS_WEB888_OPENSSH[status] = "not-applicable-config: in sshd, ssh, scp, sftp, ssh-agent, ssh-add, ssh-keygen or ssh-keysign; the image installs only openssh-sftp-server (the SSH server and client are dropbear)"
# The scan of 2026-12-29: 54 fixed in OpenSSH 10.7 (2026-12-28).
CVE_STATUS_WEB888_OPENSSH += "CVE-2026-161179 CVE-2026-161184 CVE-2026-161186 CVE-2026-161187 CVE-2026-161191 \
    CVE-2026-161195 CVE-2026-161197 CVE-2026-161199 CVE-2026-161200 CVE-2026-161202 \
    CVE-2026-161204 CVE-2026-161206 CVE-2026-161208 CVE-2026-161209 CVE-2026-161210 \
    CVE-2026-161212 CVE-2026-161213 CVE-2026-161214 CVE-2026-161215 CVE-2026-161217 \
    CVE-2026-161218 CVE-2026-161229 CVE-2026-161230 CVE-2026-161231 CVE-2026-161234 \
    CVE-2026-161235 CVE-2026-161238 CVE-2026-161239 CVE-2026-161240 CVE-2026-161241 \
    CVE-2026-161242 CVE-2026-161243 CVE-2026-161244 CVE-2026-161245 CVE-2026-161246 \
    CVE-2026-161247 CVE-2026-161248 CVE-2026-161249 CVE-2026-161250 CVE-2026-161251 \
    CVE-2026-161252 CVE-2026-161253 CVE-2026-161255 CVE-2026-161256 CVE-2026-161257 \
    CVE-2026-161258 CVE-2026-161260 CVE-2026-161261 CVE-2026-161263 CVE-2026-161266 \
    CVE-2026-161271"
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_OPENSSH_CRYPTO"
CVE_STATUS_WEB888_OPENSSH_CRYPTO = "CVE-2026-161192 CVE-2026-161193"
CVE_STATUS_WEB888_OPENSSH_CRYPTO[status] = "not-applicable-config: timing of the bundled key agreement and signature code; the image installs only openssh-sftp-server, which does neither (dropbear has its own)"
CVE_STATUS[CVE-2026-161236] = "not-reachable: control characters in log lines; of OpenSSH the image installs only openssh-sftp-server, which runs for a user already logged in, and root is the only account with a login"
