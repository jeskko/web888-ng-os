# SPDX-License-Identifier: GPL-3.0-or-later
# mksquashfs and unsquashfs are in the image for rauc (root only); rauc
# runs unsquashfs only on bundles whose signature it has checked.
# The scan of 2026-12-13 (no fixed release after 4.7.5)
CVE_STATUS[CVE-2026-150695] = "not-reachable: a NULL dereference in unsquashfs following symbolic links of extract paths, on a crafted image given to it locally; only root runs unsquashfs, and rauc only on signed bundles"
