package com.example.wxtest;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Toast;
import com.example.wxtest.ui.MainUI;

public class MainActivity extends AppCompatActivity {

    // 确保 NativeEngine 的静态代码块被执行
    static {
        try {
            // 触发 NativeEngine 类的加载，从而执行其静态代码块加载库
            Class.forName("com.example.wxtest.Util.NativeEngine");
        } catch (ClassNotFoundException e) {
            android.util.Log.e("MainActivity", "无法找到 NativeEngine 类", e);
        }
    }

    // 声明一个 native 方法
    public native String stringFromJNI();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化主界面UI
        MainUI mainUI = new MainUI(this);
        // 注意：MainUI的构造函数已经调用了init()，所以这里不需要再次调用

        // 测试 native 库加载
        testNativeLibrary();
    }

    private void testNativeLibrary() {
        try {
            String result = stringFromJNI();
            if (result != null) {
                Toast.makeText(this, "Native 库加载成功: " + result, Toast.LENGTH_SHORT).show();
                android.util.Log.i("MainActivity", "✓ Native 库加载成功: " + result);
            } else {
                Toast.makeText(this, "Native 检测失败：返回结果为空", Toast.LENGTH_SHORT).show();
                android.util.Log.e("MainActivity", "✗ Native 检测失败：返回结果为空");
            }
        } catch (UnsatisfiedLinkError e) {
            String error = "无法加载 native 库: " + e.getMessage();
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            android.util.Log.e("MainActivity", "✗ " + error);
            e.printStackTrace();
        } catch (Exception e) {
            String error = "发生未知错误: " + e.getMessage();
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            android.util.Log.e("MainActivity", "✗ " + error);
            e.printStackTrace();
        }
    }
}