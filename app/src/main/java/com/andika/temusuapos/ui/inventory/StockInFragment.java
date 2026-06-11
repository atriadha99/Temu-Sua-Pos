package com.andika.temusuapos.ui.inventory;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.databinding.FragmentStockInBinding;
import com.andika.temusuapos.model.ActivityLog;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.viewmodel.AuthViewModel;
import com.andika.temusuapos.viewmodel.LogViewModel;
import com.andika.temusuapos.viewmodel.ProductViewModel;
import java.util.ArrayList;
import java.util.List;

public class StockInFragment extends Fragment {
    private FragmentStockInBinding binding;
    private ProductViewModel productViewModel;
    private LogViewModel logViewModel;
    private AuthViewModel authViewModel;
    private List<Product> productList = new ArrayList<>();
    private Product selectedProduct;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStockInBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        logViewModel = new ViewModelProvider(this).get(LogViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupProductDropdown();

        binding.btnSave.setOnClickListener(v -> saveStockIn());
    }

    private void setupProductDropdown() {
        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            this.productList = products;
            List<String> names = new ArrayList<>();
            for (Product p : products) names.add(p.getName());
            
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, names);
            binding.actProduct.setAdapter(adapter);
        });

        binding.actProduct.setOnItemClickListener((parent, view, position, id) -> selectedProduct = productList.get(position));
    }

    private void saveStockIn() {
        if (selectedProduct == null) {
            Toast.makeText(getContext(), "Please select a product", Toast.LENGTH_SHORT).show();
            return;
        }

        if (binding.etQty.getText() == null) return;
        String qtyStr = binding.etQty.getText().toString();
        if (qtyStr.isEmpty()) {
            Toast.makeText(getContext(), "Please enter quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        int qtyIn = Integer.parseInt(qtyStr);
        String supplier = binding.etSupplier.getText() != null ? binding.etSupplier.getText().toString() : "";
        String note = binding.etNote.getText() != null ? binding.etNote.getText().toString() : "";

        selectedProduct.setStock(selectedProduct.getStock() + qtyIn);
        productViewModel.update(selectedProduct);

        logViewModel.insert(new ActivityLog("STOCK_IN", authViewModel.getUserRole(), 
            "Stock In " + qtyIn + " " + selectedProduct.getName() + " from " + supplier + ". Note: " + note));

        Toast.makeText(getContext(), "Stock In saved successfully", Toast.LENGTH_SHORT).show();
        requireActivity().getSupportFragmentManager().popBackStack();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}