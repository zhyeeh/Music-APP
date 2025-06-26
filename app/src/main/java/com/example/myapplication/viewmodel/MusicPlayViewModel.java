package com.example.myapplication.viewmodel;

import android.graphics.Color;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.models.PlayList;
import com.example.myapplication.player.MusicPlayer;

/**
 * 音乐播放ViewModel，负责管理播放状态、播放列表和音乐控制逻辑
 * 与PlayList数据结构深度集成，提供播放控制的LiveData观察能力
 */
public class MusicPlayViewModel extends ViewModel {
    private static final String TAG = "MusicPlayViewModel";
    private static final int DEFAULT_INDEX = 0;
    private static final int DEFAULT_DURATION = 0;

    // 播放模式
    public static final int REPEAT_ALL = 1;    // 全部循环
    public static final int REPEAT_ONE = 2;    // 单曲循环
    public static final int SHUFFLE = 3;       // 随机播放

    private final MutableLiveData<Integer> loopModeLiveData;

    private final MutableLiveData<PlayList> playListLiveData;
    private final MutableLiveData<Integer> currentMusicIndexLiveData;
    private final MutableLiveData<Boolean> isPlayingLiveData;
    private final MutableLiveData<Integer> currentPositionLiveData;
    private final MutableLiveData<Integer> durationLiveData;
    private final MutableLiveData<Integer> backgroundcolorLiveData;
    private final MutableLiveData<Boolean> isPlaylistEmptyLiveData;

    private MusicPlayer musicPlayer;
    // 单例实例
    private static MusicPlayViewModel instance;

    public MusicPlayViewModel() {
        // 初始化LiveData，直接关联PlayList单例
        playListLiveData = new MutableLiveData<>(PlayList.getInstance());
        currentMusicIndexLiveData = new MutableLiveData<>(DEFAULT_INDEX);
        isPlayingLiveData = new MutableLiveData<>(false);
        currentPositionLiveData = new MutableLiveData<>(DEFAULT_INDEX);
        durationLiveData = new MutableLiveData<>(DEFAULT_DURATION);
        loopModeLiveData = new MutableLiveData<>(REPEAT_ALL); // 默认循环播放
        backgroundcolorLiveData = new MutableLiveData<>(Color.BLACK);
        isPlaylistEmptyLiveData = new MutableLiveData<>(true);

        // 初始化播放列表状态
        updatePlaylistEmptyStatus();
    }

    // 单例方法
    public static synchronized MusicPlayViewModel getInstance() {
        if (instance == null) {
            instance = new MusicPlayViewModel();
        }
        return instance;
    }



    // 初始化音乐播放器
    public void initMusicPlayer(MusicPlayer player) {
        this.musicPlayer = player;
        musicPlayer.setOnMusicPreparedListener(duration -> {
            Log.d(TAG, "Music prepared, duration: " + duration);
            durationLiveData.setValue(duration);
        });
    }

    /* ====================== 播放列表相关 ====================== */
    public LiveData<PlayList> getPlayListLiveData() {

        return playListLiveData;
    }

    public PlayList getPlayList() {
        return playListLiveData.getValue();
    }

    /* ====================== 播放状态相关 ====================== */
    public LiveData<Integer> getCurrentMusicIndexLiveData() {
        return currentMusicIndexLiveData;
    }

    public void setCurrentMusicIndex(int index) {
        if (isValidIndex(index)) {
            currentMusicIndexLiveData.setValue(index);
            // 同步更新 PlayList 中的 currentIndex
            PlayList playList = getPlayList();
            if (playList != null) {
                playList.setCurrentIndex(index);
                playListLiveData.setValue(playList);  // 更新 playListLiveData
            }
            Log.d(TAG, "Current music index set to: " + currentMusicIndexLiveData.getValue());  // 打印当前更新后的索引
            Log.d(TAG, "Current music index set to: " +playListLiveData.getValue().getCurrentIndex());  // 打印当前更新后的索引
            playCurrentMusic(); // 切换索引后自动播放
        } else {
            Log.w(TAG, "Invalid music index: " + index + ", list size: " + (getPlayList() != null ? getPlayList().size() : 0));
        }
        updatePlaylistEmptyStatus();
    }

    public void setBackgroundColor(int color) {
        backgroundcolorLiveData.setValue(color);
    }

    public MusicInfo getCurrentMusic() {
        PlayList list = getPlayList();
        Integer index = currentMusicIndexLiveData.getValue();
        return list != null && index != null ? list.getMusicAtIndex(index) : null;
    }

    private boolean isValidIndex(int index) {
        PlayList list = getPlayList();
        return list != null && list.size() > 0 && index >= 0 && index < list.size();
    }

