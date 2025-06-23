package com.example.myapplication.repository;

import android.content.Context;
import android.util.Log;

import com.example.myapplication.Network.NetworkUtils;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.MusicApi;
import com.example.myapplication.models.MusicHomePageResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MusicHomeRepository {
    private static final String TAG = "MusicHomeRepository";
    private static MusicHomeRepository instance;
    private MusicApi musicApi;
    private Context context;

    private MusicHomeRepository(Context context) {
        this.context = context;
        musicApi = ApiClient.getMusicApi();
    }

    public static synchronized MusicHomeRepository getInstance(Context context) {
        if (instance == null) {
            instance = new MusicHomeRepository(context);
        }
        return instance;
    }

    public void getMusicHomePage(int current, int size, final OnMusicHomePageCallback callback) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            Log.e(TAG, "Network is not available");
            callback.onError(new Exception("Network is not available"));
            return;
        }
        Call<MusicHomePageResponse> call = musicApi.getMusicHomePage(current, size);
        call.enqueue(new Callback<MusicHomePageResponse>() {
            @Override
            public void onResponse(Call<MusicHomePageResponse> call, Response<MusicHomePageResponse> response) {
                if (response.isSuccessful()) {
                    MusicHomePageResponse musicHomePageResponse = response.body();
                    Log.d(TAG, "HTTP request successful, response: " + musicHomePageResponse);
                    callback.onSuccess(musicHomePageResponse);
                } else {
                    Log.e(TAG, "HTTP request failed: " + response.code());
                    callback.onError(new Exception("HTTP request failed: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<MusicHomePageResponse> call, Throwable t) {
                Log.e(TAG, "HTTP request failed: " + t.getMessage());
                callback.onError(t);
            }
        });
    }

    public interface OnMusicHomePageCallback {
        void onSuccess(MusicHomePageResponse response);
        void onError(Throwable error);
    }
}