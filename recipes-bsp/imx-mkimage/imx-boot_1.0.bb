# Copyright (C) 2017-2024,2026 NXP

require imx-mkimage_git.inc

SUMMARY = "Boot loader image for i.MX 8 and 9 devices"
DESCRIPTION = "Generate Boot Loader for i.MX 8 and 9 device"
HOMEPAGE = "https://github.com/nxp-imx/imx-mkimage"
SECTION = "bsp"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=59530bdf33659b29e73d4adb9f9f6552"

DEPENDS:append = " xxd-native"
DEPENDS:append:mx8m-generic-bsp = " u-boot-mkimage-native dtc-native u-boot-mkeficapsule-native"
DEPENDS:append:mx93-generic-bsp = " u-boot-mkimage-native dtc-native u-boot-mkeficapsule-native"
DEPENDS:append:mx95-generic-bsp = " u-boot-mkeficapsule-native"

# This package aggregates output deployed by other packages,
# so set the appropriate dependencies
DEPENDS:append = " \
    virtual/bootloader \
    ${IMX_EXTRA_FIRMWARE} \
    imx-atf \
    ${@bb.utils.contains('UBOOT_CONFIG', 'crrm', '${CRRM_DEPLOY_DEPENDS}', '', d)} \
    ${@bb.utils.contains('MACHINE_FEATURES', 'optee', 'optee-os', '', d)} \
"

do_compile[deptask] = "do_deploy"
do_compile[depends] += "${@bb.utils.contains('UBOOT_CONFIG', 'crrm', '${CRRM_INITRAMFS}:do_build', '', d)}"

CRRM_DEPLOY_DEPENDS ?= "\
    virtual/kernel \
    ${CRRM_INITRAMFS}"
CRRM_INITRAMFS ??= "imx-image-crrm-initramfs"

# if imx-mkimage flash target contains mcore,which would pack:
# m7_image for i.MX95, i.MX952,i.MX937
# m4_image for  i.MX 8DX，8DXL,8QM, 8QXP
# m33_image for i.MX 8ULP
# Dual core image for i.MX943

MCORE_DEFAULT_IMAGE ?= ""
MCORE_DEFAULT_IMAGE:mx8qm-nxp-bsp ?= "imx8qm_m4_TCM_power_mode_switch_m40.bin"
MCORE_DEFAULT_IMAGE:mx8qxp-nxp-bsp ?= "imx8qx_m4_TCM_power_mode_switch.bin"
MCORE_DEFAULT_IMAGE:mx8dxl-nxp-bsp ?= "imx8dxl_m4_TCM_power_mode_switch.bin"
MCORE_DEFAULT_IMAGE:mx8dx-nxp-bsp ?= "imx8qx_m4_TCM_power_mode_switch.bin"
M4_1_DEFAULT_IMAGE ?= ""
M4_1_DEFAULT_IMAGE:mx8qm-nxp-bsp ?= "imx8qm_m4_TCM_power_mode_switch_m41.bin"

# mapping
IMX_MCORE_IMAGES ?= ""
IMX_MCORE_IMAGES:mx8qm-generic-bsp ?= "m4_image.bin:${MCORE_DEFAULT_IMAGE} m4_1_image.bin:${M4_1_DEFAULT_IMAGE}"
IMX_MCORE_IMAGES:mx8x-generic-bsp ?= "m4_image.bin:${MCORE_DEFAULT_IMAGE}"
IMX_MCORE_IMAGES:mx8ulp-generic-bsp ?= "m33_image.bin:${MCORE_DEFAULT_IMAGE}"
IMX_MCORE_IMAGES:mx943-generic-bsp ?= "m33s_image.bin:${M33_IMAGE} m70_image.bin:${M70_IMAGE} m71_image.bin:${M71_IMAGE}"
IMX_MCORE_IMAGES:mx95-generic-bsp ?= "m7_image.bin:${MCORE_DEFAULT_IMAGE}"

