# Copyright 2024-2026 NXP

SUMMARY = "NXP synchronous sample rate converter"
DESCRIPTION = "Arm NEON library for synchronous audio sample rate conversion."
HOMEPAGE = "https://github.com/nxp-imx/nxp-ssrc"
SECTION = "multimedia"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://COPYING;md5=0858ec9c7a80c4a2cf16e4f825a2cc91"

SSRC_VERSION = "2.2.3"
PV = "${SSRC_VERSION}+git"

SRCBRANCH = "MM_04.11.02_2610_L6.18.54"
NXP_SSRC_SRC ?= "git://github.com/nxp-imx/nxp-ssrc.git;protocol=https"
SRC_URI = "${NXP_SSRC_SRC};branch=${SRCBRANCH}"
SRCREV = "6d2e97ca18af5350ff8bd7868d7d802135280656"

inherit pkgconfig

TOOLCHAIN = "clang"
EXTRA_OEMAKE = 'CLANGCXX="${CXX} ${CXXFLAGS}" CXX="${CXX} ${LDFLAGS}" TARGET_SYS="${TARGET_SYS}"'

do_compile() {
    oe_runmake linuxcross
}

do_install() {
    install -d ${D}${libdir}/pkgconfig ${D}${includedir}/imx-mm/audio-codec/nxp-ssrc
    install -m 0755 ${S}/exec_libcross/libssrcArmNeon.so.${SSRC_VERSION} ${D}${libdir}/
    ln -s libssrcArmNeon.so.${SSRC_VERSION} ${D}${libdir}/libssrcArmNeon.so
    sed -e 's|^libdir=.*|libdir=${libdir}|' \
        -e 's|^includedir=.*|includedir=${includedir}|' \
        ${S}/libssrc.pc > ${D}${libdir}/pkgconfig/libssrc.pc
    install -m 0644 ${S}/ssrcArmNeon/baselibrary/include/* ${D}${includedir}/imx-mm/audio-codec/nxp-ssrc/

    install -d ${D}/unit_tests/NXP_SSRC
    install -m 0755 ${S}/exec_linuxcross/ssrcArmNeon ${D}/unit_tests/NXP_SSRC/
}

FILES:${PN} += "/unit_tests/NXP_SSRC"

COMPATIBLE_HOST = "aarch64.*-linux"
COMPATIBLE_MACHINE = "(mx8-nxp-bsp|mx9-nxp-bsp)"
