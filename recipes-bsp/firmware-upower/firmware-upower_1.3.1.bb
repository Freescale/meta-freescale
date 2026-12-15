# Copyright 2021-2022 NXP
SUMMARY = "i.MX uPower firmware"
DESCRIPTION = "Firmware for the uPower microcontroller found on i.MX SoCs."
HOMEPAGE = "https://www.nxp.com/"
SECTION = "bsp"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://COPYING;md5=db4762b09b6bda63da103963e6e081de"

SRC_URI = "${FSL_MIRROR}/${BPN}-${PV}.bin;fsl-eula=true"

S = "${UNPACKDIR}/${PN}-${PV}"

inherit fsl-eula-unpack pkgconfig deploy

SRC_URI[sha256sum] = "1df3a03d69feb38a450ee63abc7713d78cf6339988476e4c9f95ebbf63790f66"

do_configure[noexec] = True

do_compile[noexec] = True

do_install() {
    install -Dm 0644 ${S}/${UPOWER_FIRMWARE_NAME} ${D}/firmware/upower.bin
}

BOOT_TOOLS = "imx-boot-tools"

do_deploy () {
    # Deploy the related firmware to be package by imx-boot
    install -d ${DEPLOYDIR}/${BOOT_TOOLS}
    install -m 0644 ${D}/firmware/upower.bin ${DEPLOYDIR}/${BOOT_TOOLS}/upower.bin
}
addtask deploy after do_install before do_build

PACKAGE_ARCH = "${MACHINE_ARCH}"

FILES:${PN} += "/firmware"
SYSROOT_DIRS += "/firmware"

COMPATIBLE_MACHINE = "(mx8ulp-nxp-bsp)"
