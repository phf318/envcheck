package com.example.wxtest.detect;

import android.content.Context;

import com.example.wxtest.ui.adapter.InfoItem;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseDetector {
    protected Context context;
    protected EnvironmentCallback callback;
    // 用于同步检测收集结果
    protected List<InfoItem> syncResults = new ArrayList<>();

    public interface EnvironmentCallback {
        void onAbnormalDetected(InfoItem item);
    }

    public BaseDetector(Context context, EnvironmentCallback callback) {
        this.context = context;
        this.callback = callback;
    }

    public abstract void detect();
    
    /**
     * 同步检测方法，返回检测结果列表
     */
    public List<InfoItem> detectSync() {
        syncResults.clear();
        detect();
        return new ArrayList<>(syncResults);
    }

    protected void reportAbnormal(InfoItem item) {
        // 如果有回调，就调用回调
        if (callback != null) {
            callback.onAbnormalDetected(item);
        }
        // 同时也收集到同步结果中
        syncResults.add(item);
    }
    
    // 添加 release 方法
    public void release() {
        // 基类的清理工作
        context = null;
        callback = null;
        if (syncResults != null) {
            syncResults.clear();
        }
    }
}