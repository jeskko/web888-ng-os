# SPDX-License-Identifier: GPL-3.0-or-later
# Xilinx's 2026.2 kernel (linux-xlnx xlnx_rebase_v6.18_LTS, 6.18.40; the
# recipe as meta-xilinx's wrynose-next has it) with the stable updates up
# to 6.18.71 on top: about 3400 of the CVEs open in 6.18.40 are fixed in
# 6.18.41 to 6.18.71, which Xilinx hasn't merged yet (6.18.64: 205 more,
# 2026-11-20; 6.18.65: 7 of the 11 the scan of 2026-11-25 had open;
# 6.18.66: 68 of the 102 new in the scan of 2026-11-30; 6.18.67: 292 of
# the 320 new in the scan of 2026-12-07; 6.18.68 on 2026-12-16;
# 6.18.69: 453 of the 494 new in the scan of 2026-12-23, 6.18.70 only
# takes two of its changes back, no CVE fix among them; 6.18.71 on
# 2026-12-27).
#
# linux-6.18.71-stable.patch.xz is stable v6.18.71 merged into Xilinx's
# tag, as one commit; scripts/kernel-stable.sh makes it again from the two
# public trees. Where Xilinx has its own version of a file and the merge
# conflicts, Xilinx's file is kept and the stable changes to it are left
# out (the list is in the patch's message). Drop this recipe when
# meta-xilinx has a kernel at least this new.
LINUX_VERSION = "6.18.71"
YOCTO_META ?= "git://git.yoctoproject.org/yocto-kernel-cache;type=kmeta;name=meta;branch=yocto-6.18;destsuffix=yocto-kmeta"
KBRANCH = "xlnx_rebase_v6.18_LTS"
SRCREV = "85261a88dc955839e3dabe5339b3a8d86ec545db"
SRCREV_meta = "f202157d297182244bde71c8ed8b6d4946deec8f"

KCONF_AUDIT_LEVEL = "0"

include recipes-kernel/linux/linux-xlnx.inc

# CVE exclusions (meta-xilinx's; its per-version list only restates
# what the version already tells)
include recipes-kernel/linux/cve-exclusion-linux-xlnx.inc

PV .= "+v2026.2"

# ours, then linux-xlnx.inc's own files (linux-xlnx-kmeta, ...) next to
# it in meta-xilinx-core
FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:${@os.path.dirname(bb.utils.which(d.getVar('BBPATH'), 'recipes-kernel/linux/linux-xlnx.inc'))}/linux-xlnx:"
SRC_URI += "file://linux-6.18.71-stable.patch.xz"
# the version check reads the Makefile: after the patch makes it 6.18.71
addtask kernel_version_sanity_check after do_patch

# Fixed in stable after 6.18.40 only in files where Xilinx's version is
# kept (above), so not fixed here; none of them is in use on a Web-888.
CVE_STATUS[CVE-2026-80655] = "not-applicable-config: ZynqMP power management (drivers/soc/xilinx/zynqmp_power.c), not built for Zynq-7000"
CVE_STATUS[CVE-2026-80743] = "not-applicable-config: Xilinx audio formatter (sound/soc/xilinx), not built"
CVE_STATUS[CVE-2026-89739] = "not-applicable-config: USB dwc3 (drivers/usb/dwc3), not built (Zynq-7000 has ChipIdea USB)"
CVE_STATUS[CVE-2026-90030] = "not-applicable-config: USB dwc3 (drivers/usb/dwc3), not built (Zynq-7000 has ChipIdea USB)"
CVE_STATUS[CVE-2026-90214] = "not-applicable-config: Xilinx audio formatter (sound/soc/xilinx), not built"
CVE_STATUS[CVE-2026-98767] = "not-applicable-config: USB dwc3 (drivers/usb/dwc3), not built (Zynq-7000 has ChipIdea USB)"
CVE_STATUS[CVE-2026-99028] = "not-applicable-config: AXI Ethernet (drivers/net/ethernet/xilinx/xilinx_axienet*), built but no such device: the FPGA design has none, the board's Ethernet is the PS GEM"
CVE_STATUS[CVE-2026-89788] = "not-applicable-config: ksmbd, the in-kernel SMB server (fs/smb/server), not built (CONFIG_SMB_SERVER is not set)"
CVE_STATUS[CVE-2026-142814] = "not-applicable-config: ksmbd (fs/smb/server) break notifications; not built (CONFIG_SMB_SERVER is not set)"
CVE_STATUS[CVE-2026-142815] = "not-applicable-config: ksmbd (fs/smb/server) queued TCP writes; not built (CONFIG_SMB_SERVER is not set)"

