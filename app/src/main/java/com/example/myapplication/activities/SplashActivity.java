package com.example.myapplication.activities;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.models.PrefManager;

public class SplashActivity extends AppCompatActivity {
    private PrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);
        // 临时测试按钮：点击清除协议状态
        Button btnClearPref = findViewById(R.id.btn_clear_pref);
        btnClearPref.setOnClickListener(v -> {
            prefManager.clearAll(); // 调用 PrefManager 的清除方法
            Toast.makeText(this, "本地数据已清除，重启 App 测试弹窗", Toast.LENGTH_SHORT).show();
        });

        // 初始化偏好设置管理类
        prefManager = new PrefManager(this);

        // 检查是否已同意隐私协议
        if (prefManager.hasAgreedPrivacy()) {
            new Handler(Looper.getMainLooper()).postDelayed(this::goToMainActivity, 1000);
            // 已同意，直接跳转到首页

        } else {
            // 未同意，显示隐私协议弹窗
            showPrivacyDialog();
        }
    }

    public void showPrivacyDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_privacy, null);
        builder.setView(dialogView);

        AlertDialog dialog=builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        //设计富文本，让协议文本可以点击
        TextView tvContent= dialogView.findViewById(R.id.tv_content);
        //拼接街富文本
        String contentText="欢迎使用音乐社区，我们将严格遵守相关法律和隐私政策保护您的个人隐私...\n\n请您阅读并同意《用户协议》与《隐私政策》";
        SpannableString spannable = new SpannableString(contentText);

        // 设置“《用户协议》”可点击
        int userStart = contentText.indexOf("《用户协议》");
        if (userStart != -1) {
            int userEnd = userStart + "《用户协议》".length();
            spannable.setSpan(new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    openUrl("https://www.mi.com");
                }
            }, userStart, userEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // 设置“《隐私政策》”可点击
        int privacyStart = contentText.indexOf("《隐私政策》");
        if (privacyStart != -1) {
            int privacyEnd = privacyStart + "《隐私政策》".length();
            spannable.setSpan(new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    openUrl("https://www.xiaomiev.com/");
                }
            }, privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        //应用富文本到TextView
        tvContent.setText(spannable);
        tvContent.setMovementMethod(LinkMovementMethod.getInstance());
        // 不同意按钮
        Button btnDisagree = dialogView.findViewById(R.id.btn_disagree);
        btnDisagree.setOnClickListener(v -> {
            dialog.dismiss();
            finish(); // 退出应用
        });

        // 同意按钮
        Button btnAgree = dialogView.findViewById(R.id.btn_agree);
        btnAgree.setOnClickListener(v -> {
            dialog.dismiss();
            // 标记已同意隐私协议
            prefManager.setPrivacyAgreed();
            // 延迟1秒后跳转到主界面
            new Handler(Looper.getMainLooper()).postDelayed(this::goToMainActivity, 1000);
        });

        dialog.show();
        // 设置对话框的宽度和高度
        //dialog.getWindow().setLayout(283, 239);

    }


    /**
     * 打开URL链接（优化版）
     */
    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // 提示用户未安装浏览器
            Toast.makeText(this, "没有可用的浏览器，请安装后重试", Toast.LENGTH_SHORT).show();
        }
    }
    private void goToMainActivity() {
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
        // 转场动画
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}