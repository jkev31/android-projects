package com.example.latihan11;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;


public interface AuthApiService {
    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

}