# Not in 6.18.71 (fixed in 7.2.10, 2026-11-29): slab sheaves (the
# same change on 6.18's names). 6.18.67 has the other three of that
# round (ext4 writeback, netlink groups, futex private hash).
SRC_URI += "file://CVE-2026-98818.patch"
# Not in 6.18.71 (fixed in 7.3.4/7.3.6, 2026-11-30): /proc pagemap and
# clear_refs on special PMDs (applies as it is; THP code, not compiled
# here) and pinned-page leaks in bio_iov_iter_align_down() (on 6.18's
# loop)
SRC_URI += "file://CVE-2026-138833.patch file://CVE-2026-139435.patch"
# Xilinx's Zynq-7000S check refuses CPU1 whenever eFuse status bit 7 is
# set; some XC7Z010s have it set and their second core runs (mainline and
# the stock firmware start it): refuse it only on the single-core parts
SRC_URI += "file://zynq-efuse-dual-core-cpu1.patch"

# Microsoft's record names no code; it is the Azure network adapter
# driver (drivers/net/ethernet/microsoft/mana, Red Hat's record)
CVE_STATUS[CVE-2026-62840] = "not-applicable-config: the Microsoft Azure Network Adapter driver (CONFIG_MICROSOFT_MANA) is not built; it exists only for x86-64 and arm64 Hyper-V guests"

# Open in 6.18.63 (the daily scan), checked against this kernel's
# configuration (/proc/config.gz on a unit) and the Makefiles that build
# each fix's files (CVSS 7.0 or more 2026-11-13, the rest 2026-11-17:
# whether each fix's files were compiled, in a build tree of this
# kernel). Not built here:
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_BPF CVE_STATUS_WEB888_K_NETFS CVE_STATUS_WEB888_K_SMB \
    CVE_STATUS_WEB888_K_OCFS2 CVE_STATUS_WEB888_K_AMD CVE_STATUS_WEB888_K_FB"
CVE_STATUS_WEB888_K_BPF = "CVE-2026-139204 CVE-2026-139304 CVE-2026-139310 CVE-2026-139311 CVE-2026-139321 CVE-2026-139325 CVE-2026-139547 CVE-2026-139606 CVE-2026-74354 CVE-2026-98376 CVE-2026-98869 CVE-2026-98813 CVE-2026-98789 CVE-2026-98599 CVE-2026-98589 CVE-2026-98628 CVE-2026-93270 CVE-2026-93135 CVE-2026-93044 CVE-2026-53106"
CVE_STATUS_WEB888_K_BPF[status] = "not-applicable-config: the bpf() syscall, its maps and verifier are not built (CONFIG_BPF_SYSCALL off)"
CVE_STATUS_WEB888_K_NETFS = "CVE-2026-64160 CVE-2026-98118"
CVE_STATUS_WEB888_K_NETFS[status] = "not-applicable-config: netfs and the network file systems using it are not built (CONFIG_NETFS_SUPPORT, 9P_FS, AFS_FS, CIFS off)"
CVE_STATUS_WEB888_K_SMB = "CVE-2026-139165 CVE-2026-99381 CVE-2026-99749 CVE-2026-99792 CVE-2026-89630 CVE-2026-89632 CVE-2026-98115 CVE-2026-99275 CVE-2026-99272 CVE-2026-97563 CVE-2026-31710 CVE-2026-98125 CVE-2026-98124"
CVE_STATUS_WEB888_K_SMB[status] = "not-applicable-config: the SMB client and server are not built (CONFIG_CIFS, CONFIG_SMB_SERVER off)"
CVE_STATUS_WEB888_K_OCFS2 = "CVE-2026-139080 CVE-2026-90320 CVE-2026-90321"
CVE_STATUS_WEB888_K_OCFS2[status] = "not-applicable-config: OCFS2 is not built (CONFIG_OCFS2_FS off)"
CVE_STATUS_WEB888_K_AMD = "CVE-2026-139434 CVE-2026-139671 CVE-2026-139774 CVE-2026-99873 CVE-2026-99620 CVE-2026-68103 CVE-2026-68447 CVE-2026-74419 CVE-2026-98436 CVE-2026-89805 CVE-2026-98926 CVE-2026-98144 CVE-2026-80657 CVE-2026-43446 CVE-2026-23295 CVE-2026-43131 CVE-2026-98106"
CVE_STATUS_WEB888_K_AMD[status] = "not-applicable-config: GPU and accelerator drivers are not built (CONFIG_DRM_AMDGPU, DRM_ACCEL_AMDXDNA, DRM_GPUSVM off)"
CVE_STATUS_WEB888_K_FB = "CVE-2026-99975 CVE-2026-80579 CVE-2026-80580 CVE-2026-80785"
CVE_STATUS_WEB888_K_FB[status] = "not-applicable-config: the framebuffer core is not built (CONFIG_FB_CORE off)"
CVE_STATUS[CVE-2025-71074] = "not-applicable-config: USB gadget FunctionFS is not built (CONFIG_USB_F_FS off)"
CVE_STATUS[CVE-2026-100072] = "not-applicable-config: ACPI is not built (an ARM device-tree system)"
CVE_STATUS[CVE-2026-43042] = "not-applicable-config: MPLS is not built (CONFIG_MPLS off)"
CVE_STATUS[CVE-2026-53024] = "not-applicable-config: greybus (staging) is not built"
CVE_STATUS[CVE-2026-63977] = "not-applicable-config: the DPLL subsystem and zl3073x are not built (CONFIG_DPLL off)"
CVE_STATUS[CVE-2026-74752] = "not-applicable-config: SCTP is not built (CONFIG_IP_SCTP off)"
CVE_STATUS[CVE-2026-89610] = "not-applicable-config: the old ntfs driver (fs/ntfs) is not in this tree; ntfs3 is not built either"
CVE_STATUS[CVE-2026-89611] = "not-applicable-config: the old ntfs driver (fs/ntfs) is not in this tree; ntfs3 is not built either"
CVE_STATUS[CVE-2026-90237] = "not-applicable-config: netfilter is not built (CONFIG_NETFILTER off)"
CVE_STATUS[CVE-2026-98364] = "not-applicable-config: IPsec (XFRM) is not built (CONFIG_XFRM off)"
CVE_STATUS[CVE-2022-1247] = "not-applicable-config: the ROSE protocol is not built (CONFIG_ROSE off)"
CVE_STATUS[CVE-2023-3397] = "not-applicable-config: JFS is not built (CONFIG_JFS_FS off)"
CVE_STATUS[CVE-2019-14899] = "not-applicable-config: needs a VPN tunnel interface to probe; TUN and WireGuard are not built"
# Built, but out of an attacker's reach on this system:
CVE_STATUS[CVE-2021-3864] = "mitigated: needs core dumps of a SUID program's descendants; fs.suid_dumpable is 0 and systemd sets kernel.core_pattern to |/bin/false (no coredump handler), and root is the only account with a login"
CVE_STATUS[CVE-2026-53091] = "not-reachable: a malformed GSO packet has to come from TUN/TAP or virtio (not built) or a raw packet socket (CAP_NET_RAW: root and systemd-networkd only); forwarding is off. The mainline fix needs a transmit-path refactor 6.18 doesn't have"
CVE_STATUS[CVE-2026-89584] = "not-reachable: needs direct I/O with crafted vectors against a bio-based block device; here only dm-verity during a RAUC install, whose nodes are root's, and root is the only account with a login"

