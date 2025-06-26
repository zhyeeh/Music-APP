package com.example.myapplication.models;

import android.graphics.Color;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

// 播放列表类，设计成单例模式
public class PlayList {
    private static final String TAG = "PlayList";
    private static PlayList instance;
    private List<MusicInfo> musicList;
    private int currentIndex = 0; // 当前播放的音乐索引


    // 私有构造函数
    private PlayList() {
        this.musicList = new ArrayList<>();
    }

    // 获取单例实例
    public static synchronized PlayList getInstance() {
        if (instance == null) {
            instance = new PlayList();
        }
        return instance;
    }

    // 获取播放列表
    public List<MusicInfo> getMusicList() {
        return musicList;
    }

    // 获取播放列表大小
    public int size() {
        return musicList.size();
    }

    // 在尾部添加音乐，确保每首歌曲只出现一次
    public void addMusicToEnd(MusicInfo musicInfo) {
        if (!musicList.contains(musicInfo)) {
            musicList.add(musicInfo);
        }
    }

    // 在当前位置插入音乐
    public void insertMusicAtCurrentPosition(MusicInfo musicInfo) {
        if (musicList.contains(musicInfo)) {
            // 如果音乐已经存在，将索引更新为该音乐所在的位置
            currentIndex = musicList.indexOf(musicInfo);
            Log.d(TAG, "Music already exists. Updated currentIndex to: " + currentIndex);
        } else {
            // 如果音乐不存在，则在当前播放位置插入
            if (currentIndex >= 0 && currentIndex < musicList.size()) {
                musicList.add(currentIndex, musicInfo);
                Log.d(TAG, "Inserted music at current position: " + currentIndex);
            } else {
                // 如果索引无效，则添加到尾部
                musicList.add(musicInfo);
                Log.d(TAG, "Inserted music at the end of the list");
            }
        }
        // 更新 PlayList
        //playListLiveData.setValue(this);
    }


    // 删除指定位置的音乐
    public void removeMusicAt(int index) {
        if (index >= 0 && index < musicList.size()) {
            musicList.remove(index);
            if (index < currentIndex) {
                currentIndex--;
            } else if (index == currentIndex && musicList.isEmpty()) {
                currentIndex = 0; // 如果列表为空，重置索引
            } else if (index == currentIndex) {
                currentIndex = Math.min(currentIndex, musicList.size() - 1);
            }
        }
    }

    // 删除当前播放的音乐
    public void removeCurrentMusic() {
        removeMusicAt(currentIndex);
    }

    // 获取指定音乐
    public MusicInfo getMusicAtIndex(int index) {
        if (index >= 0 && index < musicList.size()) {
            return musicList.get(index);
        }
        return null;
    }

    // 获取当前播放的音乐
    public MusicInfo getCurrentMusic() {
        if (!musicList.isEmpty() && currentIndex >= 0 && currentIndex < musicList.size()) {
            return musicList.get(currentIndex);
        }
        return null;
    }

    // 获取当前播放索引
    public int getCurrentIndex() {
        return currentIndex;
    }

    // 设置当前播放索引
    public void setCurrentIndex(int index) {
        if (index >= 0 && index < musicList.size()) {
            this.currentIndex = index;
        }
    }

    // 获取下一首音乐（支持循环）
    public MusicInfo getNextMusic(boolean isLoop) {
        if (musicList.isEmpty()) return null;

        if (isLoop) {
            currentIndex = (currentIndex + 1) % musicList.size();
        } else if (currentIndex < musicList.size() - 1) {
            currentIndex++;
        } else {
            return null; // 不是循环模式且已是最后一首
        }
        return musicList.get(currentIndex);
    }

    // 获取上一首音乐（支持循环）
    public MusicInfo getPreviousMusic(boolean isLoop) {
        if (musicList.isEmpty()) return null;

        if (isLoop) {
            currentIndex = (currentIndex - 1 + musicList.size()) % musicList.size();
        } else if (currentIndex > 0) {
            currentIndex--;
        } else {
            return null; // 不是循环模式且已是第一首
        }
        return musicList.get(currentIndex);
    }

    // 清空播放列表
    public void clear() {
        musicList.clear();
        currentIndex = 0;

    }


}