IMX_MCORE_DEMOS ?= "imx-m7-demos"
IMX_MCORE_DEMOS:mx8qm-generic-bsp ?= "imx-m4-demos"
IMX_MCORE_DEMOS:mx8x-generic-bsp ?= "imx-m4-demos"
IMX_MCORE_DEMOS:mx8ulp-generic-bsp ?= "imx-m33-demos"
IMX_MCORE_DEMOS:mx943-generic-bsp ?= "imx-mcore-demos"
do_compile[depends] += "${@'${IMX_MCORE_DEMOS}:do_deploy' if any(e.split(':', 1)[1] for e in d.getVar('IMX_MCORE_IMAGES').split()) else ''}"

inherit use-imx-security-controller-firmware uboot-config
inherit deploy uuu_bootloader_tag

UUU_BOOTLOADER = "imx-boot"

# Add CFLAGS with native INCDIR & LIBDIR for imx-mkimage build
CFLAGS = "-O2 -Wall -std=c99 -I ${STAGING_INCDIR_NATIVE} -L ${STAGING_LIBDIR_NATIVE}"

SC_FIRMWARE_NAME ?= "scfw_tcm.bin"

OEI_NAME ?= "oei-${OEI_CORE}-*.bin"

ATF_MACHINE_NAME ?= "bl31-${ATF_PLATFORM}.bin"
# ATF_MACHINE_NAME is a filename used as ${DEPLOY_DIR_IMAGE}/${ATF_MACHINE_NAME}.
# The appended tokens are hyphen-joined name suffixes and must not start with a
# space, or the resulting path would contain a space and the copy would fail.
# nooelint: oelint.vars.inconspaces
ATF_MACHINE_NAME:append = "${@bb.utils.contains('UBOOT_CONFIG', 'crrm', '-crrm', '', d)}"
# nooelint: oelint.vars.inconspaces
ATF_MACHINE_NAME:append = "${@bb.utils.contains('MACHINE_FEATURES', 'optee', '-optee', '', d)}"

BOOT_VARIANT ?= ""

TOOLS_NAME ?= "mkimage_imx8"

IMX_BOOT_SOC_TARGET ?= "INVALID"

DEPLOY_OPTEE = "${@bb.utils.contains('MACHINE_FEATURES', 'optee', 'true', 'false', d)}"
DEPLOY_OPTEE_STMM = "${@bb.utils.contains('MACHINE_FEATURES', 'optee stmm', 'true', 'false', d)}"

IMXBOOT_TARGETS ?= "${@bb.utils.contains('UBOOT_CONFIG', 'fspi', 'flash_flexspi', \
                       bb.utils.contains('UBOOT_CONFIG', 'nand', 'flash_nand', \
                                         'flash_multi_cores flash_dcd', d), d)}"

BOOT_STAGING = "${S}/${IMX_BOOT_SOC_TARGET}"
BOOT_STAGING:mx8m-generic-bsp = "${S}/iMX8M"
BOOT_STAGING:mx8dx-generic-bsp = "${S}/iMX8QX"
BOOT_STAGING:mx91-generic-bsp = "${S}/iMX91"
BOOT_STAGING:mx93-generic-bsp = "${S}/iMX93"
BOOT_STAGING:mx937-generic-bsp = "${S}/iMX937"
BOOT_STAGING:mx943-generic-bsp = "${S}/iMX94"
BOOT_STAGING:mx95-generic-bsp = "${S}/iMX95"
BOOT_STAGING:mx952-generic-bsp = "${S}/iMX952"

SOC_FAMILY = "INVALID"
SOC_FAMILY:mx8-generic-bsp = "mx8"
SOC_FAMILY:mx8m-generic-bsp = "mx8m"
SOC_FAMILY:mx8ulp-generic-bsp = "mx8ulp"
SOC_FAMILY:mx91-generic-bsp = "mx91"
SOC_FAMILY:mx93-generic-bsp = "mx93"
SOC_FAMILY:mx943-generic-bsp = "mx943"
SOC_FAMILY:mx95-generic-bsp = "mx95"
SOC_FAMILY:mx952-generic-bsp = "mx952"

REV_OPTION ?= "REV=${IMX_SOC_REV_UPPER}"