# The rest of the scan (2026-11-17, all below CVSS 7.0 or unscored).
# Drivers for hardware a Web-888 doesn't have, not built:
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_HW CVE_STATUS_WEB888_K_FS CVE_STATUS_WEB888_K_ARCH"
CVE_STATUS_WEB888_K_HW = "CVE-2026-139079 CVE-2026-139084 CVE-2026-139402 CVE-2026-139455 CVE-2026-139483 CVE-2026-139565 CVE-2026-139566 CVE-2026-99716 CVE-2026-99720 CVE-2026-99746 CVE-2026-98966 CVE-2026-98946 CVE-2026-93047 CVE-2026-98824 CVE-2026-98810 \
    CVE-2026-98338 CVE-2026-98333 CVE-2026-98332 CVE-2026-98815 CVE-2026-98814 CVE-2026-98153 CVE-2023-6238 \
    CVE-2026-98617 CVE-2026-98562 CVE-2026-98288 CVE-2026-98355 CVE-2026-98292 CVE-2026-90098 CVE-2026-89862 \
    CVE-2026-74272 CVE-2026-43095"
CVE_STATUS_WEB888_K_HW[status] = "not-applicable-config: a driver for hardware the board doesn't have, not built (bonding, vc4/v3d GPUs, Wi-Fi: CFG80211/MAC80211, NVMe, fbnic, libwx, stmmac, InfiniBand, Bluetooth, sparx5, qla2xxx, CXL, SoundWire SDCA, x86 coretemp, chipcap2, Intel SOF, saa7134, VFIO, mt76, ice, mlx5, USB audio, UFS, Qualcomm FastRPC, Versal NET EDAC, joysticks all off)"
CVE_STATUS_WEB888_K_FS = "CVE-2026-98250 CVE-2026-99756 CVE-2026-99679 CVE-2026-99369 CVE-2026-98960 CVE-2026-89772 CVE-2026-80899 CVE-2026-72377"
CVE_STATUS_WEB888_K_FS[status] = "not-applicable-config: the file system or file server is not built (CONFIG_BTRFS_FS, EROFS_FS, AFS_FS, XFS_FS, NFSD off)"
CVE_STATUS_WEB888_K_ARCH = "CVE-2026-99337 CVE-2026-99472 CVE-2026-99493 CVE-2026-99495 CVE-2026-99586 CVE-2026-99125 CVE-2026-97526 CVE-2026-98652 CVE-2026-90211 CVE-2026-93181 CVE-2026-98551"
CVE_STATUS_WEB888_K_ARCH[status] = "not-applicable-platform: s390, x86 or arm64 code (arm64 SMMUv3 included), or KVM (which 32-bit ARM no longer has); this is a 32-bit ARM (Zynq-7000) kernel"
CVE_STATUS[CVE-2026-98816] = "not-applicable-config: constant blinding is part of the BPF JIT, which is not built (CONFIG_BPF_JIT off)"
CVE_STATUS[CVE-2026-98938] = "not-applicable-config: Rust support is not built (CONFIG_RUST off)"
CVE_STATUS[CVE-2026-98972] = "not-applicable-config: cpusets are not built (CONFIG_CPUSETS off)"
CVE_STATUS[CVE-2026-98802] = "not-applicable-config: IPv6 segment routing is not built (CONFIG_IPV6_SEG6_LWTUNNEL off)"
CVE_STATUS[CVE-2026-93216] = "not-applicable-config: page_owner is not built (CONFIG_PAGE_OWNER off)"
CVE_STATUS[CVE-2026-68086] = "not-applicable-config: khugepaged is not built (no CONFIG_TRANSPARENT_HUGEPAGE on 32-bit ARM)"
CVE_STATUS[CVE-2026-46017] = "not-applicable-config: the deferred split queue is part of transparent huge pages, which are not built (CONFIG_TRANSPARENT_HUGEPAGE off)"
CVE_STATUS[CVE-2026-43326] = "not-applicable-config: sched_ext is not built (CONFIG_SCHED_CLASS_EXT off)"
CVE_STATUS[CVE-2026-43174] = "not-applicable-config: io_uring zero-copy receive is not built (CONFIG_IO_URING_ZCRX off)"
CVE_STATUS[CVE-2026-98427] = "not-applicable-config: CoDel is not built (CONFIG_NET_SCH_CODEL, NET_SCH_FQ_CODEL and MAC80211 off)"
CVE_STATUS[CVE-2026-74342] = "not-applicable-config: needs an LSM with a kernfs_init_security hook (SELinux); CONFIG_SECURITY is off"
CVE_STATUS[CVE-2026-98285] = "not-applicable-config: bridge VLAN filtering is not built (CONFIG_BRIDGE_VLAN_FILTERING off), and the bridge module is not installed in the image"
CVE_STATUS[CVE-2026-46153] = "not-applicable-config: 802.1Q is built as a module (CONFIG_VLAN_8021Q=m) that the image doesn't install"
CVE_STATUS[CVE-2021-3714] = "not-applicable-config: memory deduplication is not built (CONFIG_KSM off)"
CVE_STATUS[CVE-2023-6240] = "not-applicable-config: the kernel's RSA is not built (CONFIG_CRYPTO_RSA off)"
CVE_STATUS[CVE-2020-10774] = "not-applicable-config: /proc/sys/kernel/rh_features is in Red Hat's kernels only"
CVE_STATUS[CVE-2026-98983] = "not-reachable: unshare() of a namespace needs CAP_SYS_ADMIN (no user namespaces: CONFIG_NAMESPACES off) and then a failed allocation; root is the only account with a login"
CVE_STATUS[CVE-2026-98747] = "not-reachable: on unregistering a serial port that has no port device: unbinding the UART driver (root, through sysfs) or a failed probe; the board's UART is the Zynq PS UART, always present"
CVE_STATUS[CVE-2026-98558] = "not-reachable: needs a CPU taken offline (root, through sysfs); both CPUs stay online"
CVE_STATUS[CVE-2010-4563] = "not-reachable: tells whether an interface is in promiscuous mode; none is (no tcpdump or other sniffer in the image)"
# The scan of 2026-11-20 (unscored yet), the ones 6.18.64 doesn't fix:
# memory-management features that aren't built
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_MM"
CVE_STATUS_WEB888_K_MM = "CVE-2026-99643 CVE-2026-99660 CVE-2026-99669 CVE-2026-99652 CVE-2026-99701 CVE-2026-99650 CVE-2026-99727 CVE-2026-99729"
CVE_STATUS_WEB888_K_MM[status] = "not-applicable-config: in transparent huge pages, userfaultfd, KSM or device-private memory, none of them built (CONFIG_TRANSPARENT_HUGEPAGE, USERFAULTFD, KSM, DEVICE_PRIVATE off)"
CVE_STATUS[CVE-2026-99595] = "not-applicable-config: the throttle state is CFS bandwidth control's, which is not built (CONFIG_CFS_BANDWIDTH off)"
CVE_STATUS[CVE-2026-99674] = "not-reachable: the board has no CAN interface: the Zynq's CAN controllers are disabled in its device tree (no can netdevice to send to)"
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_SWAP"
CVE_STATUS_WEB888_K_SWAP = "CVE-2026-99736 CVE-2026-99738"
CVE_STATUS_WEB888_K_SWAP[status] = "not-reachable: shmem swap-in; the image sets up no swap (only root could add one, and root is the only account with a login)"
CVE_STATUS[CVE-1999-0524] = "upstream-wontfix: Linux answers ICMP timestamp requests (RFC 792) by design and never address mask requests; the clock it gives away is UTC, which the receiver shows anyway"
# The scans of 2026-11-30/12-01: 68 of the 102 new kernel CVEs are fixed
# in 6.18.66, two are patched above (their patches carry CVE: tags), and
# the rest are in code a build of this kernel (the unit's
# /proc/config.gz) doesn't compile, checked file by file; most joined
# the groups above (BPF, SMB, OCFS2, AMD, FB, HW: saa7134, Bluetooth,
# HiSilicon VFIO, CXL, mt76, ice)
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_NTFS CVE_STATUS_WEB888_K_CPUSET"
CVE_STATUS_WEB888_K_NTFS = "CVE-2026-100006 CVE-2026-100007 CVE-2026-100008 CVE-2026-100009 CVE-2026-100010 CVE-2026-99995"
CVE_STATUS_WEB888_K_NTFS[status] = "not-applicable-config: the ntfs driver (fs/ntfs) is not in this tree; ntfs3 is not built either"
CVE_STATUS_WEB888_K_CPUSET = "CVE-2026-139192 CVE-2026-139194"
CVE_STATUS_WEB888_K_CPUSET[status] = "not-applicable-config: cpusets are not built (CONFIG_CPUSETS off)"
CVE_STATUS[CVE-2026-139772] = "not-applicable-config: proxy execution with core scheduling; neither is built (CONFIG_SCHED_PROXY_EXEC, SCHED_CORE off)"
CVE_STATUS[CVE-2026-139795] = "not-applicable-config: the Microsoft Azure Network Adapter driver (CONFIG_MICROSOFT_MANA) is not built; it exists only for x86-64 and arm64 Hyper-V guests"
# The scan of 2026-12-04: 45 new kernel CVEs, fixed so far only in 7.3.7
# and 7.4 (no 6.18 release has them yet). Checked file by file against a
# build of this kernel with the unit's /proc/config.gz; none needs a
# backport.
CVE_STATUS_WEB888_K_BPF += "CVE-2026-143153 CVE-2026-143306 CVE-2026-143324 CVE-2026-143353 CVE-2026-143358 CVE-2026-143363"
CVE_STATUS_WEB888_K_SMB += "CVE-2026-143038 CVE-2026-143060"
CVE_STATUS_WEB888_K_FS += "CVE-2026-143200 CVE-2026-143339"
CVE_STATUS_WEB888_K_ARCH += "CVE-2026-143077 CVE-2026-143367"
CVE_STATUS_WEB888_K_HW += "CVE-2026-142957 CVE-2026-142961 CVE-2026-143073 CVE-2026-143094 CVE-2026-143120 \
    CVE-2026-143156 CVE-2026-143206 CVE-2026-143207 CVE-2026-143214 CVE-2026-143250 CVE-2026-143311 \
    CVE-2026-143312 CVE-2026-143316 CVE-2026-143383 CVE-2026-143390"
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_SCX CVE_STATUS_WEB888_K_TLS"
CVE_STATUS_WEB888_K_SCX = "CVE-2026-143085 CVE-2026-143194 CVE-2026-143323"
CVE_STATUS_WEB888_K_SCX[status] = "not-applicable-config: sched_ext is not built (CONFIG_SCHED_CLASS_EXT off)"
CVE_STATUS_WEB888_K_TLS = "CVE-2026-143187 CVE-2026-143188"
CVE_STATUS_WEB888_K_TLS[status] = "not-applicable-config: kernel TLS is not built (CONFIG_TLS off)"
CVE_STATUS[CVE-2026-143075] = "not-applicable-config: kprobe/uprobe/fprobe trace events are not built (CONFIG_PROBE_EVENTS off)"
CVE_STATUS[CVE-2026-143289] = "not-applicable-config: multicast routing is not built (CONFIG_IP_MROUTE, IPV6_MROUTE off)"
CVE_STATUS[CVE-2026-143293] = "not-applicable-config: virtio_blk is not built (CONFIG_VIRTIO_BLK off)"
CVE_STATUS[CVE-2026-143299] = "not-reachable: virtio_ring is built but there is no virtio transport (CONFIG_VIRTIO_PCI, VIRTIO_MMIO off), so no virtio device"
CVE_STATUS[CVE-2026-143128] = "not-applicable-config: network namespaces are not built (CONFIG_NAMESPACES off): the only netns is init_net, which is never dismantled"
CVE_STATUS[CVE-2026-143291] = "not-reachable: the board has no CAN interface: the Zynq's CAN controllers are disabled in its device tree"
CVE_STATUS[CVE-2026-143028] = "not-reachable: device-mapper tables are built through /dev/mapper/control (root's); here only dm-verity during a RAUC install, and root is the only account with a login"
CVE_STATUS[CVE-2026-143051] = "not-reachable: overlayfs data-only lower layers (lowerdir with ::) are not used; the image's overlays (/var/lib, /var/cache, /srv, /var/spool) have one lower layer, and the leak needs a failed inode allocation"
CVE_STATUS[CVE-2026-143052] = "not-reachable: the use-after-free needs an upper layer whose dentries die on dput (FUSE, not built: CONFIG_FUSE_FS off); the image's upper layers are tmpfs"
CVE_STATUS[CVE-2026-143053] = "not-reachable: concurrent GPIO label updates need line requests through /dev/gpiochip0 (root's, mode 0600); root is the only account with a login"
CVE_STATUS[CVE-2026-143109] = "not-reachable: needs open_by_handle_at (CAP_DAC_READ_SEARCH), open_tree and move_mount, all root's; root is the only account with a login"
CVE_STATUS[CVE-2026-143259] = "not-reachable: needs a SCHED_DEADLINE task (CAP_SYS_NICE: root) moved out of its class while it exits; none runs, and root is the only account with a login"
CVE_STATUS[CVE-2026-143278] = "not-reachable: on unregistering a network device with cached IPv6 routes; the board's devices (eth0, lo, sit0) are never unregistered, only root could add and remove others, and root is the only account with a login"
# The scan of 2026-12-06: 4 new kernel CVEs (fixed in 6.18.67, 7.3.x, 7.4)
CVE_STATUS_WEB888_K_SMB += "CVE-2026-143042 CVE-2026-143032"
CVE_STATUS_WEB888_K_ARCH += "CVE-2026-143420"
CVE_STATUS[CVE-2026-139188] = "not-applicable-config: traffic control is not built (CONFIG_NET_SCHED off), so no qdisc accounts GSO segments; nor are TUN or virtio_net, the usual sources of SKB_GSO_DODGY packets"
# The scan of 2026-12-07: 320 new kernel CVEs; 6.18.67 fixes 292 (none
# in the files where Xilinx's version is kept). The other 28 have no 6.18
# fix yet; checked file by file against a build of this kernel with the
# unit's /proc/config.gz: 27 in code it doesn't compile, one out of reach.
CVE_STATUS_WEB888_K_BPF += "CVE-2026-143670 CVE-2026-143677 CVE-2026-143679 CVE-2026-143683 CVE-2026-143686 \
    CVE-2026-143687 CVE-2026-143700 CVE-2026-143701 CVE-2026-143703"
