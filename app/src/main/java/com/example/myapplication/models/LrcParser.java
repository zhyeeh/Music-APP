package com.example.myapplication.models;

import java.util.ArrayList;
import java.util.List;

public class LrcParser {

    public static class LrcLine {
        long time;  // 歌词的时间戳（毫秒）
        String text;  // 歌词内容

        public LrcLine(long time, String text) {
            this.time = time;
            this.text = text;
        }

        public long getTime() {
            return time;
        }

        public String getText() {
            return text;
        }
    }

    public static class LrcParseResult {
        private List<LrcLine> lines = new ArrayList<>();  // 存储歌词行

        // 添加歌词行
        public void addLine(LrcLine line) {
            lines.add(line);
        }

        // 获取歌词行列表
        public List<LrcLine> getLines() {
            return lines;
        }
    }

    // 解析LRC歌词
    public static LrcParseResult parseLrc(String lrcContent) {
        LrcParseResult result = new LrcParseResult();
        String[] lines = lrcContent.split("\n");
        for (String line : lines) {
            // 去除空白行
            if (line.trim().isEmpty()) continue;

            // 正则匹配时间戳
            String timestampRegex = "\\[(\\d{2}):(\\d{2}\\.\\d{2})\\]";  // 匹配 [mm:ss.xx]
            if (line.matches(".*" + timestampRegex + ".*")) {
                String timeStr = line.replaceAll(".*\\[(\\d{2}):(\\d{2}\\.\\d{2})\\].*", "$1:$2");
                String lyrics = line.replaceAll("\\[(\\d{2}):(\\d{2}\\.\\d{2})\\]", "").trim();

                // 转换时间为毫秒
                long timeInMillis = parseTimeToMillis(timeStr);
                result.addLine(new LrcLine(timeInMillis, lyrics)); // 添加歌词行
            }
        }
        return result;  // 返回 LrcParseResult
    }

    // 将歌词中的时间戳转换为毫秒
    private static long parseTimeToMillis(String timeStr) {
        String[] timeParts = timeStr.split(":");
        int minutes = Integer.parseInt(timeParts[0]);
        String[] secondsParts = timeParts[1].split("\\.");
        int seconds = Integer.parseInt(secondsParts[0]);
        int milliseconds = Integer.parseInt(secondsParts[1]);

        return (minutes * 60 + seconds) * 1000 + milliseconds * 10; // 转换为毫秒
    }
}
