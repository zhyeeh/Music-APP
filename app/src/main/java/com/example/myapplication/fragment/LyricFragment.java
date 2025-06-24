package com.example.myapplication.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicHomeViewModel;

import java.util.List;

public class LyricFragment extends Fragment {

    private TextView tvLyric;
    private MusicHomeViewModel musicHomeViewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 在onCreate中初始化ViewModel
        musicHomeViewModel = new ViewModelProvider(requireActivity()).get(MusicHomeViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lyric, container, false);
        tvLyric = view.findViewById(R.id.tv_lyric);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupObservers();
    }

    private void setupObservers() {
        // 观察当前音乐索引变化
        musicHomeViewModel.getCurrentMusic().observe(getViewLifecycleOwner(), index -> {
            if (index != null) {
                // 当索引变化时，获取播放列表
                List<MusicInfo> musicList = musicHomeViewModel.getPlayListLiveData().getValue();
                if (musicList != null && !musicList.isEmpty() && index < musicList.size()) {
                    MusicInfo musicInfo = musicList.get(index);
                    updateLyrics(musicInfo.getLyricUrl());
                }
            }
        });


    }

    private void updateLyrics(String lyricUrl) {
        // 实现歌词加载逻辑
        if (lyricUrl != null && !lyricUrl.isEmpty()) {
            // 加载歌词文件并显示
            tvLyric.setText("正在加载歌词..." + lyricUrl);
            // 实际应用中这里应该是网络请求或文件读取
        } else {
            tvLyric.setText("暂无歌词");
        }
    }
}