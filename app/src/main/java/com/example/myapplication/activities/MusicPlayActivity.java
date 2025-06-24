package com.example.myapplication.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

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
import com.example.myapplication.player.MusicPlayer;
import com.example.myapplication.viewmodel.MusicHomeViewModel;
import com.example.myapplication.R;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class MusicPlayActivity extends AppCompatActivity {

    private ImageView btnClose, btnLoopMode, btnPrevious, btnPlayPause, btnNext;
    private TextView tvMusicName, tvAuthor, tvCurrentTime, tvTotalTime;
    private SeekBar sbProgress;
    private MusicPlayer musicPlayer;
    private Handler handler = new Handler();
    private MusicHomeViewModel musicHomeViewModel;
    private boolean isDraggingSeekBar = false; // 标记是否正在拖动进度条

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_play);

        musicPlayer = MusicPlayer.getInstance(this);
        musicHomeViewModel = new ViewModelProvider(this).get(MusicHomeViewModel.class);

        // 监听播放列表的变化
        musicHomeViewModel.getPlayListLiveData().observe(this, new Observer<List<MusicInfo>>() {
            @Override
            public void onChanged(List<MusicInfo> musicInfoList) {
                printPlayList(musicInfoList);
            }
        });
        Log.d("PlayList", musicHomeViewModel.getPlayListLiveData().toString());
        // 监听当前音乐索引的变化
        musicHomeViewModel.getCurrentMusic().observe(this, index -> updateMusicInfo(index));
        // 初始化视图
        initViews();

        // 创建模拟的播放列表
        createMockPlayList(musicHomeViewModel);

        // 设置 ViewPager2 适配器
        setupViewPager();

        // 设置按钮监听器
        setButtonListeners();


    }

    private void initViews() {
        btnClose = findViewById(R.id.btn_close);
        tvMusicName = findViewById(R.id.tv_music_name);
        tvAuthor = findViewById(R.id.tv_author);
        sbProgress = findViewById(R.id.sb_progress);
        tvCurrentTime = findViewById(R.id.tv_current_time);
        tvTotalTime = findViewById(R.id.tv_total_time);
        //btnLoopMode = findViewById(R.id.btn_loop_mode);
        btnPrevious = findViewById(R.id.btn_previous);
        btnPlayPause = findViewById(R.id.btn_play_pause);
        btnNext = findViewById(R.id.btn_next);
    }

    private void setupViewPager() {
        // 在 Activity 的 onCreate 方法中
        ViewPager2 viewPager = findViewById(R.id.view_pager);
        MusicFragmentAdapter adapter = new MusicFragmentAdapter(this);
        viewPager.setAdapter(adapter);
    }

    // 设置按钮监听器
    private void setButtonListeners() {
        btnClose.setOnClickListener(v -> {
            // 停止音乐播放
            if (musicPlayer.isPlaying()) {
                musicPlayer.stopMusic();
            }

            // 创建跳转到主页的 Intent
            Intent intent = new Intent(this, HomeActivity.class); // 替换为你的主页 Activity 类名
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);

            // 关闭当前 Activity
            finish();
        });


        // 播放/暂停按钮
        btnPlayPause.setOnClickListener(v -> {
            if (musicPlayer.isPlaying()) {
                musicPlayer.pauseMusic();
                btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
                musicHomeViewModel.setIsMusicPaused(true);
            } else {
                Integer index = musicHomeViewModel.getCurrentMusic().getValue();
                if (index != null &&!musicHomeViewModel.getPlayListLiveData().getValue().isEmpty()) {
                    musicPlayer.togglePlayPause();
                    btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
                    musicHomeViewModel.setIsMusicPaused(false);
                }
            }
        });

        // 下一首按钮
        btnNext.setOnClickListener(v -> {
            Integer index = musicHomeViewModel.getCurrentMusic().getValue();
            List<MusicInfo> playList = musicHomeViewModel.getPlayListLiveData().getValue();
            if (index != null && playList != null &&!playList.isEmpty()) {
                index = (index + 1) % playList.size();
                musicHomeViewModel.setCurrentMusic(index);
                musicPlayer.nextSong(playList.get(index).getMusicUrl());
            }
        });

        // 上一首按钮
        btnPrevious.setOnClickListener(v -> {
            Integer index = musicHomeViewModel.getCurrentMusic().getValue();
            List<MusicInfo> playList = musicHomeViewModel.getPlayListLiveData().getValue();
            if (index != null && playList != null &&!playList.isEmpty()) {
                index = (index - 1 + playList.size()) % playList.size();
                musicHomeViewModel.setCurrentMusic(index);
                musicPlayer.nextSong(playList.get(index).getMusicUrl());
            }
        });

