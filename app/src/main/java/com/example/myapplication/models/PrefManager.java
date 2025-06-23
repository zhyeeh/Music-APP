package com.example.myapplication.models;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefManager {
    private static final String PREF_NAME = "AppPrefs";
    private static final String KEY_PRIVACY_AGREED = "privacy_agreed";
    private SharedPreferences sharedPreferences;

    public PrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // 检查是否已同意隐私协议
    public boolean hasAgreedPrivacy() {
        return sharedPreferences.getBoolean(KEY_PRIVACY_AGREED, false);
    }

    // 标记已同意隐私协议
    public void setPrivacyAgreed() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_PRIVACY_AGREED, true);
        editor.apply();
    }

    // 清除所有偏好设置（用于测试）
    public void clearAll() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}