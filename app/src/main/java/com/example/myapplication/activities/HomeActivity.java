package com.example.myapplication.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.core.widget.NestedScrollView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.adapter.HorizontalCardAdapter;
import com.example.myapplication.adapter.ImageBannerAdapter;
import com.example.myapplication.adapter.OneColumnBannerAdapter;
import com.example.myapplication.adapter.TwoColumnAdapter;
import com.example.myapplication.fragment.PlaylistFragment;
import com.example.myapplication.models.MusicHomePageResponse;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.models.PlayList;
import com.example.myapplication.player.MusicPlayer;
import com.example.myapplication.viewmodel.MusicHomeViewModel;
import com.example.myapplication.viewmodel.MusicPlayViewModel;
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
    private MusicPlayViewModel musicPlayViewModel;
    private Handler handler = new Handler();
    private boolean isDraggingSeekBar = false;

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

        MusicPlayer musicPlayer = MusicPlayer.getInstance(getApplicationContext());


        musicHomeViewModel = new ViewModelProvider(this).get(MusicHomeViewModel.class);
        musicPlayViewModel = MusicPlayViewModel.getInstance();
        // 初始化 ViewModel 中的 MusicPlayer
        musicPlayViewModel.initMusicPlayer(musicPlayer);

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

        // 获取悬浮框视图
        setupBottomFloatBar();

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

    @Override
    protected void onResume() {

        super.onResume();
        MusicInfo currentMusic = musicPlayViewModel.getCurrentMusic();
        View bottomFloatBar = findViewById(R.id.bottom_float_bar);
        if (currentMusic != null) {
            TextView musicName = bottomFloatBar.findViewById(R.id.music_name);  // 音乐名称
            TextView musicAuthor = bottomFloatBar.findViewById(R.id.music_author);  // 音乐名称
            ImageView musicImage = bottomFloatBar.findViewById(R.id.music_image);  // 音乐图片
            bottomFloatBar.setVisibility(View.VISIBLE);
            musicName.setText(currentMusic.getMusicName());
            musicAuthor.setText(currentMusic.getAuthor());
            Glide.with(this)
                    .load(currentMusic.getCoverUrl())
                    .into(musicImage);

        } else {
            bottomFloatBar.setVisibility(View.GONE);

        }
        System.console();
        super.onResume();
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

    private void setupBottomFloatBar() {
        // 获取悬浮框视图
        View bottomFloatBar = findViewById(R.id.bottom_float_bar);

        // 获取控件
        ImageView musicImage = bottomFloatBar.findViewById(R.id.music_image);  // 音乐图片
        ImageButton playPauseButton = bottomFloatBar.findViewById(R.id.play_pause_button); // 播放暂停按钮
        SeekBar progressSeekBar = bottomFloatBar.findViewById(R.id.progress_bar);  // 进度条
        TextView musicName = bottomFloatBar.findViewById(R.id.music_name);  // 音乐名称
        TextView musicAuthor = bottomFloatBar.findViewById(R.id.music_author);  // 音乐作者
        ImageButton playlistButton = bottomFloatBar.findViewById(R.id.lv_playlist);
        // 设置播放按钮的点击事件
        playPauseButton.setOnClickListener(v -> {
            musicPlayViewModel.togglePlayPause();
        });

        // 监听当前音乐变化
        musicPlayViewModel.getPlayListLiveData().observe(this, index -> {
            MusicInfo currentMusic = musicPlayViewModel.getCurrentMusic();
            if (currentMusic != null) {
                bottomFloatBar.setVisibility(View.VISIBLE);  // 显示悬浮框
                musicName.setText(currentMusic.getMusicName());
                musicAuthor.setText(currentMusic.getAuthor());
                Glide.with(this)
                        .load(currentMusic.getCoverUrl())
                        .into(musicImage);
            } else {
                bottomFloatBar.setVisibility(View.GONE);  // 隐藏悬浮框
                return;
            }
        });

        // 观察播放列表数据变化
        musicPlayViewModel.getPlayListLiveData().observe(this, playList -> {

            if (playList.size() == 0) {
                bottomFloatBar.setVisibility(View.GONE);  // 隐藏悬浮框
                return;
            }
        });

        // 监听播放状态的变化（播放或暂停）
        musicPlayViewModel.getIsPlayingLiveData().observe(this, isPlaying -> {
            if (isPlaying != null && isPlaying) {
                playPauseButton.setImageResource(android.R.drawable.ic_media_pause);  // 设置为暂停图标
            } else {
                playPauseButton.setImageResource(android.R.drawable.ic_media_play);  // 设置为播放图标
            }
        });

        // 监听音乐总时长
        musicPlayViewModel.getDurationLiveData().observe(this, duration -> {
            if (duration != null) {
                progressSeekBar.setMax(duration);  // 设置最大进度
            }
        });

        // 监听播放进度的变化
        musicPlayViewModel.getCurrentPositionLiveData().observe(this, currentPosition -> {
            if (currentPosition != null) {
                progressSeekBar.setProgress(currentPosition);  // 设置当前进度
                //tvCurrentTime.setText(formatTime(currentPosition));  // 更新当前时间
            }
        });

        playlistButton.setOnClickListener(v -> {
            // 获取单例的播放列表
            PlayList playList = PlayList.getInstance();

            // 检查播放列表是否为空，可以根据需要添加逻辑
            if (playList.size() > 0) {
                // 创建并显示 BottomSheet
                PlaylistFragment playlistBottomSheet = new PlaylistFragment();
                playlistBottomSheet.show(getSupportFragmentManager(), playlistBottomSheet.getTag());
            } else {
                // 如果播放列表为空，提示用户
                Toast.makeText(getApplicationContext(), "播放列表为空", Toast.LENGTH_SHORT).show();
            }
        });

        // 禁用进度条的用户交互，确保只能监听更新进度
        progressSeekBar.setEnabled(true);

        // 监听进度条的拖动
        progressSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {  // 只有当用户拖动进度条时才更新时间
                    //tvCurrentTime.setText(formatTime(progress));  // 更新显示的当前时间
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // 标记拖动开始，避免在拖动时自动更新
                isDraggingSeekBar = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // 标记拖动结束，手动更新播放位置
                isDraggingSeekBar = false;
                MusicPlayer.getMediaPlayer().seekTo(seekBar.getProgress());
            }
        });

        // 设置悬浮框的点击事件，点击时跳转到 MusicPlayActivity
        bottomFloatBar.setOnClickListener(v -> {
            Intent intent = new Intent(this, MusicPlayActivity.class);
            // 添加一个额外的标志位，指示是否继续播放当前音乐
            intent.putExtra("continuePlay", true);  // 默认继续播放
            startActivity(intent);
        });

        // 定时更新进度条和当前时间
        setupProgressUpdater(progressSeekBar);
    }

    private void setupProgressUpdater(SeekBar progressSeekBar) {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isDraggingSeekBar && MusicPlayer.isPlaying()) {
                    int currentPos = MusicPlayer.getCurrentPosition();  // 获取当前播放位置
                    progressSeekBar.setProgress(currentPos);  // 更新进度条
                    //tvCurrentTime.setText(formatTime(currentPos));  // 更新显示的当前时间
                }
                handler.postDelayed(this, 1000);  // 每秒更新一次
            }
        }, 1000);
    }

    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

}


