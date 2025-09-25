package com.example.wxtest.detect.detector;

import android.content.Context;
import android.os.Debug;

import com.example.wxtest.AppConfig;
import com.example.wxtest.detect.BaseDetector;
import com.example.wxtest.Util.WarningBuilder;
import com.example.wxtest.Util.XFile;
import com.example.wxtest.Util.XLog;
import com.example.wxtest.ui.adapter.InfoItem;

import java.util.ArrayList;
import java.util.List;

public class MiscDetector extends BaseDetector {
    private static final String TAG = "MiscDetector";

    public MiscDetector(Context context, EnvironmentCallback callback) {
        super(context, callback);
    }

    @Override
    public void detect() {
        isDebuggerConnected();
        checkEmulator();
    }


    /**
     * 检测是否连接了调试器
     */
    private void isDebuggerConnected() {
        boolean result = Debug.isDebuggerConnected();
        if (result) {
            InfoItem warning = new WarningBuilder("checkDebuggerConnected", null)
                    .addDetail("check", String.valueOf(true))
                    .addDetail("level", "high")
                    .build();
            reportAbnormal(warning);
        }
    }

    /**
     * 检查模拟器特征
     */
    private void checkEmulator() {
        try {
            List<String> abnormalDetails = new ArrayList<>();

            // 检查CPU架构
            String arch = System.getProperty("os.arch");
            if (arch != null && (arch.contains("x86_64") || arch.contains("x86"))) {
                abnormalDetails.add(arch);
            }

            // 检查特征文件
            List<String> foundFiles = new ArrayList<>();
            for (String path : AppConfig.EMULATOR_FILES) {
                if (XFile.exists(path)) {
                    foundFiles.add(path);
                }
            }

            // 如果特征文件数量大于2个，添加到异常列表
            if (foundFiles.size() > 2) {
                abnormalDetails.addAll(foundFiles);
            }

            if (!abnormalDetails.isEmpty()) {
                StringBuilder details = new StringBuilder();
                for (String detail : abnormalDetails) {
                    details.append(detail).append("\n");
                }

                InfoItem warning = new WarningBuilder("checkEmulator", null)
                        .addDetail("check", details.toString().trim())
                        .addDetail("level", "high")
                        .build();

                reportAbnormal(warning);
                XLog.d(TAG, "检测到模拟器特征: " + details);
            }
        } catch (Exception e) {
            XLog.e(TAG, "检查模拟器状态失败", e);
        }
    }
}