CVE_STATUS_WEB888_K_SCX += "CVE-2026-145915"
CVE_STATUS_WEB888_K_AMD += "CVE-2026-143650 CVE-2026-143651 CVE-2026-143652 CVE-2026-143653 CVE-2026-143655"
CVE_STATUS_WEB888_K_ARCH += "CVE-2026-143627 CVE-2026-143775"
CVE_STATUS_WEB888_K_FS += "CVE-2026-143728"
CVE_STATUS_WEB888_K_HW += "CVE-2026-143484 CVE-2026-143738 CVE-2026-143740 CVE-2026-143783 CVE-2026-143784"
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_IPVS"
CVE_STATUS_WEB888_K_IPVS = "CVE-2026-143470 CVE-2026-143471 CVE-2026-143574"
CVE_STATUS_WEB888_K_IPVS[status] = "not-applicable-config: IPVS is not built (CONFIG_NETFILTER, IP_VS off)"
CVE_STATUS[CVE-2026-143664] = "not-applicable-config: core scheduling is not built (CONFIG_SCHED_CORE off)"
CVE_STATUS[CVE-2026-143483] = "not-reachable: ALSA timer slave instances are made through /dev/snd/timer or the sequencer; the board has no sound device and nothing opens the timer, and root is the only account with a login"
# The scan of 2026-12-17 (v0.21.2): 19 new kernel CVEs, fixed so far only
# in 7.3.7-7.3.9 and 7.4. Checked against the unit's /proc/config.gz and
# the files each fix touches: 17 in code this kernel doesn't compile,
# two built but out of reach.
CVE_STATUS_WEB888_K_NTFS += "CVE-2026-146155 CVE-2026-146061 CVE-2026-146060"
CVE_STATUS_WEB888_K_FS += "CVE-2026-146128"
CVE_STATUS_WEB888_K_BPF += "CVE-2026-146063"
CVE_STATUS_WEB888_K_ARCH += "CVE-2026-145929"
CVE_STATUS_WEB888_K_HW += "CVE-2026-146144 CVE-2026-146078"
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_MPTCP CVE_STATUS_WEB888_K_XFRM"
CVE_STATUS_WEB888_K_MPTCP = "CVE-2026-146007 CVE-2026-146009"
CVE_STATUS_WEB888_K_MPTCP[status] = "not-applicable-config: MPTCP is not built (CONFIG_MPTCP off)"
CVE_STATUS_WEB888_K_XFRM = "CVE-2026-146151 CVE-2026-146036"
CVE_STATUS_WEB888_K_XFRM[status] = "not-applicable-config: IPsec (XFRM) is not built, nor are skb extensions, which carry its sec_path (CONFIG_XFRM, SKB_EXTENSIONS off)"
CVE_STATUS[CVE-2026-146101] = "not-applicable-config: conntrack is part of netfilter, which is not built (CONFIG_NETFILTER off)"
CVE_STATUS[CVE-2026-145952] = "not-applicable-config: the pNFS flexfiles layout is NFSv4.1's; this kernel's NFS client is v3 only (CONFIG_NFS_V4 off)"
CVE_STATUS[CVE-2026-146085] = "not-applicable-config: hugetlb pages are not built (CONFIG_HUGETLBFS, HUGETLB_PAGE off)"
CVE_STATUS[CVE-2026-146058] = "not-applicable-config: DAMON is not built (CONFIG_DAMON off)"
CVE_STATUS[CVE-2026-146005] = "not-reachable: the watchdog's time left is readable only through the sysfs timeleft attribute, which is not built (CONFIG_WATCHDOG_SYSFS off); the ioctl needs /dev/watchdog, which systemd holds and only root can open"
CVE_STATUS[CVE-2026-146134] = "not-reachable: RWF_ATOMIC on ext4 needs a block device with atomic writes; the SD card (MMC) has none, so ext4 refuses atomic writes here (XFS, the reflink case, is not built)"
CVE_STATUS[CVE-2026-146023] = "ignored: the stall needs more than net.ipv6.route.gc_thresh (1024) cached IPv6 routes and grows with the CPUs waiting for the gc, two here: at most two gc runs back to back. The 7.3 fix doesn't apply to 6.18's ip6_fib.c; take it when 6.18 stable has it"
# The scan of 2026-12-20 (v0.21.3): two new kernel CVEs, neither compiled.
CVE_STATUS_WEB888_K_SMB += "CVE-2026-98318"
CVE_STATUS[CVE-2026-146055] = "not-applicable-config: trace event filters (kernel/trace/trace_events_filter.c) are built only with event tracing, which needs ftrace; this kernel has none (CONFIG_FTRACE off, so no TRACING, EVENT_TRACING or tracefs; PERF_EVENTS has no tracepoint events without them)"
# The scan of 2026-12-23 (v0.21.3): 494 new kernel CVEs. 6.18.69 fixes 453
# (none in the files where Xilinx's version is kept), 12 are to be fixed
# in 6.18.71 and 29 have no 6.18 fix yet. Those 41, checked file by file
# against a build of this kernel with the unit's /proc/config.gz: 33 in
# code it doesn't compile, eight built but not in use or out of reach.
CVE_STATUS_WEB888_K_SMB += "CVE-2026-146257 CVE-2026-146259 CVE-2026-146263 CVE-2026-146264 CVE-2026-146266 \
    CVE-2026-146267 CVE-2026-146268"
