package com.example.wxtest;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppConfig {
    public static String APP_PACKAGE = "com.example.wxtest";
    public static final String ZYGISK_PATH = "/data/adb/zy";

    // Root detection related constants
    public static final List<String> ROOT_PACKAGES = Arrays.asList(
            "com.noshufou.android.su",
            "com.noshufou.android.su.elite",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.yellowes.su",
            "com.koushikdutta.rommanager",
            "com.koushikdutta.rommanager.license",
            "com.dimonvideo.luckypatcher",
            "com.chelpus.lackypatch",
            "com.ramdroid.appquarantine",
            "com.ramdroid.appquarantinepro",
            "com.topjohnwu.magisk",
            "com.kingroot.kinguser",
            "com.kingo.root",
            "com.smedialink.oneclickroot",
            "com.zhiqupk.root.global",
            "com.alephzain.framaroot"
    );

    public static final List<String> ROOT_FILES = Arrays.asList(
            "/sbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/data/local/su",
            "/system/xbin/su",
            "/system/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/system/bin/.ext/.su",
            "/system/etc/.installed_su_daemon",
            "/system/etc/.has_su_daemon",
            "/system/xbin/sugote",
            "/system/xbin/sugote-mksh",
            "/system/xbin/supolicy",
            "/system/etc/init.d/99SuperSUDaemon",
            "/system/.supersu",
            "/product/bin/su",
            "/apex/com.android.runtime/bin/su",
            "/apex/com.android.art/bin/su",
            "/system_ext/bin/su",
            "/system/xbin/bstk/su",
            "/system/app/SuperUser/SuperUser.apk",
            "/system/app/Superuser.apk",
            "/system/xbin/mu_bak",
            "/odm/bin/su",
            "/vendor/bin/su",
            "/vendor/xbin/su",
            "/system/bin/.ext/su",
            "/system/usr/we-need-root/su",
            "/cache/su",
            "/data/su",
            "/dev/su",
            "/system/bin/cph_su",
            "/dev/com.koushikdutta.superuser.daemon",
            "/system/xbin/daemonsu",
            "/sbin/.mianju",
            "/sbin/nvsu",
            "/system/bin/.hid/su",
            "/system/addon.d/99-magisk.sh"
    );

    public static final List<String> BOOTLOADER_PROPS = Arrays.asList(
            "ro.boot.veritymode",
            "ro.boot.flash.locked",
            "ro.boot.ddrinfo",
            "ro.boot.bootloader",
            "ro.boot.verifiedbootstate",
            "ro.secureboot.lockstate",
            "vendor.boot.vbmeta.device_state",
            "vendor.boot.verifiedbootstate",
            "ro.boot.vbmeta.device_state",
            "ro.boot.flash.locked"
    );

    public static final List<String> MOUNT_KEYWORDS = Arrays.asList(
            "magisk", "xposed", "substrate", "frida"
    );

    public static final List<String> MAPS_KEYWORDS = Arrays.asList(
            "frida", "substrate", "xposed"
    );

    // Virtual/Emulator detection constants
    public static final int CAMERA_MINIMUM_QUANTITY_LIMIT = 1;
    public static final int SENSOR_MINIMUM_QUANTITY_LIMIT = 7;

    public static final List<String> EMULATOR_FILES = Arrays.asList(
            "/dev/socket/qemud",
            "/dev/qemu_pipe",
            "/system/lib/libc_malloc_debug_qemu.so",
            "/sys/qemu_trace",
            "/system/bin/qemu-props"
    );

    public static final List<String> EMULATOR_MOUNT_PATHS = Arrays.asList(
            "/dev/block/vda", "/dev/block/vdb", "/dev/block/vdc",
            "/dev/block/mtdblock0", "/dev/block/mtdblock1", "/dev/block/mtdblock2"
    );

    public static final List<String> QEMU_PROPS = Arrays.asList(
            "init.svc.qemud",
            "init.svc.qemu-props",
            "qemu.hw.mainkeys",
            "qemu.sf.fake_camera",
            "qemu.sf.lcd_density",
            "ro.bootloader",
            "ro.bootmode",
            "ro.hardware",
            "ro.kernel.android.qemud",
            "ro.kernel.qemu.gles",
            "ro.kernel.qemu",
            "ro.product.device",
            "ro.product.model",
            "ro.product.name",
            "ro.serialno"
    );

    // Xposed detection constants
    public static final List<String> XPOSED_PATHS = Arrays.asList(
            "/system/lib/libxposed_art.so",
            "/system/lib64/libxposed_art.so",
            "/system/framework/XposedBridge.jar",
            "/data/data/de.robv.android.xposed.installer",
            "/data/data/org.meowcat.edxposed.manager",
            "/data/data/com.solohsu.android.edxp.manager"
    );
}
