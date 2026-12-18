# Copyright 2017-2026 NXP

# Canonical DEPENDS for this native tool; the require sits in the .bb so oelint
# sees this base assignment as "after include".
# nooelint: oelint.vars.dependsappend
DEPENDS = "openssl-native zlib-native"

SRC_URI = "${IMX_MKIMAGE_SRC};branch=${SRCBRANCH} \
           file://0001-iMX8M-soc.mak-use-native-mkimage-from-sysroot.patch \
"
IMX_MKIMAGE_SRC ?= "git://github.com/nxp-imx/imx-mkimage.git;protocol=https"
SRCBRANCH = "lf-6.18.54_2.2.0"
SRCREV = "c28dff44eab7362000a976516d4839ef25fea42e"

BOOT_TOOLS = "imx-boot-tools"
SYSROOT_DIRS += "/boot"
