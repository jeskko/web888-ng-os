# web888-ng-os: firmware image for the Web-888 SDR

Yocto 6.0 "Wrynose" image for the Web-888 HF receiver (Zynq-7010): the
`meta-web888` layer and a [kas](https://kas.readthedocs.io) configuration.
Part of web888-ng, together with
[web888-ng-hw](https://github.com/jeskko/web888-ng-hw) (open FPGA, docs,
QEMU virtual Web-888) and [web888-ng](https://github.com/jeskko/web888-ng)
(the `web888d` server).

## Status

**Released for testers:** pre-releases are on the Releases page.

* **On hardware:** two Web-888s run it day and night from their SD cards
  since 2026-12-03, both with a GPS antenna, and take each release over
  the network. A tester's unit has run v0.2.0 and v0.8.0.
* **Every release** is booted, updated and rolled back in the emulator
  of web888-ng-hw first.

The latest releases; the rest, with their notes, are on the
[Releases page](https://github.com/jeskko/web888-ng-os/releases) and in
`docs/release-notes/`:

| Release | web888d | What's new |
|---|---|---|
| v0.27.0 | v0.29.0 | New modes, in the browser and as skimmers: FT2, LQ8 (experimental), VARA, PACTOR and packet radio stations; JS8 skimmers; ALE in the browser; skimmers hear better and use less CPU |
| v0.26.0 | v0.28.0 | DRM broadcasts in the browser, constellations and eye diagrams of the signals being decoded, warnings when the GPS isn't believable |
| v0.25.0 | v0.27.0 | FreeDV stations on the air and their call signs, a light for the chance of hearing a station, space weather and the highest usable frequency now; Linux 6.18.71, OE-Core's December fixes |

## What the image is

* **Boot:** U-Boot SPL with our PS7 initialisation as `BOOT.BIN`, then
  U-Boot, which sets the ADC clock (Si5351, 122.88 MHz) and picks root
  slot A or B with a boot counter
  (`meta-web888/recipes-bsp/u-boot/files/web888.env`). The kernel and
  device tree come from the slot.
* **Card layout** (`meta-web888/files/wic/web888-sd.wks`):
  * the FAT `WEB888` (boot files and `web888.txt`);
  * two 512 MB ext4 root slots;
  * an ext4 configuration partition.
* **System:** linux-xlnx 6.18 LTS, systemd, a read-only root.
  * The open `web888-sdr` driver and web888d, which loads the bitstream
    through the FPGA manager and serves the web UI (8073) and HPSDR
    (1024).
  * Bitstreams come from web888-ng-hw releases (`web888-bitstream`,
    checked by SHA-256): the HF and VHF channelizers, the default,
    from v0.7.0; the frozen stock-compatible HF and VHF ones from
    v0.2.0.
  * SSH is Dropbear on glibc, key only (`-s`): not affected by the musl
    OpenSSH `*`-password bypass (sshhole.com, 2026-11).
* **Owner settings** go in `web888.txt` on the FAT (`web888-setup`):
  * network, hostname, admin password, SSH keys and the bitstream;
  * optional tunnels to the Internet (frp, Cloudflare Tunnel, rathole or
    chisel): `docs/tunnels.md`.
  * `web888-setup.log` next to the file says what was applied.
* **Updates (from v0.3.0):** signed RAUC bundles, installed over the
  network into the other slot with `rauc install <URL>`, or from
  web888d's admin page (**Update**, from v0.9.0). The unit falls back to
  the old slot if the new one doesn't come up: `docs/updates.md`. The
  card's boot loader (no A/B) only when the owner asks (from v0.10.0,
  `web888-bootloader`).
* **For owners:** `docs/owner-guide.md` (install, settings, updates,
  backups, what the unit connects to, recovery); **for testers:**
  `docs/testing-the-sd-image.md`.

Chain-loading from the stock firmware (no card change):
`web888-chainboot-initramfs` with web888-ng-hw's `tools/chainboot`. The
project's remote unit ran this way before it got its card image.

Development image (empty root password, never for release):
`kas-container build kas/web888.yml:kas/dev.yml`. Boot it in the
emulator as the board does, from a copy of the image grown to 2 GB with
each slot's DTB given the emulator's changes:
`emu/run.sh --bootrom --boot-mode sd --sd <copy>`. `emu/tests/sd-image.sh`
does both and checks the boot; `emu/tests/ota.sh` checks updates. Why
Yocto and the SD layout: `docs/os-base.md` in web888-ng-hw.

## Goals

* SD card read-only in normal operation; written only on configuration
  save (atomic, power-safe) and on updates.
* A/B updates with automatic rollback (RAUC + U-Boot boot counter).
* Small footprint; no package manager on the device.
* SBOM (SPDX) and CVE reports with every build.

## Build

Needs podman or docker; the build runs in the kas container. Plan for
~60 GB disk and a few hours for the first build:

```
kas-container build kas/web888.yml
```

With rootless podman, `kas-container`'s user switching can fail; use
`KAS_WORK=<build dir> scripts/kas-podman.sh build kas/web888.yml` from a
plain clone instead.

Output lands in `build/tmp/deploy/images/web888/`. The update bundle
needs a signing key (`docs/updates.md`):
`WEB888_RAUC_KEY=<key.pem> kas build kas/web888.yml:kas/bundle.yml`.

## CI

`config` (GitHub-hosted, also for pull requests) checks that the kas
configuration parses. `image` builds the full image on the project's
self-hosted runner, only for pushes to `main` and tags, never for pull
requests. It is enabled by the repository variable `SELF_HOSTED_RUNNER`,
and signs the update bundle with the secret `WEB888_RAUC_KEY`. A `v*` tag
publishes a GitHub release with the card images, the update bundle, their
SBOM and `SHA256SUMS`, and the notes from `docs/release-notes/<tag>.md`.

## Licence

GPL-3.0-or-later (`COPYING`). Recipes for third-party software keep their
upstream licences; the image's licence manifest and SPDX documents list
them.
