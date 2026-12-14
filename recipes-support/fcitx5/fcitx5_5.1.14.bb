LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

SRC_URI = "https://download.fcitx-im.org/fcitx5/fcitx5/fcitx5-${PV}_dict.tar.zst"
SRC_URI[sha256sum] = "735af197545019c0a04ccd968b20bb0b67cc18bb32f04d1765dfb94c494a23a1"

SRC_URI:append = "\
    file://0001-Add-an-option-to-disable-IBus-frontend.patch \
    file://0002-Add-an-option-to-disable-AppStream-metainfo.patch \
    file://0003-Select-std-format-or-fmtlib-based-on-the-build-confi.patch \
    file://0004-Export-include-directories-relative-to-the-install-p.patch \
    file://0005-Resolve-module-include-directories-against-the-consu.patch \
"

S = "${WORKDIR}/${BPN}-${PV}"

DEPENDS = " \
    ninja-native extra-cmake-modules virtual/egl expat dbus \
    libxcb xcb-util xcb-util-keysyms xcb-util-wm xcb-imdkit libxkbcommon libxkbfile \
    wayland wayland-native wayland-protocols iso-codes cairo \
    gdk-pixbuf pango enchant2 json-c fcitx5-tools-native xkeyboard-config \
    zlib util-linux-libuuid \
    ${@bb.utils.contains("DISTRO_FEATURES", "systemd", "systemd", "libuv", d)} \
"

inherit cmake pkgconfig gettext

# Testing addons provide TestFrontend/TestIM required by m17n/chinese-addons.
# Explicit ISO codes paths prevent sysroot paths from leaking into config.h.
EXTRA_OECMAKE = "\
    -DENABLE_TEST=OFF \
    -DENABLE_TESTING_ADDONS=ON \
    -DENABLE_IBUS=OFF \
    -DENABLE_METAINFO=OFF \
    -DENABLE_X11=${@bb.utils.contains("DISTRO_FEATURES", "x11", "ON", "OFF", d)} \
    -DENABLE_WAYLAND=${@bb.utils.contains("DISTRO_FEATURES", "wayland", "ON", "OFF", d)} \
    -DEVENT_LOOP_BACKEND=${@bb.utils.contains("DISTRO_FEATURES", "systemd", "systemd", "libuv", d)} \
    -DISOCODES_ISO639_JSON=${datadir}/iso-codes/json/iso_639-3.json \
    -DISOCODES_ISO3166_JSON=${datadir}/iso-codes/json/iso_3166-1.json \
    -DENABLE_ENCHANT=ON \
    -DBUILD_SPELL_DICT=ON \
    -DENABLE_EMOJI=ON \
    -DENABLE_LIBUUID=ON \
"

FILES:${PN} += " \
   ${datadir}/icons/hicolor/128x128/apps/*.png \
   ${datadir}/icons/hicolor/16x16/apps/*.png \
   ${datadir}/icons/hicolor/22x22/apps/*.png \
   ${datadir}/icons/hicolor/24x24/apps/*.png \
   ${datadir}/icons/hicolor/32x32/apps/*.png \
   ${datadir}/icons/hicolor/48x48/apps/*.png \
   ${datadir}/icons/hicolor/scalable/apps/*.svg \
   ${datadir}/dbus-1/services/org.fcitx.Fcitx5.service \
"

FILES:${PN}-dev += "${libdir}/cmake"
