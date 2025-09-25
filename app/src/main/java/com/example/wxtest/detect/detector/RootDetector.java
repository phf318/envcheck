package com.example.wxtest.detect.detector;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import com.example.wxtest.AppConfig;
import com.example.wxtest.detect.BaseDetector;
import com.example.wxtest.Util.XCommandUtil;
import com.example.wxtest.Util.XFile;
import com.example.wxtest.Util.XLog;
import com.example.wxtest.ui.adapter.InfoItem;
import com.example.wxtest.Util.WarningBuilder;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class RootDetector extends BaseDetector {
    private Method getPropMethod;
    private String TAG = "RootDetector";
    public RootDetector(Context context, EnvironmentCallback callback) {
        super(context, callback);
        initSystemProperties();

    }
    private void initSystemProperties() {
        try {
            Class<?> cls = Class.forName("android.os.SystemProperties");
            getPropMethod = cls.getMethod("get", String.class);
        } catch (Exception e) {
            XLog.e("BootloaderDetector", "反射获取SystemProperties失败", e);
            getPropMethod = null;
        }
    }
    @Override
    public void detect() {
        checkRootPackages();
        checkRootPath();
        checkRootFiles();
        checkUnLock();
        checkMountFile();
        checkMapsFile();
        
    }

    /**
     * 通用的检查和报告方法
     * @param checkName 检查名称
     * @param items 要检查的项目列表
     * @param checker 检查逻辑的函数接口
     * @param level 风险级别
     * @param <T> 检查项目的类型
     */
    private <T> void checkAndReport(String checkName, List<T> items, ItemChecker<T> checker, String level) {
        try {
            List<String> foundItems = new ArrayList<>();
            
            for (T item : items) {
                String result = checker.check(item);
                if (result != null) {
                    foundItems.add(result);
                }
            }
            
            if (!foundItems.isEmpty()) {
                reportFoundItems(checkName, foundItems, level);
            }
        } catch (Exception e) {
            XLog.e(TAG, "检查失败: " + checkName, e);
        }
    }

    /**
     * 扫描文件内容并检查关键词
     * @param checkName 检查名称
     * @param filePath 文件路径
     * @param keywords 关键词列表
     * @param level 风险级别
     */
    private void scanFileContent(String checkName, String filePath, List<String> keywords, String level) {
        try {
            String fileContent = XFile.readFile(filePath);
            if (fileContent != null) {
                List<String> foundItems = new ArrayList<>();
                
                for (String line : fileContent.split("\n")) {
                    String lowerLine = line.toLowerCase();
                    for (String keyword : keywords) {
                        if (lowerLine.contains(keyword)) {
                            foundItems.add("[" + keyword + "]: " + line);
                        }
                    }
                }
                
                if (!foundItems.isEmpty()) {
                    reportFoundItems(checkName, foundItems, level);
                }
            }
        } catch (Exception e) {
            XLog.e(TAG, "扫描文件失败: " + checkName, e);
        }
    }

    /**
     * 报告发现的异常项目
     * @param checkName 检查名称
     * @param foundItems 发现的项目列表
     * @param level 风险级别
     */
    private void reportFoundItems(String checkName, List<String> foundItems, String level) {
        StringBuilder details = new StringBuilder();
        for (String item : foundItems) {
            details.append(item).append("\n");
        }
        
        InfoItem warning = new WarningBuilder(checkName, null)
                .addDetail("check", details.toString().trim())
                .addDetail("level", level)
                .build();
        
        reportAbnormal(warning);
    }

    /**
     * 检查项目的函数接口
     * @param <T> 检查项目的类型
     */
    private interface ItemChecker<T> {
        /**
         * 检查单个项目
         * @param item 要检查的项目
         * @return 如果发现异常返回描述信息，否则返回null
         */
        String check(T item);
    }

    /**
     * 检查Root相关应用包名
     * 遍历预定义的包名列表，检查是否有已安装的Root应用
     */
    private void checkRootPackages() {
        PackageManager pm = context.getPackageManager();
        
        checkAndReport("checkRootApp", AppConfig.ROOT_PACKAGES, packageName -> {
            try {
                pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
                return packageName; // 包存在，返回包名
            } catch (PackageManager.NameNotFoundException e) {
                return null; // 包不存在，返回null
            }
        }, "low");
    }
    /**
     * 检查Root相关文件
     * 遍历预定义的文件路径列表，检查是否存在Root相关文件
     */
    private void checkRootFiles() {
        checkAndReport("checkRootFile", AppConfig.ROOT_FILES, path -> {
            File file = new File(path);
            return file.exists() ? path : null;
        }, "medium");
    }
    /**
     * 检查PATH环境变量中是否包含su
     */
    private void checkRootPath() {
        String path = System.getenv("PATH");
        if (path != null) {
            String[] pathDirs = path.split(":");
            List<String> pathList = new ArrayList<>();
            for (String dir : pathDirs) {
                pathList.add(dir);
            }
            
            checkAndReport("checkRootPath", pathList, dir -> {
                File suFile = new File(dir, "su");
                return suFile.exists() ? suFile.getAbsolutePath() : null;
            }, "medium");
        }
    }
    

    /**
     * 使用反射的方法获取系统属性
     * @param prop
     * @return
     */
    private String getProperty(String prop) {
        // 先尝试使用反射方式
        if (getPropMethod != null) {
            try {
                Object value = getPropMethod.invoke(null, prop);
                if (value != null) {
                    return value.toString();
                }
            } catch (Exception e) {
                XLog.e(TAG, "反射获取属性失败: " + prop, e);
            }
        }

        // 反射失败则使用命令行方式
        XCommandUtil.CommandResult result = XCommandUtil.execute("getprop " + prop);
        if (result.isSuccess()) {
            return result.getSuccessMsg().trim();
        }
        return "";
    }

    /**
     * 检测设备是否解锁
     */
    private void checkUnLock() {
        try {
            List<String> abnormalProps = new ArrayList<>();

            // 检查预定义的bootloader属性
            for (String prop : AppConfig.BOOTLOADER_PROPS) {
                String value = getProperty(prop).toLowerCase();
                if (value.contains("orange") || value.contains("unlocked")) {
                    abnormalProps.add(prop + ": " + value);
                }
            }

            // 检查oem unlock属性
            String oemUnlockAllowed = getProperty("sys.oem_unlock_allowed");
            if ("1".equals(oemUnlockAllowed)) {
                abnormalProps.add("sys.oem_unlock_allowed: " + oemUnlockAllowed);
            }

            // 统一报告所有发现的解锁相关属性
            if (!abnormalProps.isEmpty()) {
                reportFoundItems("checkUnLock", abnormalProps, "medium");
            }
        } catch (Exception e) {
            XLog.e(TAG, "checkUnLock失败", e);
        }
    }
    private void checkMountFile() {
        scanFileContent("checkMountFile", "/proc/mounts", AppConfig.MOUNT_KEYWORDS, "medium");
    }

    private void checkMapsFile() {
        scanFileContent("checkMapsFile", "/proc/self/maps", AppConfig.MAPS_KEYWORDS, "high");
    }

    
}
    