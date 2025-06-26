package com.example.myapplication.player;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;

import java.io.IOException;

public class MusicPlayer {

    private static MediaPlayer mediaPlayer;
    private Context context;
    private static boolean isPlaying = false;  // 用来表示播放器是否正在播放

    private static boolean isStarting = false;  // 用来表示播放器是否正在播放
    private boolean isLooping = false;  // 是否循环播放
    private static int currentPosition = 0;  // 当前播放进度
    private Handler progressHandler = new Handler();
    private AudioManager audioManager;  // 用于获取和控制音量
    private static MusicPlayer instance;  // 单例实例
    // 新增接口，用于回调音乐准备完成事件
    public interface OnMusicPreparedListener {
        void onPrepared(int duration);
    }

    // 新增接口，用于回调音乐播放完成事件
    public interface OnMusicCompletionListener {
        void onCompletion();
    }


    private OnMusicPreparedListener onMusicPreparedListener;
    private OnMusicCompletionListener onMusicCompletionListener;

    public void setOnMusicPreparedListener(OnMusicPreparedListener listener) {
        this.onMusicPreparedListener = listener;
    }
    public void setOnMusicCompletionListener(OnMusicCompletionListener listener) {
        this.onMusicCompletionListener = listener;
    }
    public MusicPlayer(Context context) {
        this.context = context.getApplicationContext();
        mediaPlayer = new MediaPlayer();
        audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        // 设置完成监听器来支持循环播放
        mediaPlayer.setOnCompletionListener(mp -> {

            if (isPlaying) { // 检查是否正在播放
                if (isLooping) {
                    // 如果开启了循环播放，重新播放当前歌曲
                    mediaPlayer.seekTo(0);
                    mediaPlayer.start();
                } else {
                    stopMusic();  // 否则停止播放
                    // 触发音乐播放完成回调
                    if (onMusicCompletionListener != null) {
                        onMusicCompletionListener.onCompletion();
                    }
                }
            }

        });
    }
    // 获取单例实例
    public static synchronized MusicPlayer getInstance(Context context) {
        if (instance == null) {
            instance = new MusicPlayer(context.getApplicationContext());  // 使用应用上下文，避免内存泄漏
        }
        return instance;
    }

    // 播放音乐
    public void playMusic(String musicUrl) {
        try {
            if (isPlaying) {
                mediaPlayer.stop();
                isPlaying = false;
            }
            mediaPlayer.reset();
            mediaPlayer.setDataSource(musicUrl);
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                isPlaying = true;
                currentPosition = 0;
                startProgressUpdater();

                // 触发音乐准备完成回调，并传递音乐时长
                if (onMusicPreparedListener != null) {
                    onMusicPreparedListener.onPrepared(mp.getDuration());
                }
            });
            mediaPlayer.prepareAsync(); // 异步准备
        } catch (IOException e) {
            e.printStackTrace();
            // 添加错误提示
            Toast.makeText(context, "播放失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // 暂停音乐
    public void pauseMusic() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPlaying = false;  // 设置为暂停
            currentPosition = mediaPlayer.getCurrentPosition();
        }
    }

    // 播放/暂停切换
    public void togglePlayPause() {
        if (isPlaying) {
            pauseMusic();
        } else {
            if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.seekTo(currentPosition);
                mediaPlayer.start();
                isPlaying = true;  // 设置为正在播放
            }
        }
    }

    // 停止播放
    public static void stopMusic() {
        if (isPlaying) {
            mediaPlayer.stop();
            isPlaying = false;  // 设置为停止
            currentPosition = 0;
        }
    }

    // 跳转到下一首
    public void nextSong(String musicUrl) {
        stopMusic();
        playMusic(musicUrl);
    }

    // 获取当前播放进度
    public static int getCurrentPosition() {
        return mediaPlayer.getCurrentPosition();
    }

    public int getDuration() {
        if (mediaPlayer != null) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }


    // 启动进度更新
    private void startProgressUpdater() {
        progressHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer.isPlaying()) {
                    currentPosition = mediaPlayer.getCurrentPosition();
                    progressHandler.postDelayed(this, 1000);  // 每秒更新一次
                }
            }
        }, 1000);
    }

    // 设置循环播放模式
    public void setLooping(boolean looping) {
        isLooping = looping;
    }

    // 获取循环播放模式
    public boolean isLooping() {
        return isLooping;
    }

    // 创建 isPlaying 方法来返回播放状态
    public static boolean isPlaying() {
        return isPlaying;
    }

    // 添加 getMediaPlayer 方法
    public static MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }
    /**
     * 释放 MediaPlayer 资源
     */
    public void release() {
        try {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.reset();
                mediaPlayer.release();
                mediaPlayer = null;
            }
            progressHandler.removeCallbacksAndMessages(null);
            isPlaying = false;
            currentPosition = 0;
        } catch (Exception e) {
            Log.e("MusicPlayer", "释放资源失败", e);
        } finally {

        }
    }
}
