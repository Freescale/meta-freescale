# Copyright 2026 NXP
# Released under the MIT license (see COPYING.MIT for the terms)

require imx-mcore-demos.inc

LIC_FILES_CHKSUM:mx8mn-nxp-bsp = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"
LIC_FILES_CHKSUM:mx8mnul-nxp-bsp = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"

LIC_FILES_CHKSUM:mx8mp-nxp-bsp = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"
LIC_FILES_CHKSUM:mx8mpul-nxp-bsp = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"

LIC_FILES_CHKSUM:mx937-nxp-bsp = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"

LIC_FILES_CHKSUM:mx95-nxp-bsp = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"

LIC_FILES_CHKSUM:mx952-nxp-bsp = "file://COPYING;md5=ef4f968b9dae8ba406390cd617c2301d"

SRC_URI[imx8mn.sha256sum] = "96537d5f24a9e94121587dba3eafcc076d208ace27a96253fd79855119534096"
SRC_URI[imx8mnddr3l.sha256sum] = "498cc1a926664902ec238233769dd0ae2cf827aa4a2648c97c9ae36f28f2732a"

SRC_URI[imx8mp.sha256sum] = "747f49e51a88296d7bd0e49680b04844d867d4998c845c6763fb030cf3263686"

SRC_URI[imx937.sha256sum] = "9d5754b9247e1545d6f1416d6f3dd82cc98aa70b52623022441e73c93ee32833"

SRC_URI[imx95.sha256sum] = "c7174a63461b2e845186cbf79f1ad22687869c6f568f1d5e5ca0316849251360"

SRC_URI[imx952.sha256sum] = "1a8118ce3a4702d11767875eff17894b918c7a005705f7b564d6b766924bce80"

COMPATIBLE_MACHINE = "(mx8mn-nxp-bsp|mx8mnul-nxp-bsp|mx8mp-nxp-bsp|mx8mpul-nxp-bsp|mx937-nxp-bsp|mx95-nxp-bsp|mx952-nxp-bsp)"
