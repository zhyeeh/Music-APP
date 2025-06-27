package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.models.PlayList;

import java.util.ArrayList;
import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.ViewHolder> {

    private List<MusicInfo> musicList = new ArrayList<>();
    private int currentPlayingPosition = -1;
    private OnItemClickListener onItemClickListener;

    public PlaylistAdapter(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.playlist_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        MusicInfo musicInfo = musicList.get(position);

        // 设置歌曲信息和序号
        holder.musicTitle.setText(String.format("%d. %s", position + 1, musicInfo.getMusicName()));
        holder.musicAuthor.setText(musicInfo.getAuthor());

        // 高亮显示当前播放的歌曲
        if (position == currentPlayingPosition) {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.gray
            ));
            holder.musicTitle.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.blue
            ));
            holder.musicAuthor.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.blue
            ));
        } else {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.white
            ));
            holder.musicTitle.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.black
            ));
            holder.musicAuthor.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.black
            ));
        }

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(position);
            }
        });

        // 设置删除按钮事件
        holder.deleteButton.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onDeleteClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }

    public void setData(PlayList playList, int currentPosition) {
        this.musicList.clear();
        if (playList != null) {
            for (int i = 0; i < playList.size(); i++) {
                MusicInfo music = playList.getMusicAtIndex(i);
                if (music != null) {
                    this.musicList.add(music);
                }
            }
        }
        this.currentPlayingPosition = currentPosition;
        notifyDataSetChanged();
    }

    public void clearData() {
        this.musicList.clear();
        this.currentPlayingPosition = -1;
        notifyDataSetChanged();
    }

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onDeleteClick(int position);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView musicTitle;
        TextView musicAuthor;
        Button deleteButton;

        public ViewHolder(View itemView) {
            super(itemView);
            musicTitle = itemView.findViewById(R.id.music_title);
            musicAuthor = itemView.findViewById(R.id.music_author);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}