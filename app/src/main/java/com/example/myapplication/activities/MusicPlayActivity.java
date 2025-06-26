package com.example.myapplication.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.content.SharedPreferences;
import android.animation.ObjectAnimator;
import android.animation.AnimatorSet;
import android.widget.Toast;

import com.example.myapplication.adapter.MusicFragmentAdapter;
import com.example.myapplication.fragment.PlaylistBottomSheetFragment;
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
    private ImageView btnClose, btnLoopMode, btnPrevious, btnPlayPause, btnNext,btn_playlist,btn_love;
    private TextView tvMusicName, tvAuthor, tvCurrentTime, tvTotalTime;
    private SeekBar sbProgress;
    private Handler handler = new Handler();
    private boolean isDraggingSeekBar = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_play);
        // 初始化ViewModel
        viewModel = MusicPlayViewModel.getInstance();;
        // 手动初始化 MusicPlayer 实例
        MusicPlayer musicPlayer = MusicPlayer.getInstance(getApplicationContext());
        // 初始化 ViewModel 中的 MusicPlayer
        viewModel.initMusicPlayer(musicPlayer);
        // 获取 Intent 中的额外信息，查看是否继续播放当前音乐
        boolean continuePlay = getIntent().getBooleanExtra("continuePlay", false);  // 默认值为 false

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

        // 初始化收藏状态
        initializeFavoriteStatus();

        // 直接调用 togglePlayPause() 来恢复播放
        if (continuePlay) {
            // 确保恢复播放而不是重新播放
            viewModel.resumeMusic();  // 继续播放
        }
        else{
            viewModel.playCurrentMusic();
        }
    }


    private ImageView ivHeart;
    private SharedPreferences favoritePrefs;
    private boolean isFavorite = false;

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
        ivHeart = findViewById(R.id.iv_heart);
        
        // 初始化SharedPreferences
        favoritePrefs = getSharedPreferences("MusicFavorites", MODE_PRIVATE);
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
                case MusicPlayViewModel.REPEAT_ALL:
                    btnLoopMode.setImageResource(R.drawable.ic_constant);  // 顺序播放图标
                    break;
                case MusicPlayViewModel.REPEAT_ONE:
                    btnLoopMode.setImageResource(R.drawable.ic_single);     // 全部循环图标
                    break;
                case MusicPlayViewModel.SHUFFLE:
                    btnLoopMode.setImageResource(R.drawable.ic_random);     // 单曲循环图标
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
//        // 观察播放列表是否为空
//        viewModel.getIsPlaylistEmptyLiveData().observe(this, isEmpty -> {
//            if (isEmpty) {
//                Log.d(TAG, "播放列表为空，结束当前活动");
//                finish();  // 如果播放列表为空，结束 Activity
//            }
//        });
    }

    private void setButtonListeners() {
        btnClose.setOnClickListener(v -> {
            viewModel.getIsPlayingLiveData().observe(this, isPlaying -> {
                finish();
            });
        });

        btnPlayPause.setOnClickListener(v -> viewModel.togglePlayPause());
        btnNext.setOnClickListener(v -> viewModel.playNext());
        btnPrevious.setOnClickListener(v -> viewModel.playPrevious());
        // 收藏按钮点击事件
        ivHeart.setOnClickListener(v -> toggleFavorite());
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
                MusicPlayer.getMediaPlayer()
                        .seekTo(seekBar.getProgress());
            }
        });
        btn_playlist.setOnClickListener(v -> {
            // 获取单例的播放列表
            PlayList playList = PlayList.getInstance();

            // 检查播放列表是否为空，可以根据需要添加逻辑
            if (playList.size() > 0) {
                // 创建并显示 BottomSheet
                PlaylistBottomSheetFragment playlistBottomSheet = new PlaylistBottomSheetFragment();
                playlistBottomSheet.show(getSupportFragmentManager(), playlistBottomSheet.getTag());
            } else {
                // 如果播放列表为空，提示用户
                Toast.makeText(getApplicationContext(), "播放列表为空", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleFavorite() {
        MusicInfo currentMusic = viewModel.getCurrentMusic();
        if (currentMusic == null) return;

        String musicId = currentMusic.getMusicName();
        isFavorite = favoritePrefs.getBoolean(musicId, false);
        isFavorite = !isFavorite;

        // 保存收藏状态到SharedPreferences
        favoritePrefs.edit().putBoolean(musicId, isFavorite).apply();

        // 根据状态设置图标和动画
        if (isFavorite) {
            ivHeart.setImageResource(R.drawable.ic_heart);
            startFavoriteAnimation();
        } else {
            ivHeart.setImageResource(R.drawable.ic_heart_filled);
            startUnfavoriteAnimation();
        }
    }

    private void startFavoriteAnimation() {
        // 放大后缩小并旋转动画
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(ivHeart, "scaleX", 1.0f, 1.2f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(ivHeart, "scaleY", 1.0f, 1.2f, 1.0f);
        ObjectAnimator rotationY = ObjectAnimator.ofFloat(ivHeart, "rotationY", 0f, 360f);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleX, scaleY, rotationY);
        animatorSet.setDuration(1000);
        animatorSet.start();
    }

    private void startUnfavoriteAnimation() {
        // 缩小后放大动画
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(ivHeart, "scaleX", 1.0f, 0.8f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(ivHeart, "scaleY", 1.0f, 0.8f, 1.0f);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleX, scaleY);
        animatorSet.setDuration(1000);
        animatorSet.start();
    }

    private void setupProgressUpdater() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (MusicPlayer.isPlaying()) {
                    int currentPos = MusicPlayer.getCurrentPosition();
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

    private void initializeFavoriteStatus() {
        // 获取当前音乐
        MusicInfo currentMusic = viewModel.getCurrentMusic();
        if (currentMusic != null) {
            String musicId = currentMusic.getMusicName();
            // 从SharedPreferences中读取收藏状态
            isFavorite = favoritePrefs.getBoolean(musicId, false);
            ivHeart.setImageResource(isFavorite ? R.drawable.ic_heart : R.drawable.ic_heart_filled);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}