MKIMAGE_EXTRA_ARGS ?= ""
MKIMAGE_EXTRA_ARGS:mx943-nxp-bsp ?= "\
    OEI=YES \
    LPDDR_TYPE=${DDR_TYPE} \
    MSEL=${MSEL_TYPE} \
"
MKIMAGE_EXTRA_ARGS:mx95-nxp-bsp ?= "\
    OEI=YES \
    LPDDR_TYPE=${DDR_TYPE} \
    ${@'LPDDR_FW_VERSION='+d.getVar('LPDDR_FW_VERSION') if d.getVar('LPDDR_FW_VERSION') else ''} \
    ${@bb.utils.contains('SYSTEM_MANAGER_CONFIG', 'mx95alt', 'MSEL=1', '', d)}"
MKIMAGE_EXTRA_ARGS:imx95-19x19-lpddr5-frdm-pro ?= "\
    ${MKIMAGE_EXTRA_ARGS:mx95-nxp-bsp} \
    QSPI_HEADER=./scripts/fspi_header-W25Q512NWEIQ"

MKIMAGE_EXTRA_ARGS:imx95-19x19-verdin ?= "\
    ${MKIMAGE_EXTRA_ARGS:mx95-nxp-bsp} \
    QSPI_HEADER=./scripts/fspi_header_133"
MKIMAGE_EXTRA_ARGS:imx95-a1-19x19-verdin ?= "\
    ${MKIMAGE_EXTRA_ARGS:imx95-19x19-verdin} \
"
MKIMAGE_EXTRA_ARGS:mx952-nxp-bsp ?= "\
    OEI=YES \
    LPDDR_TYPE=${DDR_TYPE} \
"

UBOOT_DTB_BINARY ?= "u-boot.dtb"

CRRM_FILES = "\
    ${KERNEL_IMAGETYPE}.gz \
    ${KERNEL_IMAGETYPE}_crrm.gz \
    ${KERNEL_DEVICETREE_BASENAME}.dtb \
    ${KERNEL_DEVICETREE_BASENAME}-crrm.dtb \
    ${CRRM_INITRAMFS}-${MACHINE}.cpio.zst.u-boot"

compile_mcore() {
    for entry in ${IMX_MCORE_IMAGES}; do
        image="${entry#*:}"
        [ -n "$image" ] || continue
        if [ ! -e "${DEPLOY_DIR_IMAGE}/mcore-demos/$image" ]; then
            bbfatal "M-core image $image for ${entry%%:*} not found in ${DEPLOY_DIR_IMAGE}/mcore-demos"
        fi
        cp ${DEPLOY_DIR_IMAGE}/mcore-demos/$image ${BOOT_STAGING}/${entry%%:*}
    done
}
compile_mcore[doc] = "Stage Mcore binaries for the i.MX 8/9 boot container"

compile_mx8m() {
    bbnote 8MQ/8MM/8MN/8MP boot binary build
    for ddr_firmware in ${DDR_FIRMWARE_NAME}; do
        bbnote "Copy ddr_firmware: ${ddr_firmware} from ${RECIPE_SYSROOT}/firmware -> ${BOOT_STAGING} "
        cp ${RECIPE_SYSROOT}/firmware/${ddr_firmware}        ${BOOT_STAGING}
    done

    cp ${RECIPE_SYSROOT}/firmware/signed_dp_imx8m.bin        ${BOOT_STAGING}
    cp ${RECIPE_SYSROOT}/firmware/signed_hdmi_imx8m.bin      ${BOOT_STAGING}
    cp ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} \
                                                             ${BOOT_STAGING}/u-boot-spl.bin

    if [ "x${UBOOT_SIGN_ENABLE}" = "x1" ] ; then
        # Use DTB binary patched with signature node
        cp ${DEPLOY_DIR_IMAGE}/${UBOOT_DTB_BINARY}           ${BOOT_STAGING}/${UBOOT_DTB_NAME_EXTRA}
    else
        cp ${DEPLOY_DIR_IMAGE}/${BOOT_TOOLS}/${UBOOT_DTB_NAME_EXTRA} \
                                                             ${BOOT_STAGING}
    fi
    if [ "${UBOOT_DTB_NAME_EXTRA}" != "${UBOOT_DTB_NAME}" ] ; then
        ln -sf ${UBOOT_DTB_NAME_EXTRA}                       ${BOOT_STAGING}/${UBOOT_DTB_NAME}
    fi

    cp ${DEPLOY_DIR_IMAGE}/${BOOT_TOOLS}/u-boot-nodtb.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} \
                                                             ${BOOT_STAGING}/u-boot-nodtb.bin

    cp ${DEPLOY_DIR_IMAGE}/${ATF_MACHINE_NAME}               ${BOOT_STAGING}/bl31.bin

    cp ${DEPLOY_DIR_IMAGE}/${UBOOT_NAME_EXTRA}               ${BOOT_STAGING}/u-boot.bin

}
compile_mx8m[doc] = "Stage the DDR, HDMI/DP, SPL, ATF and U-Boot binaries for the i.MX 8M boot container"

