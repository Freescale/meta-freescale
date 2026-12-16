SUMMARY = "Traffic generator powered by DPDK"
DESCRIPTION = "Pktgen is a high-performance software traffic generator built on \
               the DPDK fast packet processing framework, used to send and \
               receive test traffic at line rate for network benchmarking."
HOMEPAGE = "https://git.dpdk.org/apps/pktgen-dpdk/"
SECTION = "console/network"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=0245ceedaef59ae0129500b0ce1e8a45"

DEPENDS += "dpdk libpcap lua lua-native"

SRC_URI = "git://dpdk.org/git/apps/pktgen-dpdk;protocol=https;nobranch=1 \
           file://fix-gcc11-mismatched-dealloc-error.patch \
"
SRCREV = "3a09aa916597fb9a97ee8eec50044cbdb9c4abde"

DPAA_VER ?= "dpaa"
export RTE_TARGET = "arm64-${DPAA_VER}-linuxapp-gcc"
export RTE_SDK = "${RECIPE_SYSROOT}/usr/share/dpdk"

inherit meson pkgconfig

MESON_BUILDTYPE = "release"
EXTRA_OEMESON += '-Dc_args="-DRTE_FORCE_INTRINSICS"'

do_configure:prepend() {
    sed -i "/^add_project_arguments('-march=native'/s/^/#&/" ${S}/meson.build
}

do_install() {
    install -d ${D}${bindir}/
    install -m 0755 app/pktgen ${D}${bindir}/
    install -m 0644 ${S}/Pktgen.lua ${D}${bindir}/
}

# DPDK's meson build links the app without propagating the distro LDFLAGS,
# so the ldflags QA check is skipped for this package.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} = "ldflags"
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_STRIP = True
PACKAGE_ARCH = "${MACHINE_ARCH}"
PARALLEL_MAKE = ""
COMPATIBLE_MACHINE = "(qoriq-arm64)"
