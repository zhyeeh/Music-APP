package com.example.myapplication.viewmodel;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.myapplication.models.MusicHomePageResponse;
import com.example.myapplication.repository.MusicHomeRepository;
import android.app.Application;

public class MusicHomeViewModel extends AndroidViewModel {
    private MutableLiveData<MusicHomePageResponse> musicHomePageResponseLiveData;
    private int currentPage = 1;

    public MusicHomeViewModel(Application application) {
        super(application);
        musicHomePageResponseLiveData = new MutableLiveData<>();
    }

    public LiveData<MusicHomePageResponse> getMusicHomePageResponseLiveData() {
        return musicHomePageResponseLiveData;
    }

    public void fetchMusicHomePage(int current, int size) {
        this.currentPage = current;
        MusicHomeRepository.getInstance(getApplication()).getMusicHomePage(current, size, new MusicHomeRepository.OnMusicHomePageCallback() {
            @Override
            public void onSuccess(MusicHomePageResponse response) {
                musicHomePageResponseLiveData.setValue(response);
            }

            @Override
            public void onError(Throwable error) {
                // 错误
                musicHomePageResponseLiveData.setValue(null);
            }
        });
    }

    public int getCurrentPage() {
        return currentPage;
    }

    // 判断是否为最后一页
    public boolean isLastPage(MusicHomePageResponse response) {
        if (response != null && response.getData() != null) {
            return response.getData().getCurrent() >= response.getData().getPages();
        }
        return false;
    }
}