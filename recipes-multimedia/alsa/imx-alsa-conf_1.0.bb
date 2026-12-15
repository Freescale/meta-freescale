SUMMARY = "ALSA configuration for the i.MX sound cards"
DESCRIPTION = "ALSA card configuration files for the sound cards of the NXP i.MX reference boards. They give the cards multichannel, surround and IEC958 devices. A separate recipe keeps alsa-lib the same on all machines of a tune."
HOMEPAGE = "https://github.com/Freescale/meta-freescale"
SECTION = "multimedia"
LICENSE = "LGPL-2.1-or-later"
# The configuration files come from alsa-lib and have its license.
# nooelint: oelint.var.licenseremotefile
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/LGPL-2.1-or-later;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

SRC_URI = "file://50-imx-cards.conf \
           file://AK4458.conf \
           file://AUDMIX-CS42448.conf \
           file://CS42448.conf \
           file://CS42888.conf \
           file://IMX-HDMI.conf \
           file://IMX-XCVR.conf \
"

S = "${UNPACKDIR}"

inherit allarch

do_configure[noexec] = True
do_compile[noexec] = True

do_install() {
    install -d ${D}${datadir}/alsa/cards
    install -m 0644 ${S}/AK4458.conf ${S}/AUDMIX-CS42448.conf ${S}/CS42448.conf \
        ${S}/CS42888.conf ${S}/IMX-HDMI.conf ${S}/IMX-XCVR.conf \
        ${D}${datadir}/alsa/cards
    install -d ${D}${sysconfdir}/alsa/conf.d
    install -m 0644 ${S}/50-imx-cards.conf ${D}${sysconfdir}/alsa/conf.d
}

FILES:${PN} += "${datadir}/alsa/cards ${sysconfdir}/alsa/conf.d"
CONFFILES:${PN} = "${sysconfdir}/alsa/conf.d/50-imx-cards.conf"

# The card configurations include the pcm definitions of alsa-conf. Do not
# add it to RDEPENDS: the package tasks of an allarch recipe would then depend
# on the tune-specific alsa-lib. alsa-lib already pulls alsa-conf in.
