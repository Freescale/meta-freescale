# The NXP BSP release for this branch (meta-imx wrynose-6.18.37-2.1.0 and
# later) adds the 0008 patch from its own bbappend. The patch needs the i.MX
# card patches that imx-alsa-conf replaced, and imx-alsa-conf already installs
# the AUDMIX-CS42448 configuration. Remove it, so alsa-lib is the same with or
# without that layer.
SRC_URI:remove:imx-nxp-bsp = "file://0008-add-conf-for-audmix-cs42448-in-aliases.conf.patch"