    /* ====================== 播放控制相关 ====================== */
    public void togglePlayPause() {
        if (musicPlayer == null) {
            Log.e(TAG, "Music player is not initialized.");
            return;
        }

        if (isPlayingLiveData.getValue() != null && isPlayingLiveData.getValue()) {
            pauseMusic();
        } else {
            startMusic();
        }
    }

    private void pauseMusic() {
        if (musicPlayer != null) {
            musicPlayer.pauseMusic();
            isPlayingLiveData.setValue(false);
            Log.d(TAG, "Music paused.");
        }
    }
    // 恢复播放音乐，不暂停
    public void resumeMusic() {
        if (musicPlayer != null && !isPlayingLiveData.getValue()) {
            musicPlayer.togglePlayPause(); // 如果音乐处于暂停状态，恢复播放
            isPlayingLiveData.setValue(true);
            Log.d(TAG, "Resuming music playback");
        }
    }
    public void startMusic() {
        PlayList list = getPlayList();
        if (list != null && list.size() > 0) {
            if (currentPositionLiveData.getValue() != null && currentPositionLiveData.getValue() > 0) {
                musicPlayer.togglePlayPause();
            } else {
                playCurrentMusic();
            }
            isPlayingLiveData.setValue(true);
            Log.d(TAG, "Music started.");
        }
    }

    public void playCurrentMusic() {
        if (musicPlayer == null || !isValidIndex(currentMusicIndexLiveData.getValue())) {
            Log.e(TAG, "Cannot play current music. Player or index is invalid.");
            return;
        }

        MusicInfo music = getCurrentMusic();
        if (music != null) {
            musicPlayer.playMusic(music.getMusicUrl());
            durationLiveData.setValue(musicPlayer.getDuration());
            isPlayingLiveData.setValue(true);
            Log.d(TAG, "Playing music: " + music.getMusicName());
        }
    }

    /* ====================== 播放模式相关 ====================== */
    public void playNext() {
        if (!isValidIndex(currentMusicIndexLiveData.getValue())) {
            return;
        }

        PlayList list = getPlayList();
        if (list == null || list.size() == 0) {
            return;
        }

        int newIndex;
        int currentMode = loopModeLiveData.getValue() != null ? loopModeLiveData.getValue() : REPEAT_ALL;

        switch (currentMode) {
            case REPEAT_ALL:
                newIndex = (currentMusicIndexLiveData.getValue() + 1) % list.size();
                break;
            case REPEAT_ONE:
                newIndex = currentMusicIndexLiveData.getValue();  // 单曲循环，当前音乐不变
                break;
            case SHUFFLE:
                // 随机播放逻辑
                int size = list.size();
                if (size > 1) {
                    int current = currentMusicIndexLiveData.getValue();
                    do {
                        newIndex = (int) (Math.random() * size);
                    } while (newIndex == current); // 确保不重复选择同一首歌
                } else {
                    newIndex = 0;
                }
                break;
            default:
                newIndex = currentMusicIndexLiveData.getValue() + 1;
                if (newIndex >= list.size()) {
                    stopPlayback();
                    return;
                }
                break;
        }

        setCurrentMusicIndex(newIndex);
        Log.d(TAG, "Playing next music, index: " + newIndex);
    }

    public void playPrevious() {
        if (!isValidIndex(currentMusicIndexLiveData.getValue())) {
            return;
        }

        PlayList list = getPlayList();
        if (list == null || list.size() == 0) {
            return;
        }

        int size = list.size();
        int newIndex;
        int currentMode = loopModeLiveData.getValue() != null ? loopModeLiveData.getValue() : REPEAT_ALL;

        switch (currentMode) {
            case REPEAT_ALL:
                newIndex = (currentMusicIndexLiveData.getValue() - 1 + size) % size;
                break;
            case REPEAT_ONE:
                newIndex = currentMusicIndexLiveData.getValue();  // 单曲循环，当前音乐不变
                break;
            case SHUFFLE:
                if (size > 1) {
                    int current = currentMusicIndexLiveData.getValue();
                    do {
                        newIndex = (int) (Math.random() * size);
                    } while (newIndex == current); // 确保不重复选择同一首歌
                } else {
                    newIndex = 0;
                }
                break;
            default:
                newIndex = currentMusicIndexLiveData.getValue() - 1;
                if (newIndex < 0) {
                    stopPlayback();
                    return;
                }
                break;
        }

        setCurrentMusicIndex(newIndex);
        Log.d(TAG, "Playing previous music, index: " + newIndex);
    }
    /**
     *
     * 删除指定位置的音乐并播放下一首
     * 用于播放列表的方法
     * @param position 要删除的音乐的位置
     */
    public void removeMusicAtAndPlayNext(int position) {
        PlayList playList = getPlayList();
        Integer currentIndex = currentMusicIndexLiveData.getValue();

        if (playList == null || currentIndex == null || position < 0 || position >= playList.size()) {
            Log.e(TAG, "Invalid position or empty playlist.");
            return;
        }

        // 删除指定位置的音乐
        playList.removeMusicAt(position);
        playListLiveData.setValue(playList); // 更新播放列表

        if (position == currentIndex) {
            // 删除的是当前播放的音乐
            if (playList.size() > 0) {
                // 删除当前歌曲后播放下一首
                removeCurrentAndPlayNext();
            } else {
                // 列表为空时停止播放
                stopPlayback();
            }
        } else if (position < currentIndex) {
            // 删除的歌曲在当前播放歌曲之前，更新索引
            setCurrentMusicIndex(currentIndex - 1);
        }

        // 更新播放列表状态（是否为空）
        updatePlaylistEmptyStatus();
    }

