package com.example.latihan11;


import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;


public interface AuthApiService {

    @POST("login")
    @FormUrlEncoded
    Call<LoginResponse> login1(
            @Field("email") String email,
            @Field("password") String password
    );

    @Headers("Accept: application/json")
    @POST("products")
    @FormUrlEncoded
    Call<ResponseBody> produkinsert(
            @Header("Authorization") String token,
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") int price,
            @Field("stock") int stock
    );

    @Headers("Accept: application/json")
    @PUT("products/{id}")
    @FormUrlEncoded
    Call<ResponseBody> produkupdate(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") int price,
            @Field("stock") int stock
    );


    @Headers("Accept: application/json")
    @DELETE("products/{id}")
    Call<ResponseBody> produkdelete(
            @Header("Authorization") String token,
            @Path("id") int id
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