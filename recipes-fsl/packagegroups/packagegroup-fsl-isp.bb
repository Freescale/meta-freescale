SUMMARY = "Image Signal Processor (ISP) packages for i.MX"
DESCRIPTION = "Packages providing Image Signal Processor (ISP) support for i.MX, \
               including the ISP userspace library, Basler camera support and the \
               VVCAM kernel module."
SECTION = "multimedia"

# basler-camera* gets dynamically renamed
PACKAGE_ARCH = "${MACHINE_ARCH}"
inherit packagegroup

ISP_PKGS ?= ""
# isp-imx and basler-camera are in dynamic-recipes/meta-oe.
ISP_PKGS:mx8mp-nxp-bsp = "\
    ${@'isp-imx basler-camera' if d.getVar('LAYERDIR_meta-oe') else ''} \
    kernel-module-isp-vvcam \
"
RDEPENDS:${PN} = "\
    ${ISP_PKGS} \
"
