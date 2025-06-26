package com.example.myapplication.fragment;

import android.animation.ObjectAnimator;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.palette.graphics.Palette;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.myapplication.R;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicPlayViewModel;

/**
 * 音乐封面展示Fragment，负责显示音乐封面和旋转动画
 */
public class ImageFragment extends Fragment {
    private static final String TAG = "ImageFragment";

    private ImageView ivCover;
    private MusicPlayViewModel viewModel;
    private ObjectAnimator coverAnimator;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_image, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 初始化视图
        ivCover = view.findViewById(R.id.iv_cover);

        // 获取共享ViewModel
        viewModel  = MusicPlayViewModel.getInstance();;

        // 初始化动画
        initCoverAnimation();

        // 设置观察者
        setupObservers();

        // 初始加载当前音乐封面
        loadCurrentMusicCover();
    }

    /**
     * 初始化封面旋转动画
     */
    private void initCoverAnimation() {
        coverAnimator = ObjectAnimator.ofFloat(ivCover, "rotation", 0f, 360f);
        coverAnimator.setDuration(10000);        // 10秒旋转一周
        coverAnimator.setInterpolator(new LinearInterpolator());
        coverAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        coverAnimator.setRepeatMode(ObjectAnimator.RESTART);
    }

    /**
     * 设置数据观察者
     */
    private void setupObservers() {
        // 观察当前音乐变化，更新封面
        viewModel.getPlayListLiveData().observe(getViewLifecycleOwner(), playList -> {
            loadMusicCoverByIndex(playList.getCurrentIndex());
        });

        // 观察播放状态变化，控制动画
        viewModel.getIsPlayingLiveData().observe(getViewLifecycleOwner(), isPlaying -> {
            // 打印当前播放状态
            Log.d(TAG, "Is playing: " + (isPlaying != null ? isPlaying : "null"));

            // 控制封面动画
            controlCoverAnimation(isPlaying);
        });
    }

    /**
     * 根据索引加载音乐封面
     */
    private void loadMusicCoverByIndex(Integer index) {
        if (index == null) return;

        MusicInfo currentMusic = viewModel.getCurrentMusic();
        if (currentMusic != null) {
            loadMusicCover(currentMusic);
        }
    }

    /**
     * 加载指定音乐的封面
     */
    private void loadMusicCover(MusicInfo musicInfo) {
        Log.d(TAG, "加载封面图片，URL: " + musicInfo.getCoverUrl());
        Log.d(TAG, "音乐信息 - 名称: " + musicInfo.getMusicName() +
                ", 作者: " + musicInfo.getAuthor());

        Glide.with(requireContext())
                .load(musicInfo.getCoverUrl())
                .apply(RequestOptions.circleCropTransform())
                .into(ivCover);
        // 提取主色并存储到ViewModel中
        Glide.with(requireContext())
                .asBitmap()
                .load(musicInfo.getCoverUrl())
                .into(new com.bumptech.glide.request.target.SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable com.bumptech.glide.request.transition.Transition<? super Bitmap> transition) {
                        extractAndSetBackgroundColor(resource);
                    }
                });
    }

    /**
     * 提取图片的主色并设置到ViewModel中
     */
    private void extractAndSetBackgroundColor(Bitmap bitmap) {
        // 使用 Palette 提取主色
        Palette.from(bitmap).generate(new Palette.PaletteAsyncListener() {
            @Override
            public void onGenerated(Palette palette) {
                if (palette != null) {
                    // 提取主色
                    int dominantColor = palette.getDominantColor(Color.BLACK);
                    Log.d(TAG, "提取的主色: " + dominantColor);

                    // 将颜色设置到ViewModel中
                    viewModel.setBackgroundColor(dominantColor);
                }
            }
        });
    }

    /**
     * 控制封面动画状态
     */
    private void controlCoverAnimation(Boolean isPlaying) {
        if (isPlaying == null) return;

        if (isPlaying) {
            if (coverAnimator.isPaused()) {
                // Resume from where it was paused
                coverAnimator.resume();
            } else if (!coverAnimator.isRunning()) {
                // Start fresh animation if not running
                coverAnimator.start();
            }
        } else {
            if (coverAnimator.isRunning()) {
                coverAnimator.pause();
            }
        }
    }

    /**
     * 加载当前播放音乐的封面（初始调用）
     */
    private void loadCurrentMusicCover() {
        MusicInfo currentMusic = viewModel.getCurrentMusic();
        if (currentMusic != null) {
            loadMusicCover(currentMusic);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (coverAnimator != null) {
            coverAnimator.cancel();
            coverAnimator = null;
        }
        ivCover = null;
    }
}