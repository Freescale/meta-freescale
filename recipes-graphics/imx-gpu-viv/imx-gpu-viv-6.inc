# Copyright (C) 2012-2016 Freescale Semiconductor
# Copyright (C) 2012-2018 O.S. Systems Software LTDA.
# Copyright 2017-2024 NXP
# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "i.MX Vivante GPU driver"
DESCRIPTION = "GPU driver and apps for i.MX"
HOMEPAGE = "https://www.nxp.com/"
SECTION = "libs"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM ?= "file://COPYING;md5=ea25d099982d035af85d193c88a1b479"

DEPENDS += "\
    ${@bb.utils.contains('DISTRO_FEATURES', 'wayland', 'wayland', \
       bb.utils.contains('DISTRO_FEATURES',     'x11', 'virtual/libx11 libxdamage libxext libxfixes', \
                                                       '', d), d)} \
"
DEPENDS += "\
    ${@bb.utils.contains('DISTRO_FEATURES',     'x11', 'libxcb libxshmfence libxxf86vm', \
                                                       '', d)} \
"
DEPENDS:append:imxdrm = " libdrm wayland"
DEPENDS:append:mx8-nxp-bsp = " patchelf-native"

DEPENDS:append:libc-musl = " gcompat"

PROVIDES += "\
    imx-gpu-viv \
    libgal-imx \
    virtual/egl \
    virtual/libopenvg \
    ${EXTRA_PROVIDES} \
"
EXTRA_PROVIDES = "\
    ${PROVIDES_OPENCL} \
    ${PROVIDES_OPENVX} \
"
EXTRA_PROVIDES:append:imxgpu3d = " \
    virtual/libgles1 \
    virtual/libgles2 \
    virtual/libgles3 \
"
EXTRA_PROVIDES:append:mx8-nxp-bsp = " \
    virtual/libgbm \
"

# OpenCL is only provided when the machine selects this recipe as its OpenCL
# provider, see IMXGPU_OPENCL_PROVIDER in imx-base.inc.
PROVIDES_OPENCL = "${@oe.utils.conditional('IMXGPU_OPENCL_PROVIDER', d.getVar('BPN'), \
                      'opencl-headers opencl-clhpp opencl-icd-loader virtual/libopencl1', '', d)}"

# Note: OpenVX is fully supported on i.MX 8 QuadMax and 8 QuadPlus.
# However, only limited support is provided on other i.MX 8 machines
# as needed for i.MX machine learning packages.
PROVIDES_OPENVX = ""
PROVIDES_OPENVX:mx8-nxp-bsp = "virtual/libopenvx"
PROVIDES_OPENVX:mx8mm-nxp-bsp = ""

PE = "1"

inherit fsl-eula-unpack

SRC_URI = "${FSL_MIRROR}/${BPN}-${PV}-${IMX_SRCREV_ABBREV}.bin;fsl-eula=true"

S = "${UNPACKDIR}/${BPN}-${PV}-${IMX_SRCREV_ABBREV}"

PACKAGECONFIG ?= ""

# Enables valgrind annotations for libgal-imx
PACKAGECONFIG[valgrind] = ""

# Note: if you add a package here, see the Debian-rename block at the end of
# this file to prevent a naming conflict.
PACKAGES =+ "\
    libgles1-imx libgles1-imx-dev \
    libgles2-imx libgles2-imx-dev \
    libgles3-imx-dev \
    libglslc-imx libglslc-imx-dev \
    ${PACKAGES_OPENCL} \
    libopenvg-imx libopenvg-imx-dev \
    libvdk-imx libvdk-imx-dev \
    libegl-imx libegl-imx-dev \
    libgal-imx libgal-imx-dev \
    libvsc-imx \
    ${PACKAGES_GBM} \
    imx-gpu-viv-tools \
    imx-gpu-viv-demos \
    ${PACKAGES_VULKAN} \
    ${PACKAGES_OPENVX} \
    libnn-imx \
    libspirv-imx \
"

PACKAGES_GBM = ""
PACKAGES_GBM:mx8-nxp-bsp = "libgbm-imx libgbm-imx-dev"

PACKAGES_OPENCL = "${@oe.utils.conditional('IMXGPU_OPENCL_PROVIDER', d.getVar('BPN'), \
                      'libclc-imx libopencl-imx libopencl-imx-dev', '', d)}"

PACKAGES_OPENVX = "${@bb.utils.contains("PROVIDES_OPENVX", "virtual/libopenvx", \
                      "libopenvx-imx libopenvx-imx-dev", "", d)}"

