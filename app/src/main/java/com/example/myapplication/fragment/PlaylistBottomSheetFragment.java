package com.example.myapplication.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
    private static final String TAG = "PlaylistBottomSheetFragment";
    private RecyclerView recyclerView;
    private PlaylistAdapter adapter;
    private MusicPlayViewModel musicPlayViewModel;
    private TextView emptyView;
    private TextView titleView; // 新增标题视图引用
    private ImageView playModeImageView; // 用于切换播放模式的图标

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
        playModeImageView = view.findViewById(R.id.iv_play_mode); // 获取播放模式图标

        // 设置RecyclerView布局管理器
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setHasFixedSize(true);

        // 获取ViewModel实例
        musicPlayViewModel = MusicPlayViewModel.getInstance();;

        // 初始化适配器
        adapter = new PlaylistAdapter(new PlaylistAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                musicPlayViewModel.setCurrentMusicIndex(position);
                dismiss(); // 关闭底部菜单
            }

            @Override
            public void onDeleteClick(int position) {
                if (musicPlayViewModel.getPlayList() != null) {
                    // 调用 ViewModel 中的删除方法，并让它自动处理播放逻辑
                    musicPlayViewModel.removeMusicAtAndPlayNext(position);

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
        // 观察循环模式变化
        musicPlayViewModel.getLoopModeLiveData().observe(this, loopMode -> {
            switch (loopMode) {
                case MusicPlayViewModel.REPEAT_ALL:
                    playModeImageView.setImageResource(R.drawable.ic_constant);  // 顺序播放图标
                    break;
                case MusicPlayViewModel.REPEAT_ONE:
                    playModeImageView.setImageResource(R.drawable.ic_single);     // 全部循环图标
                    break;
                case MusicPlayViewModel.SHUFFLE:
                    playModeImageView.setImageResource(R.drawable.ic_random);     // 单曲循环图标
                    break;
            }
        });
        // 初始化空状态和标题计数
        updateEmptyViewVisibility();
        updateTitleWithCount();
        // 设置播放模式点击切换
        playModeImageView.setOnClickListener(v -> {
            musicPlayViewModel.toggleLoopMode(); // 切换播放模式
        });
        return view;
    }

    private void updateAdapter() {
        PlayList playList = musicPlayViewModel.getPlayList();
        int currentIndex = musicPlayViewModel.getPlayList().getCurrentIndex();

        // 打印 PlayList 和当前音乐索引
        Log.d(TAG, "updateAdapter called");
        Log.d(TAG, "Current PlayList: " + (playList != null ? playList.toString() : "null"));
        Log.d(TAG, "Current Index: " + currentIndex);

        if (playList != null) {
            Log.d(TAG, "PlayList is not null, setting data to adapter");
            // 打印播放列表的大小
            Log.d(TAG, "PlayList size: " + playList.size());
            adapter.setData(playList, currentIndex);
        } else {
            Log.d(TAG, "PlayList is null, clearing adapter data");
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