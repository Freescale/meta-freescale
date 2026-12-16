# Copyright 2017-2026 NXP
# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "Installs i.MX-specific kernel headers"
DESCRIPTION = "Installs i.MX-specific kernel headers to userspace. \
               New headers are installed in ${includedir}/imx."
HOMEPAGE = "https://github.com/nxp-imx/linux-imx"
SECTION = "devel"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_DEFAULT_DEPS = True
DEPENDS += "bison-native rsync-native unifdef-native"

SRC_URI = "${LINUX_IMX_SRC}"
LINUX_IMX_SRC ?= "git://github.com/nxp-imx/linux-imx.git;protocol=https;branch=${SRCBRANCH}"
SRCBRANCH = "lf-6.18.y"
LOCALVERSION = "-lts-${SRCBRANCH}"
KBRANCH = "${SRCBRANCH}"
SRCREV = "6e694eda40aabd6671fca82b5416dbd76beeebb9"

do_configure[noexec] = True

do_compile[noexec] = True

IMX_UAPI_HEADERS = "\
    dma-buf.h \
    hantrodec.h \
    hx280enc.h \
    ipu.h \
    imx_vpu.h \
    mxc_dcic.h \
    mxc_mlb.h \
    mxc_sim_interface.h \
    mxc_v4l2.h \
    mxcfb.h \
    pxp_device.h \
    pxp_dma.h \
    version.h \
    videodev2.h \
"

IMX_UAPI_HEADERS_SOUND = "\
    sound/compress_offload.h \
    sound/compress_params.h \
"

do_install() {
    # We install all headers inside of B so we can copy only the
    # i.MX-specific ones, and there is no risk of a new header to be
    # installed by mistake.
    oe_runmake headers_install INSTALL_HDR_PATH=${B}${exec_prefix}

    ################################################
    # BEGIN Copy of exceptional logic from linux-libc-headers
    # Kernel should not be exporting this header
    rm -f ${B}${exec_prefix}/include/scsi/scsi.h

    # The ..install.cmd conflicts between various configure runs
    find ${B}${includedir} -name ..install.cmd | xargs rm -f
    # END Copy from linux-libc-headers
    ################################################

    # Install i.MX-specific headers only
    for h in ${IMX_UAPI_HEADERS}; do
        install -D -m 0644 ${B}${includedir}/linux/$h \
                       ${D}${includedir}/imx/linux/$h
    done
    install -d ${D}${includedir}/imx/linux/sound
    for h in ${IMX_UAPI_HEADERS_SOUND}; do
        install -D -m 0644 ${B}${includedir}/$h \
                       ${D}${includedir}/imx/$h
    done
    install -D -m 0644 ${B}${includedir}/drm/imx_drm.h \
                   ${D}${includedir}/imx/drm/imx_drm.h
}

# Allow to build empty main package, this is required in order for -dev package
# to be propagated into the SDK
#
# Without this setting the RDEPENDS in other recipes fails to find this
# package, therefore causing the -dev package also to be skipped effectively not
# populating it into SDK
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
ALLOW_EMPTY:${PN} = True

PACKAGE_ARCH = "${MACHINE_SOCARCH}"

# Restrict this recipe to NXP BSP only, this recipe is not compatible
# with mainline BSP
COMPATIBLE_HOST = '(null)'
COMPATIBLE_HOST:use-nxp-bsp = '.*'
