# SPDX-License-Identifier: GPL-3.0-or-later
SUMMARY = "web888d web UI"
DESCRIPTION = "The browser UI served by web888d (TypeScript/Preact, built \
by the web888-ng CI and published as a release asset), so the image build \
needs no Node toolchain."
HOMEPAGE = "https://github.com/jeskko/web888-ng"
LICENSE = "GPL-3.0-or-later & MIT"
LICENSE:${PN} = "GPL-3.0-or-later & MIT"
# the UI is GPL-3.0+; the bundled Preact and @preact/signals are MIT
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-3.0-or-later;md5=1c76c4cc354acaac30ed4d5eefea7245 \
                    file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "https://github.com/jeskko/web888-ng/releases/download/v${PV}/web888d-ui-v${PV}.tar.gz;subdir=ui"
# from the release's SHA256SUMS
SRC_URI[sha256sum] = "f922db776aae77a4e78b232f7b470e10918e9c000dd96d2f76dcdb1ad83cb2f8"

S = "${UNPACKDIR}/ui"

inherit allarch

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
	install -d ${D}${datadir}/web888d/ui
	install -m 0644 ${S}/*.html ${S}/*.js ${S}/*.css ${S}/*.wasm ${D}${datadir}/web888d/ui/
	# model weights fetched on demand (Gen, nrgen.bin)
	install -m 0644 ${S}/*.bin ${D}${datadir}/web888d/ui/
	# the map's world
	install -d ${D}${datadir}/web888d/ui/map
	install -m 0644 ${S}/map/*.json ${D}${datadir}/web888d/ui/map/
	# the translations (index.json and one catalogue per language)
	install -d ${D}${datadir}/web888d/ui/i18n
	install -m 0644 ${S}/i18n/*.json ${D}${datadir}/web888d/ui/i18n/
}

FILES:${PN} = "${datadir}/web888d/ui"
