# Copyright 2020-2022 NXP

SUMMARY = "NXP i.MX CAAM Keyctl"
DESCRIPTION = "NXP i.MX keyctl tool to manage CAAM Keys"
HOMEPAGE = "https://github.com/nxp-imx/keyctl_caam"
SECTION = "base"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=8636bd68fc00cc6a3809b7b58b45f982"

DEPENDS = "openssl"

SRCBRANCH = "lf-6.18.54_2.2.0"
KEYCTL_CAAM_SRC ?= "git://github.com/nxp-imx/keyctl_caam.git;protocol=https"
SRC_URI = "${KEYCTL_CAAM_SRC};branch=${SRCBRANCH}"
SRCREV = "fc0fb26be28f645d155c69245ec0fb93d9414662"

TARGET_CC_ARCH += "${LDFLAGS}"

EXTRA_OEMAKE = "OPENSSL_PATH=${STAGING_INCDIR}"

do_install () {
    oe_runmake DESTDIR=${D} install
}

COMPATIBLE_MACHINE = "(imx-generic-bsp|qoriq)"

