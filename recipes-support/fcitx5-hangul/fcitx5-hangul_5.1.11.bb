LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

DEPENDS = "fcitx5 fcitx5-tools-native libhangul"
RDEPENDS:${PN} = "fcitx5 libhangul"

SRC_URI = "https://download.fcitx-im.org/fcitx5/${BPN}/${BPN}-${PV}.tar.zst"
SRC_URI[sha256sum] = "94f5f9b4d69aed88c735ca27e60d63c63b65679824d011a0559da8e95f329b8c"

SRC_URI:append = "\
    file://0001-Add-CMAKE_SYSROOT-to-find-additional-cmake-file.patch \
    file://0002-Add-cmake-option-ENABLE_METAINFO.patch \
"

inherit cmake pkgconfig

EXTRA_OECMAKE += " \
    -DCMAKE_SYSROOT=${RECIPE_SYSROOT} \
    -DENABLE_METAINFO=OFF \
"

FILES:${PN} += "\
    ${libdir}/fcitx5/libhangul.so \
    ${datadir}/icons \
    ${datadir}/fcitx5 \
"