CVE_STATUS_WEB888_K_HW += "CVE-2026-139082 CVE-2026-139085 CVE-2026-146303 CVE-2026-146353 CVE-2026-146364 \
    CVE-2026-146365 CVE-2026-157541 CVE-2026-157577 CVE-2026-157580 CVE-2026-157599 CVE-2026-157600 \
    CVE-2026-157601 CVE-2026-157651"
CVE_STATUS_WEB888_K_AMD += "CVE-2026-146249"
CVE_STATUS_WEB888_K_FS += "CVE-2026-157483"
CVE_STATUS_WEB888_K_SCX += "CVE-2026-157509"
CVE_STATUS_WEB888_K_MM += "CVE-2026-146367"
CVE_STATUS_WEB888_K_MPTCP += "CVE-2026-146287"
CVE_STATUS_WEB888_K_BPF += "CVE-2026-157587"
CVE_STATUS_GROUPS += "CVE_STATUS_WEB888_K_AMT"
CVE_STATUS_WEB888_K_AMT = "CVE-2026-157527 CVE-2026-157528 CVE-2026-157529 CVE-2026-157530"
CVE_STATUS_WEB888_K_AMT[status] = "not-applicable-config: automatic multicast tunneling is not built (CONFIG_AMT off)"
CVE_STATUS[CVE-2026-157667] = "not-applicable-config: virtual machine sockets are not built (CONFIG_VSOCKETS off)"
CVE_STATUS[CVE-2026-146319] = "not-applicable-config: virtiofs and FUSE are not built (CONFIG_VIRTIO_FS, FUSE_FS off)"
CVE_STATUS[CVE-2026-157452] = "not-applicable-config: the ALSA sequencer is not built (CONFIG_SND_SEQUENCER off)"
CVE_STATUS[CVE-2026-156728] = "not-applicable-config: xHCI is not built (CONFIG_USB_XHCI_HCD, USB_XHCI_SIDEBAND off); Zynq-7000 has ChipIdea USB 2.0"
CVE_STATUS[CVE-2026-146381] = "not-applicable-config: the legacy PCI I/O files are not built (HAVE_PCI_LEGACY, which 32-bit ARM doesn't define), nor is lockdown (CONFIG_SECURITY off); the board has no PCI"
CVE_STATUS[CVE-2026-157692] = "not-applicable-config: needs registered buffers in huge pages of 4 GiB or more; huge pages are not built (CONFIG_HUGETLBFS, TRANSPARENT_HUGEPAGE off) and this is a 32-bit system"
CVE_STATUS[CVE-2026-157693] = "not-applicable-config: what a busy SQPOLL thread holds up is attaching BPF trampolines and removing ftrace ops; neither is built (CONFIG_BPF_SYSCALL, FTRACE off)"
CVE_STATUS[CVE-2026-157628] = "not-applicable-config: needs a driver that has fewer receive queues after its XDP program is removed at unregistering, as virtio_net (CONFIG_VIRTIO_NET off); XDP programs can't be loaded here (CONFIG_BPF_SYSCALL off)"
CVE_STATUS[CVE-2026-157496] = "not-reachable: a program's own data in a file it zeroes with fallocate(FALLOC_FL_ZERO_RANGE) up to its unaligned end; the one writable ext4 (/config) holds settings that root's services write, web888d without that call"
CVE_STATUS[CVE-2026-157637] = "not-reachable: needs the program that owns a listening TCP socket to shutdown() it and listen() on it again while a SYN comes in; the unit's listeners (systemd's for SSH, systemd-resolved, web888d) don't, and root is the only account with a login"
CVE_STATUS[CVE-2026-157697] = "not-reachable: system.* attributes on an overlay whose upper layer takes them (f2fs, NTFS, FUSE; none built); the image's upper layers are tmpfs, which has only the POSIX ACLs, and those are checked"
# Two that 6.18.69 brought in with its fixes (CVE-2026-142911 has no 6.18
# fix yet, -99499's is in 6.18.71): only btrfs reads with page faults off,
# as the first needs; the second is s390's PCI.
CVE_STATUS_WEB888_K_FS += "CVE-2026-142911"
CVE_STATUS_WEB888_K_ARCH += "CVE-2026-99499"
# The scan of 2026-12-29 (v0.26.0).
CVE_STATUS_WEB888_K_ARCH += "CVE-2026-157754 CVE-2026-157760 CVE-2026-157765"
CVE_STATUS_WEB888_K_AMD += "CVE-2026-157777 CVE-2026-157779"
CVE_STATUS_WEB888_K_HW += "CVE-2026-157751"
CVE_STATUS[CVE-2026-157704] = "not-applicable-config: the Intel Xe GPU driver is not built (CONFIG_DRM_XE off)"
CVE_STATUS[CVE-2026-161608] = "not-applicable-config: fs-verity is not built (CONFIG_FS_VERITY off)"
CVE_STATUS[CVE-2026-157846] = "not-reachable: needs a hwmon attribute whose mode root has changed; the board registers no hwmon device, and root is the only account with a login"
CVE_STATUS[CVE-2026-157707] = "not-reachable: needs a receive window of 0 at connection setup, set with TCP_REPAIR_WINDOW (CAP_NET_ADMIN); nothing in the image uses TCP_REPAIR, and root is the only account with a login"
# The scan of 2026-12-30.
CVE_STATUS_WEB888_K_HW += "CVE-2026-161622 CVE-2026-161623 CVE-2026-161662"
CVE_STATUS_WEB888_K_SMB += "CVE-2026-161733"
CVE_STATUS[CVE-2026-161700] = "not-applicable-config: the VMClock PTP driver (virtual machines') is not built (CONFIG_PTP_1588_CLOCK_VMCLOCK off)"
