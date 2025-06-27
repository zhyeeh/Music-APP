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

    private List<LrcParser.LrcLine> lrcLines = new ArrayList<>();
    private MusicPlayViewModel musicPlayViewModel;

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
            fetchLyricsFromUrl(lyricUrl);
        } else {
            lyricAdapter.setLyrics(new ArrayList<>());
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
                    lrcLines = result.getLines();
                    getActivity().runOnUiThread(() -> displayLyrics());
                }
            }

            @Override
            public void onFailure(Call call, IOException e) {
                getActivity().runOnUiThread(() -> lyricAdapter.setLyrics(new ArrayList<>()));
            }
        });
    }

    private void displayLyrics() {
        if (!lrcLines.isEmpty()) {
            lyricAdapter.setLyrics(lrcLines);
            handler.post(lyricUpdater);
        }
    }

    private void setupLyricUpdater() {
        lyricUpdater = new Runnable() {
            @Override
            public void run() {
                updateCurrentLyricLine();
                handler.postDelayed(this, 100);
            }
        };
    }

    private void updateCurrentLyricLine() {
        if (lrcLines.isEmpty() || musicPlayViewModel == null) return;

        long currentTime = musicPlayViewModel.getCurrentTime();
        int currentPosition = findCurrentLyricPosition(currentTime);

        if (currentPosition != lastHighlightedPosition) {
            lyricAdapter.setCurrentPosition(currentPosition);
            scrollToCenter(currentPosition);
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

    private void scrollToCenter(int position) {
        if (layoutManager == null) return;

        // 计算需要滚动的距离
        final int targetPosition = position;
        rvLyrics.post(() -> {
            int recyclerViewHeight = rvLyrics.getHeight();

            // 获取当前位置的视图
            View view = layoutManager.findViewByPosition(targetPosition);
            if (view == null) {
                // 如果视图不可见，先滚动到该位置
                layoutManager.scrollToPositionWithOffset(targetPosition, 0);
                rvLyrics.post(() -> {
                    // 再次尝试获取视图并居中
                    View targetView = layoutManager.findViewByPosition(targetPosition);
                    if (targetView != null) {
                        centerViewInRecyclerView(targetView, recyclerViewHeight);
                    }
                });
                return;
            }

            // 居中显示当前歌词
            centerViewInRecyclerView(view, recyclerViewHeight);
        });
    }

    private void centerViewInRecyclerView(View view, int recyclerViewHeight) {
        // 获取视图在RecyclerView中的位置
        int top = view.getTop();
        int viewHeight = view.getHeight();

        // 计算需要滚动的距离使视图居中
        int offset = top - (recyclerViewHeight - viewHeight) / 2;

        // 平滑滚动到计算的位置
        rvLyrics.smoothScrollBy(0, offset);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(lyricUpdater);
    }
}