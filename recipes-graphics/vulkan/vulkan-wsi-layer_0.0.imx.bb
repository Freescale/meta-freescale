SUMMARY = "Vulkan WSI layer"
DESCRIPTION = "Vulkan Window System Integration Layer"
HOMEPAGE = "https://gitlab.freedesktop.org/mesa/vulkan-wsi-layer"
SECTION = "graphics"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=c2e771b72d60a13d2de384cb49055d00"
DEPENDS = "libdrm vulkan-loader"

PV = "0.0.imx+git"

SRC_URI = "git://gitlab.freedesktop.org/mesa/vulkan-wsi-layer.git;protocol=https;branch=main \
           file://0001-MGS-9070-add-arm-r56p0-wsi-layer-changes.patch \
           file://0002-wsialloc-initialize-local_strides-array.patch \
           file://0003-MGS-6801-ccc-vkmark-on-wayland.patch \
           file://0004-Add-support-VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR.patch \
           file://0005-MGS-7487-nxp-fix-Vulkan-test-report-warning-msg.patch \
           file://0006-MGS-9060-mali-fix-swapchainMaintenance1-incorrectly-.patch \
           file://0007-MGS-6283-nxp-fix-segfault-in-opaque-alpha-init-on-OO.patch \
           file://0001-wayland-Add-C-guard-before-__STDC_VERSION__-define.patch"
SRCREV = "c4993dd16baf288c4b696e56ecf7cd03839a6f8b"

REQUIRED_DISTRO_FEATURES = "vulkan"

inherit cmake pkgconfig features_check

PACKAGECONFIG ??= "${@bb.utils.contains('DISTRO_FEATURES', 'wayland', 'wayland', 'headless', d)}"

PACKAGECONFIG[headless] = " \
    -DBUILD_WSI_HEADLESS=1, \
    -DBUILD_WSI_HEADLESS=0, \
    ,,, \
    wayland"
PACKAGECONFIG[wayland] = " \
    -DBUILD_WSI_WAYLAND=1 -DENABLE_WAYLAND_FIFO_PRESENTATION_THREAD=1 -DSELECT_EXTERNAL_ALLOCATOR=dma_buf_heaps, \
    -DBUILD_WSI_WAYLAND=0, \
    wayland wayland-native wayland-protocols,,, \
    headless"

EXTRA_OECMAKE = "\
    -DBUILD_WSI_DISPLAY=0 \
    -DBUILD_WSI_IMAGE_COMPRESSION_CONTROL_SWAPCHAIN=1 \
    -DCMAKE_BUILD_TYPE=Release \
    -DCMAKE_EXPORT_COMPILE_COMMANDS=1 \
    -DENABLE_INSTRUMENTATION=1 \
    -DKERNEL_HEADER_DIR=${KERNEL_HEADER_DIR} \
    -DVULKAN_WSI_LAYER_EXPERIMENTAL=0 "

# The KERNEL_HEADER_DIR setting is required by the CMake apparently
# in order to find the DRM headers. However, the Yocto build provides
# the DRM headers via a separate recipe libdrm in order to avoid the
# kernel dependency. The CMake fails if the variable is not defined,
# so set it to an invalid value in case the build ever actually needs
# the kernel headers for something else.
KERNEL_HEADER_DIR = "KERNEL_HEADER_DIR_NOT_PROVIDED_BY_YOCTO"

do_install() {
    install -d ${D}${sysconfdir}/vulkan/implicit_layer.d
    install -m 0755 ${B}/libVkLayer_window_system_integration.so ${D}${sysconfdir}/vulkan/implicit_layer.d/
    install -m 0644 ${B}/VkLayer_window_system_integration.json ${D}${sysconfdir}/vulkan/implicit_layer.d
}

# Adjust packaging variables for unversioned library
SOLIBS = ".so"
FILES_SOLIBSDEV = ""

# The NXP changes for the Mali GPU of the i.MX 95 family. OE-core has its own
# vulkan-wsi-layer, which stays the default; imx-base.inc selects this version
# on the Mali machines.
DEFAULT_PREFERENCE = "-1"
PACKAGE_ARCH = "${MACHINE_SOCARCH}"
COMPATIBLE_MACHINE = "(imxmali)"