PACKAGES_VULKAN = ""
PACKAGES_VULKAN:imxvulkan = "libvulkan-imx libvulkan-imx-dev"
PACKAGES_VULKAN:mx8mm-nxp-bsp = "libvulkan-imx libvulkan-imx-dev"

# libgbm-imx, libvulkan-imx, libopenvx-imx, libopencl-imx and libclc-imx (and
# their -dev variants) enter PACKAGES only through the machine-conditional
# PACKAGES_GBM/_VULKAN and the PROVIDES_OPENVX- and IMXGPU_OPENCL_PROVIDER-gated
# PACKAGES_OPENVX/_OPENCL above. Declare them as potentially present so their
# FILES/RDEPENDS/RPROVIDES/INSANE_SKIP assignments are recognised even when the
# current parse does not activate those conditions.
PACKAGES_DYNAMIC += "^libgbm-imx ^libvulkan-imx ^libopenvx-imx ^libopencl-imx ^libclc-imx"

# MACHINE_HAS_VIVANTE_KERNEL_DRIVER_SUPPORT is a machine capability flag that a
# machine conf may set on its own, so COMPATIBLE_MACHINE cannot express this skip.
# nooelint: oelint.task.noanonpython
python __anonymous () {
        has_vivante_kernel_driver_support = (d.getVar('MACHINE_HAS_VIVANTE_KERNEL_DRIVER_SUPPORT') or '0')
        if has_vivante_kernel_driver_support != '1':
                raise bb.parse.SkipPackage('The kernel of machine needs to have Vivante kernel driver support for this recipe to be used.')
}

BACKEND = "${@bb.utils.contains("DISTRO_FEATURES", "wayland", "wayland", "fb", d)}"

# The packaged binaries have been stripped of debug info, so disable
# operations accordingly.
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_DEBUG_SPLIT = True
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_STRIP = True
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_SYSROOT_STRIP = True

# FIXME: The provided binary doesn't provide soname. If in future BSP
# release the libraries are fixed, we can drop this hack.
REALSOLIBS := "${SOLIBS}"
SOLIBS = "${SOLIBSDEV}"

# FIXME: All binaries lack GNU_HASH in elf binary but as we don't have
# the source we cannot fix it. Disable the insane check for now.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP += "ldflags"

IS_MX6SL = "0"
IS_MX6SL:mx6sl-nxp-bsp = "1"

IS_MX8 = "0"
IS_MX8:mx8-nxp-bsp = "1"

PACKAGE_FP_TYPE = "hardfp"

HAS_GBM = "false"
HAS_GBM:mx8-nxp-bsp = "true"

IMX_SOC = "IMX_SOC_NOT_SET"
IMX_SOC:mx8qm-nxp-bsp = "mx8qm"
IMX_SOC:mx8qxp-nxp-bsp = "mx8qxp"
IMX_SOC:mx8dx-nxp-bsp = "mx8qxp"
IMX_SOC:mx8mp-nxp-bsp = "mx8mp"
IMX_SOC:mx8mq-nxp-bsp = "mx8mq"
IMX_SOC:mx8mn-nxp-bsp = "mx8mn"
IMX_SOC:mx8ulp-nxp-bsp = "mx8ulp"

