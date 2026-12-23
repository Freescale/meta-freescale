# Copyright 2021-2026 NXP
SUMMARY = "NXP i.MX ELE firmware"
DESCRIPTION = "EdgeLock Secure Enclave firmware for i.MX series SoCs"
HOMEPAGE = "https://www.nxp.com/"
SECTION = "base"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"

inherit fsl-eula-unpack use-imx-security-controller-firmware deploy

SRC_URI = "${FSL_MIRROR}/${BP}-${IMX_SRCREV_ABBREV}.bin;fsl-eula=true"
IMX_SRCREV_ABBREV = "de828be"
SRC_URI[sha256sum] = "0ea4006822ba5b66f7f3684ece4ffd7da27e3ce93e4a133b05e22e9710b5681e"

S = "${UNPACKDIR}/${BP}-${IMX_SRCREV_ABBREV}"

do_compile[noexec] = True

do_install() {
    install -d ${D}${nonarch_base_libdir}/firmware/imx/ele
    for fw in ${SECO_FIRMWARE_NAME} ${SECOEXT_FIRMWARE_NAME}; do
        install -m 0644 ${S}/$fw ${D}${nonarch_base_libdir}/firmware/imx/ele
    done

    # The boot container firmware, for imx-boot and the U-Boot boot container
    install -d ${D}/firmware
    for fw in ${SECO_FIRMWARE_NAME}; do
        install -m 0644 ${S}/$fw ${D}/firmware
    done
}

do_deploy () {
    # Deploy the related firmware to be packaged by imx-boot
    install -m 0644 -t ${DEPLOYDIR} ${D}/firmware/*
}
addtask deploy after do_install before do_build

# The boot container firmware goes into a separate package, which images
# do not install.
PACKAGES =+ "${PN}-boot"

# Package the deployed ELE firmware blob explicitly (filesoverride).
# nooelint: oelint.var.filesoverride
FILES:${PN} = "${nonarch_base_libdir}/firmware"
FILES:${PN}-boot += "/firmware"
SYSROOT_DIRS += "/firmware"

RREPLACES:${PN} = "firmware-sentinel"
RPROVIDES:${PN} = "firmware-sentinel"

COMPATIBLE_MACHINE = "(mx8ulp-generic-bsp|mx9-generic-bsp)"
