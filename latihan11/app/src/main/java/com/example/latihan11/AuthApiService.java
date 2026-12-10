package com.example.latihan11;


import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;


public interface AuthApiService {

    @POST("login")
    @FormUrlEncoded
    Call<LoginResponse> login1(
            @Field("email") String email,
            @Field("password") String password
    );

    @POST("produkinsert")
    @FormUrlEncoded
    Call<LoginResponse> produkinsert(
            @Field("kode") String kode,
            @Field("nama") String nama,
            @Field("satuan") String satuan,
            @Field("harga") String harga
    );

    @POST("produkupdate")
    @FormUrlEncoded
    Call<LoginResponse> produkupdate(
            @Field("kode") String kode,
            @Field("nama") String nama,
            @Field("satuan") String satuan,
            @Field("harga") String harga
    );

    @POST("produkdelete")
    @FormUrlEncoded
    Call<LoginResponse> produkdelete(
            @Field("kode") String kode
    );

    @Headers("Accept: application/json")
    @GET("products")
    Call<ProdukResponse> produkread(

            @Header("Authorization") String token
    );

    @GET("produkreadget")
    Call<ProdukResponse> produkreadget(
            @Query("kode") String kode
    );

}