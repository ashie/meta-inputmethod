LICENSE = "LGPL-2.1-or-later"
LIC_FILES_CHKSUM = "file://LICENSES/LGPL-2.1-or-later.txt;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

SRC_URI = "https://download.fcitx-im.org/fcitx5/fcitx5/fcitx5-${PV}_dict.tar.zst"
SRC_URI[sha256sum] = "735af197545019c0a04ccd968b20bb0b67cc18bb32f04d1765dfb94c494a23a1"

SRC_URI:append = "\
    file://0003-Select-std-format-or-fmtlib-based-on-the-build-confi.patch \
    file://0004-Export-include-directories-relative-to-the-install-p.patch \
    file://0005-Resolve-module-include-directories-against-the-consu.patch \
"
FILESEXTRAPATHS:prepend := "${FILE_DIRNAME}/../fcitx5/fcitx5:"

S = "${WORKDIR}/fcitx5-${PV}"

# fmt is the fallback for host compilers without std::format.
DEPENDS = "extra-cmake-modules gettext fmt"

inherit cmake pkgconfig gettext native

OECMAKE_GENERATOR = "Unix Makefiles"

# Native sysroot lacks libc headers; use host headers for DL/Intl/pthread checks.
EXTRA_OECMAKE = " \
    -DENABLE_TEST=OFF \
    -DENABLE_TESTING_ADDONS=OFF \
    -DENABLE_COVERAGE=OFF \
    -DEVENT_LOOP_BACKEND=none \
    -DENABLE_X11=OFF \
    -DENABLE_WAYLAND=OFF \
    -DENABLE_DBUS=OFF \
    -DENABLE_KEYBOARD=OFF \
    -DENABLE_XDGAUTOSTART=OFF \
    -DENABLE_EMOJI=OFF \
    -DENABLE_LIBUUID=OFF \
    -DENABLE_ENCHANT=OFF \
    -DBUILD_SPELL_DICT=ON \
    -DDL_INCLUDE_DIR=/usr/include \
    -DLibIntl_INCLUDE_DIR=/usr/include \
    -DPTHREAD_INCLUDE_DIR=/usr/include \
"

LDFLAGS:append = " -Wl,--no-as-needed -ldl "

do_compile() {
    cmake --build ${B} --target Fcitx5Utils
    cmake --build ${B} --target Fcitx5Config
    cmake --build ${B} --target comp-spell-dict
}

# The target build invokes the literal command name Fcitx5::comp-spell-dict.
do_install() {
    DESTDIR=${D} make install -C src/lib/fcitx-utils
    DESTDIR=${D} make install -C src/lib/fcitx-config
    install -d ${D}/${bindir}
    install -m 755 ${B}/bin/comp-spell-dict ${D}/${bindir}/Fcitx5::comp-spell-dict
}

BBCLASSEXTEND = "native nativesdk"
