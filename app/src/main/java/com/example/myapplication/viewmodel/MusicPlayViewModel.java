package com.example.myapplication.viewmodel;

import android.graphics.Color;
import android.util.Log;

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
    public static final int NORMAL = 0;        // 顺序播放
    public static final int REPEAT_ALL = 1;    // 全部循环
    public static final int REPEAT_ONE = 2;    // 单曲循环

    // 当前播放模式
    private final MutableLiveData<Integer> loopModeLiveData;


    // 播放列表数据（直接引用单例实例）
    private final MutableLiveData<PlayList> playListLiveData;
    // 当前播放音乐索引
    private final MutableLiveData<Integer> currentMusicIndexLiveData;
    // 播放状态（播放/暂停）
    private final MutableLiveData<Boolean> isPlayingLiveData;
    // 当前播放进度（毫秒）
    private final MutableLiveData<Integer> currentPositionLiveData;
    // 音乐总时长（毫秒）
    private final MutableLiveData<Integer> durationLiveData;
    // 背景颜色
    private final MutableLiveData<Integer> backgroundcolorLiveData;

    // 音乐播放器实例
    private MusicPlayer musicPlayer;

    public MusicPlayViewModel() {
        // 初始化LiveData，直接关联PlayList单例
        playListLiveData = new MutableLiveData<>(PlayList.getInstance());
        currentMusicIndexLiveData = new MutableLiveData<>(DEFAULT_INDEX);
        isPlayingLiveData = new MutableLiveData<>(false);
        currentPositionLiveData = new MutableLiveData<>(DEFAULT_INDEX);
        durationLiveData = new MutableLiveData<>(DEFAULT_DURATION);
        loopModeLiveData = new MutableLiveData<>(NORMAL); // 默认顺序播放
        backgroundcolorLiveData = new MutableLiveData<>(Color.BLACK);
    }

    /**
     * 初始化音乐播放器
     *
     * @param player 音乐播放器实例
     */
    public void initMusicPlayer(MusicPlayer player) {
        this.musicPlayer = player;
        // 设置音乐准备完成监听器，更新总时长
        musicPlayer.setOnMusicPreparedListener(duration -> {
            Log.d(TAG, "Music prepared, duration: " + duration);
            durationLiveData.setValue(duration);
        });
    }

    /* ====================== 播放列表相关 ====================== */

    /**
     * 获取播放列表LiveData
     *
     * @return 播放列表LiveData对象
     */
    public LiveData<PlayList> getPlayListLiveData() {
        return playListLiveData;
    }

    /**
     * 获取当前播放列表实例
     *
     * @return PlayList单例实例
     */
    public PlayList getPlayList() {
        return playListLiveData.getValue();
    }

    /* ====================== 播放状态相关 ====================== */

    /**
     * 获取当前音乐索引LiveData
     *
     * @return 音乐索引LiveData对象
     */
    public LiveData<Integer> getCurrentMusicIndexLiveData() {
        return currentMusicIndexLiveData;
    }

    /**
     * 设置当前播放音乐索引
     *
     * @param index 音乐索引（自动校验有效性）
     */
    public void setCurrentMusicIndex(int index) {
        if (isValidIndex(index)) {
            currentMusicIndexLiveData.setValue(index);
            playCurrentMusic(); // 切换索引后自动播放
        } else {
            Log.w(TAG, "Invalid music index: " + index + ", list size: " + (getPlayList() != null ? getPlayList().size() : 0));
        }
    }

    /**
     * 设置当前背景颜色
     *
     * @param color 背景颜色
     */
    public void setBackgroundColor(int color) {
        backgroundcolorLiveData.setValue(color);
    }

    /**
     * 获取当前播放音乐
     *
     * @return 当前播放的MusicInfo对象，若无则返回null
     */
    public MusicInfo getCurrentMusic() {
        PlayList list = getPlayList();
        Integer index = currentMusicIndexLiveData.getValue();
        return list != null && index != null ? list.getMusicAtIndex(index) : null;
    }

    /**
     * 检查索引是否有效
     *
     * @param index 待检查的索引值
     * @return 有效返回true，否则false
     */
    private boolean isValidIndex(int index) {
        PlayList list = getPlayList();
        return list != null && index >= 0 && index < list.size();
    }

    /* ====================== 播放控制相关 ====================== */

    /**
     * 切换播放/暂停状态
     */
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

    /**
     * 暂停音乐播放
     */
    private void pauseMusic() {
        if (musicPlayer != null) {
            musicPlayer.pauseMusic();
            isPlayingLiveData.setValue(false);
            Log.d(TAG, "Music paused.");
        }
    }

    /**
     * 开始播放音乐
     */
    private void startMusic() {
        PlayList list = getPlayList();
        if (list != null && list.size() > 0) {
            if (currentPositionLiveData.getValue() != null && currentPositionLiveData.getValue() > 0) {
                // 有进度时继续播放
                musicPlayer.togglePlayPause();
            } else {
                // 无进度时播放当前索引音乐
                playCurrentMusic();
            }
            isPlayingLiveData.setValue(true);
            Log.d(TAG, "Music started.");
        }
    }

    /**
     * 播放当前索引音乐
     */
    private void playCurrentMusic() {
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

    /**
     * 播放下一首音乐（支持循环）
     */
    public void playNext() {
        if (isValidIndex(currentMusicIndexLiveData.getValue())) {
            PlayList list = getPlayList();
            int newIndex;
            switch (loopModeLiveData.getValue()) {
                case REPEAT_ALL:
                    newIndex = (currentMusicIndexLiveData.getValue() + 1) % list.size();
                    break;
                case REPEAT_ONE:
                    newIndex = currentMusicIndexLiveData.getValue();  // 单曲循环，当前音乐不变
                    break;
                default:
                    newIndex = (currentMusicIndexLiveData.getValue() + 1) % list.size();
                    break;
            }
            setCurrentMusicIndex(newIndex);
            Log.d(TAG, "Playing next music, index: " + newIndex);
        }
    }

    /**
     * 播放上一首音乐（支持循环）
     */
    public void playPrevious() {
        if (isValidIndex(currentMusicIndexLiveData.getValue())) {
            PlayList list = getPlayList();
            int size = list.size();
            int newIndex;
            switch (loopModeLiveData.getValue()) {
                case REPEAT_ALL:
                    newIndex = (currentMusicIndexLiveData.getValue() - 1 + size) % size;
                    break;
                case REPEAT_ONE:
                    newIndex = currentMusicIndexLiveData.getValue();  // 单曲循环，当前音乐不变
                    break;
                default:
                    newIndex = (currentMusicIndexLiveData.getValue() - 1 + size) % size;
                    break;
            }
            setCurrentMusicIndex(newIndex);
            Log.d(TAG, "Playing previous music, index: " + newIndex);
        }
    }

    /**
     * 更新播放进度
     *
     * @param progress 进度值（毫秒）
     */
    public void updateProgress(int progress) {
        currentPositionLiveData.setValue(progress);
        Log.d(TAG, "Progress updated: " + progress);
    }

    /* ====================== LiveData获取方法 ====================== */

    /**
     * 获取播放状态LiveData
     *
     * @return 播放状态LiveData对象
     */
    public LiveData<Boolean> getIsPlayingLiveData() {
        return isPlayingLiveData;
    }

    /**
     * 获取当前播放进度LiveData
     *
     * @return 进度LiveData对象（毫秒）
     */
    public LiveData<Integer> getCurrentPositionLiveData() {
        return currentPositionLiveData;
    }

    /**
     * 获取音乐总时长LiveData
     *
     * @return 总时长LiveData对象（毫秒）
     */
    public LiveData<Integer> getDurationLiveData() {
        return durationLiveData;
    }

    /**
     * 获取LoopMode
     *
     * @return 模仿模式 loopModeLiveData
     */
    public LiveData<Integer> getLoopModeLiveData(){
        return loopModeLiveData;
    }

    /**
     * 获取当前播放的时间（毫秒）
     * @return 当前播放时间（毫秒）
     */
    public long getCurrentTime() {
        return musicPlayer.getCurrentPosition();
    }

    /**
     * 获取当前背景颜色（毫秒）
     * @return 当前背景颜色
     */
    public MutableLiveData<Integer> getBackgroundColorLiveData() {
        return backgroundcolorLiveData;
    }

    /* ====================== 资源释放 ====================== */

    @Override
    protected void onCleared() {
        super.onCleared();
        if (musicPlayer != null) {
            musicPlayer.release();
            Log.d(TAG, "Music player released.");
        }
    }

    /* ===================== 切换播放模式  ================== */

    /**
     * 切换播放模式（顺序播放、全部循环、单曲循环）
     */
    public void toggleLoopMode() {
        int currentMode = loopModeLiveData.getValue() != null ? loopModeLiveData.getValue() : NORMAL;
        int newMode;
        switch (currentMode) {
            case NORMAL:
                newMode = REPEAT_ALL;  // 从顺序播放切换到全部循环
                break;
            case REPEAT_ALL:
                newMode = REPEAT_ONE;  // 从全部循环切换到单曲循环
                break;
            default:
                newMode = NORMAL;      // 从单曲循环切换到顺序播放
                break;
        }
        loopModeLiveData.setValue(newMode);
    }
}