compile_seco_atf_uboot() {
    cp ${DEPLOY_DIR_IMAGE}/${ATF_MACHINE_NAME}               ${BOOT_STAGING}/bl31.bin
    cp ${DEPLOY_DIR_IMAGE}/${UBOOT_NAME_EXTRA}                     ${BOOT_STAGING}/u-boot.bin
    for seco_firmware in ${SECO_FIRMWARE_NAME}; do
        cp ${RECIPE_SYSROOT}/firmware/${seco_firmware}        ${BOOT_STAGING}/
    done
    if [ -e ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} ] ; then
        cp ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} \
                                                             ${BOOT_STAGING}/u-boot-spl.bin
    fi
}
compile_seco_atf_uboot[doc] = "Stage the ATF, SECO and U-Boot to boot container"

compile_mx8() {
    bbnote i.MX 8DX/8DXL/8QM/8QXP boot binary build
    compile_seco_atf_uboot
    cp ${RECIPE_SYSROOT}/firmware/${SC_FIRMWARE_NAME}       ${BOOT_STAGING}/scfw_tcm.bin
}
compile_mx8[doc] = "Stage the ATF, SECO, U-Boot plus SCFW for the i.MX 8DX/8DXL/8QM/8QXP boot containerr"

compile_mx8ulp() {
    bbnote 8ULP boot binary build
    compile_seco_atf_uboot
    cp ${RECIPE_SYSROOT}/firmware/upower.bin                ${BOOT_STAGING}/upower.bin
}
compile_mx8ulp[doc] = "Stage the SECO, ATF, U-Boot plus uPower for the i.MX 8ULP boot container"

compile_mx9() {
    bbnote i.MX i.MX 93/91 boot binary build
    for ddr_firmware in ${DDR_FIRMWARE_NAME}; do
        bbnote "Copy ddr_firmware: ${ddr_firmware} from ${RECIPE_SYSROOT}/firmware -> ${BOOT_STAGING} "
        cp ${RECIPE_SYSROOT}/firmware/${ddr_firmware}        ${BOOT_STAGING}
    done

    for seco_firmware in ${SECO_FIRMWARE_NAME}; do
        cp ${RECIPE_SYSROOT}/firmware/${seco_firmware}        ${BOOT_STAGING}/
    done
    cp ${DEPLOY_DIR_IMAGE}/${ATF_MACHINE_NAME} ${BOOT_STAGING}/bl31.bin
    cp ${DEPLOY_DIR_IMAGE}/${UBOOT_NAME_EXTRA}                     ${BOOT_STAGING}/u-boot.bin
    if [ -e ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} ] ; then
        cp ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} \
                                                             ${BOOT_STAGING}/u-boot-spl.bin
    fi
}
compile_mx9[doc] = "Stage the DDR, SECO/ELE, ATF and U-Boot binaries for the i.MX 93/91 boot container"