//        // 循环模式按钮
//        btnLoopMode.setOnClickListener(v -> {
//            // Toggle loop mode here if needed
//        });

        // 更新播放进度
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
                if (musicPlayer.isPlaying()) {
                    musicPlayer.getMediaPlayer().seekTo(seekBar.getProgress());
                }
            }
        });

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (musicPlayer.isPlaying()) {
                    int currentPos = musicPlayer.getCurrentPosition();
                    sbProgress.setProgress(currentPos);
                    tvCurrentTime.setText(formatTime(currentPos));
                }
                handler.postDelayed(this, 1000); // 每秒更新一次
            }
        }, 1000);
    }

    private void updateMusicInfo(int index) {
        List<MusicInfo> playList = musicHomeViewModel.getPlayListLiveData().getValue();
        if (playList != null && !playList.isEmpty()) {
            MusicInfo currentMusic = playList.get(index);
            tvMusicName.setText(currentMusic.getMusicName());
            tvAuthor.setText(currentMusic.getAuthor());
            musicPlayer.playMusic(currentMusic.getMusicUrl());

            // 在 MediaPlayer 准备好之后设置总时长
            musicPlayer.getMediaPlayer().setOnPreparedListener(mp -> {
                sbProgress.setMax(mp.getDuration());  // 设置进度条的最大值为歌曲的总时长
                tvTotalTime.setText(formatTime(mp.getDuration()));  // 设置总时长
                musicPlayer.getMediaPlayer().start();  // 开始播放
            });
        }
    }

    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    // 测试数据
    private void createMockPlayList(MusicHomeViewModel musicHomeViewModel) {
        // 创建 MusicInfo 对象
        MusicInfo music1 = new MusicInfo();
        music1.setId(20L);
        music1.setMusicName("向云端");
        music1.setAuthor("小霞 / 海洋Bo");
        music1.setCoverUrl("http://p2.music.126.net/TmOHxaGnFNlwNX8aPz66oA==/109951168638913915.jpg");
        music1.setMusicUrl("https://cdn.cnbj1.fds.api.mi-img.com/migame-monitor-public/music/video/20.mp3");
        music1.setLyricUrl("https://cdn.cnbj1.fds.api.mi-img.com/migame-monitor-public/music/lrc/20.txt");

        MusicInfo music2 = new MusicInfo();
        music2.setId(18L);
        music2.setMusicName("无名的人（合唱版）");
        music2.setAuthor("毕琛 / 小宋同学");
        music2.setCoverUrl("http://p2.music.126.net/tVmsKEjD5S1E1GZF0ysgjg==/109951169407701416.jpg");
        music2.setMusicUrl("https://cdn.cnbj1.fds.api.mi-img.com/migame-monitor-public/music/video/18.mp3");
        music2.setLyricUrl("https://cdn.cnbj1.fds.api.mi-img.com/migame-monitor-public/music/lrc/18.txt");

        MusicInfo music3 = new MusicInfo();
        music3.setId(19L);
        music3.setMusicName("如山");
        music3.setAuthor("珑龚");
        music3.setCoverUrl("http://p2.music.126.net/QZeqaCRcAiGYcdhgF9ljKg==/109951169487951049.jpg");
        music3.setMusicUrl("https://cdn.cnbj1.fds.api.mi-img.com/migame-monitor-public/music/video/19.mp3");
        music3.setLyricUrl("https://cdn.cnbj1.fds.api.mi-img.com/migame-monitor-public/music/lrc/19.txt");

        // 添加到播放列表
        musicHomeViewModel.addMusicToPlayList(music1);
        musicHomeViewModel.addMusicToPlayList(music2);
        musicHomeViewModel.addMusicToPlayList(music3);
    }

    // 打印 playList 内容
    private void printPlayList(List<MusicInfo> playList) {
        StringBuilder sb = new StringBuilder();
        sb.append("播放列表中的音乐：\n");

        for (MusicInfo music : playList) {
            sb.append("音乐名称：").append(music.getMusicName()).append("，作者：").append(music.getAuthor()).append("\n");
            sb.append("音乐url：").append(music.getMusicUrl()).append("\n");
            sb.append("音乐图片url：").append(music.getCoverUrl());
        }
        Log.d("PlayList", sb.toString());
    }
}