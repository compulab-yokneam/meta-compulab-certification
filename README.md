# CompuLab W8997 certification kit 1.0
Optional Wrynose layer for AW-CM276NF / 88W8997 on the unified `cl-imx93`
image. Enable it only in the dedicated certification build. The normal
`bld-xwayland` build does not include this layer.

## Contents and provenance
- NXP driver: `lf-6.12.49_2.2.0`, pinned at
  `84ca65c9ff935d7f2999af100a82531c22c65234` (driver 540.p33).
- Kernel source pinned at `151c7ba2014af60c740993848036dea9b7a4a3e9`, with
  a certification fragment disabling its in-tree NXP driver copy.
- SDIO table export patch supplies the `sdio:c*v02DFd9141*` module alias.
- Exact user-tested `labtool` 1.1.0.164-A1 executable and `SetUp.ini` from
  `MFG-W8997-MF-LABTOOL-U14-1.1.0.164-A1-16.80.205.p164`.
- `SHA256SUMS` and `provenance.json` beside the files record their identity.
  Installation checks these hashes. Packaging disables stripping and debug
  splitting to preserve the executable bytes.

The proprietary vendor files use `LICENSE = "CLOSED"`; this layer does not
supply a new redistribution license for them.

## Build
From the BSP root, create the configuration once:
```sh
sources/meta-compulab-certification/scripts/setup-build bld-xwayland bld-certification
```

The setup script copies the normal build's configuration, removes its devtool
workspace layer, adds this layer, selects `cl-imx93`, and assigns a separate
`tmp` and deploy directory. Downloads and sstate cache are shared; workdirs,
pkgdata and images are separate. The script refuses to overwrite an existing
configuration. Review copied site-specific settings when using another base.

```sh
source sources/openembedded-core/oe-init-build-env bld-certification
bitbake cl-imx9-certification
```

The image includes the normal `cl-imx9` packages plus
`w8997-certification-kit`. Output is under
`bld-certification/tmp/deploy/images/cl-imx93/`.

Individual package builds:
```sh
bitbake w8997-labtool kernel-module-nxp-wlan
```

The driver selection is scoped to `cl-imx93`. Other MACHINE values retain
normal BSP driver selection. Keep production builds free of this layer.
The normal BSP's kernel localversion propagation fix remains necessary so
external modules match the kernel release.

## Target use
The preserved files are installed in
`/usr/lib/compulab-certification/w8997/1.1.0.164-A1/`.

```sh
cd /usr/lib/compulab-certification/w8997/1.1.0.164-A1
sha256sum -c SHA256SUMS
uname -r
modinfo -F vermagic moal
modinfo -F alias moal | grep -i '02dfd9141'
```

`SetUp.ini` uses `ETH_PORT = mlan0`. Keep the preserved copy unchanged; copy
the directory to a working location if a test requires configuration edits.
Run `./labtool` from that working directory after applying the lab's approved
manufacturing firmware and driver loading procedure. This kit does not
change production `modprobe.d`, NetworkManager settings, or automatically
switch the radio into manufacturing mode.

Manufacturing firmware and calibration files referenced by `SetUp.ini` are
not included in this kit. The vendor archive's `16.80.205.p164` identifier
records its provenance; it is not evidence that the firmware is installed.


# UCM-iMX93 / AW-CM276NF manufacturing RF test package
This package runs native ARM64 Labtool with 88W8997 manufacturing firmware.

## Compatibility and validation
- Hardware tested: UCM-iMX93 with AzureWave AW-CM276NF, SDIO device `02df:9141`.
- kernel: `6.18.20-3.1-lts-next-g151c7ba2014a-dirty`.
- Labtool: 1.0.0.164, rebuilt for ARM64 with a fix for native Ethernet `hostcmd` transport.
- Firmware reported by Labtool: 16.80.205.164; manufacturing version: 2.0.0.63.
- Runtime requirements: glibc 2.38 or newer, libbluetooth.so.3, libstdc++.so.6, libgcc_s.so.1, libm.so.6 and libpthread.so.0.

