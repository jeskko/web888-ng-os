# SPDX-License-Identifier: GPL-3.0-or-later
SUMMARY = "web888d web UI"
DESCRIPTION = "The browser UI served by web888d (TypeScript/Preact, built \
by the web888-ng CI and published as a release asset), so the image build \
needs no Node toolchain."
HOMEPAGE = "https://github.com/jeskko/web888-ng"
LICENSE = "GPL-3.0-or-later & MIT & BSD-2-Clause & BSD-3-Clause & Apache-2.0"
LICENSE:${PN} = "GPL-3.0-or-later & MIT & BSD-2-Clause & BSD-3-Clause & Apache-2.0"
# the UI is GPL-3.0+; the bundled Preact and @preact/signals are MIT; the
# FreeDV decoder has rade_c (BSD-2-Clause) and FARGAN (BSD-3-Clause) in it;
# DRM's sound decoder is libxaac (Apache-2.0)
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-3.0-or-later;md5=1c76c4cc354acaac30ed4d5eefea7245 \
                    file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302 \
                    file://${COMMON_LICENSE_DIR}/BSD-2-Clause;md5=cb641bc04cda31daea161b1bc15da69f \
                    file://${COMMON_LICENSE_DIR}/BSD-3-Clause;md5=550794465ba0ec5312d6919e203a55f9 \
                    file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = "https://github.com/jeskko/web888-ng/releases/download/v${PV}/web888d-ui-v${PV}.tar.gz;subdir=ui"
# from the release's SHA256SUMS
SRC_URI[sha256sum] = "355d96153838ffdacff7127483d2b6918c9bb80e4101c76f38f138af43de0c94"

S = "${UNPACKDIR}/ui"

inherit allarch

# drm-sound: xaac.wasm, the decoder of DRM broadcasts' sound (AAC and
# xHE-AAC: patents in some countries, NOTICE-libxaac.md in web888-ng). An
# image without it: PACKAGECONFIG:remove:pn-web888d-ui = "drm-sound"
PACKAGECONFIG ??= "drm-sound"
PACKAGECONFIG[drm-sound] = ""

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
	if ${@bb.utils.contains('PACKAGECONFIG', 'drm-sound', 'false', 'true', d)}; then
		rm -f ${D}${datadir}/web888d/ui/xaac.wasm
	fi
}

FILES:${PN} = "${datadir}/web888d/ui"
