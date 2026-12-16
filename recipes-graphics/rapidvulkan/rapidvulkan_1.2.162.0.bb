SUMMARY = "Low level header only C++11 RAII wrapper classes for the Vulkan API"
DESCRIPTION = "Header-only C++11 RAII wrapper classes that manage Vulkan API object lifetimes automatically."
HOMEPAGE = "https://github.com/Unarmed1000/RapidVulkan"
SECTION = "graphics"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=b98f636daed34d12d11e25f3185c0204"

DEPENDS = "vulkan-loader"

SRC_URI = "git://github.com/Unarmed1000/RapidVulkan;protocol=https;branch=master"
SRCREV = "e39a407c5ae880792d8843ada65a19dd26b3dca7"

REQUIRED_DISTRO_FEATURES = "vulkan"

inherit cmake features_check

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
ALLOW_EMPTY:${PN} = True