    /**
     * 删除当前音乐并播放下一首
     */
    private void removeCurrentAndPlayNext() {
        PlayList playList = getPlayList();
        Integer currentIndex = currentMusicIndexLiveData.getValue();

        if (playList == null || currentIndex == null || playList.size() == 0) {
            Log.e(TAG, "Cannot remove music. Playlist is empty or invalid.");
            return;
        }


        // 根据当前播放模式选择下一首
        int newIndex = -1;
        switch (loopModeLiveData.getValue()) {
            case REPEAT_ALL:
                newIndex = (currentIndex) % playList.size();
                break;
            case REPEAT_ONE:
                newIndex = currentIndex;
                break;
            case SHUFFLE:
                int size = playList.size();
                if (size > 1) {
                    do {
                        newIndex = (int) (Math.random() * size);
                    } while (newIndex == currentIndex); // 确保不重复选择当前音乐
                } else {
                    newIndex = 0;
                }
                break;
            default:
                Log.w(TAG, "Unknown loop mode, stopping playback.");
                return;
        }

        // 设置新的当前音乐索引，并播放
        setCurrentMusicIndex(newIndex);
        Log.d(TAG, "Music removed and next music started. New index: " + newIndex);
    }


    public void stopPlayback() {
        if (musicPlayer != null) {
            musicPlayer.stopMusic();
            isPlayingLiveData.setValue(false);
            currentPositionLiveData.setValue(0);
            Log.d(TAG, "Music playback stopped.");
        }
    }

    public void updateProgress(int progress) {
        currentPositionLiveData.setValue(progress);
        Log.d(TAG, "Progress updated: " + progress);
    }

    /* ====================== LiveData获取方法 ====================== */
    public LiveData<Boolean> getIsPlayingLiveData() {
        return isPlayingLiveData;
    }

    public LiveData<Integer> getCurrentPositionLiveData() {
        return currentPositionLiveData;
    }

    public LiveData<Integer> getDurationLiveData() {
        return durationLiveData;
    }

    public LiveData<Integer> getLoopModeLiveData(){
        return loopModeLiveData;
    }

    public long getCurrentTime() {
        return musicPlayer != null ? musicPlayer.getCurrentPosition() : 0;
    }

    public MutableLiveData<Integer> getBackgroundColorLiveData() {
        return backgroundcolorLiveData;
    }

    public LiveData<Boolean> getIsPlaylistEmptyLiveData() {
        return isPlaylistEmptyLiveData;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (musicPlayer != null) {
            musicPlayer.release();
            Log.d(TAG, "Music player released.");
        }
    }

    public void toggleLoopMode() {
        int currentMode = loopModeLiveData.getValue() != null ? loopModeLiveData.getValue() : REPEAT_ALL;
        int newMode;

        switch (currentMode) {
            case REPEAT_ALL:
                newMode = REPEAT_ONE;  // 从全部循环切换到单曲循环
                break;
            case REPEAT_ONE:
                newMode = SHUFFLE;     // 从单曲循环切换到随机播放
                break;
            case SHUFFLE:
                newMode = REPEAT_ALL;  // 从随机播放切换到全部循环
                break;
            default:
                newMode = REPEAT_ALL;  // 默认从全部循环开始
                break;
        }

        loopModeLiveData.setValue(newMode);
        Log.d(TAG, "Loop mode changed to: " + newMode);
    }

    private void updatePlaylistEmptyStatus() {
        PlayList list = getPlayList();
        boolean isEmpty = list == null || list.size() == 0;
        isPlaylistEmptyLiveData.setValue(isEmpty);
        Log.d(TAG, "Playlist empty status updated: " + isEmpty);
    }
}
