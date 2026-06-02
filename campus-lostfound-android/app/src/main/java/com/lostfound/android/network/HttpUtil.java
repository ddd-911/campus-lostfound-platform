package com.lostfound.android.network;

import android.os.Handler;
import android.os.Looper;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * 网络请求工具类
 * BASE_URL 指向后端地址，Android 模拟器中 10.0.2.2 = 宿主机 localhost
 */
public class HttpUtil {

    private static final String BASE_URL = "http://10.0.2.2:8080/api";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final Gson GSON = new Gson();

    private static OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private static Handler handler = new Handler(Looper.getMainLooper());

    // ========== 通用回调 ==========
    public interface HttpCallback {
        void onSuccess(String response);
        void onFailure(String error);
    }

    // ========== 带类型解析的回调 ==========
    public interface Callback<T> {
        void onSuccess(T data);
        void onFailure(String error);
    }

    // ===== GET 请求 =====
    public static void get(String url, HttpCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + url)
                .get()
                .build();
        enqueue(request, callback);
    }

    public static void get(String url, String queryString, HttpCallback callback) {
        String fullUrl = BASE_URL + url + (queryString != null && !queryString.isEmpty() ? "?" + queryString : "");
        Request request = new Request.Builder()
                .url(fullUrl)
                .get()
                .build();
        enqueue(request, callback);
    }

    // ===== POST 请求（JSON body） =====
    public static void post(String url, Object body, HttpCallback callback) {
        String json = GSON.toJson(body);
        RequestBody requestBody = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + url)
                .post(requestBody)
                .build();
        enqueue(request, callback);
    }

    // ===== PUT 请求（JSON body） =====
    public static void put(String url, Object body, HttpCallback callback) {
        String json = body != null ? GSON.toJson(body) : "";
        RequestBody requestBody = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + url)
                .put(requestBody)
                .build();
        enqueue(request, callback);
    }

    public static void put(String url, String queryString, HttpCallback callback) {
        String fullUrl = BASE_URL + url + (queryString != null && !queryString.isEmpty() ? "?" + queryString : "");
        Request request = new Request.Builder()
                .url(fullUrl)
                .put(RequestBody.create("", JSON))
                .build();
        enqueue(request, callback);
    }

    // ===== DELETE 请求 =====
    public static void delete(String url, HttpCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + url)
                .delete()
                .build();
        enqueue(request, callback);
    }

    // ========== 带类型解析的便捷方法 ==========
    public static <T> void get(String url, Type typeOfT, Callback<T> callback) {
        get(url, new TypedCallback<T>(typeOfT, callback));
    }

    public static <T> void get(String url, String queryString, Type typeOfT, Callback<T> callback) {
        get(url, queryString, new TypedCallback<T>(typeOfT, callback));
    }

    public static <T> void post(String url, Object body, Type typeOfT, Callback<T> callback) {
        post(url, body, new TypedCallback<T>(typeOfT, callback));
    }

    public static <T> void put(String url, Object body, Type typeOfT, Callback<T> callback) {
        put(url, body, new TypedCallback<T>(typeOfT, callback));
    }

    public static <T> void put(String url, String queryString, Type typeOfT, Callback<T> callback) {
        put(url, queryString, new TypedCallback<T>(typeOfT, callback));
    }

    // ========== 底层 enqueue ==========
    private static void enqueue(Request request, HttpCallback callback) {
        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handler.post(() -> callback.onFailure("网络连接失败: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "";
                handler.post(() -> callback.onSuccess(body));
            }
        });
    }

    // ========== 内部辅助：解析 Result 并提取 data ==========
    private static class TypedCallback<T> implements HttpCallback {
        private final Type typeOfT;
        private final Callback<T> callback;
        TypedCallback(Type typeOfT, Callback<T> callback) {
            this.typeOfT = typeOfT;
            this.callback = callback;
        }
        @Override
        public void onSuccess(String response) {
            try {
                // 先解析外层 Result
                Result<T> result = GSON.fromJson(response, Result.class);
                if (result == null) {
                    callback.onFailure("解析响应失败");
                    return;
                }
                if (!result.isSuccess()) {
                    callback.onFailure(result.getMsg());
                    return;
                }
                // 把 data 字段转为目标类型
                T data = GSON.fromJson(GSON.toJson(result.getData()), typeOfT);
                callback.onSuccess(data);
            } catch (Exception e) {
                callback.onFailure("解析数据失败: " + e.getMessage());
            }
        }

        @Override
        public void onFailure(String error) {
            callback.onFailure(error);
        }
    }
}