compile_mx9sm() {
    compile_mx9

    bbnote i.MX 95/952/943/937 boot binary build
    cp ${RECIPE_SYSROOT}/firmware/${OEI_NAME} ${BOOT_STAGING}
    cp ${RECIPE_SYSROOT}/firmware/${SYSTEM_MANAGER_FIRMWARE_NAME}.bin \
       ${BOOT_STAGING}/${SYSTEM_MANAGER_FIRMWARE_BASENAME}.bin
}
compile_mx9sm[doc] = "Stage the i.MX 93 binaries plus the OEI and System Manager for the i.MX 95/952/943/937 boot container"

compile_soc() {
    case $1 in
    mx8m)
        compile_mx8m
        ;;
    mx8)
        compile_mcore
        compile_mx8
        ;;
    mx8ulp)
        compile_mcore
        compile_mx8ulp
        ;;
    mx91|mx93)
        compile_mx9
        ;;
    mx943|mx95|mx952|mx937)
        compile_mcore
        compile_mx9sm
        ;;
    *)
        bbfatal "Unsupported SoC: $1"
        ;;
    esac
}
compile_soc[doc] = "Switch compile_xx for each soc "

do_compile() {
    # mkimage for i.MX8
    # Copy TEE binary to SoC target folder to mkimage
    if ${DEPLOY_OPTEE}; then
        cp ${DEPLOY_DIR_IMAGE}/tee.bin ${BOOT_STAGING}
        if ${DEPLOY_OPTEE_STMM}; then
            # Copy tee.bin to tee.bin-stmm
            cp ${DEPLOY_DIR_IMAGE}/tee.bin ${BOOT_STAGING}/tee.bin-stmm
        fi
    fi
    # Copy CRRM binaries to SoC target folder to mkimage
    if [ ${@bb.utils.filter('UBOOT_CONFIG', 'crrm', d)} ]; then
        for f in ${CRRM_FILES}; do
            cp ${DEPLOY_DIR_IMAGE}/$f ${BOOT_STAGING}/$f
        done
        ln -sf ${CRRM_INITRAMFS}-${MACHINE}.cpio.zst.u-boot \
            ${BOOT_STAGING}/initramfs.cpio.zst.u-boot
    fi

    for type in ${UBOOT_CONFIG}; do
        if [ "${@d.getVarFlags('UBOOT_DTB_NAME')}" = "None" ]; then
            UBOOT_DTB_NAME_FLAGS="${type}:${UBOOT_DTB_NAME}"
        else
            UBOOT_DTB_NAME_FLAGS="${@' '.join(flag + ':' + dtb for flag, dtb in (d.getVarFlags('UBOOT_DTB_NAME')).items()) if d.getVarFlags('UBOOT_DTB_NAME') is not None else '' }"
        fi

        for key_value in ${UBOOT_DTB_NAME_FLAGS}; do
            type_key="${key_value%%:*}"
            dtb_name="${key_value#*:}"

            if [ "$type_key" = "$type" ]
            then
                bbnote "UBOOT_CONFIG = $type, UBOOT_DTB_NAME = $dtb_name"

                UBOOT_CONFIG_EXTRA="$type_key"
                if [ -e ${DEPLOY_DIR_IMAGE}/${BOOT_TOOLS}/${dtb_name}-${type} ] ; then
                    UBOOT_DTB_NAME_EXTRA="${dtb_name}-${type}"
                else
                    # backward compatibility
                    UBOOT_DTB_NAME_EXTRA="${dtb_name}"
                fi
                UBOOT_NAME_EXTRA="u-boot-${MACHINE}.bin-${UBOOT_CONFIG_EXTRA}"
                BOOT_CONFIG_MACHINE_EXTRA="imx-boot${BOOT_VARIANT}-${MACHINE}-${UBOOT_CONFIG_EXTRA}.bin"

                for target in ${IMXBOOT_TARGETS}; do
                    compile_soc ${SOC_FAMILY}
                    case $target in
                    *no_v2x)
                        # Special target build for i.MX 8DXL with V2X off
                        bbnote "building ${IMX_BOOT_SOC_TARGET} - ${REV_OPTION} V2X=NO ${target}"
                        make SOC=${IMX_BOOT_SOC_TARGET} ${REV_OPTION} V2X=NO dtbs=${UBOOT_DTB_NAME_EXTRA} flash_linux_m4
                        ;;
                    *stmm_capsule)
                        # target for flash_evk_stmm_capsule or
                        # flash_singleboot_stmm_capsule or flash_lpboot_sm_all_stmm_capsule
                        cp ${RECIPE_SYSROOT_NATIVE}/${bindir}/mkeficapsule ${BOOT_STAGING}
                        bbnote "building ${IMX_BOOT_SOC_TARGET} - TEE=tee.bin-stmm ${MKIMAGE_EXTRA_ARGS} ${target}"
                        cp ${DEPLOY_DIR_IMAGE}/CRT.* ${BOOT_STAGING}
                        make SOC=${IMX_BOOT_SOC_TARGET} TEE=tee.bin-stmm ${MKIMAGE_EXTRA_ARGS} dtbs=${UBOOT_DTB_NAME} ${REV_OPTION} ${target}
                        ;;
                    *)
                        bbnote "building ${IMX_BOOT_SOC_TARGET} - ${REV_OPTION} ${MKIMAGE_EXTRA_ARGS} ${target}"
                        make SOC=${IMX_BOOT_SOC_TARGET} ${REV_OPTION} ${MKIMAGE_EXTRA_ARGS} dtbs=${UBOOT_DTB_NAME} ${target}
                        ;;
                    esac

                    if [ -e "${BOOT_STAGING}/flash.bin" ]; then
                        cp ${BOOT_STAGING}/flash.bin ${S}/${BOOT_CONFIG_MACHINE_EXTRA}-${target}
                    fi
                done

                unset UBOOT_CONFIG_EXTRA
                unset UBOOT_DTB_NAME_EXTRA
                unset UBOOT_NAME_EXTRA
                unset BOOT_CONFIG_MACHINE_EXTRA
            fi

            unset type_key
            unset dtb_name
        done

        unset UBOOT_DTB_NAME_FLAGS
    done
    unset type
}

