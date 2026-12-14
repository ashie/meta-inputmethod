LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

DEPENDS = "fcitx5 fcitx5-tools-native m17n-lib"
RDEPENDS:${PN} = "fcitx5 m17n-lib"

SRC_URI = "https://download.fcitx-im.org/fcitx5/${BPN}/${BPN}-${PV}.tar.zst"
SRC_URI[sha256sum] = "15d31e53d24e8d642699a2e0c7ba3915dd7345ed5c2cdbd1b61cfd25aaa68b80"

SRC_URI:append = "\
    file://0001-Add-CMAKE_SYSROOT-to-find-additional-cmake-file.patch \
    file://0002-Add-cmake-option-ENABLE_METAINFO.patch \
"

inherit cmake pkgconfig

EXTRA_OECMAKE += " \
    -DCMAKE_SYSROOT=${RECIPE_SYSROOT} \
    -DENABLE_METAINFO=OFF \
    -DENABLE_TEST=OFF \
"

FILES:${PN} += "\
    ${libdir}/fcitx5/libm17n.so \
    ${datadir}/icons \
    ${datadir}/fcitx5 \
"
