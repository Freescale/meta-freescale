# Copyright 2020-2021,2025 NXP

require recipes-security/optee-imx/optee-client-fslc.inc

# Share the i.MX init script with qoriq and recipes in other layers
# whose default search paths do not include optee-imx/optee-client
# nooelint: oelint.vars.outofcontext, oelint.vars.fileextrapaths
FILESEXTRAPATHS:prepend := "${THISDIR}/../optee-imx/optee-client:"

DEPENDS += "util-linux-libuuid"

SRC_URI:remove = "git://github.com/OP-TEE/optee_client.git;branch=master;protocol=https"
SRC_URI:prepend = "${OPTEE_CLIENT_SRC};branch=${OPTEE_CLIENT_BRANCH} "

OPTEE_CLIENT_SRC ?= "git://github.com/nxp-qoriq/optee_client.git;protocol=https"

inherit pkgconfig

do_install:append () {
    if ! ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'true', 'false', d)}; then
        rm -rf ${D}${libdir}/systemd
    fi
}
