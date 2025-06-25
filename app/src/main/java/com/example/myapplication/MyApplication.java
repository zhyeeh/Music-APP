package com.example.myapplication;

import android.app.Application;

import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.viewmodel.MusicPlayViewModel;

import me.jessyan.autosize.AutoSize;
import me.jessyan.autosize.AutoSizeConfig;

public class MyApplication extends Application {
    private MusicPlayViewModel musicPlayViewModel;
    @Override
    public void onCreate() {
        super.onCreate();

        // 在这里进行全局初始化操作
        // 例如初始化第三方库，设置全局配置等
        AutoSize.initCompatMultiProcess(this);
        AutoSizeConfig.getInstance()
                .setCustomFragment(true)
                .setDesignWidthInDp(392)
                .setDesignHeightInDp(871)
                .setBaseOnWidth(true)
                .getUnitsManager().setSupportDP(true).setSupportSP(true);
    }


}
