# Copied from meta-arm/recipes-security/optee/optee-os.inc.
# See: https://github.com/nxp-imx/imx-manifest/blob/imx-linux-wrynose/imx-6.18.54-2.2.0.xml#L23

# SUMMARY/DESCRIPTION/HOMEPAGE are the verbatim meta-arm values (see header),
# kept identical to the mirrored source rather than reworked locally. The
# optee-os-tadevkit variants re-set SUMMARY/DESCRIPTION for the devkit.
# nooelint: oelint.var.override
SUMMARY = "OP-TEE Trusted OS"
# nooelint: oelint.var.override
DESCRIPTION = "Open Portable Trusted Execution Environment - Trusted side of the TEE"
# nooelint: oelint.var.override
HOMEPAGE = "https://www.op-tee.org/"
SECTION = "base"

LICENSE = "BSD-2-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=c1f21c4f72f372ef38a5a4aee55ec173"

inherit deploy python3native
require optee-fslc.inc

CVE_PRODUCT = "linaro:op-tee op-tee:op-tee_os trustedfirmware:op-tee"

DEPENDS:append = " python3-cryptography-native python3-pyelftools-native"

DEPENDS:append:toolchain-clang = " compiler-rt lld-native"

# BitBake expands the branch/tag options at parse time; oelint cannot evaluate them.
# nooelint: oelint.vars.srcurioptions
SRC_URI = "git://github.com/OP-TEE/optee_os.git;protocol=https;${OPTEE_SRC_URI_BRANCH_OR_TAG}"

B = "${WORKDIR}/build"

EXTRA_OEMAKE += "\
    PLATFORM=${OPTEEMACHINE} \
    CFG_${OPTEE_CORE}_core=y \
    CROSS_COMPILE_core=${HOST_PREFIX} \
    CROSS_COMPILE_ta_${OPTEE_ARCH}=${HOST_PREFIX} \
    AFLAGS="${CFLAGS}" \
    ta-targets=ta_${OPTEE_ARCH} \
    O=${B} \
"
EXTRA_OEMAKE += "HOST_PREFIX=${HOST_PREFIX}"
EXTRA_OEMAKE += "CROSS_COMPILE64=${HOST_PREFIX}"

# Enable BTI in optee
EXTRA_OEMAKE += "${@bb.utils.contains('MACHINE_FEATURES', 'arm-branch-protection', 'CFG_TA_BTI=1 CFG_CORE_PAUTH=y CFG_TA_PAUTH=y', '', d)}"

LDFLAGS[unexport] = True
CPPFLAGS[unexport] = True
AS[unexport] = True
LD[unexport] = True

do_compile() {
    oe_runmake -C ${S} all
}
do_compile[cleandirs] = "${B}"

do_install() {
    #install core in firmware
    install -d ${D}${nonarch_base_libdir}/firmware/
    install -m 644 ${B}/core/*.bin ${B}/core/tee.elf ${D}${nonarch_base_libdir}/firmware/

    #install tas in optee_armtz
    install -d ${D}${nonarch_base_libdir}/optee_armtz/
    install -m 444 ${B}/ta/*/*.ta ${D}${nonarch_base_libdir}/optee_armtz
}

PACKAGE_ARCH = "${MACHINE_ARCH}"

do_deploy() {
    install -d ${DEPLOYDIR}/${MLPREFIX}optee
    install -m 644 ${D}${nonarch_base_libdir}/firmware/* ${DEPLOYDIR}/${MLPREFIX}optee

    install -d ${DEPLOYDIR}/${MLPREFIX}optee/ta
    install -m 644 ${B}/ta/*/*.elf ${DEPLOYDIR}/${MLPREFIX}optee/ta
}

addtask deploy before do_build after do_install

SYSROOT_DIRS += "${nonarch_base_libdir}/firmware"

PACKAGES += "${PN}-ta"
# OP-TEE installs only its firmware image tree; the main package holds it explicitly.
# nooelint: oelint.var.filesoverride
FILES:${PN} = "${nonarch_base_libdir}/firmware/"
FILES:${PN}-ta += "${nonarch_base_libdir}/optee_armtz/*"

# The OP-TEE OS image can contain text relocations by design, and the -dev
# package ships the TA devkit static libraries.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} = "textrel"
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN}-dev = "staticdev"
# Keep the boolean spelling used by the upstream recipe.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_STRIP = True