Labtool command `88` successfully read the firmware version. Commands `35 1 13 1 20 400` and `35 0` returned `0x00000000` for start and stop. These results validate command communication and acceptance. They do not establish measured RF power, correct calibration, a compliant random payload, or completion of certification testing.

The package does not include module-specific `WlanCalData_ext.conf`. Source code and SDK are not included. Distribution and use of vendor components remain subject to their applicable licenses.

## 1. Check the target and preserve its normal configuration
Run as root on the target:

```sh
uname -r
getconf GNU_LIBC_VERSION
ethtool -i mlan0
lsmod | grep -E 'moal|mlan|mwifiex|btmrvl'
modprobe -c | grep '^options moal'
```

Build modules against that target kernel
Record the normal Wi-Fi driver, firmware and service configuration. Keep the original BSP/module packages available if these packages replace an existing vendor driver. Record any previously added blacklists under `/etc/modprobe.d/` or `/usr/lib/modprobe.d/`. This procedure does not require adding permanent blacklists.
Copy this directory to the target

## 2. Build the vendor modules in your Yocto BSP
The provided `kernel-module-nxp-wlan` directory contains a **`.bbappend`**, not a standalone recipe. It requires the base `kernel-module-nxp-wlan` recipe from your BSP layers.

Before building:

1. Put the append and its `files/` directory in your custom layer, retaining the directory structure.
2. Adapt the `:cl-imx93` overrides to your MACHINE override. Without that change, a different MACHINE may silently select the base recipe's driver revision instead of the intended 8997-capable version.

In your configured BSP build environment (substitute your actual machine):

```sh
MACHINE=your-machine bitbake -e kernel-module-nxp-wlan > /tmp/nxp-wlan-environment.txt
grep -E '^(SRCBRANCH|SRCREV|SRC_URI|S|EXTRA_OEMAKE)=' /tmp/nxp-wlan-environment.txt
MACHINE=your-machine bitbake kernel-module-nxp-wlan
```

Confirm the effective revision is `84ca65c9ff935d7f2999af100a82531c22c65234`, the patch is included, and SD8997 support is enabled. Preserve build logs and the exact BSP/kernel revision. Compilation against an older kernel may require compatibility changes; successful source selection is not proof of runtime compatibility.

Deploy the resulting **both `mlan` and `moal` module packages** from your build's deploy directory. Package format and versioned names depend on your BSP. The Debian installation example below applies only to targets using dpkg. If dependencies are missing, build/install those from the same BSP rather than forcing installation.

## 3. Stop normal Wi-Fi and install the modules
Unload only modules that are currently loaded, in this order:
```sh
modprobe -r moal
modprobe -r mlan
modprobe -r mwifiex_sdio
modprobe -r mwifiex
```

A “module not found” message for an absent module is harmless. If a loaded module is in use, resolve the users first; do not force removal.

From the package directory:
```sh
dpkg -i ./kernel-module-mlan-*.deb ./kernel-module-moal-*.deb
depmod -a
modinfo -F vermagic moal
modinfo -F alias moal | grep -i 9141
```

Confirm the vermagic matches the running kernel. From the Labtool package directory, install the firmware:

```sh
install -d /lib/firmware/mrvl
install -m 0644 ./sdio8997_sdio_combo.bin /lib/firmware/mrvl/sdio8997_sdio_combo.bin
```

The alias output should include `sdio:c*v02DFd9141*`. Installing only packages named `kernel-module-nxp-wlan-*` does not install these split module packages.

## 4. Load manufacturing firmware
```sh
moal_path=$(modinfo -n moal)
modprobe cfg80211
modprobe mlan
insmod "$moal_path" mfg_mode=1 drv_mode=1 \
    fw_name=mrvl/sdio8997_sdio_combo.bin cal_data_cfg=none

dmesg | tail -80
ip link show
ls -l /sys/bus/sdio/devices/mmc2:0001:1/driver
```

`insmod` bypasses `options moal mod_para=...` in modprobe configuration. Dependencies must therefore be loaded first. Do not add `mod_para=`: this driver treats that as an empty filename and fail

