package com.example.myapplication.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.myapplication.R;

public class GlideTestActivity extends AppCompatActivity {
    private static final String TEST_IMAGE_URL = "http://p2.music.126.net/c6HoLIZv7UXg0VZrrGQIAA==/109951169682372495.jpg";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_glide_test);

        ImageView testImageView = findViewById(R.id.test_image_view);

        // 使用 Glide 加载图片并设置请求配置
        Glide.with(this)
                .load(TEST_IMAGE_URL)
                .apply(new RequestOptions()
                        .diskCacheStrategy(DiskCacheStrategy.ALL)  // 设置磁盘缓存策略
                        .skipMemoryCache(true)  // 禁用内存缓存
                        .placeholder(android.R.drawable.ic_menu_report_image)  // 使用安卓内置图标作为占位图
                        .error(android.R.drawable.ic_menu_report_image))  // 加载失败时显示同样的图标
                .into(testImageView);
    }
}