do_install () {
    install -d ${D}/boot
    for type in ${UBOOT_CONFIG}; do

        bbnote "UBOOT_CONFIG = $type"

        UBOOT_CONFIG_EXTRA="$type"
        BOOT_CONFIG_MACHINE_EXTRA="imx-boot${BOOT_VARIANT}-${MACHINE}-${UBOOT_CONFIG_EXTRA}.bin"

        for target in ${IMXBOOT_TARGETS}; do
            install -m 0644 ${S}/${BOOT_CONFIG_MACHINE_EXTRA}-${target} ${D}/boot/
        done

        unset UBOOT_CONFIG_EXTRA
        unset BOOT_CONFIG_MACHINE_EXTRA
    done

    unset type
}

deploy_mcore() {
    for entry in ${IMX_MCORE_IMAGES}; do
        [ -n "${entry#*:}" ] || continue
        install -m 0644 ${BOOT_STAGING}/${entry%%:*} ${DEPLOYDIR}/${BOOT_TOOLS}
    done
}
deploy_mcore[doc] = "Deploy M4/M33/M7 image to the boot tools folder"

deploy_mx8m() {
    install -d ${DEPLOYDIR}/${BOOT_TOOLS}
    for ddr_firmware in ${DDR_FIRMWARE_NAME}; do
        install -m 0644 ${RECIPE_SYSROOT}/firmware/${ddr_firmware} ${DEPLOYDIR}/${BOOT_TOOLS}
    done

    install -m 0644 ${BOOT_STAGING}/signed_dp_imx8m.bin      ${DEPLOYDIR}/${BOOT_TOOLS}
    install -m 0644 ${BOOT_STAGING}/signed_hdmi_imx8m.bin    ${DEPLOYDIR}/${BOOT_TOOLS}
    install -m 0755 ${BOOT_STAGING}/${TOOLS_NAME}            ${DEPLOYDIR}/${BOOT_TOOLS}
    install -m 0755 ${BOOT_STAGING}/mkimage_fit_atf.sh       ${DEPLOYDIR}/${BOOT_TOOLS}
}
deploy_mx8m[doc] = "Deploy the i.MX 8M DDR and HDMI/DP firmware together with the mkimage helpers to the boot tools folder"

