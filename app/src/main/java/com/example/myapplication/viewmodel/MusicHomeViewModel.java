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
    private int currentPage = 0;  // 当前请求的页码
    private List<MusicInfo> bannerMusicList = new ArrayList<>();
    private List<MusicInfo> cardMusicList = new ArrayList<>();
    private List<MusicInfo> oneColumnMusicList = new ArrayList<>();
    private List<MusicInfo> twoColumnsMusicList = new ArrayList<>();

    // 播放列表LiveData（直接关联PlayList单例）
    private final MutableLiveData<List<MusicInfo>> playListLiveData;

    // 标记是否为最后一页
    private MutableLiveData<Boolean> isLastPageLiveData = new MutableLiveData<>(false);

    // 当前播放音乐的索引
    private MutableLiveData<Integer> currentMusic = new MutableLiveData<>(0);

    // 当前是否暂停
    private MutableLiveData<Boolean> isMusicPaused = new MutableLiveData<>(false);

    public MusicHomeViewModel(Application application) {
        super(application);
        // 初始化 MutableLiveData 对象
        musicHomePageResponseLiveData = new MutableLiveData<>();
        // 直接关联 PlayList 单例的音乐列表
        playListLiveData = new MutableLiveData<>(PlayList.getInstance().getMusicList());
    }

    // 获取 Banner 音乐列表
    public List<MusicInfo> getBannerMusicList() {
        return bannerMusicList;
    }

    // 获取横滑大卡音乐列表
    public List<MusicInfo> getCardMusicList() {
        return cardMusicList;
    }

    // 获取每日推荐音乐列表
    public List<MusicInfo> getOneColumnMusicList() {
        return oneColumnMusicList;
    }

    // 获取一行两列音乐列表
    public List<MusicInfo> getTwoColumnsMusicList() {
        return twoColumnsMusicList;
    }

    // 获取是否为最后一页的 LiveData
    public LiveData<Boolean> getIsLastPageLiveData() {
        return isLastPageLiveData;
    }

    // 获取播放列表的 LiveData
    public LiveData<List<MusicInfo>> getPlayListLiveData() {
        return playListLiveData;
    }

    // 获取存储音乐主页响应数据的 LiveData 对象
    public LiveData<MusicHomePageResponse> getMusicHomePageResponseLiveData() {
        return musicHomePageResponseLiveData;
    }

    // 获取当前播放音乐的索引
    public LiveData<Integer> getCurrentMusic() {
        return currentMusic;
    }

    // 设置当前播放音乐的索引
    public void setCurrentMusic(int index) {
        currentMusic.setValue(index);
    }

    // 设置是否暂停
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

            @Override
            public void onError(Throwable error) {
                // 请求失败时，将 LiveData 的值设为 null
                musicHomePageResponseLiveData.setValue(null);
            }
        });
    }

    // 获取当前请求的页码
    public int getCurrentPage() {
        return currentPage;
    }

    // 判断当前获取的数据是否为最后一页
    public boolean isLastPage(MusicHomePageResponse response) {
        if (response != null && response.getData() != null) {
            return response.getData().getCurrent() >= response.getData().getPages();
        }
        return false;
    }

    // 处理音乐主页响应数据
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
                    if (info.getStyle() == 1) {
                        bannerMusicList.addAll(info.getMusicInfoList());
                    } else if (info.getStyle() == 2) {
                        cardMusicList.addAll(info.getMusicInfoList());
                    } else if (info.getStyle() == 3) {
                        oneColumnMusicList.addAll(info.getMusicInfoList());
                    } else if (info.getStyle() == 4) {
                        twoColumnsMusicList.addAll(info.getMusicInfoList());
                    }
                }
            }
        }
    }

    // 向播放列表的尾部添加音乐
    public void addMusicToEndOfPlayList(MusicInfo musicInfo) {
        PlayList.getInstance().addMusicToEnd(musicInfo);
        playListLiveData.setValue(PlayList.getInstance().getMusicList());
    }

    // 向播放列表的当前位置插入音乐
    public void insertMusicAtCurrentPosition(MusicInfo musicInfo) {
        // 插入音乐到播放列表的当前位置
        PlayList.getInstance().insertMusicAtCurrentPosition(musicInfo);

        // 获取当前 PlayList 和 currentIndex
        PlayList playList = PlayList.getInstance();
        int currentIndex = playList.getCurrentIndex(); // 获取当前播放索引

        // 打印日志：打印当前 PlayList 和 currentIndex
        Log.d(TAG, "Inserted music at current position. PlayList size: " + playList.size());
        Log.d(TAG, "Current Index after insertion: " + currentIndex);

        // 更新 PlayList 数据
        playListLiveData.setValue(playList.getMusicList());
    }

}
