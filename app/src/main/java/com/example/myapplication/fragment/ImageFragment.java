package com.example.myapplication.fragment;

import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.fragment.app.Fragment;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.myapplication.R;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.player.MusicPlayer;
import com.example.myapplication.viewmodel.MusicHomeViewModel;
import java.util.List;

public class ImageFragment extends Fragment {
    private static final String TAG = "ImageFragment";
    private ImageView ivCover;
    private MusicHomeViewModel musicHomeViewModel;
    private MusicPlayer musicPlayer;
    private ObjectAnimator animator;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_image, container, false);
        ivCover = view.findViewById(R.id.iv_cover);
        musicHomeViewModel = new ViewModelProvider(requireActivity()).get(MusicHomeViewModel.class);
        musicPlayer = MusicPlayer.getInstance(requireContext());
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 创建旋转动画
        animator = ObjectAnimator.ofFloat(ivCover, "rotation", 0f, 360f);
        animator.setDuration(10000); // 旋转一周的时间
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ObjectAnimator.INFINITE); // 无限循环

        // 观察 currentMusic 的变化
        musicHomeViewModel.getCurrentMusic().observe(getViewLifecycleOwner(), new Observer<Integer>() {
            @Override
            public void onChanged(Integer index) {
                musicHomeViewModel.getPlayListLiveData().observe(getViewLifecycleOwner(), new Observer<List<MusicInfo>>() {
                    @Override
                    public void onChanged(List<MusicInfo> musicInfoList) {
                        if (!musicInfoList.isEmpty() && index != null) {
                            // 根据 currentMusic 的索引获取对应的音乐信息
                            MusicInfo musicInfo = musicInfoList.get(index);
                            // 使用 Glide 加载音乐封面图片并裁剪成圆形
                            Glide.with(requireContext())
                                    .load(musicInfo.getCoverUrl())
                                    .apply(RequestOptions.circleCropTransform())
                                    .into(ivCover);
                            // 打印当前播放的音乐日志
                            Log.d(TAG, "当前播放的音乐：" + musicInfo.getMusicName() + " - " + musicInfo.getAuthor());
                        } else {
                            // 播放列表为空时给出日志提示
                            Log.d(TAG, "播放列表为空，没有音乐可播放。");
                        }
                    }
                });
            }
        });

        // 监听音乐播放状态
        musicPlayer.getMediaPlayer().setOnPreparedListener(mp -> {
            if (musicPlayer.isPlaying()) {
                animator.start();
            }
        });
        musicPlayer.getMediaPlayer().setOnCompletionListener(mp -> {
            animator.pause();
        });

        // 监听 MusicPlayer 的暂停操作
        musicHomeViewModel.getIsMusicPaused().observe(getViewLifecycleOwner(), isPaused -> {
            if (isPaused != null) {
                if (isPaused) {
                    animator.pause();
                } else {
                    animator.resume();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (animator != null) {
            animator.cancel();
        }
    }
}