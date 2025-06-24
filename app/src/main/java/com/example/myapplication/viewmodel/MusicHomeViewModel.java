package com.example.myapplication.viewmodel;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.myapplication.models.HomePageInfo;
import com.example.myapplication.models.MusicHomePageResponse;
import com.example.myapplication.models.MusicInfo;
import com.example.myapplication.models.PlayList;
import com.example.myapplication.repository.MusicHomeRepository;

import android.app.Application;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * MusicHomeViewModel 类用于管理音乐主页的数据获取和状态，继承自 AndroidViewModel 以持有 Application 上下文。
 * 该类使用 LiveData 来存储和更新音乐主页的响应数据，支持分页数据的获取，并能判断是否为最后一页。
 */
public class MusicHomeViewModel extends AndroidViewModel {
    private static final String TAG = "MusicHomeViewModel";
    // 用于存储音乐主页响应数据的 MutableLiveData 对象，可被观察以更新 UI
    private MutableLiveData<MusicHomePageResponse> musicHomePageResponseLiveData;
    // 当前请求的页码，初始值为 0
    private int currentPage = 0;
    // 存储不同类型的音乐列表
    private List<MusicInfo> bannerMusicList = new ArrayList<>();
    private List<MusicInfo> cardMusicList = new ArrayList<>();
    private List<MusicInfo> oneColumnMusicList = new ArrayList<>();
    private List<MusicInfo> twoColumnsMusicList = new ArrayList<>();
    private MutableLiveData<List<MusicInfo>> playListLiveData = new MutableLiveData<>(new ArrayList<>());
    // 标记是否为最后一页
    private MutableLiveData<Boolean> isLastPageLiveData = new MutableLiveData<>(false);
    // 当前播放音乐的索引
    private MutableLiveData<Integer> currentMusic = new MutableLiveData<>(0);
    private MutableLiveData<Boolean> isMusicPaused = new MutableLiveData<>(false);

    /**
     * 构造函数，接收 Application 实例。
     * 初始化 MutableLiveData 对象，用于存储音乐主页的响应数据。
     *
     * @param application 应用程序的 Application 实例，用于提供全局上下文
     */
    public MusicHomeViewModel(Application application) {
        super(application);
        // 初始化 MutableLiveData 对象
        musicHomePageResponseLiveData = new MutableLiveData<>();
    }

    /**
     * 获取 Banner 音乐列表
     *
     * @return Banner 音乐列表
     */
    public List<MusicInfo> getBannerMusicList() {
        return bannerMusicList;
    }

    /**
     * 获取横滑大卡音乐列表
     *
     * @return 横滑大卡音乐列表
     */
    public List<MusicInfo> getCardMusicList() {
        return cardMusicList;
    }

    /**
     * 获取每日推荐音乐列表
     *
     * @return 每日推荐音乐列表
     */
    public List<MusicInfo> getOneColumnMusicList() {
        return oneColumnMusicList;
    }

    /**
     * 获取一行两列音乐列表
     *
     * @return 一行两列音乐列表
     */
    public List<MusicInfo> getTwoColumnsMusicList() {
        return twoColumnsMusicList;
    }

    /**
     * 获取是否为最后一页的 LiveData
     *
     * @return 是否为最后一页的 LiveData
     */
    public LiveData<Boolean> getIsLastPageLiveData() {
        return isLastPageLiveData;
    }


    // 获取播放列表的 LiveData
    public LiveData<List<MusicInfo>> getPlayListLiveData() {
        return playListLiveData;
    }

    /**
     * 获取存储音乐主页响应数据的 LiveData 对象。
     * 外部类可以通过观察这个 LiveData 对象来获取数据更新。
     *
     * @return 存储音乐主页响应数据的 LiveData 对象
     */
    public LiveData<MusicHomePageResponse> getMusicHomePageResponseLiveData() {
        return musicHomePageResponseLiveData;
    }

    public MutableLiveData<Boolean> getIsMusicPaused() {
        return isMusicPaused;
    }

    public void setIsMusicPaused(boolean paused) {
        isMusicPaused.setValue(paused);
    }

