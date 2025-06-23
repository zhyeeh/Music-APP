package com.example.myapplication.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication.R;
import com.example.myapplication.adapter.HorizontalCardAdapter;
import com.example.myapplication.adapter.ImageBannerAdapter;
import com.example.myapplication.adapter.TwoColumnAdapter;
import com.example.myapplication.models.HomePageInfo;
import com.example.myapplication.models.MusicHomePageResponse;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicHomeViewModel;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private static final String TAG = "HomeActivity";
    private Banner<MusicInfo, ImageBannerAdapter> topBanner;
    private Banner<MusicInfo, HorizontalCardAdapter> horizontalCardBanner;
    private Banner<MusicInfo, HorizontalCardAdapter> oneColumnBanner;
    private TwoColumnAdapter twoColumnAdapter;
    private RecyclerView twoColumnsRecyclerView;
    private List<MusicInfo> twoColumnsMusicList = new ArrayList<>();
    private MusicHomeViewModel musicHomeViewModel;
    private List<MusicInfo> bannerMusicList = new ArrayList<>();
    private List<MusicInfo> cardMusicList = new ArrayList<>();
    private List<MusicInfo> oneColumnMusicList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefreshLayout;
    private boolean isLastPage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        // 初始化 SwipeRefreshLayout
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                // 发起新的请求，current 设置为 1
                musicHomeViewModel.fetchMusicHomePage(1, 5);
            }
        });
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
            isLastPage = false;
        });

        // 发起请求
        musicHomeViewModel.fetchMusicHomePage(1, 5);

        // 监听数据变化
        musicHomeViewModel.getMusicHomePageResponseLiveData().observe(this, new Observer<MusicHomePageResponse>() {
            @Override
            public void onChanged(MusicHomePageResponse musicHomePageResponse) {
                if (musicHomePageResponse != null) {
                    // 判断是否为最后一页
                    isLastPage = musicHomeViewModel.isLastPage(musicHomePageResponse);
                    // 处理数据
                    processResponseData(musicHomePageResponse);
                    // 设置三个 Banner 的数据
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

        // 添加滚动监听，实现加载更多
        twoColumnsRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
                int totalItemCount = layoutManager.getItemCount();
                if (lastVisibleItemPosition >= totalItemCount - 1 && dy > 0 && !isLastPage) {
                    // 加载下一页数据
                    int nextPage = musicHomeViewModel.getCurrentPage() + 1;
                    Log.d(TAG, "加载更多，加载第 " + nextPage + " 页数据");
                    musicHomeViewModel.fetchMusicHomePage(nextPage, 5);
                }
            }
        });
    }

    private void processResponseData(MusicHomePageResponse response) {
        if (response.getData().getCurrent() == 1) {
            // 下拉刷新时，清空 Banner、横滑大卡和每日推荐的数据
            bannerMusicList.clear();
            cardMusicList.clear();
            oneColumnMusicList.clear();
        }

        if (response.getData() != null && response.getData().getRecords() != null) {
            for (HomePageInfo info : response.getData().getRecords()) {
                if (info.getMusicInfoList() != null) {
                    if (info.getStyle() == 1) { // Banner 模块
                        bannerMusicList.addAll(info.getMusicInfoList());
                        Log.d(TAG, "添加 Banner 数据: " + info.getModuleName() + ", 大小: " + info.getMusicInfoList().size());
                    } else if (info.getStyle() == 2) { // 横滑大卡模块（推荐好歌）
                        cardMusicList.addAll(info.getMusicInfoList());
                        Log.d(TAG, "添加 横滑大卡 数据: " + info.getModuleName() + ", 大小: " + info.getMusicInfoList().size());
                    } else if (info.getStyle() == 3) { // 每日推荐模块
                        oneColumnMusicList.addAll(info.getMusicInfoList());
                        Log.d(TAG, "添加 每日推荐 数据: " + info.getModuleName() + ", 大小: " + info.getMusicInfoList().size());
                    } else if (info.getStyle() == 4) { // 一行两列模块（热门金曲）
                        twoColumnsMusicList.addAll(info.getMusicInfoList());
                        Log.d(TAG, "添加 一行两列 数据: " + info.getModuleName() + ", 大小: " + info.getMusicInfoList().size());
                    }
                }
            }
        }
    }

    private void setupTopBanner() {
        if (bannerMusicList.isEmpty()) {
            Log.d(TAG, "Banner 数据为空");
            return;
        }

        ImageBannerAdapter adapter = new ImageBannerAdapter(bannerMusicList,this);
        topBanner.setAdapter(adapter)
                .setIndicator(new CircleIndicator(this))
                .setLoopTime(3000)
                .start();

        Log.d(TAG, "顶部 Banner 设置完成，数据大小: " + bannerMusicList.size());
    }

    private void setupHorizontalCardBanner() {
        if (cardMusicList.isEmpty()) {
            Log.d(TAG, "横滑大卡 数据为空");
            return;
        }

        HorizontalCardAdapter adapter = new HorizontalCardAdapter(cardMusicList,this);
        horizontalCardBanner.setAdapter(adapter)
                .setBannerGalleryMZ(15, 0.8f) // 使用 MZ 画廊模式（左右卡片可见）
                .isAutoLoop(false)
                .start();

        Log.d(TAG, "横滑大卡 Banner 设置完成，数据大小: " + cardMusicList.size());
    }

    private void setupOneColumnBanner() {
        if (oneColumnMusicList.isEmpty()) {
            Log.d(TAG, "每日推荐 数据为空");
            return;
        }

        HorizontalCardAdapter adapter = new HorizontalCardAdapter(oneColumnMusicList,this);
        oneColumnBanner.setAdapter(adapter)
                .setIndicator(new CircleIndicator(this))
                .setLoopTime(3000)
                .start();

        Log.d(TAG, "每日推荐 Banner 设置完成，数据大小: " + oneColumnMusicList.size());
    }

    private void setupTwoColumnsRecyclerView() {
        if (twoColumnsMusicList.isEmpty()) {
            Log.d(TAG, "一行两列 数据为空");
            return;
        }

        if (twoColumnAdapter == null) {
            twoColumnAdapter = new TwoColumnAdapter(twoColumnsMusicList,this);
            GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
            twoColumnsRecyclerView.setLayoutManager(layoutManager);
            twoColumnsRecyclerView.setAdapter(twoColumnAdapter);
        } else {
            twoColumnAdapter.notifyDataSetChanged();
        }

        Log.d(TAG, "一行两列 RecyclerView 设置完成，数据大小: " + twoColumnsMusicList.size());
    }
}