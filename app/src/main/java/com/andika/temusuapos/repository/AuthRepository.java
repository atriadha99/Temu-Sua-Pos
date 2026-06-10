package com.andika.temusuapos.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.andika.temusuapos.model.User;
import com.andika.temusuapos.network.ApiService;
import com.andika.temusuapos.network.LoginRequest;
import com.andika.temusuapos.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    private ApiService apiService;

    public AuthRepository() {
        apiService = RetrofitClient.getApiService();
    }

    public LiveData<User> login(String username, String password) {
        MutableLiveData<User> loginResult = new MutableLiveData<>();

        // MOCK LOGIN for now
        if (username.equals("admin") && password.equals("admin")) {
            loginResult.setValue(new User("1", "admin", "ADMIN", "mock_token"));
        } else if (username.equals("kasir") && password.equals("kasir")) {
            loginResult.setValue(new User("2", "kasir", "KASIR", "mock_token"));
        } else if (username.equals("inventory") && password.equals("inventory")) {
            loginResult.setValue(new User("3", "inventory", "INVENTORY", "mock_token"));
        } else if (username.equals("finance") && password.equals("finance")) {
            loginResult.setValue(new User("4", "finance", "FINANCE", "mock_token"));
        } else {
            loginResult.setValue(null); // Error
        }

        /* 
        // Real API Call
        apiService.login(new LoginRequest(username, password)).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    loginResult.setValue(response.body());
                } else {
                    loginResult.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                loginResult.setValue(null);
            }
        });
        */

        return loginResult;
    }
}
