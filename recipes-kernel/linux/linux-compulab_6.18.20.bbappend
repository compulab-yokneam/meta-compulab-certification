FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Kernel source baseline used for certification kit 1.0 build validation.
SRCREV:cl-imx93 = "151c7ba2014af60c740993848036dea9b7a4a3e9"
SRC_URI:append:cl-imx93 = " file://w8997-certification.cfg"
