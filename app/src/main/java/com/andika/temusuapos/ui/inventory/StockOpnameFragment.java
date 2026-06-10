package com.andika.temusuapos.ui.inventory;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.andika.temusuapos.databinding.FragmentStockOpnameBinding;
import com.andika.temusuapos.model.ActivityLog;
import com.andika.temusuapos.model.InventoryItem;
import com.andika.temusuapos.viewmodel.AuthViewModel;
import com.andika.temusuapos.viewmodel.InventoryViewModel;
import com.andika.temusuapos.viewmodel.LogViewModel;
import java.util.List;
import java.util.Map;

public class StockOpnameFragment extends Fragment {
    private FragmentStockOpnameBinding binding;
    private InventoryViewModel viewModel;
    private LogViewModel logViewModel;
    private AuthViewModel authViewModel;
    private InventoryAdapter adapter;
    private List<InventoryItem> currentItems;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStockOpnameBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(InventoryViewModel.class);
        logViewModel = new ViewModelProvider(this).get(LogViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        setupRecyclerView();

        viewModel.getAllItems().observe(getViewLifecycleOwner(), items -> {
            this.currentItems = items;
            adapter.setItems(items);
            
            if (items.isEmpty()) {
                seedInitialData();
            }
        });

        binding.btnSubmit.setOnClickListener(v -> submitOpname());
    }

    private void seedInitialData() {
        viewModel.insertItem(new InventoryItem("Biji Kopi", "kg", 10));
        viewModel.insertItem(new InventoryItem("Susu", "liter", 20));
        viewModel.insertItem(new InventoryItem("Syrup Vanilla", "botol", 5));
        viewModel.insertItem(new InventoryItem("Gula", "kg", 15));
        viewModel.insertItem(new InventoryItem("Cup 12oz", "pcs", 100));
    }

    private void setupRecyclerView() {
        adapter = new InventoryAdapter();
        binding.rvInventory.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvInventory.setAdapter(adapter);
    }

    private void submitOpname() {
        Map<Integer, Integer> actuals = adapter.getActualQuantities();
        if (actuals.isEmpty()) {
            Toast.makeText(getContext(), "Please enter actual quantities", Toast.LENGTH_SHORT).show();
            return;
        }

        for (InventoryItem item : currentItems) {
            if (actuals.containsKey(item.getId())) {
                int actual = actuals.get(item.getId());
                viewModel.adjustStock(item, actual, "Stock Opname");
                logViewModel.insert(new ActivityLog("STOCK_ADJUSTMENT", authViewModel.getUserRole(), "Adjusted " + item.getName() + " to " + actual));
            }
        }

        Toast.makeText(getContext(), "Stock Opname submitted successfully", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
