package com.andika.temusuapos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.databinding.ActivityLoginBinding;
import com.andika.temusuapos.model.ActivityLog;
import com.andika.temusuapos.viewmodel.AuthViewModel;
import com.andika.temusuapos.viewmodel.LogViewModel;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;
    private LogViewModel logViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        logViewModel = new ViewModelProvider(this).get(LogViewModel.class);

        // Check if already logged in
        if (viewModel.isLoggedIn()) {
            navigateToDashboard(viewModel.getUserRole());
            return;
        }

        binding.btnLogin.setOnClickListener(v -> {
            String username = binding.etUsername.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            binding.pbLoading.setVisibility(View.VISIBLE);
            binding.btnLogin.setEnabled(false);

            viewModel.login(username, password).observe(this, user -> {
                binding.pbLoading.setVisibility(View.GONE);
                binding.btnLogin.setEnabled(true);

                if (user != null) {
                    viewModel.saveSession(user);
                    logViewModel.insert(new ActivityLog("LOGIN", user.getUsername(), "User logged into the system"));
                    navigateToDashboard(user.getRole());
                } else {
                    Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void navigateToDashboard(String role) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("role", role);
        startActivity(intent);
        finish();
    }
}
