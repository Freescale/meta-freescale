SUMMARY = "udev rules for QorIQ SoCs"
DESCRIPTION = "udev rules for Freescale QorIQ SOCs"
HOMEPAGE = "https://github.com/Freescale/meta-freescale/"
SECTION = "base"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://71-fsl-dpaa-persistent-networking.rules;beginline=1;endline=1;md5=b2dccaa94b3629a08bfb4f983cad6f89"

SRC_URI = "\
    file://71-fsl-dpaa-persistent-networking.rules \
    file://72-fsl-dpaa-persistent-networking.rules \
    file://73-fsl-dpaa-persistent-networking.rules \
    file://74-ls1046a-xfi2-networking.rules \
    file://73-fsl-enetc-networking.rules \
"
S = "${UNPACKDIR}"

RULE = "71-fsl-dpaa-persistent-networking.rules"
RULE:e6500 = "72-fsl-dpaa-persistent-networking.rules"
RULE:e6500-64b = "72-fsl-dpaa-persistent-networking.rules"
RULE:t1024 = "72-fsl-dpaa-persistent-networking.rules"
RULE:qoriq-arm64 = "73-fsl-dpaa-persistent-networking.rules \
                    73-fsl-enetc-networking.rules \
"
RULE:ls1046a = "73-fsl-dpaa-persistent-networking.rules \
                74-ls1046a-xfi2-networking.rules \
"
RULE:ls1012a = ""

do_install () {
    install -d ${D}${sysconfdir}/udev/rules.d/
    for r in ${RULE};do
        install -m 0644 ${UNPACKDIR}/${r} ${D}${sysconfdir}/udev/rules.d/
    done
}

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
ALLOW_EMPTY:${PN} = True

COMPATIBLE_MACHINE = "(qoriq)"
# RULE is picked by SoC overrides, and QorIQ's SOCARCH is per core, not
# per SoC.
PACKAGE_ARCH = "${MACHINE_ARCH}"

