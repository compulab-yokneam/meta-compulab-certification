require recipes-fsl/images/cl-imx9.bb
SUMMARY = "CompuLab i.MX93 W8997 certification image"
COMPATIBLE_MACHINE = "^cl-imx93$"
IMAGE_INSTALL:append = " w8997-certification-kit"
export IMAGE_BASENAME = "cl-imx9-certification"