Expected milestones are firmware download completion, `WLAN FW is active`, and creation of `mlan0` bound to the vendor driver.

In the tested setup, `get_fw_info failed`, version `0.0.0.p0`, and a zero MAC appeared during driver initialization, but Labtool subsequently read the correct manufacturing firmware version. Treat command `88` as the next required communication check; these initialization messages alone are not proof of success or failure.

## 5. Run Labtool and verify communication
Keep `SetUp.ini` beside the executable and run from that directory:

```sh
chmod +x ./labtool
./labtool
```

At the Labtool prompts, select `1` for Wi-Fi, then enter `88`. The tested response was:

```text
FW Version: 16.80.205.164    Mfg Version: 2.0.0.63
SOC OR Version: 2.1         Customer ID: 0
RF OR Version: 8.6          Customer ID: 0
```

The initial `SIOCGIWPRIV: Operation not supported` / “no private ioctls” message can still appear. The patched executable uses the Ethernet hostcmd fallback. A valid response to `88`, rather than that initial message, determines whether communication works.

Do not proceed if `88` reports `0xFFFFFFF9`, zero versions or an ioctl error.

## 6. Configure the measurement and transmit
Before measurements, agree with the laboratory on band, channel, bandwidth, rate, antenna path, target power, packet length, interpacket gap and payload requirements. Consult Labtool's command-specific help, such as `22?` and `35?`, and the 88W8997 Labtool User Guide V5.0.

Command `22` sets power using calibration data. The supplied configuration selects `NO_EEPROM=1` and names `WlanCalData_ext.conf`.

The following is the tested packet-transmission example, not a complete certification measurement configuration. At the Labtool Wi-Fi prompt:

```text
35 1 13 1 20 400
```

This requests repeated 54 Mbps packets, a configured 20 microsecond gap and 1024-byte packet length (`400` hexadecimal). It does not set channel, bandwidth, antenna path or calibrated power. It uses the default payload pattern; random/pseudorandom payload suitability has not been verified. Command `18` generates an unmodulated carrier and is not a substitute for random-data packets.

Confirm the signal on the measurement instrument. Stop transmission explicitly:

```text
35 0
```

Successful start and stop returned `DutIf_AdjustPcktSifs: 0x00000000`. Exit with `99` from the Wi-Fi menu, then `99` from the main menu.

## 7. Restore normal Wi-Fi
After stopping TX and exiting Labtool:
```sh
modprobe -r moal
modprobe -r mlan
```

Restore any blacklist, module-autoload and service settings changed for the test. The vendor packages may install moal autoload/configuration files; inspect those before rebooting so both drivers are not unintentionally loaded. If these packages replaced original vendor packages, reinstall the originals when restoring that BSP configuration.

For a target whose normal driver was `mwifiex_sdio`, a power cycle after restoring the normal boot configuration is the cleanest way to avoid retaining manufacturing firmware. Then verify normal driver ownership with `ethtool -i mlan0` (or the actual Wi-Fi interface name), check firmware initialization and restore normal Wi-Fi services. If autoload is intentionally disabled, load `mwifiex_sdio` explicitly after the power cycle.

Do not replace or rename the production firmware with the manufacturing binary. Keep the production BSP on its validated normal driver unless a separate production-driver qualification is performed.

## Troubleshooting and evidence
| Symptom | Check or correction |
| --- | --- |
| `mlan0` owned by `mwifiex_sdio` | Unload the normal Wi-Fi stack before loading vendor modules. |
| `Invalid block: #}` / module-parameter file error | Use the direct `insmod` sequence above; do not use empty `mod_para=`. |
| Unknown `cfg80211_*` symbols | Load `cfg80211` first; if errors remain, check kernel/module compatibility. |
| `88` returns `0xFFFFFFF9` | Confirm patched binary, driver ownership, manufacturing firmware and ioctl error output. |

For support, retain `uname -r`, `modinfo moal`, `lsmod`, device binding, the firmware-load dmesg, Labtool `88` output, exact RF commands and measurement results. Keep this package, its matching BSP/kernel and patched-source/build records together; temporary recipe sysroots and mutable build revisions are not durable release records.
