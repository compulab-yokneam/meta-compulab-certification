FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# W8997 certification kit 1.0: retain SD8997 (02df:9141) support.
SRCBRANCH:cl-imx93 = "lf-6.12.49_2.2.0"
SRCREV:cl-imx93 = "84ca65c9ff935d7f2999af100a82531c22c65234"
SRC_URI:append:cl-imx93 = " file://0001-moal-export-sdio-device-table.patch"
