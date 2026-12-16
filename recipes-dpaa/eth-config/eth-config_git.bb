SUMMARY = "Ethernet config files"
DESCRIPTION = "Ethernet Configuration Files"
HOMEPAGE = "https://github.com/nxp-qoriq/eth-config"
SECTION = "eth-config"
LICENSE = "BSD-3-Clause AND GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://LICENSE;md5=47716bd5b656aa5e298a132a64d2d1e4"

PR = "r2"

SRC_URI = "git://github.com/nxp-qoriq/eth-config;protocol=https;nobranch=1"
SRCREV = "00fa9c6db5813735676b30b1516e30a460d61b28"

EXTRA_OEMAKE = "D=${D}"

do_install() {
    oe_runmake install
    chown -R root:root ${D}
}

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
CLEANBROKEN = True
