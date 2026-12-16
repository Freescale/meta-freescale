SUMMARY = "DPAA2 AIOP service layer"
DESCRIPTION = "DPAA2 Accelerated I/O Processing service layer"
HOMEPAGE = "https://github.com/nxp-qoriq/aiopsl"
SECTION = "dpaa2"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=faf479bdc4702d8033049f97e153f876"

BASEDEPENDS = ""

SRC_URI = "git://github.com/nxp-qoriq/aiopsl;protocol=https;nobranch=1"
SRCREV = "87d83d8e99770325cc7ad9e10965c9959e7cb828"

do_configure[noexec] = True
do_compile[noexec] = True

DEMOS_PATH:ls2088a = "LS2088A"
DEMOS_PATH:ls1088a = "LS1088A"

do_install () {
    install -d ${D}/usr/aiop/bin
    install -d ${D}/usr/aiop/
    cp --no-preserve=ownership -rf ${S}/demos/images/*  ${D}/usr/aiop/bin
    cp --no-preserve=ownership -rf ${S}/misc/setup/scripts ${D}/usr/aiop/
    cp --no-preserve=ownership -rf ${S}/misc/setup/traffic_files/ ${D}/usr/aiop/
}

FILES:${PN} += "/usr/aiop/*"
# The package ships AIOP accelerator-core firmware, whose ELF machine type is not
# the host BSP arch, so the arch QA check flags it by design.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} += "arch"
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_STRIP = True
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_DEBUG_SPLIT = True
COMPATIBLE_MACHINE = "(ls2088a|ls1088a)"
