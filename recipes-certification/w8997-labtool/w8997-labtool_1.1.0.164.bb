SUMMARY = "Preserved W8997 certification labtool 1.1.0.164-A1"
LICENSE = "CLOSED"
DEPENDS = "bluez5"
COMPATIBLE_MACHINE = "^cl-imx93$"
SRC_URI = "file://labtool file://SetUp.ini file://SHA256SUMS file://provenance.json"
S = "${UNPACKDIR}"

# Preserve the tested executable; do not strip or split debug data.
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
# Vendor binary uses SysV hashes; relinking would change the tested artifact.
INSANE_SKIP:${PN} += "already-stripped ldflags"
LABTOOL_DIR = "${libdir}/compulab-certification/w8997/1.1.0.164-A1"

do_compile[noexec] = "1"
do_configure[noexec] = "1"
do_install() {
    cd ${UNPACKDIR}
    sha256sum -c SHA256SUMS
    install -d ${D}${LABTOOL_DIR}
    install -m 0755 labtool ${D}${LABTOOL_DIR}/labtool
    install -m 0644 SetUp.ini SHA256SUMS provenance.json ${D}${LABTOOL_DIR}/
}
FILES:${PN} = "${LABTOOL_DIR}"
