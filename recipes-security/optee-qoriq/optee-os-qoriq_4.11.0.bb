require optee-os.nxp.inc

OPTEE_OS_BRANCH = "lf-6.18.54_2.2.0"
PV .= "+git"
SRCREV = "7fdd331b8c956d198d4c9140436ff29d38e65f1f"

do_install:append () {
    install -d ${D}${nonarch_base_libdir}/firmware/
    install -m 644 ${B}/core/*.bin ${D}${nonarch_base_libdir}/firmware/
    install -m 644 ${B}/core/tee-raw.bin ${D}${nonarch_base_libdir}/firmware/tee_${MACHINE}.bin

    # Install embedded TAs
    install -d ${D}${base_libdir}/optee_armtz/
    install -m 444 ${B}/ta/*/*.ta ${D}${base_libdir}/optee_armtz/
}

do_deploy:append () {
    install -d ${DEPLOYDIR}/optee
    install -m 644 ${D}${nonarch_base_libdir}/firmware/* ${DEPLOYDIR}/optee/
}

# OP-TEE installs the trusted-application store and firmware tree; the main
# package holds exactly those directories. The firmware tree already comes
# from optee-os-fslc.inc (FILES:${PN} = "${nonarch_base_libdir}/firmware/");
# extend it with the trusted-application store rather than restating the
# shared value.
FILES:${PN} += "${nonarch_base_libdir}/optee_armtz/"
