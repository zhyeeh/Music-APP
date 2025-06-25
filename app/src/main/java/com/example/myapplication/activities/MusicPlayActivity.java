package com.example.myapplication.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import com.example.myapplication.adapter.MusicFragmentAdapter;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.models.PlayList;
import com.example.myapplication.player.MusicPlayer;
import com.example.myapplication.R;

import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.myapplication.viewmodel.MusicPlayViewModel;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class MusicPlayActivity extends AppCompatActivity {
    private static final String TAG = "MusicPlayActivity";
    private MusicPlayViewModel viewModel;
    private ImageView btnClose, btnLoopMode, btnPrevious, btnPlayPause, btnNext,btn_playlist;
    private TextView tvMusicName, tvAuthor, tvCurrentTime, tvTotalTime;
    private SeekBar sbProgress;
    private Handler handler = new Handler();
    private boolean isDraggingSeekBar = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_play);

        // 初始化ViewModel
        viewModel = new ViewModelProvider(this).get(MusicPlayViewModel.class);
        viewModel.initMusicPlayer(MusicPlayer.getInstance(this));

        // 从Intent获取数据
        getPlayListFromIntent();

        // 初始化视图
        initViews();

        // 设置ViewPager
        setupViewPager();

        // 设置观察者
        setupObservers();

        // 设置按钮监听器
        setButtonListeners();

        // 设置进度更新
        setupProgressUpdater();
    }

    private void getPlayListFromIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            // 获取音乐列表
            ArrayList<MusicInfo> musicInfoList = intent.getParcelableArrayListExtra("playList");
            int currentIndex = intent.getIntExtra("currentMusicIndex", 0);

            // 获取PlayList单例
            PlayList playList = PlayList.getInstance();

            // 清空原有列表
            playList.getMusicList().clear();

            // 将音乐列表添加到PlayList中
            if (musicInfoList != null) {
                for (MusicInfo musicInfo : musicInfoList) {
                    playList.addMusicToEnd(musicInfo);
                }
            }

            // 设置PlayList到ViewModel
            //viewModel.setPlayList(playList);

            // 设置当前音乐索引
            viewModel.setCurrentMusicIndex(currentIndex);
        }
    }

    private void initViews() {
        btnClose = findViewById(R.id.btn_close);
        tvMusicName = findViewById(R.id.tv_music_name);
        tvAuthor = findViewById(R.id.tv_author);
        sbProgress = findViewById(R.id.sb_progress);
        tvCurrentTime = findViewById(R.id.tv_current_time);
        tvTotalTime = findViewById(R.id.tv_total_time);
        btnPrevious = findViewById(R.id.btn_previous);
        btnPlayPause = findViewById(R.id.btn_play_pause);
        btnNext = findViewById(R.id.btn_next);
        btnLoopMode=findViewById(R.id.btn_loop_mode);
        btn_playlist=findViewById(R.id.btn_playlist);
    }

    private void setupViewPager() {
        ViewPager2 viewPager = findViewById(R.id.view_pager);
        MusicFragmentAdapter adapter = new MusicFragmentAdapter(this);
        viewPager.setAdapter(adapter);
    }

    private void setupObservers() {

        // 观察背景颜色变化
        viewModel.getBackgroundColorLiveData().observe(this, color -> {
            if (color != null) {
                // 打印日志，显示颜色变化
                Log.d(TAG, "背景颜色已更新: " + String.format("#%06X", (0xFFFFFF & color)));
                // 更新Activity背景颜色
                View rootView = findViewById(R.id.background_page);
                rootView.setBackgroundColor(color);
                ViewPager2 fragmentView=findViewById(R.id.view_pager);
                fragmentView.setBackgroundColor(color);
                // 打印更新后的背景颜色
                Log.d(TAG, "Activity背景已更新为: " + String.format("#%06X", (0xFFFFFF & color)));
            }
        });
        // 观察循环模式变化
        viewModel.getLoopModeLiveData().observe(this, loopMode -> {
            switch (loopMode) {
                case MusicPlayViewModel.NORMAL:
                    btnLoopMode.setImageResource(R.drawable.ic_constant);  // 顺序播放图标
                    break;
                case MusicPlayViewModel.REPEAT_ALL:
                    btnLoopMode.setImageResource(R.drawable.ic_random);     // 全部循环图标
                    break;
                case MusicPlayViewModel.REPEAT_ONE:
                    btnLoopMode.setImageResource(R.drawable.ic_single);     // 单曲循环图标
                    break;
            }
        });
        // 观察当前音乐变化
        viewModel.getCurrentMusicIndexLiveData().observe(this, index -> {
            MusicInfo currentMusic = viewModel.getCurrentMusic();
            if (currentMusic != null) {
                tvMusicName.setText(currentMusic.getMusicName());
                tvAuthor.setText(currentMusic.getAuthor());
                // 可在此处添加专辑封面更新逻辑
            } else {
                // 处理无音乐的情况（如播放列表为空）
                tvMusicName.setText("无音乐播放");
                tvAuthor.setText("");
            }
        });

        // 观察播放状态变化
        viewModel.getIsPlayingLiveData().observe(this, isPlaying -> {
            btnPlayPause.setImageResource(
                    isPlaying != null && isPlaying
                            ? android.R.drawable.ic_media_pause
                            : android.R.drawable.ic_media_play
            );
        });

        // 观察播放进度变化
        viewModel.getCurrentPositionLiveData().observe(this, position -> {
            if (position != null && !isDraggingSeekBar) {
                sbProgress.setProgress(position);
                tvCurrentTime.setText(formatTime(position));
            }
        });

        // 观察总时长变化
        viewModel.getDurationLiveData().observe(this, duration -> {
            if (duration != null) {

                sbProgress.setMax(duration);
                tvTotalTime.setText(formatTime(duration));

            }
        });
    }

    private void setButtonListeners() {
        btnClose.setOnClickListener(v -> {
            viewModel.getIsPlayingLiveData().observe(this, isPlaying -> {
                if (isPlaying != null && isPlaying) {
                    MusicPlayer.getInstance(this).stopMusic();
                }
                Intent intent = new Intent(this, HomeActivity.class);

                startActivity(intent);
                finish();
            });
        });

        btnPlayPause.setOnClickListener(v -> viewModel.togglePlayPause());
        btnNext.setOnClickListener(v -> viewModel.playNext());
        btnPrevious.setOnClickListener(v -> viewModel.playPrevious());
        // 切换播放模式
        btnLoopMode.setOnClickListener(v -> {
            viewModel.toggleLoopMode(); // 切换播放模式
        });
        sbProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    tvCurrentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                isDraggingSeekBar = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                isDraggingSeekBar = false;
                MusicPlayer.getInstance(MusicPlayActivity.this)
                        .getMediaPlayer()
                        .seekTo(seekBar.getProgress());
            }
        });
    }

    private void setupProgressUpdater() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (MusicPlayer.getInstance(MusicPlayActivity.this).isPlaying()) {
                    int currentPos = MusicPlayer.getInstance(MusicPlayActivity.this)
                            .getCurrentPosition();
                    viewModel.updateProgress(currentPos);
                }
                handler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}