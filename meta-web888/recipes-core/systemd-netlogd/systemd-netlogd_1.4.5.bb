# SPDX-License-Identifier: MIT

SUMMARY = "Forwards the systemd journal to a remote syslog server"
DESCRIPTION = "systemd-netlogd reads the journal and sends it to a syslog \
server over UDP, TCP, TLS or DTLS, in RFC 5424 or BSD format. It keeps its \
place in the journal, so it catches up after the server or network was \
away. On the Web-888 web888d configures and starts it ([syslog] system)."
HOMEPAGE = "https://github.com/systemd/systemd-netlogd"
SECTION = "base"
# src/share/siphash24.c: CC0 (public domain); the rest LGPL-2.1-or-later
LICENSE = "LGPL-2.1-or-later & CC0-1.0"
LIC_FILES_CHKSUM = "file://LICENSE.LGPL2.1;md5=4fbd65380cdd255951079008b364516c"

SRC_URI = "git://github.com/systemd/systemd-netlogd.git;protocol=https;branch=main;tag=v${PV} \
           file://web888.conf \
"
SRCREV = "20534091417686d1185acb3f29e93944d8663c4b"

inherit meson pkgconfig systemd useradd features_check

REQUIRED_DISTRO_FEATURES = "systemd"
DEPENDS = "gperf-native systemd openssl libcap"

# its man page needs Sphinx; the image has no man pages
do_configure:prepend() {
    sed -i "/^subdir('doc')/d" ${S}/meson.build
}

# Upstream installs under its prefix (/usr/lib/systemd by default; the
# meson class's /usr here): the daemon in systemd's libexec directory and
# the unit with the others, as distributions do
do_install:append() {
    install -d ${D}${nonarch_libdir}/systemd ${D}${systemd_system_unitdir}/systemd-netlogd.service.d
    mv ${D}${prefix}/systemd-netlogd ${D}${nonarch_libdir}/systemd/
    sed -e 's!^ExecStart=.*!ExecStart=${nonarch_libdir}/systemd/systemd-netlogd!' \
        ${D}${prefix}/system/systemd-netlogd.service \
        > ${D}${systemd_system_unitdir}/systemd-netlogd.service
    rm -r ${D}${prefix}/system
    install -m 0644 ${UNPACKDIR}/web888.conf ${D}${systemd_system_unitdir}/systemd-netlogd.service.d/
}

FILES:${PN} += "${nonarch_libdir}/systemd/systemd-netlogd ${systemd_system_unitdir}"
CONFFILES:${PN} = "${sysconfdir}/netlogd.conf"

# its own user, in the journal's group (to read the system journal). The
# group is systemd's; made here too, as the image may install this
# package first (useradd skips a group that exists)
USERADD_PACKAGES = "${PN}"
USERADD_DEPENDS = "systemd"
GROUPADD_PARAM:${PN} = "--system systemd-journal"
USERADD_PARAM:${PN} = "--system --no-create-home --home-dir / --shell /sbin/nologin --gid systemd-journal systemd-journal-netlog"

SYSTEMD_SERVICE:${PN} = "systemd-netlogd.service"
# web888d starts it when [syslog] system is set
SYSTEMD_AUTO_ENABLE = "disable"
