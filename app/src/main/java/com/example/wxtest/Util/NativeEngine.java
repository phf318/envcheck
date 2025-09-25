package com.example.wxtest.Util;

import com.example.wxtest.detect.DetectCallback;

public class NativeEngine {

    private static final String TAG = "NativeEngine";

    static {
        try {
            System.loadLibrary("envcheck");
            android.util.Log.i(TAG, "Native库加载成功");
        } catch (UnsatisfiedLinkError e) {
            android.util.Log.e(TAG, "Native库加载失败: " + e.getMessage());
            android.util.Log.e(TAG, "错误堆栈:", e);
            throw e; // 重新抛出异常，让应用知道库加载失败
        } catch (Exception e) {
            android.util.Log.e(TAG, "加载库时发生未知错误: " + e.getMessage());
            android.util.Log.e(TAG, "错误堆栈:", e);
            throw e;
        }
    }

    // 声明本地方法
    public static native String popen(String command);
    
    public native int open(String path, int flags);
    public static native void startDetect(DetectCallback callback);
    public static native void stopDetect();  
}
