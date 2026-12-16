# Header-only library, so the main package is empty. imx-gpu-sdk RDEPENDS on it
# to pull the headers into the SDK, and only builds on imxgpu machines.
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
ALLOW_EMPTY:${PN}:imxgpu = True
