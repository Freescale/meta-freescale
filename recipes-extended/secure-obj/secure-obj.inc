DESCRIPTION = "OP-TEE trusted application and key management library for storing and using cryptographic keys inside the QorIQ ARM TrustZone secure world"
HOMEPAGE = "https://github.com/nxp-qoriq/secure_obj"
LICENSE = "BSD-3-Clause"

# Canonical DEPENDS definition for the secure-obj recipes; oelint's
# dependsappend rule wants only appends in an included file.
# nooelint: oelint.vars.dependsappend
DEPENDS = "openssl optee-client-qoriq optee-os-qoriq"

inherit python3native

LDFLAGS += "${TOOLCHAIN_OPTIONS}"

SRC_URI = "git://github.com/nxp-qoriq/secure_obj;protocol=https;nobranch=1"
SRCREV = "4706a6534ec09f9a46bfe305c5e49badca32b4c6"

WRAP_TARGET_PREFIX ?= "${TARGET_PREFIX}"
export SECURE_STORAGE_PATH = "${S}/secure_storage_ta/ta/"
export OPTEE_CLIENT_EXPORT = "${RECIPE_SYSROOT}/usr"

EXTRA_OEMAKE = 'CC="${CC}" LD="${CC}"'

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
ALLOW_EMPTY:${PN} = True
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_STRIP = True
PARALLEL_MAKE = ""
# Build links against toolchain libs without the distro LDFLAGS QA can track.
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} = "ldflags"
COMPATIBLE_MACHINE = "(qoriq-arm64)"
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
DEBUG_BUILD = True

RDEPENDS:${PN} = "bash libcrypto libssl"
