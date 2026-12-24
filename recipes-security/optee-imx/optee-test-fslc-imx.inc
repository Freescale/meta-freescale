# Copied from meta-imx/meta-imx-bsp/recipes-security/optee/optee-test-imx.inc.
# See: https://github.com/nxp-imx/imx-manifest/blob/imx-linux-wrynose/imx-6.18.54-2.2.0.xml#L41
require optee-test-fslc.inc

inherit features_check

REQUIRED_MACHINE_FEATURES = "optee"

# Match the upstream URL with its dynamically expanded branch/tag options.
# nooelint: oelint.vars.srcurioptions
SRC_URI:remove = "git://github.com/OP-TEE/optee_test.git;protocol=https;${OPTEE_SRC_URI_BRANCH_OR_TAG}"

SRC_URI:prepend = "${OPTEE_TEST_SRC};branch=${SRCBRANCH} "

OPTEE_TEST_SRC ?= "git://github.com/nxp-imx/imx-optee-test.git;protocol=https"

EXTRA_OEMAKE:append:libc-musl = " OPTEE_OPENSSL_EXPORT=${STAGING_INCDIR}"
CFLAGS:append:libc-musl = " -Wno-error=deprecated-declarations"
CFLAGS += "-Wno-error=unterminated-string-initialization"

COMPATIBLE_MACHINE = "(imx-nxp-bsp)"
