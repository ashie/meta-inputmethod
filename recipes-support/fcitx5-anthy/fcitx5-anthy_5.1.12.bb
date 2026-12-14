LICENSE = "GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/GPL-2.0-or-later.txt;md5=fed54355545ffd980b814dab4a3b312c"

DEPENDS = "fcitx5 anthy fcitx5-tools-native"
RDEPENDS:${PN} = "fcitx5 libanthy0 anthy"

SRC_URI = "https://download.fcitx-im.org/fcitx5/${BPN}/${BPN}-${PV}.tar.zst"
SRC_URI[sha256sum] = "0aa7e6dfdf9594dcd4c85aa5e82b64ab39ea5c0aa53d576c4e2f5010b907af8f"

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
    ${libdir}/fcitx5/libanthy.so \
    ${datadir}/icons \
    ${datadir}/fcitx5 \
"
