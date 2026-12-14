LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

DEPENDS = "fcitx5-tools-native boost zstd python3-native"

SRC_URI = " \
    https://download.fcitx-im.org/fcitx5/libime/libime-${PV}.tar.zst;name=src \
    https://download.fcitx-im.org/data/lm_sc.arpa-20250113.tar.zst;name=opengram_lm \
    https://download.fcitx-im.org/data/dict-20250327.tar.zst;name=opengram_dict \
    https://download.fcitx-im.org/data/table-20240108.tar.zst;name=table_dict \
"
SRC_URI[src.sha256sum] = "d720088f8a687243116120fa9b3123e3a56a86c46f8e4cbe1f191cb5a2a0182a"
SRC_URI[opengram_lm.sha256sum] = "ee83ecf20d52e8bccdba4cf6cd57183d53c257713a5eb77ee3a63d50fc3796dd"
SRC_URI[opengram_dict.sha256sum] = "7ca6be4754c0d4c27ba7702c0dce651659bd2ca1faa5cbf2848d81a0053c8c13"
SRC_URI[table_dict.sha256sum] = "3e9d87b04a393f131723472c8eaa860dd23c378a3d4f6a9005513b2a95b3614b"

SRC_URI:append = "\
    file://0001-Add-CMAKE_SYSROOT-to-find-additional-cmake-file.patch \
    file://0002-Use-CMAKE_INSTALL_INCLUDEDIR-instead-of-CMAKE_INSTAL.patch \
"

S = "${WORKDIR}/libime-${PV}"

FILESEXTRAPATHS =. "${FILE_DIRNAME}/libime-tools-1.1.14:"

inherit cmake pkgconfig python3native native

EXTRA_OECMAKE += " \
    -DENABLE_TEST=OFF \
"

do_unpack[opengram_lm.noexec] = "1"
do_unpack[opengram_dict.noexec] = "1"
do_unpack[table_dict.noexec] = "1"
do_unpack_extra() {
    cp ${DL_DIR}/lm_sc.arpa-20250113.tar.zst ${S}/data/
    cp ${DL_DIR}/dict-20250327.tar.zst ${S}/data/
    cp ${DL_DIR}/table-20240108.tar.zst ${S}/data/
}
addtask unpack_extra after do_unpack before do_patch

do_compile() {
    cmake --build ${B} --target libime_pinyindict
    cmake --build ${B} --target libime_tabledict
    cmake --build ${B} --target libime_slm_build_binary
    cmake --build ${B} --target libime_prediction
}

do_install() {
    install -d ${D}/${bindir}
    install -d ${D}/${libdir}
    install -m 755 bin/libime_pinyindict ${D}/${bindir}/
    install -m 755 bin/libime_pinyindict ${D}/${bindir}/LibIME::pinyindict
    install -m 755 bin/libime_tabledict ${D}/${bindir}/
    install -m 755 bin/libime_tabledict ${D}/${bindir}/LibIME::tabledict
    install -m 755 bin/libime_slm_build_binary ${D}/${bindir}/
    install -m 755 bin/libime_slm_build_binary ${D}/${bindir}/LibIME::slm_build_binary
    install -m 755 bin/libime_prediction ${D}/${bindir}/
    install -m 755 bin/libime_prediction ${D}/${bindir}/LibIME::prediction
    install -m 644 bin/libIMECore.so* ${D}/${libdir}
    install -m 644 bin/libIMEPinyin.so* ${D}/${libdir}
    install -m 644 bin/libIMETable.so* ${D}/${libdir}
}

BBCLASSEXTEND = "native nativesdk"
