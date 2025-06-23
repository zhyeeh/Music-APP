package com.example.myapplication.viewmodel;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.myapplication.models.MusicHomePageResponse;
import com.example.myapplication.repository.MusicHomeRepository;
import android.app.Application;

/**
 * MusicHomeViewModel 类用于管理音乐主页的数据获取和状态，继承自 AndroidViewModel 以持有 Application 上下文。
 * 该类使用 LiveData 来存储和更新音乐主页的响应数据，支持分页数据的获取，并能判断是否为最后一页。
 */
public class MusicHomeViewModel extends AndroidViewModel {
    // 用于存储音乐主页响应数据的 MutableLiveData 对象，可被观察以更新 UI
    private MutableLiveData<MusicHomePageResponse> musicHomePageResponseLiveData;
    // 当前请求的页码，初始值为 1
    private int currentPage = 1;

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
     * 获取存储音乐主页响应数据的 LiveData 对象。
     * 外部类可以通过观察这个 LiveData 对象来获取数据更新。
     *
     * @return 存储音乐主页响应数据的 LiveData 对象
     */
    public LiveData<MusicHomePageResponse> getMusicHomePageResponseLiveData() {
        return musicHomePageResponseLiveData;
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
}