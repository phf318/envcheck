package com.example.wxtest.ui.fragment;

import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wxtest.detect.EnvironmentDetector;
import com.example.wxtest.R;
import com.example.wxtest.Util.XLog;
import com.example.wxtest.ui.adapter.InfoAdapter;
import com.example.wxtest.ui.adapter.InfoItem;

import java.util.List;

public class EnvironmentFragment extends Fragment {
    private RecyclerView recyclerView;
    private InfoAdapter adapter;
    private TextView loadingText;
    private EnvironmentDetector detector;
    private String TAG = "EnvironmentFragment";
    private boolean isDetectionRunning = false;
    private Handler loadingHandler;
    private int dotCount = 0;
    private static final int UPDATE_LOADING_TEXT = 1;

    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        detector = EnvironmentDetector.getInstance(requireContext());
        loadingHandler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(@NonNull Message msg) {
                if (msg.what == UPDATE_LOADING_TEXT && loadingText != null) {
                    updateLoadingText();
                    sendEmptyMessageDelayed(UPDATE_LOADING_TEXT, 500); // 每500ms更新一次
                }
            }
        };
    }
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_environment, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        loadingText = view.findViewById(R.id.loadingText);
        return view;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initRecyclerView();
    }

    private void startDetection() {
        if (isDetectionRunning) return; // 防止重复启动
        
        isDetectionRunning = true;
        XLog.d(TAG, "开始环境检测");
        
        // 在后台线程执行检测
        new Thread(() -> {
            try {
                // 执行一轮完整检测
                List<InfoItem> results = detector.runDetection();
                
                // 在主线程更新UI
                requireActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    
                    // 添加所有检测结果到列表
                    for (InfoItem item : results) {
                        adapter.addItem(item);
                    }
                    
                    // 隐藏加载状态
                    showLoading(false);
                    XLog.d(TAG, "检测完成，显示了 " + results.size() + " 个结果");
                });
                
            } catch (Exception e) {
                XLog.e(TAG, "检测过程出错", e);
                requireActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    
                    // 显示错误信息
                    InfoItem errorItem = new InfoItem("检测失败", "环境检测过程中发生错误");
                    errorItem.addDetail("错误信息", e.getMessage());
                    adapter.addItem(errorItem);
                    showLoading(false);
                });
            } finally {
                isDetectionRunning = false;
            }
        }).start();
    }


    private void initRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        adapter = new InfoAdapter(true);
        recyclerView.setAdapter(adapter);

        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                outRect.bottom = 8;
            }
        });
    }


    @Override
    public void onResume() {
        super.onResume();
        if (!isDetectionRunning) {
            showLoading(true);
            startDetection();
       
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // 取消加载动画相关的消息
        if (loadingHandler != null) {
            loadingHandler.removeMessages(UPDATE_LOADING_TEXT);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // 清理Handler资源
        if (loadingHandler != null) {
            loadingHandler.removeCallbacksAndMessages(null);
            loadingHandler = null;
        }
        
        showLoading(false);

        // 清理RecyclerView资源
        if (recyclerView != null) {
            recyclerView.setAdapter(null);
        }
        adapter = null;
    }
   
    private void updateLoadingText() {
        if (!isAdded() || loadingText == null) return;

        dotCount = (dotCount + 1) % 4;
        SpannableStringBuilder builder = new SpannableStringBuilder();
        builder.append("check env ing");

        for (int i = 0; i < dotCount; i++) {
            SpannableString dot = new SpannableString(" .");
            dot.setSpan(new ForegroundColorSpan(Color.parseColor("#2196F3")),
                    0, dot.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.append(dot);
        }

        loadingText.setText(builder);
    }
    private void showLoading(boolean show) {
        if (loadingText != null) {
            loadingText.setVisibility(show ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);

            if (show) {
                dotCount = 0;
                loadingHandler.sendEmptyMessage(UPDATE_LOADING_TEXT);
            } else {
                loadingHandler.removeMessages(UPDATE_LOADING_TEXT);
            }
        }
    }

}