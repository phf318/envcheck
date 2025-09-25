package com.example.wxtest.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
// import com.example.wxtest.ui.fragment.FingerprintFragment;
import com.example.wxtest.ui.fragment.EnvironmentFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {
    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // 每次需要时创建新的 Fragment 实例
        // return position == 0 ? new FingerprintFragment() : new EnvironmentFragment();
        return new EnvironmentFragment(); // 暂时只返回 EnvironmentFragment
    }

    @Override
    public int getItemCount() {
        // return 2; // 暂时只显示一个 Fragment
        return 1; // 暂时只显示 EnvironmentFragment
    }
}