SUMMARY = "OpenGL Image Library"
DESCRIPTION = "OpenGL Image (GLI) is a header only C++ image library for graphics software."
HOMEPAGE = "http://gli.g-truc.net"
BUGTRACKER = "https://github.com/g-truc/gli/issues"

SECTION = "libs"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://readme.md;beginline=19;endline=20;md5=ab03b667ee630c1abb1add70365a50fb"

SRC_URI = "\
    git://github.com/g-truc/gli;protocol=https;branch=master \
    file://0001-CMakeLists.txt-Update-cmake_minimum_required-to-3.5.patch \
"
SRCREV = "0c171ee87fcfe35a7e0e0445adef06f92e0b6a91"

inherit cmake

# This is a header-only library, so the main package will be empty.
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
ALLOW_EMPTY:${PN} = True

BBCLASSEXTEND = "native"
