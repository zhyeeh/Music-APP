package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.LrcParser;

import java.util.List;

public class LyricAdapter extends RecyclerView.Adapter<LyricAdapter.LyricViewHolder> {

    private List<LrcParser.LrcLine> lyrics;
    private int currentPosition = -1;

    public LyricAdapter(List<LrcParser.LrcLine> lyrics) {
        this.lyrics = lyrics;
    }

    // 更新歌词数据
    public void setLyrics(List<LrcParser.LrcLine> lyrics) {
        this.lyrics = lyrics;
        notifyDataSetChanged(); // 更新 RecyclerView
    }

    // 设置当前高亮的歌词位置
    public void setCurrentPosition(int position) {
        this.currentPosition = position;
        notifyDataSetChanged(); // 更新 RecyclerView
    }

    @NonNull
    @Override
    public LyricViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lyric, parent, false);
        return new LyricViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LyricViewHolder holder, int position) {
        LrcParser.LrcLine lyric = lyrics.get(position);
        holder.lyricTextView.setText(lyric.getText());

        // 高亮当前播放的歌词
        if (position == currentPosition) {
            holder.lyricTextView.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.colorAccent)); // 高亮颜色
        } else {
            holder.lyricTextView.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.white)); // 普通颜色
        }
    }

    @Override
    public int getItemCount() {
        return lyrics != null ? lyrics.size() : 0;
    }

    static class LyricViewHolder extends RecyclerView.ViewHolder {
        TextView lyricTextView;

        public LyricViewHolder(View itemView) {
            super(itemView);
            lyricTextView = itemView.findViewById(R.id.tv_lyric);
        }
    }
}
