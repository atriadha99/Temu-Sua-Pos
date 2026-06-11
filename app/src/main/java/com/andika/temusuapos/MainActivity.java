package com.andika.temusuapos;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.databinding.ActivityMainBinding;
import com.andika.temusuapos.ui.ActivityLogFragment;
import com.andika.temusuapos.ui.DashboardFragment;
import com.andika.temusuapos.ui.ProfileFragment;
import com.andika.temusuapos.ui.admin.UserManagementFragment;
import com.andika.temusuapos.ui.finance.FinancialReportFragment;
import com.andika.temusuapos.ui.inventory.StockInFragment;
import com.andika.temusuapos.ui.inventory.StockOpnameFragment;
import com.andika.temusuapos.ui.inventory.StockOutFragment;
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

        setSupportActionBar(binding.toolbar);

        ActionBarDrawerToggle drawerToggle = new ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar, R.string.app_name, R.string.app_name);
        binding.drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            return insets;
        });

        String role = getIntent().getStringExtra("role");
        if (role == null) {
            role = authViewModel.getUserRole();
        }

        updateNavHeader(role);
        setupNavigation(role);
        
        // Default Fragment
        if (role != null && savedInstanceState == null) {
            loadInitialFragment(role);
        }
    }

    private void updateNavHeader(String role) {
        View headerView = binding.navView.getHeaderView(0);
        TextView tvRole = headerView.findViewById(R.id.tv_user_role);
        
        tvRole.setText(role != null ? role.toUpperCase() : "GUEST");
    }

    private void loadInitialFragment(String role) {
        Fragment initialFragment = switch (role.toUpperCase()) {
            case "ADMIN", "FINANCE" -> new DashboardFragment();
            case "KASIR" -> new PosFragment();
            case "INVENTORY" -> new ProductListFragment();
            default -> new PosFragment();
        };
        replaceFragment(initialFragment);
        binding.bnvMain.setSelectedItemId(R.id.nav_dashboard);
    }

    private void setupNavigation(String role) {
        if (role == null) return;

        // Drawer Navigation
        binding.navView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_logout) {
                logout();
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
            } else if (itemId == R.id.nav_stock_in) {
                replaceFragment(new StockInFragment());
            } else if (itemId == R.id.nav_stock_out) {
                replaceFragment(new StockOutFragment());
            } else if (itemId == R.id.nav_reports) {
                replaceFragment(new FinancialReportFragment());
            } else if (itemId == R.id.nav_users) {
                replaceFragment(new UserManagementFragment());
            } else if (itemId == R.id.nav_activity_logs) {
                replaceFragment(new ActivityLogFragment());
            }
            binding.drawerLayout.closeDrawers();
            return true;
        });

        // Bottom Navigation
        binding.bnvMain.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                replaceFragment(new DashboardFragment());
            } else if (itemId == R.id.nav_main_action) {
                if (role.equalsIgnoreCase("KASIR")) {
                    replaceFragment(new PosFragment());
                } else {
                    replaceFragment(new ProductListFragment());
                }
            } else if (itemId == R.id.nav_history) {
                replaceFragment(new TransactionHistoryFragment());
            } else if (itemId == R.id.nav_profile) {
                replaceFragment(new ProfileFragment());
            }
            return true;
        });

        // Filter menu items based on role
        filterMenuByRole(role);
    }

    private void filterMenuByRole(String role) {
        Menu menu = binding.navView.getMenu();
        boolean isAdmin = role.equalsIgnoreCase("ADMIN");
        boolean isKasir = role.equalsIgnoreCase("KASIR");
        boolean isInventory = role.equalsIgnoreCase("INVENTORY");
        boolean isFinance = role.equalsIgnoreCase("FINANCE");

        menu.findItem(R.id.nav_users).setVisible(isAdmin);
        menu.findItem(R.id.nav_activity_logs).setVisible(isAdmin);
        menu.findItem(R.id.nav_settings).setVisible(isAdmin);

        menu.findItem(R.id.nav_pos).setVisible(isAdmin || isKasir);
        menu.findItem(R.id.nav_history).setVisible(isAdmin || isKasir);

        menu.findItem(R.id.nav_products).setVisible(isAdmin || isInventory);
        menu.findItem(R.id.nav_stock).setVisible(isAdmin || isInventory);
        menu.findItem(R.id.nav_stock_in).setVisible(isAdmin || isInventory);
        menu.findItem(R.id.nav_stock_out).setVisible(isAdmin || isInventory);

        menu.findItem(R.id.nav_reports).setVisible(isAdmin || isFinance);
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
