package com.example.myapplication.api;

import com.example.myapplication.api.MusicApi;
import com.youth.banner.BuildConfig;

import java.lang.ref.Cleaner;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://hotfix-service-prod.g.mi.com/";
    private static final int TIMEOUT = 30; // 超时时间（秒）
    private static Retrofit retrofit = null;
    private static MusicApi musicApi = null;
    private static OkHttpClient okHttpClient = null;

    public static OkHttpClient getOkHttpClient() {
        if (okHttpClient == null) {
            okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(TIMEOUT, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT, TimeUnit.SECONDS)
                    .writeTimeout(TIMEOUT, TimeUnit.SECONDS)
                    .build();
        }
        return okHttpClient;
    }

    // 获取Retrofit实例
    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // 获取MusicApi实例
    public static MusicApi getMusicApi() {
        if (musicApi == null) {
            musicApi = getRetrofit().create(MusicApi.class);
        }
        return musicApi;
    }
}