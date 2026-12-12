SUMMARY = "i.MX GPU performance counter library"
DESCRIPTION = "libgpuperfcnt reads the hardware performance counters of the i.MX GPUs (Vivante and Mali) and the DDR performance counters. Profiling tools such as gputop and nnshark use it."
HOMEPAGE = "https://github.com/nxp-imx/libgpuperfcnt"
SECTION = "libs"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=0858ec9c7a80c4a2cf16e4f825a2cc91"

# The Vivante backend builds against the HAL headers of the GPU driver.
# The Mali backend reads the counters from the kernel and needs no headers.
DEPENDS = "imx-gpu-viv"
DEPENDS:imxmali = ""

PV = "1.4.0+git"

SRC_URI = "${LIBGPUPERFCNT_SRC};branch=${SRCBRANCH}"
LIBGPUPERFCNT_SRC ?= "git://github.com/nxp-imx/libgpuperfcnt.git;protocol=https"
SRCBRANCH = "release"
SRCREV = "d5b8022acc7ed9338cee1775dd5b52a8f57906b1"

inherit cmake

EXTRA_OECMAKE = "-DCMAKE_POLICY_VERSION_MINIMUM=3.5 -DENABLE_SHARED=ON"
EXTRA_OECMAKE:append:imxmali = " -DMALI_GPU=ON"

PACKAGE_ARCH = "${MACHINE_SOCARCH}"

COMPATIBLE_MACHINE = "(imxgpu)"
