package com.example.myapplication.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.LyricAdapter;
import com.example.myapplication.models.LrcParser;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicPlayViewModel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
public class LyricFragment extends Fragment {

    private RecyclerView rvLyrics;
    private LyricAdapter lyricAdapter;
    private LinearLayoutManager layoutManager;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable lyricUpdater;
    private int lastHighlightedPosition = -1;

    private List<LrcParser.LrcLine> lrcLines = new ArrayList<>();  // 存储歌词行
    private MusicPlayViewModel musicPlayViewModel; // 使用 MusicPlayViewModel 来获取播放时间

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lyric, container, false);
        rvLyrics = view.findViewById(R.id.rv_lyrics);
        setupRecyclerView();
        return view;
    }

    private void setupRecyclerView() {
        layoutManager = new LinearLayoutManager(getContext());
        rvLyrics.setLayoutManager(layoutManager);
        lyricAdapter = new LyricAdapter(new ArrayList<>());
        rvLyrics.setAdapter(lyricAdapter);
        // 添加分割线
        rvLyrics.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        musicPlayViewModel =  MusicPlayViewModel.getInstance();;
        setupObservers();
        setupLyricUpdater();
    }

    private void setupObservers() {
        // 观察当前音乐索引变化
        musicPlayViewModel.getPlayListLiveData().observe(getViewLifecycleOwner(), playList -> {
            if (playList != null) {
                List<MusicInfo> musicList = musicPlayViewModel.getPlayListLiveData().getValue().getMusicList();
                if (musicList != null && !musicList.isEmpty() && playList.getCurrentIndex() < musicList.size()) {
                    MusicInfo musicInfo = musicList.get(playList.getCurrentIndex());
                    updateLyrics(musicInfo.getLyricUrl());
                }
            }
        });
    }

    private void updateLyrics(String lyricUrl) {
        if (lyricUrl != null && !lyricUrl.isEmpty()) {
            fetchLyricsFromUrl(lyricUrl); // 从网络加载歌词
        } else {
            lyricAdapter.setLyrics(new ArrayList<>()); // 没有歌词时显示空列表
        }
    }

    private void fetchLyricsFromUrl(String url) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String lyrics = response.body().string();
                    LrcParser.LrcParseResult result = LrcParser.parseLrc(lyrics);
                    lrcLines = result.getLines();  // 获取歌词行列表
                    getActivity().runOnUiThread(() -> displayLyrics());
                }
            }

            @Override
            public void onFailure(Call call, IOException e) {
                getActivity().runOnUiThread(() -> lyricAdapter.setLyrics(new ArrayList<>())); // 网络请求失败时清空歌词
            }
        });
    }

    private void displayLyrics() {
        if (!lrcLines.isEmpty()) {
            lyricAdapter.setLyrics(lrcLines); // 设置歌词数据
            handler.post(lyricUpdater); // 开始更新歌词
        }
    }

    private void setupLyricUpdater() {
        lyricUpdater = new Runnable() {
            @Override
            public void run() {
                updateCurrentLyricLine();
                handler.postDelayed(this, 100); // 每100ms更新一次歌词，增加精度
            }
        };
    }

    private void updateCurrentLyricLine() {
        if (lrcLines.isEmpty() || musicPlayViewModel == null) return;

        long currentTime = musicPlayViewModel.getCurrentTime();
        int currentPosition = findCurrentLyricPosition(currentTime);

        if (currentPosition != lastHighlightedPosition) {
            lyricAdapter.setCurrentPosition(currentPosition); // 更新当前歌词行
            scrollToCurrentLyric(currentPosition); // 滚动到当前歌词行并居中
            lastHighlightedPosition = currentPosition;
        }
    }

    private int findCurrentLyricPosition(long currentTime) {
        for (int i = 0; i < lrcLines.size(); i++) {
            if (currentTime < lrcLines.get(i).getTime()) {
                return Math.max(0, i - 1);
            }
        }
        return lrcLines.size() - 1;
    }

    private void scrollToCurrentLyric(int position) {
        // 获取 RecyclerView 高度和单行歌词的高度，计算滚动位置
        int recyclerViewHeight = rvLyrics.getHeight();
        int itemHeight = recyclerViewHeight / 8; // 估算行高
        int scrollPosition = position * itemHeight - recyclerViewHeight / 2 + itemHeight / 2;
        rvLyrics.smoothScrollToPosition(position); // 滚动到当前歌词行
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 移除回调，防止内存泄漏
        handler.removeCallbacks(lyricUpdater);
    }
}
