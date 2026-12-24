# Copied from meta-imx/meta-imx-bsp/recipes-security/optee/optee-os-tadevkit-imx.inc.
# See: https://github.com/nxp-imx/imx-manifest/blob/imx-linux-wrynose/imx-6.18.54-2.2.0.xml#L41

require optee-os-common-fslc-imx.inc

SUMMARY = "OP-TEE Trusted OS TA devkit"
DESCRIPTION = "OP-TEE TA devkit for build TAs"
HOMEPAGE = "https://www.op-tee.org/"

DEPENDS += "python3-pycryptodome-native"

do_install() {
    #install TA devkit
    install -d ${D}${includedir}/optee/export-user_ta/
    for f in ${B}/export-ta_${OPTEE_ARCH}/* ; do
        cp -aR --no-preserve=ownership $f ${D}${includedir}/optee/export-user_ta/
    done
}

do_deploy() {
    echo "Do not inherit do_deploy from optee-os."
}
SPDX_DEPLOY_ALLOW_EMPTY:task-deploy = "1"

# The TA devkit ships only its headers under ${includedir}/optee, packed
# explicitly. This deliberately replaces the "${nonarch_base_libdir}/firmware/"
# default from optee-os-fslc.inc (the devkit has no firmware payload). The
# include's FILES:${PN} overrides the bitbake.conf default with a hard "=", so
# a "?=" here would let that config default win instead; and the devkit content
# is not additive to the base package. Keep the full replacement.
# nooelint: oelint.var.filesoverride oelint.var.override
FILES:${PN} = "${includedir}/optee/"

# The TA devkit -dev package embeds build paths in its generated files, so the
# buildpaths QA check cannot pass for it.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN}-dev += "buildpaths"
