package com.andika.temusuapos.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.model.User;
import com.andika.temusuapos.repository.AuthRepository;
import com.andika.temusuapos.utils.SessionManager;

public class AuthViewModel extends AndroidViewModel {
    private AuthRepository repository;
    private SessionManager sessionManager;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthRepository();
        sessionManager = new SessionManager(application);
    }

    public LiveData<User> login(String username, String password) {
        return repository.login(username, password);
    }

    public void saveSession(User user) {
        sessionManager.saveSession(user);
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public String getUserRole() {
        return sessionManager.getUserRole();
    }

    public void logout() {
        sessionManager.logout();
    }
}
