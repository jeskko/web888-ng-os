# SPDX-License-Identifier: GPL-3.0-or-later
# OpenSSL flaws without a fixed 3.5 release (the image builds 3.5.10 from
# recipes-backports). In the image libcrypto/libssl are used by rauc
# (bundle signatures: CMS verify, and decrypting), kmod (module
# signatures), libcurl (rauc's HTTPS; built without HTTP/3, so no QUIC)
# and the openssl tool (root only). web888d has its own TLS (rustls/ring)
# and dropbear its own crypto.
# The scan of 2026-11-20 (not in the 3.5.10 release notes)
CVE_STATUS[CVE-2026-95690] = "ignored: DTLS handshake reassembly; nothing in the image speaks DTLS (libcurl and rauc use TLS over TCP)"
