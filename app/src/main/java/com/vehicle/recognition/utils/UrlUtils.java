package com.vehicle.recognition.utils;

import com.vehicle.recognition.api.RetrofitClient;

public class UrlUtils {
    /**
     * 将后端返回的相对路径转为完整URL
     * 例如 /uploads/xxx.jpg -> http://10.0.2.2:5000/uploads/xxx.jpg
     */
    public static String fullUrl(String path) {
        if (path == null || path.isEmpty()) return "";
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        String base = RetrofitClient.BASE_URL;
        if (base.endsWith("/") && path.startsWith("/")) {
            return base + path.substring(1);
        }
        return base + path;
    }
}
