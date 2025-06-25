package com.example.myapplication.models;

import android.graphics.Color;
import java.util.ArrayList;
import java.util.List;

// 播放列表类，设计成单例模式
public class PlayList {

    private static PlayList instance;
    private List<MusicInfo> musicList;
    private int currentIndex = 0; // 当前播放的音乐索引
    private int currentPosition = 0; // 当前播放进度（毫秒）
    private boolean isPlaying = false; // 播放状态
    private int backgroundColor = Color.BLACK; // 背景颜色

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

    // 获取当前播放进度
    public int getCurrentPosition() {
        return currentPosition;
    }

    // 设置播放进度
    public void setCurrentPosition(int position) {
        this.currentPosition = position;
    }

    // 获取播放状态
    public boolean getIsPlaying() {
        return isPlaying;
    }

    // 设置播放状态
    public void setIsPlaying(boolean isPlaying) {
        this.isPlaying = isPlaying;
    }

    // 获取背景颜色
    public int getBackgroundColor() {
        return backgroundColor;
    }

    // 设置背景颜色
    public void setBackgroundColor(int color) {
        this.backgroundColor = color;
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
        if (!musicList.contains(musicInfo)) {
            if (currentIndex >= 0 && currentIndex < musicList.size()) {
                musicList.add(currentIndex, musicInfo);
            } else {
                musicList.add(musicInfo); // 如果索引无效，则添加到尾部
            }
        }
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
        currentPosition = 0;
        isPlaying = false;
    }

    // 更新当前播放状态并设置播放进度
    public void updatePlayingState(boolean isPlaying, int position) {
        this.isPlaying = isPlaying;
        this.currentPosition = position;
    }
}
