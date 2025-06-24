package com.example.myapplication.adapter;

import static android.content.ContentValues.TAG;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.myapplication.R;
import com.example.myapplication.activities.MusicPlayActivity;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicHomeViewModel;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.adapter.BannerImageAdapter;
import com.youth.banner.holder.BannerImageHolder;

import java.util.ArrayList;
import java.util.List;

public class ImageBannerAdapter extends BannerAdapter<MusicInfo, ImageBannerAdapter.CardHolder> {
    private Context context;
    private MusicHomeViewModel musicHomeViewModel;

    public ImageBannerAdapter(List<MusicInfo> data, Context context, MusicHomeViewModel musicHomeViewModel) {
        super(data);
        this.context = context;
        this.musicHomeViewModel = musicHomeViewModel;
    }

    // 实现 onCreateHolder(ViewGroup, int) 方法
    @Override
    public ImageBannerAdapter.CardHolder onCreateHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.banner_card_item, parent, false);
        return new ImageBannerAdapter.CardHolder(view);
    }

    @Override
    public void onBindView(ImageBannerAdapter.CardHolder holder, MusicInfo data, int position, int size) {
        // 加载图片
        Glide.with(holder.itemView)
                .load(data.getCoverUrl())
                .centerCrop()
                .into(holder.imageView);

        // 设置标题和描述
        holder.titleView.setText(data.getMusicName());
        holder.authorView.setText(data.getAuthor());

        // 为图标添加点击事件，跳转到播放界面并播放该音乐，同时添加到播放列表
        holder.imageView.setOnClickListener(v -> {
            Log.d(TAG, "点击图片，添加音乐到播放列表并跳转播放界面");

            // 获取当前播放列表和索引
            List<MusicInfo> playList = musicHomeViewModel.getPlayListLiveData().getValue();

            // 插入音乐到当前位置
            musicHomeViewModel.insertMusicAtCurrentPosition(data);


            // 跳转播放界面
            Intent intent = new Intent(context, MusicPlayActivity.class);
            if (playList != null) {
                intent.putParcelableArrayListExtra("playList", new ArrayList<>(playList));
            }
            context.startActivity(intent);
        });

        // 为增加图标添加点击事件，显示增加至候选的弹窗
        holder.addMusicIcon.setOnClickListener(v -> {
            showAddToCandidateDialog(data);
        });
    }

    private void showMusicNameDialog(String musicName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("音乐名称")
                .setMessage(musicName)
                .setPositiveButton("确定", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showAddToCandidateDialog(MusicInfo musicInfo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("增加至候选")
                .setMessage("是否将 " + musicInfo.getMusicName() + " 增加至候选？")
                .setPositiveButton("是", (dialog, which) -> {
                    if (musicHomeViewModel != null) {
                        musicHomeViewModel.addMusicToEndOfPlayList(musicInfo);
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("否", (dialog, which) -> dialog.dismiss())
                .show();
    }

    class CardHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleView;
        TextView authorView;
        ImageView addMusicIcon;

        public CardHolder(View view) {
            super(view);
            imageView = view.findViewById(R.id.card_image);
            titleView = view.findViewById(R.id.card_title);
            authorView = view.findViewById(R.id.card_author);
            addMusicIcon = view.findViewById(R.id.add_music_icon);
        }
    }
}