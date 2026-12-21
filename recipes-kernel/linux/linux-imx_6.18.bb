# Copyright 2013-2016 Freescale Semiconductor
# Copyright 2017-2026 NXP
# Copyright 2018 O.S. Systems Software LTDA.
# Released under the MIT license (see COPYING.MIT for the terms)
#
# SPDX-License-Identifier: MIT
#

SUMMARY = "Linux Kernel provided and supported by NXP"
DESCRIPTION = "Linux Kernel provided and supported by NXP with focus on \
               i.MX Family Reference Boards. It includes support for many IPs such as GPU, VPU and IPU."
HOMEPAGE = "https://github.com/nxp-imx/linux-imx"
SECTION = "kernel"

require recipes-kernel/linux/linux-imx.inc

DEPENDS += "coreutils-native"

SRC_URI = "${LINUX_IMX_SRC}"
LINUX_IMX_SRC ?= "git://github.com/nxp-imx/linux-imx.git;protocol=https;branch=${SRCBRANCH}"
SRCBRANCH = "lf-6.18.y"
KBRANCH = "${SRCBRANCH}"
KERNEL_LOCALVERSION = "-2.2.0"
SRCREV = "95410b04686fe850013838671606751bf66370a4"

# PV is defined in the base in linux-imx.inc file and uses the LINUX_VERSION definition
# required by kernel-yocto.bbclass.
#
# LINUX_VERSION define should match to the kernel version referenced by SRC_URI and
# should be updated once patchlevel is merged.
LINUX_VERSION = "6.18.54"

KBUILD_DEFCONFIG:mx6-generic-bsp = "imx_v7_defconfig"
KBUILD_DEFCONFIG:mx7-generic-bsp = "imx_v7_defconfig"
KBUILD_DEFCONFIG:mx8-generic-bsp = "imx_v8_defconfig"
KBUILD_DEFCONFIG:mx9-generic-bsp = "imx_v8_defconfig"

DEFAULT_PREFERENCE = "1"

# DELTA_KERNEL_DEFCONFIG is no longer supported. Testing that a key is defined at
# all, and aborting the parse, have no declarative form in BitBake.
# nooelint: oelint.task.noanonpython
python __anonymous () {
    import bb
    # Fail fast if DELTA_KERNEL_DEFCONFIG is present in the datastore (even if empty)
    if "DELTA_KERNEL_DEFCONFIG" in d.keys():
        val = d.getVar("DELTA_KERNEL_DEFCONFIG", expand=False)
        bb.error(f"Detected deprecated/unsupported variable 'DELTA_KERNEL_DEFCONFIG' (value: '{val}').")
        bb.fatal("Please remove 'DELTA_KERNEL_DEFCONFIG' and use supported kernel configuration methods, "
                 "e.g., configuration fragments via kernel-yocto or a maintained defconfig.")
}

do_deploy:append() {
    if [ ${@bb.utils.filter('UBOOT_CONFIG', 'crrm', d)} ]; then
        baseName=${KERNEL_IMAGETYPE}-${KERNEL_IMAGE_NAME}
        gzip -c ${DEPLOYDIR}/$baseName${KERNEL_IMAGE_BIN_EXT} > \
            ${DEPLOYDIR}/$baseName${KERNEL_IMAGE_BIN_EXT}.gz
        ln -sf $baseName${KERNEL_IMAGE_BIN_EXT}.gz $deployDir/${KERNEL_IMAGETYPE}.gz
        # FIXME: For now, the CRRM kernel is just a copy of the regular kernel
        ln -sf $baseName${KERNEL_IMAGE_BIN_EXT}    $deployDir/${KERNEL_IMAGETYPE}_crrm
        ln -sf $baseName${KERNEL_IMAGE_BIN_EXT}.gz $deployDir/${KERNEL_IMAGETYPE}_crrm.gz
    fi
}

COMPATIBLE_MACHINE = "(imx-nxp-bsp)"

CVE_STATUS_GROUPS = "CVE_STATUS_KERNEL"
# nooelint: oelint.vars.mispell.unknown - group name listed in CVE_STATUS_GROUPS
CVE_STATUS_KERNEL = " \
    CVE-2026-31501 CVE-2026-43414 CVE-2026-64067 CVE-2026-72064 CVE-2026-72329 CVE-2026-72477 CVE-2026-72493 CVE-2026-74350 CVE-2026-74568 CVE-2026-74723 \
    CVE-2026-80634 CVE-2026-80693 CVE-2026-80668 CVE-2026-89537 CVE-2026-89654 CVE-2026-89788 CVE-2026-90104 CVE-2026-98432 CVE-2026-98464 CVE-2026-98490 \
    CVE-2026-98548 CVE-2026-98549 CVE-2026-98959 CVE-2026-99078 CVE-2026-99079 CVE-2026-99153 CVE-2026-99154 CVE-2026-99304 CVE-2026-99306 CVE-2026-99310 \
    CVE-2026-99356 CVE-2026-99362 CVE-2026-99366 CVE-2026-99370 CVE-2026-99385 CVE-2026-99513 CVE-2026-99544 CVE-2026-99590 CVE-2026-99634 CVE-2026-99676 \
    CVE-2026-99679 CVE-2026-99680 CVE-2026-99999 \
"
# nooelint: oelint.vars.mispell.unknown - group name listed in CVE_STATUS_GROUPS
CVE_STATUS_KERNEL[status] = "cpe-stable-backport: Backported in NXP LTS Kernel 6.18.54"
