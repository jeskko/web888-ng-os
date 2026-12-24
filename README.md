# web888-ng-os: firmware image for the Web-888 SDR

Yocto 6.0 "Wrynose" image for the Web-888 HF receiver (Zynq-7010): the
`meta-web888` layer and a [kas](https://kas.readthedocs.io) configuration.
Part of web888-ng, together with
[web888-ng-hw](https://github.com/jeskko/web888-ng-hw) (open FPGA, docs,
QEMU virtual Web-888) and [web888-ng](https://github.com/jeskko/web888-ng)
(the `web888d` server).

## Status

**Released for testers:** pre-releases are on the Releases page.

* **On hardware:**
  * v0.2.0's SD card image booted on a tester's Web-888 from the card on
    2026-10-30, with the right RF frequencies.
  * The same unit ran web888d v0.11.0 with the channelizer from its card
    on 2026-11-14.
  * Two more Web-888s run from their cards since 2026-12-03 (v0.17.1, one
    switched from the stock card over the network); one with a GPS
    antenna ran this release's GPS work in a development image.
* **Most testing** is still in the emulator of web888-ng-hw.

| Release | web888d | What's new |
|---|---|---|
| v0.23.0 | v0.25.0 | 64 receivers (web888-ng-hw v0.7.0), audio without gaps for a full receiver, time-code delays against GPS, a steadier NAVTEX decoder; CVE statuses |
| v0.22.0 | v0.24.0 | About 40 % less CPU for the FT8/FT4 skimmers and more decodes, times right over midnight, a TDoA page; an update whose web888d doesn't stay up goes back by itself; Linux 6.18.70 |
| v0.21.3 | v0.23.1 | Security fixes: glibc (DNS responses with RES_NOAAAA, a regex double free), avahi's wide-area DNS-SD off; CVE statuses |
| v0.21.2 | v0.23.1 | Security and package updates: curl 8.24.0, OpenSSL 3.5.10, PCRE2 10.50, glib and OE-Core fixes, Linux 6.18.68; chrony 4.9, frp 0.72.1, cloudflared 2026.12.0 |
| v0.21.1 | v0.23.1 | The AGC no longer silences the audio for seconds after a click; zoomed waterfalls at half the CPU; the admin page behind a TLS proxy again |
| v0.21.0 | v0.23.0 | Security fixes from an audit of the Internet-facing endpoints (the web listener, WebSocket limits, HPSDR sources, a waterfall crash, limits that hold); services restart on any exit; the ADC clock locked to GPS |
| v0.20.1 | v0.22.0 | Security fixes: Dropbear 2026.95 (ECDSA host keys could leak through signing times), Linux 6.18.67; CVE statuses |
| v0.20.0 | v0.22.0 | The system log to a syslog server (systemd-netlogd, `[syslog] system`), no BusyBox syslogd, ECDSA P-384 SSH host keys by default, RBU's times fixed |
| v0.19.0 | v0.21.0 | The ADC clock from the time-code stations without GPS (`[timecode] correct_clock`), channelizer timestamps ~1 ms earlier (fixed), new admin tab layouts |
| v0.18.1 | v0.20.0 | Both CPU cores on boards whose eFuse marks the second one disabled; CVE statuses |
| v0.18.0 | v0.20.0 | The board's GPS: chrony's reference clock, GPS sample timestamps (the PPS stamp, hw v0.6.0), the EXT CLK connector; ed25519 SSH host keys |
| v0.17.1 | v0.19.0 | Kernel security fixes: Linux 6.18.66 (IP fragments, IPv6 routes, ...), block and pagemap backports |
| v0.17.0 | v0.19.0 | Config files that don't stop web888d (#9); a shedding order for the skimmers; WSPR with a third less CPU; a better CW decoder in the page |
| v0.16.2 | v0.18.1 | Four kernel security fixes (ext4, futex, slab, netlink) |
| v0.16.1 | v0.18.1 | Several SSH keys in `web888.txt`; a fix for the made-up admin password; a status bar mark for a newer release |
| v0.16.0 | v0.18.0 | Signals explained and labelled, neural noise reduction (experimental), DGPS beacons, twin passband tuning; Linux 6.18.65 |
| v0.15.0 | v0.17.0 | The receiver as a clock: time-code stations to chrony, NTP for the local network |
| v0.14.0 | | Linux 6.18.64; chrony keeps the clock, with a reference-clock socket for the receiver's LF time-code stations |
| v0.13.0 | v0.16.0 | The page in Finnish, Swedish and German; a Config box |
| v0.12.0 | v0.15.0 | Listener tools, Opus audio, HF propagation forecasts, ADC overload events, an info page, access limits; every CVE in the image assessed |
| v0.11.0 | v0.14.0 | Decoders in the browser, AM AGC speeds, 24 kS/s audio |
| v0.10.0 | v0.13.0 | Logs and a settings backup on the admin page; the card's boot loader updated when the owner asks; the owner's guide |
| v0.9.3 | v0.12.1 | Safe mode: a unit that keeps failing to start stays reachable |
| v0.9.2 | | No unassessed CVEs of CVSS 7.0 or more |
| v0.9.1 | | Security: kernel 6.18.63, newer packages, unused ones removed |
| v0.9.0 | v0.12.0 | Live DX spots, a map of the stations heard, OS updates from the admin page, metrics |
| v0.8.0 | v0.11.0 | FT8, FT4 and WSPR decoded in the browser; skimmers on less CPU |
| v0.7.0 | v0.10.0 | The channelizer by default; VHF reception (experimental: `band = vhf`); NBFM |
| v0.6.0 | v0.9.0 | The channelizer with zoom spectra in the FPGA |
| v0.5.0 | v0.8.0 | KiwiSDR clients such as kiwirecorder and SuperSDR |
| v0.4.0 | v0.7.0 | One image for both bitstreams; the phone layout and frequency labels |
| v0.3.0 | v0.6.0 | Updates over the network, tunnels |
| v0.2.0 | | A second image with the channelizer bitstream |
| v0.1.0 | | The first SD card image |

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
    checked by SHA-256): HF and VHF from v0.2.0, the HF channelizer
    (the default since v0.7.0) from v0.4.0, the VHF channelizer from
    v0.5.0.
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
project's own remote unit runs this way.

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
