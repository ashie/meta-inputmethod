LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

DEPENDS = "fcitx5 fcitx5-tools-native libchewing"
RDEPENDS:${PN} = "fcitx5 libchewing"

SRC_URI = "https://download.fcitx-im.org/fcitx5/${BPN}/${BPN}-${PV}.tar.zst"
SRC_URI[sha256sum] = "83c48a8625d281a906f4b449582e354ce189205f0eee41a4bbca872c0af8e8da"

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
    ${libdir}/fcitx5/libchewing.so \
    ${datadir}/icons \
    ${datadir}/fcitx5 \
"
