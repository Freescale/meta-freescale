# Copyright 2019-2024 NXP

SUMMARY = "NXP i.MX SECO firmware"
DESCRIPTION = "Firmware for i.MX Security Controller Subsystem"
HOMEPAGE = "https://www.nxp.com/"
SECTION = "base"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://COPYING;md5=ca53281cc0caa7e320d4945a896fb837"

inherit fsl-eula-unpack use-imx-security-controller-firmware deploy

SRC_URI = "${FSL_MIRROR}/${BPN}-${PV}-${IMX_SRCREV_ABBREV}.bin;fsl-eula=true"

SRC_URI[sha256sum] = "bd8dc01966076836aabff53f2463295294166595006e1db430db21b6ffa6b667"
IMX_SRCREV_ABBREV = "0333596"

S = "${UNPACKDIR}/${BPN}-${PV}-${IMX_SRCREV_ABBREV}"

do_compile[noexec] = True

do_install:append() {
    install -d ${D}${base_libdir}/firmware/${PN}
    install -m 0644 ${S}/firmware/seco/${SECO_FIRMWARE_NAME} ${D}${base_libdir}/firmware/${PN}

    # The boot container firmware, for imx-boot
    install -d ${D}/firmware
    install -m 0644 ${S}/firmware/seco/${SECO_FIRMWARE_NAME} ${D}/firmware
}

addtask deploy after do_install
do_deploy () {
    # Deploy i.MX8 SECO firmware files
    install -m 0644 -t ${DEPLOYDIR} ${D}/firmware/*
}

# The boot container firmware goes into a separate package, which images
# do not install. It comes before ${PN}, which takes all files.
PACKAGES =+ "${PN}-boot"

# The prebuilt SECO firmware is deployed under /lib/firmware, so the main
# package claims the root path explicitly (filesoverride).
# nooelint: oelint.var.filesoverride
FILES:${PN} = "/"
FILES:${PN}-boot += "/firmware"
SYSROOT_DIRS += "/firmware"
COMPATIBLE_MACHINE = "(mx8qm-generic-bsp|mx8qxp-generic-bsp|mx8dxl-generic-bsp|mx8dx-generic-bsp)"
