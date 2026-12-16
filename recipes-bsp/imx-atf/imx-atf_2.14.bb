# Copyright (C) 2017-2026 NXP

SUMMARY = "ARM Trusted Firmware for i.MX"
DESCRIPTION = "ARM Trusted Firmware (TF-A) for NXP i.MX SoCs."
HOMEPAGE = "https://github.com/nxp-imx/imx-atf"
SECTION = "bsp"
LICENSE = "BSD-3-Clause"
# Source ships no standalone license file; reference the common BSD-3-Clause text.
# nooelint: oelint.var.licenseremotefile
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/BSD-3-Clause;md5=550794465ba0ec5312d6919e203a55f9"

CVE_PRODUCT = "arm:arm-trusted-firmware \
               arm:trusted_firmware-a \
               arm:arm_trusted_firmware \
               arm_trusted_firmware_project:arm_trusted_firmware \
               trustedfirmware:trusted_firmware-a"

# Baremetal, just need a compiler
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_DEFAULT_DEPS = True
DEPENDS = "virtual/cross-cc"

# Bring in clang compiler if using clang as default
DEPENDS:append:toolchain-clang = " clang-cross-${TARGET_ARCH}"

PV .= "+git${SRCPV}"

SRC_URI = "\
    ${ATF_SRC};branch=${SRCBRANCH} \
    file://0001-feat-imx952-support-full-system-power-control-option.patch \
"
ATF_SRC ?= "git://github.com/nxp-imx/imx-atf.git;protocol=https"
SRCBRANCH = "lf_v2.14"
SRCREV = "af9eb2c1748ee3abc0ead7dc76e462f50c573036"

# Build out of tree and from scratch: the TF-A Makefile does not track
# build options such as SPD, so an incremental build after a
# PACKAGECONFIG change would relink nothing and deploy a stale bl31.bin.
B = "${WORKDIR}/build"
do_compile[cleandirs] = "${B}"

inherit deploy

PACKAGECONFIG ??= "\
    ${@bb.utils.filter('UBOOT_CONFIG', 'crrm', d)} \
    ${@bb.utils.filter('MACHINE_FEATURES', 'optee', d)}"

PACKAGECONFIG[crrm] = "IMX_CRRM=1"
PACKAGECONFIG[debug] = "DEBUG=1,DEBUG=0"
PACKAGECONFIG[optee] = "SPD=opteed"

ATF_PLATFORM ??= "INVALID"

# FIXME: We should return INVALID here but currently only i.MX8M has support to override the UART
# base address in source code.
ATF_BOOT_UART_BASE ?= ""

# Selects whether BL31 requests a full SoC/board power-down or reset via
# SCMI (IMX9_SCMI_SYS_PWR_FULL_SHUTDOWN/_RESET).
ATF_SYS_PWR_FULL_CTRL ?= "0"

EXTRA_OEMAKE += "\
    CROSS_COMPILE=${TARGET_PREFIX} \
    PLAT=${ATF_PLATFORM} \
    BUILD_BASE=${B} \
    ${PACKAGECONFIG_CONFARGS} \
    bl31 \
"
# Let the Makefile handle setting up the CFLAGS and LDFLAGS as it is a standalone application
CFLAGS[unexport] = True
LDFLAGS[unexport] = True
AS[unexport] = True
LD[unexport] = True

# CC and LD introduce arguments which conflict with those otherwise provided by
# this recipe. The heads of these variables excluding those arguments
# are therefore used instead.
def remove_options_tail (in_string):
    from itertools import takewhile
    return ' '.join(takewhile(lambda x: not x.startswith('-'), in_string.split(' ')))

# LD can have linker suffix in its name e.g. aarch64-yoe-linux-ld.lld so we need to
# drop .lld as well along with options from LD
EXTRA_OEMAKE += 'LD="${HOST_PREFIX}ld.bfd"'

EXTRA_OEMAKE += 'CC="${@remove_options_tail(d.getVar('CC'))}"'

# Set the UART to use during the boot.
EXTRA_OEMAKE += 'IMX_BOOT_UART_BASE=${ATF_BOOT_UART_BASE}'

EXTRA_OEMAKE += 'SYS_PWR_FULL_CTRL=${ATF_SYS_PWR_FULL_CTRL}'

do_configure[noexec] = True

# The Makefile is in ${S}, while the build output goes to ${B}.
do_compile() {
    oe_runmake -C ${S}
}

do_install[noexec] = True

# The appends join without a leading space to build the contiguous bl31
# filename, so the inconspaces leading-space convention does not apply here.
ANNOTATED_NAME = "bl31-${ATF_PLATFORM}.bin"
# Contiguous filename append, see above.
# nooelint: oelint.vars.inconspaces
ANNOTATED_NAME:append = "${@bb.utils.contains('PACKAGECONFIG', 'crrm', '-crrm', '', d)}"
# Contiguous filename append, see above.
# nooelint: oelint.vars.inconspaces
ANNOTATED_NAME:append = "${@bb.utils.contains('PACKAGECONFIG', 'optee', '-optee', '', d)}"

addtask deploy after do_compile
do_deploy() {
    OUTPUT_FOLDER="${@bb.utils.contains('PACKAGECONFIG', 'debug', 'debug', 'release', d)}"
    for deploydir in ${DEPLOYDIR} ${DEPLOYDIR}/imx-boot-tools; do
        install -Dm 0644 ${B}/${ATF_PLATFORM}/${OUTPUT_FOLDER}/bl31.bin $deploydir/${ANNOTATED_NAME}
    done
    ln -sf ${ANNOTATED_NAME} ${DEPLOYDIR}/bl31.bin
}

PACKAGE_ARCH = "${MACHINE_ARCH}"
COMPATIBLE_MACHINE = "(mx8-generic-bsp|mx9-generic-bsp)"
