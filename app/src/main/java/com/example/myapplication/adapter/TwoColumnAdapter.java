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
import com.example.myapplication.R;
import com.example.myapplication.activities.MusicPlayActivity;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.viewmodel.MusicHomeViewModel;

import java.util.ArrayList;
import java.util.List;

public class TwoColumnAdapter extends RecyclerView.Adapter<TwoColumnAdapter.CardHolder> {

    private Context context;
    private List<MusicInfo> oneColumnMusicList;
    private MusicHomeViewModel musicHomeViewModel;

    public TwoColumnAdapter(Context context, List<MusicInfo> oneColumnMusicList, MusicHomeViewModel musicHomeViewModel) {
        this.context = context;
        this.oneColumnMusicList = oneColumnMusicList;
        this.musicHomeViewModel = musicHomeViewModel;
    }

    @Override
    public CardHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.two_column_recycler_item, parent, false);
        return new CardHolder(view);
    }

    @Override
    public void onBindViewHolder(CardHolder holder, int position) {
        MusicInfo musicInfo = oneColumnMusicList.get(position);

        // 加载图片
        Glide.with(holder.itemView)
                .load(musicInfo.getCoverUrl())
                .centerCrop()
                .into(holder.imageView);

        // 设置标题和描述
        holder.titleView.setText(musicInfo.getMusicName());
        holder.authorView.setText(musicInfo.getAuthor());



        holder.imageView.setOnClickListener(v -> {
            Log.d(TAG, "点击图片，添加音乐到播放列表并跳转播放界面");

            // 获取当前播放列表和索引
            List<MusicInfo> playList = musicHomeViewModel.getPlayListLiveData().getValue();

            // 插入音乐到当前位置
            musicHomeViewModel.insertMusicAtCurrentPosition(musicInfo);


            // 跳转播放界面
            Intent intent = new Intent(context, MusicPlayActivity.class);
            if (playList != null) {
                intent.putParcelableArrayListExtra("playList", new ArrayList<>(playList));
            }
            context.startActivity(intent);
        });

        // 为增加图标添加点击事件，显示增加至候选的弹窗
        holder.addMusicIcon.setOnClickListener(v -> {
            showAddToCandidateDialog(musicInfo);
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

    @Override
    public int getItemCount() {
        return oneColumnMusicList.size();
    }

    class CardHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleView;
        TextView authorView;
        ImageView addMusicIcon;

        public CardHolder(View view) {
            super(view);
            imageView = view.findViewById(R.id.new_card_image);
            titleView = view.findViewById(R.id.new_card_title);
            authorView = view.findViewById(R.id.new_card_author);
            addMusicIcon = view.findViewById(R.id.new_add_music_icon);
        }
    }
}