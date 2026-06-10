package com.andika.temusuapos.model;

import com.squareup.moshi.Json;

public class User {
    @Json(name = "id")
    private String id;
    @Json(name = "username")
    private String username;
    @Json(name = "role")
    private String role; // ADMIN, KASIR, INVENTORY, FINANCE
    @Json(name = "token")
    private String token;

    public User(String id, String username, String role, String token) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.token = token;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getToken() { return token; }
}
