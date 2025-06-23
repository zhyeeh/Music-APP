package com.example.myapplication.api;

import com.example.myapplication.models.MusicHomePageResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MusicApi {

    @GET("music/homePage") // 更新为实际的 API 端点
    Call<MusicHomePageResponse> getMusicHomePage(@Query("current") int current, @Query("size") int size);
}