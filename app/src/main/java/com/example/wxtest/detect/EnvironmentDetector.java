package com.example.wxtest.detect;

import android.content.Context;

import com.example.wxtest.detect.detector.MiscDetector;
import com.example.wxtest.detect.detector.RootDetector;
import com.example.wxtest.detect.detector.NativeDetector;
import com.example.wxtest.Util.XLog;
import com.example.wxtest.Util.MiscUtil;
import com.example.wxtest.ui.adapter.InfoItem;

import java.util.ArrayList;
import java.util.List;

public class EnvironmentDetector {
    private static final String TAG = "EnvironmentDetector";
    private static EnvironmentDetector instance;
    private final Context context;

    private EnvironmentDetector(Context context) {
        this.context = context.getApplicationContext();
    }

    public static synchronized EnvironmentDetector getInstance(Context context) {
        if (instance == null) {
            instance = new EnvironmentDetector(context);
        }
        return instance;
    }

    /**
     * 执行一轮完整检测，返回所有检测结果
     */
    public List<InfoItem> runDetection() {
        List<InfoItem> results = new ArrayList<>();
        XLog.d(TAG, "开始执行检测");
        
        try {
            // 1. 收集系统信息
            XLog.d(TAG, "收集系统信息");
            String systemInfoString = MiscUtil.getCompleteSystemInfoString();
            InfoItem systemInfoItem = new InfoItem("设备系统信息", "当前设备的完整系统属性");
            systemInfoItem.addDetail("系统信息", systemInfoString);
            results.add(systemInfoItem);
            
            // 2. 执行各种安全检测
            results.addAll(runSecurityDetection());
            
        } catch (Exception e) {
            XLog.e(TAG, "检测过程出错", e);
            InfoItem errorItem = new InfoItem("检测失败", "检测过程中发生错误");
            errorItem.addDetail("错误信息", e.getMessage());
            results.add(errorItem);
        }
        
        XLog.d(TAG, "检测完成，共发现 " + results.size() + " 项");
        return results;
    }
    
    /**
     * 执行安全检测
     */
    private List<InfoItem> runSecurityDetection() {
        List<InfoItem> securityResults = new ArrayList<>();
        
        try {
            // Root检测
            XLog.d(TAG, "执行Root检测");
            RootDetector rootDetector = new RootDetector(context, null);
            List<InfoItem> rootResults = rootDetector.detectSync();
            securityResults.addAll(rootResults);
            rootDetector.release();
            
            // Native检测
            XLog.d(TAG, "执行Native检测");
            NativeDetector nativeDetector = new NativeDetector(context, null);
            List<InfoItem> nativeResults = nativeDetector.detectSync();
            securityResults.addAll(nativeResults);
            nativeDetector.release();
            
            // 其他安全检测
            XLog.d(TAG, "执行其他安全检测");
            MiscDetector miscDetector = new MiscDetector(context, null);
            List<InfoItem> miscResults = miscDetector.detectSync();
            securityResults.addAll(miscResults);
            miscDetector.release();
            
        } catch (Exception e) {
            XLog.e(TAG, "安全检测失败", e);
            InfoItem errorItem = new InfoItem("安全检测失败", "部分安全检测无法完成");
            errorItem.addDetail("错误", e.getMessage());
            securityResults.add(errorItem);
        }
        
        return securityResults;
    }
}