package com.lostfound.android.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences 工具类（预留）
 * 用于本地存储登录信息
 */
public class SpUtil {

    private static final String NAME = "campus_lost_found";
    private static SharedPreferences sp;

    public static void init(Context context) {
        sp = context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static void putString(String key, String value) {
        if (sp != null) sp.edit().putString(key, value).apply();
    }

    public static String getString(String key, String defValue) {
        return sp != null ? sp.getString(key, defValue) : defValue;
    }

    public static void putLong(String key, long value) {
        if (sp != null) sp.edit().putLong(key, value).apply();
    }

    public static long getLong(String key, long defValue) {
        return sp != null ? sp.getLong(key, defValue) : defValue;
    }

    public static void clear() {
        if (sp != null) sp.edit().clear().apply();
    }
}