do_install () {
    install -d ${D}${libdir}
    install -d ${D}${includedir}
    install -d ${D}${bindir}

    cp --no-preserve=ownership -P ${S}/gpu-core/usr/lib/*.so* ${D}${libdir}
    cp --no-preserve=ownership -r ${S}/gpu-core/usr/include/* ${D}${includedir}
    cp --no-preserve=ownership -r ${S}/gpu-demos/opt ${D}
    cp --no-preserve=ownership -r ${S}/gpu-tools/gmem-info/usr/bin/* ${D}${bindir}

    # Use vulkan header from vulkan-headers recipe to support vkmark
    rm -rf ${D}${includedir}/vulkan/

    # Install SOC-specific drivers
    if [ -d ${S}/gpu-core/usr/lib/${IMX_SOC} ]; then
        cp --no-preserve=ownership -r ${S}/gpu-core/usr/lib/${IMX_SOC}/* ${D}${libdir}
    fi

    install -d ${D}${libdir}/pkgconfig
    if ${HAS_GBM}; then
        install -m 0644 ${S}/gpu-core/usr/lib/pkgconfig/gbm.pc ${D}${libdir}/pkgconfig/gbm.pc
    fi

    install -m 0644 ${S}/gpu-core/usr/lib/pkgconfig/glesv1_cm.pc ${D}${libdir}/pkgconfig/glesv1_cm.pc
    install -m 0644 ${S}/gpu-core/usr/lib/pkgconfig/glesv2.pc    ${D}${libdir}/pkgconfig/glesv2.pc
    install -m 0644 ${S}/gpu-core/usr/lib/pkgconfig/vg.pc        ${D}${libdir}/pkgconfig/vg.pc

    # Install backend-specific drivers
    if [ "${BACKEND}" = "wayland" ]; then
        # Wayland backend
        install -m 0644 ${S}/gpu-core/usr/lib/pkgconfig/egl_wayland.pc ${D}${libdir}/pkgconfig/egl.pc
        cp --no-preserve=ownership -r ${S}/gpu-core/usr/lib/wayland/* ${D}${libdir}
    elif [ "${IS_MX8}" != "1" ]; then
        # Framebuffer backend for i.MX 6 and 7
        install -m 0644 ${S}/gpu-core/usr/lib/pkgconfig/egl_linuxfb.pc ${D}${libdir}/pkgconfig/egl.pc
        cp --no-preserve=ownership -r ${S}/gpu-core/usr/lib/fb/* ${D}${libdir}
    else
        # Framebuffer backend for i.MX 8 and beyond
        install -m 0644 ${S}/gpu-core/usr/lib/pkgconfig/egl.pc         ${D}${libdir}/pkgconfig/egl.pc
        cp --no-preserve=ownership -r ${S}/gpu-core/usr/lib/wayland/* ${D}${libdir}
        set -f
        for f in ${FILES:libvdk-imx} ${FILES:libvdk-imx-dev}; do
            set +f
            rm -rf ${D}/$f
        done
        rm -rf \
            ${D}/opt/viv_samples/es20 \
            ${D}/opt/viv_samples/tiger \
            ${D}/opt/viv_samples/vdk
    fi
    if [ "${BACKEND}" = "wayland" ] && [ "${IS_MX8}" != "1" ]; then
        # Special case for libVDK on Wayland backend, deliver fb library as well.
        install -m 0644 ${S}/gpu-core/usr/lib/fb/libVDK.so.1.2.0 ${D}${libdir}/libVDK-fb.so.1.2.0
    fi

    if [ -z "${PACKAGES_OPENCL}" ]; then
        set -f
        for f in ${FILES:libopencl-imx} ${FILES:libopencl-imx-dev} ${FILES:libclc-imx}; do
            set +f
            rm -rf ${D}$f
        done
        rm -rf ${D}/opt/viv_samples/cl11
    else
        # Install Vendor ICDs for OpenCL's installable client driver loader (ICDs Loader)
        install -Dm 0644 ${S}/gpu-core/etc/OpenCL/vendors/Vivante.icd ${D}${sysconfdir}/OpenCL/vendors/Vivante.icd

        if [ "${OPENCL_VX_INTRINSIC_EXTENSION_PACKAGES}" = "" ]; then
            rm -f ${D}${includedir}/CL/cl_viv_vx_ext.h
        fi
    fi

    if [ -z "${PACKAGES_OPENVX}" ]; then
        set -f
        for f in ${FILES:libopenvx-imx} ${FILES:libopenvx-imx-dev}; do
            set +f
            rm -rf ${D}$f
        done
    fi

    if [ "${IS_MX8}" = "1" ]; then
        if [ -z "${PACKAGES_VULKAN}" ]; then
            set -f
            for f in ${FILES:libvulkan-imx} ${FILES:libvulkan-imx-dev}; do
                set +f
                rm -rf ${D}$f
            done
        else
            install -Dm 0644 ${S}/gpu-core/usr/share/vulkan/icd.d/verisilicon_icd.json ${D}${datadir}/vulkan/icd.d/verisilicon_icd.json
            sed -i "s,/usr/lib,${libdir}," ${D}${datadir}/vulkan/icd.d/verisilicon_icd.json
        fi
    fi

    # FIXME: MX6SL does not have 3D support; hack it for now
    if [ "${IS_MX6SL}" = "1" ]; then
        rm -rf ${D}${libdir}/libCLC* ${D}${includedir}/CL \
               \
               ${D}${libdir}/libGLES* ${D}${libdir}/pkgconfig/gles*.pc \
               \
               ${D}${libdir}/libOpenCL* ${D}${includedir}/CL \
               \
               ${D}${libdir}/libOpenVG.3d.so \
               \
               ${D}${libdir}/libVivanteOpenCL.so \
               \
               ${D}/opt/viv_samples/vdk \
               ${D}/opt/viv_samples/es20 ${D}/opt/viv_samples/cl11

        ln -sf libOpenVG.2d.so ${D}${libdir}/libOpenVG.so
    fi

    find ${D}${libdir} -type f -exec chmod 644 {} \;
    find ${D}${includedir} -type f -exec chmod 644 {} \;

    chown -R root:root "${D}"
}

do_install:append:libc-musl() {
    # libs
    for f in `find ${D}${libdir} -name '*.so*' -type f`
    do
        patchelf --add-needed libgcompat.so.0 $f
    done
    # binaries
    for f in `find ${D}/opt ${D}${bindir} -name '*' -type f -executable`
    do
        # prune scripts
        if `patchelf --print-interpreter $f 2>&1 > /dev/null`
        then
            patchelf --set-interpreter ${root_prefix}`patchelf --print-interpreter $f` $f
            patchelf --add-needed libgcompat.so.0 $f
        fi
    done
}

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
ALLOW_EMPTY:${PN} = True

FILES:libclc-imx += "${libdir}/libCLC${SOLIBS}"
FILES:libegl-imx += "${libdir}/libEGL${REALSOLIBS} ${libdir}/libEGL${SOLIBS} "
FILES:libegl-imx-dev += "${includedir}/EGL ${includedir}/KHR ${libdir}/pkgconfig/egl.pc"
FILES:libgal-imx += "${libdir}/libGAL${SOLIBS} ${libdir}/libGAL_egl${SOLIBS}"
FILES:libvsc-imx += "${libdir}/libVSC${SOLIBS}"
FILES:libgbm-imx += "${libdir}/libgbm*${REALSOLIBS} ${libdir}/libgbm${SOLIBS} ${libdir}/libgbm_viv${SOLIBS}"
FILES:libgbm-imx-dev += "${libdir}/pkgconfig/gbm.pc ${includedir}/gbm.h"
FILES:libvulkan-imx += "\
    ${libdir}/libvulkan_VSI${REALSOLIBS} \
    ${datadir}/vulkan"
FILES:libvulkan-imx-dev += "${includedir}/vulkan ${libdir}/libvulkan_VSI${SOLIBSDEV}"
FILES:libspirv-imx += "\
    ${libdir}/libSPIRV_viv${SOLIBS} \
"
FILES:libopenvx-imx += "\
    ${libdir}/libOpenVX${REALSOLIBS} \
    ${libdir}/libOpenVXC${SOLIBS} \
    ${libdir}/libOpenVXU${SOLIBS} \
    ${libdir}/libOvx*${SOLIBS} \
    ${libdir}/libArchModelSw${SOLIBS} \
"
FILES:libopenvx-imx-dev += "${includedir}/VX ${libdir}/libOpenVX${SOLIBSDEV}"
FILES:libgles1-imx += "${libdir}/libGLESv1*${REALSOLIBS} ${libdir}/libGLESv1*${SOLIBS} ${libdir}/libGLES_*${REALSOLIBS} ${libdir}/libGLES_*${SOLIBS}"
FILES:libgles1-imx-dev += "${includedir}/GLES ${libdir}/pkgconfig/glesv1_cm.pc"
FILES:libgles2-imx += "${libdir}/libGLESv2${REALSOLIBS} ${libdir}/libGLESv2${SOLIBS}"
FILES:libgles2-imx-dev += "${includedir}/GLES2 ${libdir}/pkgconfig/glesv2.pc"
FILES:libgles3-imx-dev += "${includedir}/GLES3"
FILES:libglslc-imx += "${libdir}/libGLSLC${SOLIBS}"
FILES:libopencl-imx += "${libdir}/libOpenCL${REALSOLIBS} \
                        ${libdir}/libVivanteOpenCL${SOLIBS} \
                        ${libdir}/libLLVM_viv${SOLIBS} \
                        ${sysconfdir}/OpenCL/vendors/Vivante.icd"
FILES:libopencl-imx-dev += "${includedir}/CL ${libdir}/libOpenCL${SOLIBSDEV}"
FILES:libopenvg-imx += "${libdir}/libOpenVG*${REALSOLIBS} ${libdir}/libOpenVG*${SOLIBS}"
FILES:libopenvg-imx-dev += "${includedir}/VG ${libdir}/pkgconfig/vg.pc"
FILES:libvdk-imx += "${libdir}/libVDK*${REALSOLIBS}"
FILES:libvdk-imx-dev += "${includedir}/*vdk*.h ${libdir}/libVDK${SOLIBSDEV}"
FILES:libnn-imx += "${libdir}/libNN*${SOLIBS}"
FILES:imx-gpu-viv-tools += "${bindir}/gmem_info"
FILES:imx-gpu-viv-demos += "/opt"

OPENCL_VX_INTRINSIC_EXTENSION_PACKAGES = ""
OPENCL_VX_INTRINSIC_EXTENSION_PACKAGES:mx8qm-nxp-bsp = "libclc-imx libopencl-imx-dev"
OPENCL_VX_INTRINSIC_EXTENSION_PACKAGES:mx8mp-nxp-bsp = "libclc-imx libopencl-imx-dev"

RDEPENDS:libgal-imx += "${@bb.utils.contains('PACKAGECONFIG', 'valgrind', 'valgrind', '', d)}"
RDEPENDS:libgbm-imx:append = " libdrm"
RDEPENDS:libopenvx-imx = "${OPENCL_VX_INTRINSIC_EXTENSION_PACKAGES}"
RDEPENDS:libgles2-imx = "libglslc-imx"
# as long as there is no libgles3: ship libgles3-dev along with
# libgles2-dev - otherwise GLES3 headers have to be added manually
RDEPENDS:libgles2-imx-dev += "libgles3-imx-dev"
RDEPENDS:libopencl-imx = "libclc-imx"

RRECOMMENDS:libgal-imx += "kernel-module-imx-gpu-viv"

RPROVIDES:${PN}:append:imxgpu3d = " imx-gpu-viv"
RPROVIDES:libgal-imx += "libgal-imx"
RPROVIDES:libvulkan-imx = "virtual-vulkan-icd"
RPROVIDES:libgles1-imx = "libgles-imx"
RPROVIDES:libgles1-imx-dev = "libgles-imx-dev"
RPROVIDES:libopencl-imx = "virtual-opencl-icd"

# libEGL.so is used by some demo apps from Freescale
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:libegl-imx += "dev-so"
# Prebuilt Vivante blob: its build-time dependencies are not expressed as recipe
# DEPENDS, so the build-deps QA check cannot be satisfied here.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:libgal-imx += "build-deps"
# libgbm ships its unversioned .so in the runtime package for dlopen consumers.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:libgbm-imx += "dev-so"
# The runtime package pulls -dev packages (OpenCL/VX intrinsic extensions) by
# design; the dev-deps QA check does not fit this prebuilt driver layout.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:libopenvx-imx += "dev-deps"
# libEGL does dlopen of libGLESv1.so
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:libgles1-imx += "dev-so"
# libEGL does dlopen of libGLESv2.so
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:libgles2-imx += "dev-so"
# libEGL does dlopen of libOpenVG.so
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:libopenvg-imx += "dev-so"
# Prebuilt demo binaries under /opt carry vendor rpaths and link the -dev
# packages; the rpaths and dev-deps QA checks do not apply to them.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:imx-gpu-viv-demos += "rpaths dev-deps"
# It will use gcompat at runtime therefore checking for these at compile time wont be useful as
# they dont match musl/gcompat but it should run fine
# Recipe-wide skip, read by insane.bbclass for every package; the
# INSANE_SKIP:libc-musl:append form would replace the value on musl.
# nooelint: oelint.vars.insaneskip, oelint.vars.overrideappend
INSANE_SKIP:append:libc-musl = " file-rdeps"

# The OpenGL interface packages keep their -imx suffix: Debian renaming would
# drop it and collide with the generic mesa package names.
DEBIAN_NOAUTONAME:libegl-imx = "1"
DEBIAN_NOAUTONAME:libegl-imx-dev = "1"
DEBIAN_NOAUTONAME:libgles1-imx = "1"
DEBIAN_NOAUTONAME:libgles1-imx-dev = "1"
DEBIAN_NOAUTONAME:libgles2-imx = "1"
DEBIAN_NOAUTONAME:libgles2-imx-dev = "1"
DEBIAN_NOAUTONAME:libgles3-imx-dev = "1"
DEBIAN_NOAUTONAME:libgbm-imx = "1"
DEBIAN_NOAUTONAME:libgbm-imx-dev = "1"

# The generic names stay provided: consumers that dlopen a GL backend depend on
# them by name rather than through shlibs, as cogl-1.0 does for libgles2.
RPROVIDES:libegl-imx += "libegl"
RPROVIDES:libegl-imx-dev += "libegl-dev"
RPROVIDES:libgles1-imx += "libgles1"
RPROVIDES:libgles1-imx-dev += "libgles1-dev"
RPROVIDES:libgles2-imx += "libgles2"
RPROVIDES:libgles2-imx-dev += "libgles2-dev"
RPROVIDES:libgles3-imx-dev += "libgles3-dev"
RPROVIDES:libgbm-imx += "libgbm"
RPROVIDES:libgbm-imx-dev += "libgbm-dev"
