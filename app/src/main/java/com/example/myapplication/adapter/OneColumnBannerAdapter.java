package com.example.myapplication.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicHomeViewModel;
import com.youth.banner.adapter.BannerAdapter;
import java.util.List;

public class OneColumnBannerAdapter extends BannerAdapter<MusicInfo, OneColumnBannerAdapter.OneColumnCardHolder> {

    private Context context;
    private MusicHomeViewModel musicHomeViewModel;

    public OneColumnBannerAdapter(List<MusicInfo> data, Context context, MusicHomeViewModel musicHomeViewModel) {
        super(data);
        this.context = context;
        this.musicHomeViewModel = musicHomeViewModel;
    }

    @Override
    public OneColumnCardHolder onCreateHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.banner_card_item, parent, false);
        return new OneColumnCardHolder(view);
    }

    @Override
    public void onBindView(OneColumnCardHolder holder, MusicInfo data, int position, int size) {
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
                        musicHomeViewModel.addMusicToPlayList(musicInfo);
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("否", (dialog, which) -> dialog.dismiss())
                .show();
    }

    class OneColumnCardHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleView;
        TextView authorView;
        ImageView addMusicIcon;

        public OneColumnCardHolder(View view) {
            super(view);
            imageView = view.findViewById(R.id.card_image);
            titleView = view.findViewById(R.id.card_title);
            authorView = view.findViewById(R.id.card_author);
            addMusicIcon = view.findViewById(R.id.add_music_icon);
        }
    }
}