package com.example.myapplication.adapter;

import android.app.AlertDialog;
import android.content.Context;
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
import com.example.myapplication.models.MusicInfo;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.adapter.BannerImageAdapter;
import com.youth.banner.holder.BannerImageHolder;

import java.util.List;

public class ImageBannerAdapter extends BannerAdapter<MusicInfo, ImageBannerAdapter.CardHolder> {
    private Context context;

    public ImageBannerAdapter(List<MusicInfo> data, Context context) {
        super(data);
        this.context = context;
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

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            // 处理卡片点击
        });

        // 为图标添加点击事件，显示音乐名称
        holder.imageView.setOnClickListener(v -> {
            showMusicNameDialog(data.getMusicName());
        });

        // 为增加图标添加点击事件，显示增加至候选的弹窗
        holder.addMusicIcon.setOnClickListener(v -> {
            showAddToCandidateDialog(data.getMusicName());
        });
    }

    private void showMusicNameDialog(String musicName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("音乐名称")
                .setMessage(musicName)
                .setPositiveButton("确定", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showAddToCandidateDialog(String musicName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("增加至候选")
                .setMessage("是否将 " + musicName + " 增加至候选？")
                .setPositiveButton("是", (dialog, which) -> {
                    // 处理增加至候选的逻辑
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