deploy_mx8() {
    install -d ${DEPLOYDIR}/${BOOT_TOOLS}
    for seco_firmware in ${SECO_FIRMWARE_NAME}; do
        install -m 0644 ${BOOT_STAGING}/${seco_firmware}    ${DEPLOYDIR}/${BOOT_TOOLS}
    done
    install -m 0755 ${S}/${TOOLS_NAME}                       ${DEPLOYDIR}/${BOOT_TOOLS}
    if [ -e ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} ] ; then
        install -m 0644 ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} \
                                                             ${DEPLOYDIR}/${BOOT_TOOLS}
    fi
}
deploy_mx8[doc] = "Deploy the i.MX 8DX/8DXL/8QM/8QXP SECO firmware, mkimage tool and SPL to the boot tools folder"

deploy_mx8ulp() {
    deploy_mx8
}
deploy_mx8ulp[doc] = "Deploy the i.MX 8ULP SECO firmware, mkimage tool and SPL to the boot tools folder"

deploy_mx9() {
    install -d ${DEPLOYDIR}/${BOOT_TOOLS}
    for ddr_firmware in ${DDR_FIRMWARE_NAME}; do
        install -m 0644 ${RECIPE_SYSROOT}/firmware/${ddr_firmware} ${DEPLOYDIR}/${BOOT_TOOLS}
    done
    for seco_firmware in ${SECO_FIRMWARE_NAME}; do
        install -m 0644 ${BOOT_STAGING}/${seco_firmware}    ${DEPLOYDIR}/${BOOT_TOOLS}
    done
    install -m 0755 ${S}/${TOOLS_NAME}                       ${DEPLOYDIR}/${BOOT_TOOLS}
    if [ -e ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG} ] ; then
        install -m 0644 ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG} \
                                                             ${DEPLOYDIR}/${BOOT_TOOLS}
    fi
}
deploy_mx9[doc] = "Deploy the i.MX 91,93 DDR and SECO/ELE firmware"

deploy_mx9sm() {
    deploy_mx9
    install -m 0644 ${BOOT_STAGING}/${OEI_NAME} ${DEPLOYDIR}/${BOOT_TOOLS}
    install -m 0644 ${BOOT_STAGING}/${SYSTEM_MANAGER_FIRMWARE_BASENAME}.bin \
                ${DEPLOYDIR}/${BOOT_TOOLS}/${SYSTEM_MANAGER_FIRMWARE_NAME}.bin
}
deploy_mx9sm[doc] = "Deploy the  i.MX 93 boot tools plus the OEI and System Manager for i.MX 937,943,95,952"

deploy_soc() {
    case $1 in
    mx8m)
        deploy_mx8m
        ;;
    mx8)
        deploy_mx8
        deploy_mcore
        ;;
    mx8ulp)
        deploy_mx8ulp
        deploy_mcore
        ;;
    mx91|mx93)
        deploy_mx9
        ;;
    mx943|mx95|mx952|mx937)
        deploy_mx9sm
        deploy_mcore
        ;;
    *)
        bbfatal "Unsupported SoC: $1"
        ;;
    esac
}
deploy_soc[doc] = "Switch deploy_xx for each soc"

