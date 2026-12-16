SUMMARY = "Auto Response Control Module"
DESCRIPTION = "Kernel module providing QorIQ SEC auto-response control."
HOMEPAGE = "https://github.com/nxp-qoriq-yocto-sdk/auto-resp"
SECTION = "kernel"
LICENSE = "BSD-3-Clause OR GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://COPYING;md5=b5881ecf398da8a03a3f4c501e29d287"

inherit module

SRC_URI = "git://github.com/nxp-qoriq-yocto-sdk/auto-resp;branch=nxp/sdk-v2.0.x;protocol=https"
SRCREV = "9a74743167dcfcfbca5056eedbff9a52337c9712"

EXTRA_OEMAKE = "CROSS_COMPILE=${TARGET_PREFIX} SYSROOT=${STAGING_DIR_TARGET}"
export KERNEL_PATH

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_STRIP = True

do_compile:prepend() {
    sed -i -e 's,EXTRA_CFLAGS += -I$(PWD),EXTRA_CFLAGS += -I${S},' ${S}/armodule/source/Makefile
}

do_install(){
    install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}
    install -d ${D}${bindir}
    install -m 644 ${B}/bin/ar.ko ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/
    install -m 0755 ${S}/bin/ar_*_tool ${D}${bindir}/
    install -m 0644 ${S}/bin/ar_*_cfg ${D}${bindir}/
}

FILES:${PN} += "${bindir}/"
# The userspace tools are linked by the module Makefile via CROSS_COMPILE and do
# not consume the OE LDFLAGS, so the ldflags QA check cannot pass here.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} = "ldflags"
COMPATIBLE_MACHINE = "(t1040|t1042)"

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
CLEANBROKEN = True
