package com.example.myapplication.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.core.widget.NestedScrollView;
import com.example.myapplication.R;
import com.example.myapplication.adapter.HorizontalCardAdapter;
import com.example.myapplication.adapter.ImageBannerAdapter;
import com.example.myapplication.adapter.OneColumnBannerAdapter;
import com.example.myapplication.adapter.TwoColumnAdapter;
import com.example.myapplication.models.MusicHomePageResponse;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicHomeViewModel;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;
import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private static final String TAG = "HomeActivity";
    private Banner<MusicInfo, ImageBannerAdapter> topBanner;
    private Banner<MusicInfo, HorizontalCardAdapter> horizontalCardBanner;
    private Banner<MusicInfo, OneColumnBannerAdapter> oneColumnBanner;
    private TwoColumnAdapter twoColumnAdapter;
    private RecyclerView twoColumnsRecyclerView;
    private MusicHomeViewModel musicHomeViewModel;
    private SwipeRefreshLayout swipeRefreshLayout;
    private NestedScrollView nestedScrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        // 初始化 SwipeRefreshLayout
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        // 初始化 NestedScrollView
        nestedScrollView = findViewById(R.id.nestedScrollView);
        // 初始化三个 Banner
        topBanner = findViewById(R.id.banner);
        horizontalCardBanner = findViewById(R.id.horizontal_card_banner);
        oneColumnBanner = findViewById(R.id.one_column_banner);
        twoColumnsRecyclerView = findViewById(R.id.two_columns_recyclerView);

        musicHomeViewModel = new ViewModelProvider(this).get(MusicHomeViewModel.class);

        // 设置刷新监听器
        swipeRefreshLayout.setOnRefreshListener(() -> {
            // 重置页码并发起新请求
            musicHomeViewModel.fetchMusicHomePage(1, 5);
        });

        // 发起请求
        musicHomeViewModel.fetchMusicHomePage(1, 5);

        // 监听数据变化
        musicHomeViewModel.getMusicHomePageResponseLiveData().observe(this, new Observer<MusicHomePageResponse>() {
            @Override
            public void onChanged(MusicHomePageResponse musicHomePageResponse) {
                if (musicHomePageResponse != null) {
                    // 设置四个 Banner 的数据
                    setupTopBanner();
                    setupHorizontalCardBanner();
                    setupOneColumnBanner();
                    setupTwoColumnsRecyclerView();
                    // 停止刷新动画
                    swipeRefreshLayout.setRefreshing(false);
                } else {
                    Toast.makeText(HomeActivity.this, "获取数据失败", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 监听是否为最后一页
        musicHomeViewModel.getIsLastPageLiveData().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLastPage) {
                // 添加滚动监听，实现加载更多
                nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
                    @Override
                    public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                        if (scrollY == (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight()) && scrollY > oldScrollY && !isLastPage) {
                            // 加载下一页数据
                            int nextPage = musicHomeViewModel.getCurrentPage() + 1;
                            Log.d(TAG, "加载更多，加载第 " + nextPage + " 页数据");
                            musicHomeViewModel.fetchMusicHomePage(nextPage, 5);
                        }
                    }
                });
            }
        });



        /************************************
         *
         * 测试音乐播放器的代码
         *
         * ***********************************/



//        // 启动音乐播放活动
//        Intent intent = new Intent(this, MusicPlayActivity.class);
//        startActivity(intent);
        /*************************************/




    }

    private void setupTopBanner() {
        List<MusicInfo> bannerMusicList = musicHomeViewModel.getBannerMusicList();
        if (bannerMusicList.isEmpty()) {
            Log.d(TAG, "Banner 数据为空");
            return;
        }

        ImageBannerAdapter adapter = new ImageBannerAdapter(bannerMusicList, this, musicHomeViewModel);
        topBanner.setAdapter(adapter)
                .setIndicator(new CircleIndicator(this))
                .setLoopTime(3000)
                .start();

        Log.d(TAG, "顶部 Banner 设置完成，数据大小: " + bannerMusicList.size());
    }

    private void setupHorizontalCardBanner() {
        List<MusicInfo> cardMusicList = musicHomeViewModel.getCardMusicList();
        if (cardMusicList.isEmpty()) {
            Log.d(TAG, "横滑大卡 数据为空");
            return;
        }

        HorizontalCardAdapter adapter = new HorizontalCardAdapter(cardMusicList, this, musicHomeViewModel);
        horizontalCardBanner.setAdapter(adapter)
                .setBannerGalleryMZ(15, 0.8f) // 使用 MZ 画廊模式（左右卡片可见）
                .isAutoLoop(false)
                .start();

        Log.d(TAG, "横滑大卡 Banner 设置完成，数据大小: " + cardMusicList.size());
    }

    private void setupOneColumnBanner() {
        List<MusicInfo> oneColumnMusicList = musicHomeViewModel.getOneColumnMusicList();
        if (oneColumnMusicList.isEmpty()) {
            Log.d(TAG, "每日推荐 数据为空");
            return;
        }

        OneColumnBannerAdapter adapter = new OneColumnBannerAdapter(oneColumnMusicList, this, musicHomeViewModel);
        oneColumnBanner.setAdapter(adapter)
                .setIndicator(new CircleIndicator(this))
                .setLoopTime(3000)
                .start();

        Log.d(TAG, "每日推荐 Banner 设置完成，数据大小: " + oneColumnMusicList.size());
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setupTwoColumnsRecyclerView() {
        List<MusicInfo> twoColumnsMusicList = musicHomeViewModel.getTwoColumnsMusicList();
        if (twoColumnsMusicList.isEmpty()) {
            Log.d(TAG, "一行两列 数据为空");
            return;
        }

        if (twoColumnAdapter == null) {
            twoColumnAdapter = new TwoColumnAdapter(this, twoColumnsMusicList, musicHomeViewModel);
            GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
            twoColumnsRecyclerView.setLayoutManager(layoutManager);
            twoColumnsRecyclerView.setAdapter(twoColumnAdapter);
        } else {
            twoColumnAdapter.notifyDataSetChanged();
        }

        Log.d(TAG, "一行两列 RecyclerView 设置完成，数据大小: " + twoColumnsMusicList.size());
    }
}
