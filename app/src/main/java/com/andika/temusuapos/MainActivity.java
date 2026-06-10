package com.andika.temusuapos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.databinding.ActivityMainBinding;
import com.andika.temusuapos.ui.ActivityLogFragment;
import com.andika.temusuapos.ui.DashboardFragment;
import com.andika.temusuapos.ui.inventory.StockOpnameFragment;
import com.andika.temusuapos.ui.pos.PosFragment;
import com.andika.temusuapos.ui.pos.TransactionHistoryFragment;
import com.andika.temusuapos.ui.products.ProductListFragment;
import com.andika.temusuapos.viewmodel.AuthViewModel;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        String role = getIntent().getStringExtra("role");
        if (role == null) {
            role = authViewModel.getUserRole();
        }

        setupNavigation(role);
        
        // Default Fragment
        if (role != null && savedInstanceState == null) {
            loadInitialFragment(role);
        }
    }

    private void loadInitialFragment(String role) {
        Fragment initialFragment;
        switch (role.toUpperCase()) {
            case "ADMIN":
            case "FINANCE":
                initialFragment = new DashboardFragment();
                break;
            case "KASIR":
                initialFragment = new PosFragment();
                break;
            case "INVENTORY":
                initialFragment = new ProductListFragment();
                break;
            default:
                initialFragment = new PosFragment();
        }
        replaceFragment(initialFragment);
    }

    private void setupNavigation(String role) {
        if (role == null) return;

        int menuResId;
        switch (role.toUpperCase()) {
            case "ADMIN":
                menuResId = R.menu.admin_menu;
                break;
            case "KASIR":
                menuResId = R.menu.kasir_menu;
                break;
            case "INVENTORY":
                menuResId = R.menu.inventory_menu;
                break;
            case "FINANCE":
                menuResId = R.menu.finance_menu;
                break;
            default:
                menuResId = R.menu.kasir_menu;
        }

        binding.bnvMain.inflateMenu(menuResId);
        binding.bnvMain.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_logout) {
                logout();
                return true;
            } else if (itemId == R.id.nav_products) {
                replaceFragment(new ProductListFragment());
            } else if (itemId == R.id.nav_stock) {
                replaceFragment(new StockOpnameFragment());
            } else if (itemId == R.id.nav_pos) {
                replaceFragment(new PosFragment());
            } else if (itemId == R.id.nav_dashboard) {
                replaceFragment(new DashboardFragment());
            } else if (itemId == R.id.nav_history) {
                replaceFragment(new TransactionHistoryFragment());
            } else if (itemId == R.id.nav_reports) {
                replaceFragment(new DashboardFragment());
            } else if (itemId == R.id.nav_users) {
                replaceFragment(new ActivityLogFragment());
            }
            return true;
        });
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void logout() {
        authViewModel.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
