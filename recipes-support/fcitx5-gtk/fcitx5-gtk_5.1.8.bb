LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

DEPENDS = "fcitx5 gtk+ gtk+3 fcitx5-tools-native glib-2.0-native libxkbcommon"

SRC_URI = "https://download.fcitx-im.org/fcitx5/${BPN}/${BPN}-${PV}.tar.zst"
SRC_URI[sha256sum] = "30624b941effec61e45c6f3e7012ae819c9f8809e34ee8bc39eba9d237bf6b11"

inherit cmake pkgconfig gtk-immodules-cache
GTKIMMODULES_PACKAGES = "${PN}2 ${PN}3"

SRC_URI:append = "\
    file://0001-Fix-exported-CMake-interface-to-avoid-build-host-pat.patch \
"

EXTRA_OECMAKE += " \
    -DCMAKE_SYSROOT=${RECIPE_SYSROOT} \
    -DENABLE_METAINFO=OFF \
    -DENABLE_GTK4_IM_MODULE=OFF \
    -DENABLE_GIR=OFF \
"

DEBIAN_NOAUTONAME:${PN}2 = "1"
DEBIAN_NOAUTONAME:${PN}3 = "1"
PACKAGES =+ "fcitx5-gclient ${PN}2 ${PN}3"

FILES:fcitx5-gclient = "${libdir}/libFcitx5GClient.so.*"

RDEPENDS:${PN}2 = "fcitx5-gclient"
RDEPENDS:${PN}3 = "fcitx5-gclient"

ALLOW_EMPTY:${PN} = "1"
RDEPENDS:${PN} = "${PN}2 ${PN}3"

FILES:${PN}2 += "\
    ${libdir}/gtk-2.0/2.10.0/immodules/im-fcitx5.so \
"

FILES:${PN}3 += "\
    ${libdir}/gtk-3.0/3.0.0/immodules/im-fcitx5.so \
"

PACKAGE_WRITE_DEPS += "qemu-native"