do_deploy() {
    deploy_soc ${SOC_FAMILY}

    # copy tee.bin to deploy path
    if ${DEPLOY_OPTEE}; then
       install -m 0644 ${DEPLOY_DIR_IMAGE}/tee.bin ${DEPLOYDIR}/${BOOT_TOOLS}
    fi

    # copy crrm to deploy path
    if [ ${@bb.utils.filter('UBOOT_CONFIG', 'crrm', d)} ]; then
        for f in ${CRRM_FILES}; do
            cp ${DEPLOY_DIR_IMAGE}/$f                        ${DEPLOYDIR}/${BOOT_TOOLS}/$f
        done
        ln -s ${CRRM_INITRAMFS}-${MACHINE}.cpio.zst.u-boot   ${DEPLOYDIR}/${BOOT_TOOLS}/initramfs.cpio.zst.u-boot
    fi

    # copy makefile (soc.mak) for reference
    install -m 0644 ${BOOT_STAGING}/soc.mak                  ${DEPLOYDIR}/${BOOT_TOOLS}

    # copy stmm files to deploy path
    if ${DEPLOY_OPTEE_STMM}; then
        install -m 0644 ${BOOT_STAGING}/tee.bin-stmm         ${DEPLOYDIR}/${BOOT_TOOLS}
        install -m 0644 ${BOOT_STAGING}/capsule1.bin         ${DEPLOYDIR}/${BOOT_TOOLS}
        install -m 0644 ${BOOT_STAGING}/CRT.*                ${DEPLOYDIR}/${BOOT_TOOLS}
        install -m 0755 ${BOOT_STAGING}/mkeficapsule         ${DEPLOYDIR}/${BOOT_TOOLS}
    fi

    for type in ${UBOOT_CONFIG}; do
        UBOOT_CONFIG_EXTRA="$type"
        UBOOT_NAME_EXTRA="u-boot-${MACHINE}.bin-${UBOOT_CONFIG_EXTRA}"
        BOOT_CONFIG_MACHINE_EXTRA="imx-boot${BOOT_VARIANT}-${MACHINE}-${UBOOT_CONFIG_EXTRA}.bin"

        if [ -e ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} ] ; then
            install -m 0644 ${DEPLOY_DIR_IMAGE}/u-boot-spl.bin-${MACHINE}-${UBOOT_CONFIG_EXTRA} \
                                                             ${DEPLOYDIR}/${BOOT_TOOLS}
        fi
        # copy the tool mkimage to deploy path and sc fw, dcd and uboot
        install -m 0644 ${DEPLOY_DIR_IMAGE}/${UBOOT_NAME_EXTRA}  ${DEPLOYDIR}/${BOOT_TOOLS}

        # copy the generated boot image to deploy path
        for target in ${IMXBOOT_TARGETS}; do
            # Use first "target" as IMAGE_IMXBOOT_TARGET
            if [ "$IMAGE_IMXBOOT_TARGET" = "" ]; then
                IMAGE_IMXBOOT_TARGET="$target"
                echo "Set boot target as $IMAGE_IMXBOOT_TARGET"
            fi
            install -m 0644 ${S}/${BOOT_CONFIG_MACHINE_EXTRA}-${target} ${DEPLOYDIR}
        done

        # The first UBOOT_CONFIG listed will be the imx-boot binary
        if [ ! -f "${DEPLOYDIR}/imx-boot" ]; then
            ln -sf ${BOOT_CONFIG_MACHINE_EXTRA}-${IMAGE_IMXBOOT_TARGET} ${DEPLOYDIR}/imx-boot
        else
            bbwarn "Use custom wks.in for $UBOOT_CONFIG = $type"
        fi

        unset UBOOT_CONFIG_EXTRA
        unset UBOOT_NAME_EXTRA
        unset BOOT_CONFIG_MACHINE_EXTRA
    done
    unset type
}
addtask deploy before do_build after do_compile

PACKAGE_ARCH = "${MACHINE_ARCH}"
# The bootloader image is deployed under /boot and packed there explicitly.
# nooelint: oelint.var.filesoverride
FILES:${PN} = "/boot"

COMPATIBLE_MACHINE = "(mx8-generic-bsp|mx9-generic-bsp)"
# Where IMX_EXTRA_FIRMWARE carries imx-system-manager and imx-oei, which are
# built with the bare-metal Arm toolchain from dynamic-layers/arm-toolchain,
# the boot container can only be built alongside that layer.
COMPATIBLE_MACHINE:mx943-nxp-bsp = "${@bb.utils.contains('BBFILE_COLLECTIONS', 'arm-toolchain', '(mx943-nxp-bsp)', '(^$)', d)}"
COMPATIBLE_MACHINE:mx95-generic-bsp = "${@bb.utils.contains('BBFILE_COLLECTIONS', 'arm-toolchain', '(mx95-generic-bsp)', '(^$)', d)}"
