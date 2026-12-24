# Copyright 2020-2021,2025-2026 NXP
require recipes-security/optee-imx/optee-test-fslc.inc

DEPENDS:remove = "optee-client optee-os-tadevkit"
DEPENDS:append = " optee-client-qoriq optee-os-qoriq-tadevkit"

# Match the upstream URL with its dynamically expanded branch/tag options.
# nooelint: oelint.vars.srcurioptions
SRC_URI:remove = "git://github.com/OP-TEE/optee_test.git;protocol=https;${OPTEE_SRC_URI_BRANCH_OR_TAG}"
SRC_URI:remove = "file://run-ptest"
SRC_URI:prepend = "${OPTEE_TEST_SRC};branch=${OPTEE_TEST_BRANCH} "

OPTEE_TEST_SRC ?= "git://github.com/nxp-qoriq/optee_test.git;protocol=https"

REQUIRED_MACHINE_FEATURES = "optee"

inherit features_check

COMPATIBLE_MACHINE = "(qoriq-arm64)"
