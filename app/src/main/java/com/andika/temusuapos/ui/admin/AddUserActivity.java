package com.andika.temusuapos.ui.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.databinding.ActivityAddUserBinding;
import com.andika.temusuapos.model.User;
import com.andika.temusuapos.viewmodel.UserViewModel;
import java.util.UUID;

public class AddUserActivity extends AppCompatActivity {
    private ActivityAddUserBinding binding;
    private UserViewModel viewModel;
    private final String[] roles = {"Admin", "Kasir", "Inventory", "Finance"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddUserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        setupToolbar();
        setupRoleDropdown();

        binding.btnSave.setOnClickListener(v -> saveUser());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRoleDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        binding.actRole.setAdapter(adapter);
    }

    private void saveUser() {
        if (binding.etFullname.getText() == null || binding.etUsername.getText() == null || 
            binding.etPassword.getText() == null || binding.actRole.getText() == null) {
            return;
        }

        String fullname = binding.etFullname.getText().toString().trim();
        String username = binding.etUsername.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String role = binding.actRole.getText().toString();
        boolean isActive = binding.switchActive.isChecked();

        if (fullname.isEmpty() || username.isEmpty() || password.isEmpty() || role.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(UUID.randomUUID().toString(), username, role.toUpperCase(), "mock_token");
        user.setFullname(fullname);
        user.setActive(isActive);

        viewModel.insert(user);

        Toast.makeText(this, "User " + username + " created successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}