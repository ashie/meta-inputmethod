SUMMARY = "Mozc for Fcitx5"
DESCRIPTION = "An input method engine for Fcitx5, based on the Mozc engine"
HOMEPAGE = "https://github.com/fcitx-contrib/fcitx5-mozc"
BUGTRACKER = "https://github.com/fcitx-contrib/fcitx5-mozc/issues"
SECTION = "Graphics/Input Method"

# The superproject, Mozc and protobuf use BSD-3-Clause; Abseil uses Apache-2.0.
# Fcitx5 addon sources carry LGPL notices in their headers.
LICENSE = "BSD-3-Clause & Apache-2.0 & LGPL-2.0-or-later"
LIC_FILES_CHKSUM = " \
    file://LICENSE;md5=a99d0ac991a24e8bcece98a0fe5bf5bd \
    file://mozc/LICENSE;md5=6ae333b67f21a94c8683f6adf7087ce0 \
    file://abseil-cpp/LICENSE;md5=df52c6edb7adc22e533b2bacc3bd3915 \
    file://protobuf/LICENSE;md5=37b5762e07f0af8c74ce80a8bda4266b \
    file://src/unix/fcitx5/mozc_engine.cc;beginline=1;endline=18;md5=99980f16099687489191fcef62f0318b \
"

DEPENDS = "fcitx5 zlib gettext-native"

inherit cmake pkgconfig python3native

# Older branches of oe-core unpack the local and https files into WORKDIR.
UNPACKDIR ?= "${WORKDIR}"

SRC_URI = " \
    gitsm://github.com/fcitx-contrib/fcitx5-mozc.git;protocol=https;branch=master;nobranch=1 \
    https://github.com/fcitx-contrib/fcitx5-mozc/releases/download/latest/mozc_data.inc;name=mozcdata \
    file://0001-build-use-python3-instead-of-python-in-generator-scr.patch \
    file://0002-build-use-python3-instead-of-python-in-base.cmake.patch \
    file://0003-build-find-Fcitx5CompilerSettings.cmake-next-to-the-.patch \
    file://0004-build-look-for-the-Fcitx5-headers-in-the-sysroot-too.patch \
"
# Pin dictionary contents even though the upstream latest URL is mutable.
SRC_URI[mozcdata.sha256sum] = "f918272cdd0ba0d0ce850bfe18588994ea4eecf889e9ef387a48f2014c960f61"

# PR #81 head, squash-merged into master as 100409b2a5e8 with the same tree.
# nobranch=1 is needed because this commit is not an ancestor of master.
SRCREV = "fc75a1de456f718176ac9c207732f10a5d211da8"

S = "${UNPACKDIR}/git"

# Place the pre-generated dictionary where oss_data_manager.cc includes it.
do_unpack[postfuncs] += "install_mozc_data"
install_mozc_data() {
    install -m 0644 ${UNPACKDIR}/mozc_data.inc ${S}/mozc/src/data_manager/oss/mozc_data.inc
}

# Apply the upstream patch to remove unused generators and libupb linkage.
do_patch[postfuncs] += "apply_protobuf_patch"
apply_protobuf_patch() {
    patch -p1 -N -d ${S}/protobuf < ${S}/patches/protobuf.patch
}

# Build a host protoc from the same vendored sources as the target protobuf.
NATIVE_B = "${B}-native"

NATIVE_OECMAKE = " \
    -DBUILD_MOZC_ADDON=OFF \
    -Dprotobuf_BUILD_PROTOC_BINARIES=ON \
    -Dprotobuf_WITH_ZLIB=OFF \
    -DBUILD_TESTING=OFF \
    -Dprotobuf_BUILD_TESTS=OFF \
    -DCMAKE_BUILD_TYPE=Release \
    -DCMAKE_C_COMPILER=${@oecmake_map_compiler('BUILD_CC', d)[0]} \
    -DCMAKE_CXX_COMPILER=${@oecmake_map_compiler('BUILD_CXX', d)[0]} \
    -DCMAKE_C_FLAGS='${BUILD_CFLAGS} ${BUILD_CPPFLAGS}' \
    -DCMAKE_CXX_FLAGS='${BUILD_CXXFLAGS} ${BUILD_CPPFLAGS}' \
    -DCMAKE_EXE_LINKER_FLAGS='${BUILD_LDFLAGS}' \
"

do_configure:prepend() {
    mkdir -p ${NATIVE_B}
    cmake -S ${S} -B ${NATIVE_B} ${NATIVE_OECMAKE}
    cmake --build ${NATIVE_B} --target protoc ${PARALLEL_MAKE}
}

EXTRA_OECMAKE = " \
    -DBUILD_MOZC_ADDON=ON \
    -DBUILD_TESTING=OFF \
    -Dprotobuf_BUILD_TESTS=OFF \
    -Dprotobuf_WITH_ZLIB=ON \
    -Dprotobuf_BUILD_PROTOC_BINARIES=OFF \
    -DPROTOC_EXECUTABLE=${NATIVE_B}/protobuf/protoc \
"

# Ship only the addon and its data, not development files for bundled libraries.
do_install:append() {
    rm -rf ${D}${includedir}/mozc
    rm -rf ${D}${libdir}/cmake
    rm -f ${D}${libdir}/*.a
}

FILES:${PN} = " \
    ${libdir}/fcitx5/libmozc.so \
    ${datadir}/fcitx5 \
"

RDEPENDS:${PN} = "fcitx5"
