package com.example.wxtest.Util;

import android.os.Build;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

public class MiscUtil {
    private static final String TAG = "MiscUtil";
    
    // 常用系统属性列表
    private static final List<String> IMPORTANT_PROPERTIES = Arrays.asList(
            "ro.product.model",
            "ro.product.brand", 
            "ro.product.name",
            "ro.product.device",
            "ro.product.manufacturer",
            "ro.hardware",
            "ro.build.version.release",
            "ro.build.version.sdk",
            "ro.build.fingerprint",
            "ro.build.display.id",
            "ro.build.type",
            "ro.debuggable",
            "ro.secure",
            "ro.boot.veritymode",
            "ro.boot.flash.locked",
            "sys.oem_unlock_allowed",
            "sys.usb.state",
            "ro.bootloader",
            "ro.serialno"
    );
    
    public static String getSystemProperty(String prop) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // 使用反射获取 SystemProperties
                Class<?> systemProperties = Class.forName("android.os.SystemProperties");
                Method getMethod = systemProperties.getMethod("get", String.class);
                Object value = getMethod.invoke(null, prop);
                return value != null ? value.toString() : "";
            } else {
                // Android P 以下版本直接使用 SystemProperties
                Class<?> systemProperties = Class.forName("android.os.SystemProperties");
                Method getMethod = systemProperties.getMethod("get", String.class);
                Object value = getMethod.invoke(null, prop);
                return value != null ? value.toString() : "";
            }
        } catch (Exception e) {
            XLog.e("MiscUtil", "Failed to get property " + prop + ": " + e.getMessage());
            return "";
        }
    }
    
    /**
     * 获取完整的系统信息并以字符串形式返回
     * @return 格式化的系统信息字符串
     */
    public static String getCompleteSystemInfoString() {
        StringBuilder sb = new StringBuilder();
        
        try {
            XLog.i(TAG, "开始收集系统信息...");
            
            // 添加Build信息
            sb.append("=== Java Build 信息 ===\n");
            sb.append("BRAND: ").append(Build.BRAND).append("\n");
            sb.append("MODEL: ").append(Build.MODEL).append("\n");
            sb.append("DEVICE: ").append(Build.DEVICE).append("\n");
            sb.append("MANUFACTURER: ").append(Build.MANUFACTURER).append("\n");
            sb.append("HARDWARE: ").append(Build.HARDWARE).append("\n");
            sb.append("FINGERPRINT: ").append(Build.FINGERPRINT).append("\n");
            sb.append("VERSION.RELEASE: ").append(Build.VERSION.RELEASE).append("\n");
            sb.append("VERSION.SDK_INT: ").append(Build.VERSION.SDK_INT).append("\n");
            
            // 添加系统属性信息
            sb.append("\n=== 系统属性信息 ===\n");
            int validCount = 0;
            for (String prop : IMPORTANT_PROPERTIES) {
                String value = getSystemProperty(prop);
                if (value != null && !value.isEmpty()) {
                    sb.append(prop).append(": ").append(value).append("\n");
                    validCount++;
                }
            }
            
            sb.append("\n=== 统计信息 ===\n");
            sb.append("有效属性数量: ").append(validCount).append("\n");
            sb.append("检查属性总数: ").append(IMPORTANT_PROPERTIES.size()).append("\n");
            
            XLog.i(TAG, String.format("系统信息收集完成，共获取%d个有效属性", validCount));
            
        } catch (Exception e) {
            XLog.e(TAG, "获取系统信息失败: " + e.getMessage(), e);
            sb.append("获取系统信息时发生错误: ").append(e.getMessage());
        }
        
        return sb.toString();
    }
}
