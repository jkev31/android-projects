package com.example.latihanrestapi;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface ApiService { // hanya deklarasi method. Isinya dibuatkan Retrofit

    // 1. Login
    @POST("login") // method HTTP dan path, disambung ke BASE_URL
    @FormUrlEncoded
    Call<LoginResponse> login1(
            @Field("email") String email, // body form. Nama field harus sama dengan $request->validate([...]) di Laravel
            @Field("password") String password
    );

    // 2. READ
    @Headers("Accept: application/json") // kalau token salah, Laravel membalas JSON 401,
                                        // bukan mencoba redirect ke halaman login
    @GET("products")
    Call<ProdukResponse> produkread(
            @Header("Authorization") String token // tempat mengirim Bearer <token> yang dicek Sanctum
    );

    // 3. CREATE
    @Headers("Accept: application/json")
    @POST("products")
    @FormUrlEncoded
    Call<ProdukSingleResponse> produkinsert(
            @Header("Authorization") String token,
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") int price,
            @Field("stock") int stock
    );
}
