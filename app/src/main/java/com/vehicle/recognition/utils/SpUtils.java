package com.vehicle.recognition.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.vehicle.recognition.model.User;

/**
 * SharedPreferences 工具类 - 保存登录状态
 */
public class SpUtils {
    private static final String SP_NAME = "vehicle_sp";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USER_JSON = "user_json";
    private static final String KEY_IS_LOGIN = "is_login";

    private static SharedPreferences getSp(Context context) {
        return context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
    }

    public static void saveUser(Context context, User user) {
        getSp(context).edit()
                .putInt(KEY_USER_ID, user.getId())
                .putString(KEY_USERNAME, user.getUsername())
                .putString(KEY_USER_JSON, new Gson().toJson(user))
                .putBoolean(KEY_IS_LOGIN, true)
                .apply();
    }

    public static User getUser(Context context) {
        String json = getSp(context).getString(KEY_USER_JSON, null);
        if (json == null) return null;
        return new Gson().fromJson(json, User.class);
    }

    public static int getUserId(Context context) {
        return getSp(context).getInt(KEY_USER_ID, -1);
    }

    public static boolean isLogin(Context context) {
        return getSp(context).getBoolean(KEY_IS_LOGIN, false);
    }

    public static void logout(Context context) {
        getSp(context).edit().clear().apply();
    }
}
