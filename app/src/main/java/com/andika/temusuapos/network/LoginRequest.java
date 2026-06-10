package com.andika.temusuapos.network;

import com.squareup.moshi.Json;

public class LoginRequest {
    @Json(name = "username")
    private String username;
    @Json(name = "password")
    private String password;

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
