LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

DEPENDS = "fcitx5 gtk+ gtk+3 fcitx5-tools-native glib-2.0-native"

SRC_URI = "https://download.fcitx-im.org/fcitx5/${BPN}/${BPN}-${PV}.tar.xz"
SRC_URI[sha256sum] = "bb64a6b39c4e1bd3ba1c7b0d0ff53bce434786fe484e7908ed62593896e73d75"

inherit cmake pkgconfig gtk-immodules-cache
GTKIMMODULES_PACKAGES = "${PN}2 ${PN}3"

SRC_URI:append = "\
    file://0001-Enable-to-build-against-older-GLib-2.60.patch \
    file://0002-Fix-compile-add-missing-include-7.patch \
    file://0003-Remove-unused-header.patch \
    file://0004-Add-include-limits.patch \
    file://0005-Fix-exported-CMake-interface-to-avoid-build-host-pat.patch \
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
