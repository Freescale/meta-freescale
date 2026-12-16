# Set generic compiler for system manager core
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_DEFAULT_DEPS = True
DEPENDS += "${SM_COMPILER}"
DEPENDS:append:mx943-nxp-bsp = " srecord-native"
SM_COMPILER ?= "gcc-arm-none-eabi-native"
PROVIDES += "virtual/imx-system-manager"

inherit deploy

PACKAGE_ARCH = "${MACHINE_ARCH}"

# Set monitor mode for none, one, or two
PACKAGECONFIG[m0] = "M=0,,,,,m1 m2"
PACKAGECONFIG[m1] = ",,,,,m0 m2"
PACKAGECONFIG[m2] = "M=2,,,,,m0 m1"

SYSTEM_MANAGER_CONFIG ?= "INVALID"

LDFLAGS[unexport] = True

EXTRA_OEMAKE = "\
    CONFIG=${SYSTEM_MANAGER_CONFIG} \
    SM_CROSS_COMPILE=arm-none-eabi- \
    V=1 \
    ${PACKAGECONFIG_CONFARGS} \
"

do_configure() {
    oe_runmake clean
    # Some configurations, such as mx95frdm-pro and the i.MX 95 rpmsg and
    # jailhouse ones, are only provided under configs/other, which the cfg
    # target does not search.
    if [ ! -e ${S}/configs/${SYSTEM_MANAGER_CONFIG}.cfg ] && \
       [ -e ${S}/configs/other/${SYSTEM_MANAGER_CONFIG}.cfg ]; then
        ${S}/configs/configtool.pl \
            -i ${S}/configs/other/${SYSTEM_MANAGER_CONFIG}.cfg \
            -o ${S}/configs/${SYSTEM_MANAGER_CONFIG}
    else
        oe_runmake cfg
    fi
}

do_install() {
    install -D -p -m 0644 \
        ${B}/build/${SYSTEM_MANAGER_CONFIG}/${SYSTEM_MANAGER_FIRMWARE_BASENAME}.bin \
        ${D}/firmware/${SYSTEM_MANAGER_FIRMWARE_BASENAME}-${SYSTEM_MANAGER_CONFIG}.bin
}

addtask deploy after do_install
do_deploy() {
    install -p -m 0644 ${D}/firmware/* ${DEPLOYDIR}/
}

# Firmware-only package; the single custom path deliberately replaces defaults.
# nooelint: oelint.var.filesoverride
FILES:${PN} = "/firmware"
SYSROOT_DIRS += "/firmware"

COMPATIBLE_MACHINE = "(mx95-generic-bsp|mx943-generic-bsp|mx952-generic-bsp)"
