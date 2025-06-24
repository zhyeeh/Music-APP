package com.example.myapplication.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicHomeViewModel;

public class LyricFragment extends Fragment {

    private TextView tvLyric;
    private MusicHomeViewModel musicHomeViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lyric, container, false);
        tvLyric = view.findViewById(R.id.tv_lyric);
        musicHomeViewModel = new MusicHomeViewModel(requireActivity().getApplication());
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 观察当前音乐的变化
        musicHomeViewModel.getCurrentMusic().observe(getViewLifecycleOwner(), index -> {
            musicHomeViewModel.getPlayListLiveData().observe(getViewLifecycleOwner(), musicInfoList -> {
                if (!musicInfoList.isEmpty() && index != null) {
                    // 根据 currentMusic 的索引获取对应的音乐信息
                    MusicInfo musicInfo = musicInfoList.get(index);
                    String lyricUrl = musicInfo.getLyricUrl();
                    // 读取歌词文件

                    String lyric = LyricReader.readLyricFromUrl(lyricUrl);
                    tvLyric.setText(lyric);
                }
            });
        });
    }
}