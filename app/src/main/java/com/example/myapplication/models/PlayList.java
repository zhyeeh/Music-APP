package com.example.myapplication.models;

import java.util.ArrayList;
import java.util.List;

// 播放列表类
public class PlayList {
    private List<MusicInfo> musicList;

    public PlayList() {
        this.musicList = new ArrayList<>();
    }

    public List<MusicInfo> getMusicList() {
        return musicList;
    }

    public void addMusic(MusicInfo musicInfo) {
        musicList.add(musicInfo);
    }
}