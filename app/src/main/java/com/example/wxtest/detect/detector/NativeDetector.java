package com.example.wxtest.detect.detector;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.wxtest.Util.NativeEngine;
import com.example.wxtest.Util.XLog;
import com.example.wxtest.detect.BaseDetector;
import com.example.wxtest.detect.DetectCallback;
import com.example.wxtest.ui.adapter.InfoItem;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class NativeDetector extends BaseDetector implements DetectCallback {
    private static final String TAG = "NativeDetector";
    private Handler mainHandler;
    private CountDownLatch detectionLatch;
    private boolean isDetectionComplete = false;
    private final Object lockObject = new Object();
    
    public NativeDetector(Context context, EnvironmentCallback callback) {
        super(context, callback);
        mainHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void detect() {
        XLog.d(TAG, "开始Native检测");
        
        try {
            // 创建计数器等待检测完成
            detectionLatch = new CountDownLatch(1);
            isDetectionComplete = false;
            
            // 启动native检测
            NativeEngine.startDetect(this);
            
            // 等待检测完成或超时（10秒）
            boolean finished = detectionLatch.await(10, TimeUnit.SECONDS);
            if (!finished) {
                XLog.w(TAG, "Native检测超时");
                InfoItem timeoutItem = new InfoItem("Native检测", "检测超时");
                timeoutItem.addDetail("状态", "检测时间超过10秒，可能存在问题");
                reportAbnormal(timeoutItem);
            }
            
        } catch (Exception e) {
            XLog.e(TAG, "Native检测出错", e);
            InfoItem errorItem = new InfoItem("Native检测", "检测失败");
            errorItem.addDetail("错误信息", e.getMessage());
            reportAbnormal(errorItem);
        } finally {
            // 停止检测
            try {
                NativeEngine.stopDetect();
            } catch (Exception e) {
                XLog.e(TAG, "停止native检测时出错", e);
            }
        }
    }

    @Override
    public Context getContext() {
        return context;
    }

    @Override
    public void onDetectWarning(String type, String level, String detail) {
        XLog.d(TAG, "收到Native检测警告: " + type + " - " + level + " - " + detail);
        
        // 在主线程处理回调
        mainHandler.post(() -> {
            InfoItem item = new InfoItem("Native检测 - " + type, getLevelDescription(level));
            item.addDetail("检测详情", detail);
            item.addDetail("风险等级", level);
            item.addDetail("检测时间", new java.util.Date().toString());
            
            reportAbnormal(item);
            
            // 检查是否为基本检测项完成的标志
            if (isBasicDetectionComplete(type)) {
                synchronized (lockObject) {
                    if (!isDetectionComplete) {
                        isDetectionComplete = true;
                        if (detectionLatch != null) {
                            XLog.d(TAG, "检测完成，释放CountDownLatch");
                            detectionLatch.countDown();
                        }
                    } else {
                        XLog.d(TAG, "检测已完成，跳过重复的countDown调用");
                    }
                }
            }
        });
    }
    
    private String getLevelDescription(String level) {
        switch (level.toUpperCase()) {
            case "HIGH":
                return "高风险环境检测";
            case "MEDIUM":
                return "中等风险环境检测";
            case "LOW":
                return "低风险环境检测";
            default:
                return "环境检测";
        }
    }
    
    /**
     * 检查是否为基本检测项完成
     */
    private boolean isBasicDetectionComplete(String type) {
        // 当收到进程检测结果时，认为所有检测完成（因为进程检测是最后执行的）
        return type.contains("checkProcess_native") || 
               type.contains("checkSelinux_native") ||
               type.contains("checkMaps_native") ||
               type.contains("checkPathExistence_native");
    }
    
    @Override
    public void release() {
        try {
            NativeEngine.stopDetect();
        } catch (Exception e) {
            XLog.e(TAG, "释放资源时出错", e);
        }
        
        // 确保检测完成（防止死锁）
        synchronized (lockObject) {
            if (!isDetectionComplete && detectionLatch != null) {
                XLog.d(TAG, "强制完成检测，释放CountDownLatch");
                isDetectionComplete = true;
                detectionLatch.countDown();
            } else {
                XLog.d(TAG, "检测已完成或CountDownLatch为空，跳过release中的countDown");
            }
        }
        
        super.release();
    }
}
