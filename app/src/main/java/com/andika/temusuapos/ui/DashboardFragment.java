package com.andika.temusuapos.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.andika.temusuapos.R;
import com.andika.temusuapos.databinding.FragmentDashboardBinding;
import com.andika.temusuapos.databinding.ItemTopProductBinding;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.ui.admin.UserManagementFragment;
import com.andika.temusuapos.viewmodel.AuthViewModel;
import com.andika.temusuapos.viewmodel.ProductViewModel;
import com.andika.temusuapos.viewmodel.TransactionViewModel;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.andika.temusuapos.viewmodel.UserViewModel;

import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private TransactionViewModel transactionViewModel;
    private ProductViewModel productViewModel;
    private UserViewModel userViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        AuthViewModel authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        String role = authViewModel.getUserRole();
        setupDashboardByRole(role);
        setupChart();
        setupTopProducts();
    }

    private void setupTopProducts() {
        TopProductAdapter adapter = new TopProductAdapter();
        binding.rvTopProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvTopProducts.setAdapter(adapter);
        
        // Mock Top Products
        List<String[]> topProducts = new ArrayList<>();
        topProducts.add(new String[]{"Temu Aren Latte", "45 sold"});
        topProducts.add(new String[]{"Cappuccino", "32 sold"});
        topProducts.add(new String[]{"V60", "28 sold"});
        adapter.submitList(topProducts);
    }

    private static class TopProductAdapter extends ListAdapter<String[], TopProductAdapter.TopProductViewHolder> {

        protected TopProductAdapter() {
            super(new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull String[] oldItem, @NonNull String[] newItem) {
                    return oldItem[0].equals(newItem[0]);
                }

                @Override
                public boolean areContentsTheSame(@NonNull String[] oldItem, @NonNull String[] newItem) {
                    return oldItem[1].equals(newItem[1]);
                }
            });
        }

        @NonNull
        @Override
        public TopProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemTopProductBinding binding = ItemTopProductBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new TopProductViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull TopProductViewHolder holder, int position) {
            String[] p = getItem(position);
            holder.binding.tvRank.setText(String.valueOf(position + 1));
            holder.binding.tvName.setText(p[0]);
            holder.binding.tvQty.setText(p[1]);
        }

        static class TopProductViewHolder extends RecyclerView.ViewHolder {
            ItemTopProductBinding binding;
            TopProductViewHolder(ItemTopProductBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    private void setupDashboardByRole(String role) {
        if (role == null) return;

        if (role.equalsIgnoreCase("ADMIN")) {
            binding.layoutAdminQuickMenu.setVisibility(View.VISIBLE);
            binding.tvDashboardTitle.setText(R.string.nav_dashboard);
            
            binding.tvCard1Label.setText(R.string.total_users);
            userViewModel.getAllUsers().observe(getViewLifecycleOwner(), users -> 
                binding.tvCard1Value.setText(String.valueOf(users != null ? users.size() : 0))
            );

            binding.tvCard2Label.setText(R.string.total_products);
            productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> 
                binding.tvCard2Value.setText(String.valueOf(products != null ? products.size() : 0))
            );

            binding.tvCard3Label.setText(R.string.active_roles);
            binding.tvCard3Value.setText("4");

            // Quick Menu Actions
            binding.btnUserManagement.setOnClickListener(v -> 
                requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new UserManagementFragment())
                    .addToBackStack(null)
                    .commit()
            );

            binding.btnActivityLogs.setOnClickListener(v -> 
                requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ActivityLogFragment())
                    .addToBackStack(null)
                    .commit()
            );

            binding.btnSettings.setOnClickListener(v -> 
                Toast.makeText(getContext(), R.string.nav_settings, Toast.LENGTH_SHORT).show()
            );
        } else {
            binding.layoutAdminQuickMenu.setVisibility(View.GONE);
            binding.tvDashboardTitle.setText(R.string.financial_report);

            transactionViewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
                double todaySales = 0;
                int count = 0;
                if (transactions != null) {
                    for (Transaction t : transactions) {
                        todaySales += t.getTotal();
                        count++;
                    }
                }
                binding.tvCard1Value.setText(String.format(Locale.getDefault(), "Rp %,.0f", todaySales));
                binding.tvCard2Value.setText(String.valueOf(count));
            });

            productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
                int lowStockCount = 0;
                if (products != null) {
                    for (com.andika.temusuapos.model.Product p : products) {
                        if (p.getStock() < 10) lowStockCount++;
                    }
                }
                binding.tvCard3Value.setText(String.format(Locale.getDefault(), "%d Items", lowStockCount));
            });
        }
    }

    private void setupChart() {
        List<Entry> omzetEntries = new ArrayList<>();
        omzetEntries.add(new Entry(0, 100000));
        omzetEntries.add(new Entry(1, 150000));
        omzetEntries.add(new Entry(2, 120000));
        omzetEntries.add(new Entry(3, 200000));
        omzetEntries.add(new Entry(4, 180000));
        omzetEntries.add(new Entry(5, 250000));
        omzetEntries.add(new Entry(6, 300000));

        LineDataSet omzetSet = new LineDataSet(omzetEntries, "Omzet");
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
        int secondaryColor = ContextCompat.getColor(requireContext(), R.color.secondary);

        omzetSet.setColor(primaryColor);
        omzetSet.setCircleColor(primaryColor);
        omzetSet.setLineWidth(2f);
        omzetSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        omzetSet.setDrawFilled(true);
        omzetSet.setFillColor(secondaryColor);
        omzetSet.setDrawValues(false);

        LineData lineData = new LineData(omzetSet);
        binding.lineChart.setData(lineData);
        
        binding.lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        binding.lineChart.getXAxis().setDrawGridLines(false);
        binding.lineChart.getAxisRight().setEnabled(false);
        binding.lineChart.getDescription().setEnabled(false);
        binding.lineChart.animateY(1000);
        binding.lineChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}