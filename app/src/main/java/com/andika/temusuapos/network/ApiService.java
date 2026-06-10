package com.andika.temusuapos.network;

import com.andika.temusuapos.model.User;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.GET;

public interface ApiService {
    @GET("health")
    Call<Void> checkHealth();

    @POST("auth/login")
    Call<User> login(@Body LoginRequest request);
}
