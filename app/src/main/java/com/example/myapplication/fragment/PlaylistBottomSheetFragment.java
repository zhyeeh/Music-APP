package com.example.myapplication.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.PlaylistAdapter;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.models.PlayList;
import com.example.myapplication.viewmodel.MusicPlayViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class PlaylistBottomSheetFragment extends BottomSheetDialogFragment {

    private RecyclerView recyclerView;
    private PlaylistAdapter adapter;
    private MusicPlayViewModel musicPlayViewModel;
    private TextView emptyView;
    private TextView titleView; // 新增标题视图引用

    public PlaylistBottomSheetFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_playlist_bottom_sheet, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_playlist);
        emptyView = view.findViewById(R.id.empty_view);
        titleView = view.findViewById(R.id.text_title); // 初始化标题视图

        // 设置RecyclerView布局管理器
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setHasFixedSize(true);

        // 获取ViewModel实例
        musicPlayViewModel = new ViewModelProvider(requireActivity()).get(MusicPlayViewModel.class);

        // 初始化适配器
        adapter = new PlaylistAdapter(new PlaylistAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                musicPlayViewModel.setCurrentMusicIndex(position);
                dismiss(); // 选择歌曲后关闭底部菜单
            }

            @Override
            public void onDeleteClick(int position) {
                PlayList playList = musicPlayViewModel.getPlayList();
                if (playList != null && position < playList.size()) {
                    // 记录当前播放位置
                    int currentIndex = musicPlayViewModel.getPlayList().getCurrentIndex();

                    // 从播放列表中删除歌曲
                    playList.removeMusicAt(position);

                    // 如果删除的是当前播放的歌曲，更新播放位置
                    if (currentIndex == position) {
                        if (playList.size() > 0) {
                            musicPlayViewModel.setCurrentMusicIndex(Math.min(currentIndex, playList.size() - 1));
                        } else {
                            musicPlayViewModel.stopPlayback(); // 列表为空时停止播放
                        }
                    } else if (currentIndex > position) {
                        // 更新当前索引（如果删除的歌曲在当前播放歌曲之前）
                        musicPlayViewModel.setCurrentMusicIndex(currentIndex - 1);
                    }

                    // 更新适配器
                    updateAdapter();
                }
            }
        });

        recyclerView.setAdapter(adapter);

        // 观察播放列表数据变化
        musicPlayViewModel.getPlayListLiveData().observe(getViewLifecycleOwner(), playList -> {
            updateAdapter();
            updateEmptyViewVisibility();
            updateTitleWithCount(); // 更新标题计数
        });

        // 观察当前播放位置变化，高亮显示当前播放歌曲
        musicPlayViewModel.getCurrentMusicIndexLiveData().observe(getViewLifecycleOwner(), index -> {
            updateAdapter();
        });

        // 初始化空状态和标题计数
        updateEmptyViewVisibility();
        updateTitleWithCount();

        return view;
    }

    private void updateAdapter() {
        PlayList playList = musicPlayViewModel.getPlayList();
        int currentIndex = musicPlayViewModel.getPlayList().getCurrentIndex();

        if (playList != null) {
            adapter.setData(playList, currentIndex);
        } else {
            adapter.clearData();
        }
    }

    private void updateEmptyViewVisibility() {
        PlayList playList = musicPlayViewModel.getPlayList();
        if (playList == null || playList.size() == 0) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }

    // 新增方法：更新标题栏显示歌曲数量
    private void updateTitleWithCount() {
        PlayList playList = musicPlayViewModel.getPlayList();
        int count = playList != null ? playList.size() : 0;
        titleView.setText(getString(R.string.playlist_title_with_count, count));
    }
}