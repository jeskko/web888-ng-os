# SPDX-License-Identifier: GPL-3.0-or-later
# U-Boot for the Web-888's own SD boot: SPL (boot.bin, with the PS7
# initialisation of our Vivado design) and U-Boot (u-boot.img) with the
# board's device tree, the A/B boot chooser and the ADC clock set up
# (files/web888.env), the environment raw on the SD card.
#
# ps7/ps7_init_gpl.*: exported by web888-ng-hw's FPGA build (fpga.yml,
# from 3dc8d1f), the same PS configuration in the HF and VHF builds; two
# empty parameter lists made "(void)" for the compiler. Its DDR, clock
# and PLL tables match the stock first-stage loader's.
FILESEXTRAPATHS:prepend := "${THISDIR}/files:${THISDIR}/files/ps7:${THISDIR}/../../files/dts:"

SRC_URI += " \
    file://0001-zynq-environment-in-raw-MMC-when-booting-from-SD.patch \
    file://web888.cfg \
    file://web888.env \
    file://zynq-web888.dts \
    file://zynq-web888-u-boot.dtsi \
    file://ps7_init_gpl.c \
    file://ps7_init_gpl.h \
"

do_configure:prepend() {
	cp ${UNPACKDIR}/zynq-web888.dts ${UNPACKDIR}/zynq-web888-u-boot.dtsi ${S}/arch/arm/dts/
	grep -q zynq-web888.dtb ${S}/arch/arm/dts/Makefile || \
		sed -i 's/^dtb-$(CONFIG_ARCH_ZYNQ) += \\$/&\n\tzynq-web888.dtb \\/' ${S}/arch/arm/dts/Makefile
	grep -q zynq-web888.dtb ${S}/arch/arm/dts/Makefile
	install -d ${S}/board/xilinx/zynq/zynq-web888
	cp ${UNPACKDIR}/ps7_init_gpl.c ${UNPACKDIR}/ps7_init_gpl.h ${S}/board/xilinx/zynq/zynq-web888/
	cp ${UNPACKDIR}/web888.env ${S}/board/xilinx/zynq/
}

# Flaws in U-Boot's network stack, which web888.cfg leaves out
# (CONFIG_NO_NET: the boot is from the SD card only)
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_UBOOT_NET"
CVE_STATUS_WEB888_UBOOT_NET = "CVE-2026-29008 CVE-2026-71971 CVE-2026-74220 CVE-2026-74221 CVE-2026-74222 CVE-2026-74225 CVE-2026-29007"
CVE_STATUS_WEB888_UBOOT_NET[status] = "not-applicable-config: U-Boot is built without networking (CONFIG_NO_NET)"
CVE_STATUS[CVE-2026-71974] = "not-applicable-config: the Android boot method is not built (only efi, efi_mgr and extlinux bootmeths)"
CVE_STATUS[CVE-2026-71972] = "not-applicable-config: U-Boot is built without video or BMP support"
CVE_STATUS[CVE-2026-71973] = "not-reachable: U-Boot reads SquashFS only from the rootfs slots, which RAUC writes from signed bundles; a crafted image needs root or the SD card in hand, and with either U-Boot itself can be replaced"
# The scan of 2026-12-24 (up to 2027.01-rc5; no fixes in the branch yet)
CVE_STATUS[CVE-2026-158994] = "not-applicable-config: U-Boot is built without btrfs"
CVE_STATUS[CVE-2026-158995] = "not-applicable-config: U-Boot is built without cramfs"
CVE_STATUS[CVE-2026-158996] = "not-reachable: needs a crafted SquashFS image; U-Boot reads files only from the FAT and the rootfs slots, which RAUC writes from signed bundles; writing another one needs root or the SD card in hand, and with either U-Boot itself can be replaced"
CVE_STATUS[CVE-2026-162430] = "not-reachable: about boards whose U-Boot holds several signing keys; ours holds none and checks no FIT signatures (the bundles are signed for RAUC, in Linux); writing another kernel needs root or the SD card in hand, and with either U-Boot itself can be replaced"
# The scan of 2027-01-02 (both fixed in 2026.04)
CVE_STATUS[CVE-2025-70291] = "not-reachable: the mv command is run only by hand at the U-Boot prompt, on the serial console (the boot script does not use it, and there is no networking), and the overflow needs names of gigabytes; whoever is at the prompt can boot anything anyway"
CVE_STATUS[CVE-2025-70292] = "not-reachable: needs a path of gigabytes given at the U-Boot prompt, on the serial console; the boot script loads fixed, short paths from the rootfs slots, which RAUC writes from signed bundles"
