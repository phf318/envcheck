package com.example.wxtest.ui;


import android.os.Build;
import android.view.View;

import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;

import androidx.viewpager2.widget.ViewPager2;
import androidx.fragment.app.FragmentActivity;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.example.wxtest.R;
import com.example.wxtest.ui.adapter.ViewPagerAdapter;

public class MainUI {
    private final FragmentActivity activity;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private ViewPagerAdapter pagerAdapter;

    public MainUI(FragmentActivity activity) {
        this.activity = activity;

        initUI();
        setupStatusBar();
    }

    public void init() {
        // 这个方法保持向后兼容，但实际工作已在构造函数中完成
    }

    private void initUI() {
        // 注意：不再设置布局，因为这应该在Activity中完成
        // 设置 Toolbar
        // ImageButton menuButton = activity.findViewById(R.id.menuButton);
        // menuButton.setOnClickListener(v -> showBottomSheetMenu());

        // 初始化视图
        viewPager = activity.findViewById(R.id.viewPager);
        tabLayout = activity.findViewById(R.id.tabLayout);

        // 设置适配器
        pagerAdapter = new ViewPagerAdapter(activity);
        viewPager.setAdapter(pagerAdapter);

        // 设置离屏页面限制
        viewPager.setOffscreenPageLimit(1);

        // 添加页面切换监听
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                // 在这里处理页面切换事件
            }
        });

        // 设置TabLayout和ViewPager2关联
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // 目前只有一个页面：环境检测
            String[] titles = new String[]{"环境检测"};
            tab.setText(titles[position]);
        }).attach();
    }

    private void setupStatusBar() {
        // 设置状态栏透明
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = activity.getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(activity.getResources().getColor(R.color.primary_color));

            // 设置状态栏文字颜色
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decorView = window.getDecorView();
                decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
    }


}