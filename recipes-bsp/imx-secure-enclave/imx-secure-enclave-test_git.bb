require recipes-bsp/imx-secure-enclave/imx-secure-enclave.inc

SUMMARY = "NXP i.MX Secure Enclave dual-library (ELE-HSM + SHE) test"
DESCRIPTION += "dual_lib_test: uses libele_hsm.so and lib_she.so together in one process on i.MX95."

PACKAGECONFIG ?= "ele ele-seco"
PACKAGECONFIG[ele] = ",,imx-secure-enclave,"
PACKAGECONFIG[ele-seco] = ",,imx-secure-enclave-seco,"

# Overwrite EXTRA_OEMAKE setting in .inc file
EXTRA_OEMAKE = ""

do_compile[noexec] = "True"

do_install() {
    oe_runmake -C ${S} DESTDIR=${D} install_dual_test
}

COMPATIBLE_MACHINE = "(mx95-nxp-bsp)"
