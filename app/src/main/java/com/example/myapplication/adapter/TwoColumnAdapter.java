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
import java.util.List;

public class TwoColumnAdapter extends RecyclerView.Adapter<TwoColumnAdapter.CardHolder> {

    private List<MusicInfo> data;
    private Context context;

    public TwoColumnAdapter(List<MusicInfo> data, Context context) {
        this.data = data;
        this.context = context;
    }

    @Override
    public CardHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.banner_card_item, parent, false);
        return new CardHolder(view);
    }

    @Override
    public void onBindViewHolder(CardHolder holder, int position) {
        MusicInfo musicInfo = data.get(position);
        // 加载图片
        Glide.with(holder.itemView)
                .load(musicInfo.getCoverUrl())
                .centerCrop()
                .into(holder.imageView);

        // 设置标题和描述
        holder.titleView.setText(musicInfo.getMusicName());
        holder.authorView.setText(musicInfo.getAuthor());

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            // 处理卡片点击
        });

        // 为图标添加点击事件，显示音乐名称
        holder.imageView.setOnClickListener(v -> {
            showMusicNameDialog(musicInfo.getMusicName());
        });

        // 为增加图标添加点击事件，显示增加至候选的弹窗
        holder.addMusicIcon.setOnClickListener(v -> {
            showAddToCandidateDialog(musicInfo.getMusicName());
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

    @Override
    public int getItemCount() {
        return data.size();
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