package com.vu.androidnetwork.service;

import com.vu.androidnetwork.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface UserService {
    @GET("users")
    Call<List<User>> getAllUsers();

    @GET("users/{id}")
    Call<User> getUserById(@Path("id")String id);

    @POST("users")
    boolean insertNewUser(@Body User user);

}
