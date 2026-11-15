SUMMARY = "W8997 certification kit 1.0"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"
COMPATIBLE_MACHINE = "^cl-imx93$"
inherit packagegroup
RDEPENDS:${PN} = "w8997-labtool kernel-module-nxp-wlan"
