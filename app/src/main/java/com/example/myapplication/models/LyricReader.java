package com.example.myapplication.models;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class LyricReader {

    // 从 URL 读取歌词
    public static String readLyricFromUrl(String lyricUrl) {
        StringBuilder lyric = new StringBuilder();
        try {
            URL url = new URL(lyricUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                lyric.append(line).append("\n");
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
            return "读取歌词失败";
        }
        return lyric.toString();
    }
}
