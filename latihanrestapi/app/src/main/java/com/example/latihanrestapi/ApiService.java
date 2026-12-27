package com.example.latihanrestapi;

import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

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

    // 4. SHOW
    @Headers("Accept: application/json")
    @GET("products/{id}")
    Call<ProdukSingleResponse> produkshow(
            @Header("Authorization") String token,
            @Path("id") int id
    );

    // 5. UPDATE PUT: ganti semua field
    @Headers("Accept: application/json")
    @PUT("products/{id}")
    @FormUrlEncoded
    Call<ProdukSingleResponse> produkupdate(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") int price,
            @Field("stock") int stock
    );

    // 6. UPDATE PATCH: hanya field yang berubah
    @Headers("Accept: application/json")
    @PATCH("products/{id}")
    @FormUrlEncoded
    Call<ProdukSingleResponse> produkpatch(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") Integer price,
            @Field("stock") Integer stock
    );

    // 7. DELETE
    @Headers("Accept: application/json")
    @DELETE("products/{id}")
    Call<ProdukSingleResponse> produkdelete(
            @Header("Authorization") String token,
            @Path("id") int id
    );
}
