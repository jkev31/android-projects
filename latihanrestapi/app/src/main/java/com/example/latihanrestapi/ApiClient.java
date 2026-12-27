package com.example.latihanrestapi;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) { // Retrofit dibuat sekali saja, lalu dipakai ulang
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY); // Logcat menampilkan seluruh request
                                                                            // dan response, termasuk password dan token

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(ApiConfig.BASE_URL) // menggunakan BASE_URL dari ApiConfig
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create()) // memasang Gson untuk mengubah JSON ke class model
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}
