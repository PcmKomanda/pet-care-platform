package com.example.kursinis_app.api;

import com.example.kursinis_app.SessionController;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String PRIMARY_HOST = "10.0.2.2";
    private static final String FALLBACK_HOST = "127.0.0.1";
    private static final String BASE_URL = "http://" + PRIMARY_HOST + ":8080/";

    // 10.0.2.2 (host loopback alias) is unreachable from apps on some emulator
    // images with virtual Wi-Fi. The fallback goes through the adb reverse
    // tunnel ("adb reverse tcp:8080 tcp:8080"), which always works.
    private static volatile boolean preferFallback = false;

    private static Retrofit retrofit;

    public static ApiService getApiService() {

        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(2, TimeUnit.SECONDS)
                    .addInterceptor(ApiClient::intercept)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();
        }

        return retrofit.create(ApiService.class);
    }

    private static Response intercept(Interceptor.Chain chain) throws IOException {
        Request request = chain.request();

        String token = SessionController.getToken();
        if (token != null && request.header("Authorization") == null) {
            request = request.newBuilder()
                    .header("Authorization", "Bearer " + token)
                    .build();
        }

        boolean equals = PRIMARY_HOST.equals(request.url().host());
        if (preferFallback && equals) {
            return chain.proceed(withHost(request, FALLBACK_HOST));
        }

        try {
            return chain.proceed(request);
        } catch (IOException e) {
            if (!equals || !isConnectFailure(e)) {
                throw e;
            }
            Response response = chain.proceed(withHost(request, FALLBACK_HOST));
            preferFallback = true;
            return response;
        }
    }

    private static boolean isConnectFailure(IOException e) {
        return e instanceof java.net.ConnectException
                || String.valueOf(e.getMessage()).contains("failed to connect");
    }

    private static Request withHost(Request request, String host) {
        return request.newBuilder()
                .url(request.url().newBuilder().host(host).build())
                .build();
    }
}