    /**
     * 发起获取音乐主页数据的请求。
     * 调用 MusicHomeRepository 类的方法来执行网络请求，并设置回调处理请求结果。
     *
     * @param current 当前请求的页码
     * @param size    每页请求的数据数量
     */
    public void fetchMusicHomePage(int current, int size) {
        // 更新当前页码
        this.currentPage = current;
        // 调用 MusicHomeRepository 的方法获取音乐主页数据，并传入回调接口
        MusicHomeRepository.getInstance(getApplication()).getMusicHomePage(current, size, new MusicHomeRepository.OnMusicHomePageCallback() {
            /**
             * 当网络请求成功时调用此方法。
             * 将获取到的音乐主页响应数据设置到 MutableLiveData 中，触发观察者更新 UI。
             *
             * @param response 包含音乐主页数据的响应对象
             */
            @Override
            public void onSuccess(MusicHomePageResponse response) {
                // 处理响应数据
                processResponseData(response);
                // 判断是否为最后一页
                boolean isLast = isLastPage(response);
                isLastPageLiveData.setValue(isLast);
                // 将成功获取到的响应数据设置到 LiveData 中
                musicHomePageResponseLiveData.setValue(response);
            }

            /**
             * 当网络请求失败时调用此方法。
             * 将 MutableLiveData 的值设置为 null，通知观察者请求失败。
             *
             * @param error 表示请求失败原因的 Throwable 对象
             */
            @Override
            public void onError(Throwable error) {
                // 请求失败时，将 LiveData 的值设为 null
                musicHomePageResponseLiveData.setValue(null);
            }
        });
    }

    /**
     * 获取当前请求的页码。
     *
     * @return 当前请求的页码
     */
    public int getCurrentPage() {
        return currentPage;
    }

    /**
     * 判断当前获取的数据是否为最后一页。
     * 通过比较当前页码和总页数来确定是否为最后一页。
     *
     * @param response 包含音乐主页数据的响应对象
     * @return 如果是最后一页返回 true，否则返回 false
     */
    public boolean isLastPage(MusicHomePageResponse response) {
        // 检查响应对象和分页数据是否为空
        if (response != null && response.getData() != null) {
            // 比较当前页码和总页数，判断是否为最后一页
            return response.getData().getCurrent() >= response.getData().getPages();
        }
        // 响应或分页数据为空时，默认不是最后一页
        return false;
    }

    /**
     * 处理音乐主页响应数据
     *
     * @param response 音乐主页响应数据
     */
    private void processResponseData(MusicHomePageResponse response) {
        if (response.getData().getCurrent() == 1) {
            // 下拉刷新时，清空 Banner、横滑大卡和每日推荐的数据
            bannerMusicList.clear();
            cardMusicList.clear();
            oneColumnMusicList.clear();
            twoColumnsMusicList.clear();
        }

        if (response.getData() != null && response.getData().getRecords() != null) {
            for (HomePageInfo info : response.getData().getRecords()) {
                if (info.getMusicInfoList() != null) {
                    if (info.getStyle() == 1) { // Banner 模块
                        bannerMusicList.addAll(info.getMusicInfoList());
                    } else if (info.getStyle() == 2) { // 横滑大卡模块（推荐好歌）
                        cardMusicList.addAll(info.getMusicInfoList());
                    } else if (info.getStyle() == 3) { // 每日推荐模块
                        oneColumnMusicList.addAll(info.getMusicInfoList());
                    } else if (info.getStyle() == 4) { // 一行两列模块（热门金曲）
                        twoColumnsMusicList.addAll(info.getMusicInfoList());
                    }
                }
            }
        }
    }


    // 向播放列表中添加音乐
    public void addMusicToPlayList(MusicInfo musicInfo) {
        List<MusicInfo> currentList = playListLiveData.getValue();
        if (currentList == null) {
            currentList = new ArrayList<>();
        }
        currentList.add(musicInfo);
        playListLiveData.setValue(currentList);
    }

    // 向播放列表的指定位置插入音乐
    public void insertMusicToPlayList(MusicInfo musicInfo, int insertIndex) {
        List<MusicInfo> currentList = playListLiveData.getValue();
        Log.d(TAG, "准备插入音乐，当前播放列表大小: " + (currentList != null ? currentList.size() : 0));
        Log.d(TAG, "插入位置: " + insertIndex);
        if (currentList == null) {
            currentList = new ArrayList<>();
        }

        if (insertIndex >= 0 && insertIndex <= currentList.size()) {
            // 创建一个新的列表
            List<MusicInfo> newPlayList = new ArrayList<>(currentList);
            newPlayList.add(insertIndex, musicInfo);

            playListLiveData.setValue(newPlayList);
            //printPlayList();
        }
    }


    // 获取当前播放音乐的索引
    public LiveData<Integer> getCurrentMusic() {
        return currentMusic;
    }

    // 设置当前播放音乐的索引
    public void setCurrentMusic(int index) {
        currentMusic.setValue(index);
    }
}