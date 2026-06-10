package com.andika.temusuapos.ui.products;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.andika.temusuapos.databinding.FragmentProductListBinding;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.viewmodel.ProductViewModel;

public class ProductListFragment extends Fragment {
    private FragmentProductListBinding binding;
    private ProductViewModel viewModel;
    private ProductAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        setupRecyclerView();

        viewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            adapter.setProducts(products);
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    viewModel.searchProducts(s.toString()).observe(getViewLifecycleOwner(), products -> {
                        adapter.setProducts(products);
                    });
                } else {
                    viewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
                        adapter.setProducts(products);
                    });
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.fabAdd.setOnClickListener(v -> {
            startActivity(new android.content.Intent(getContext(), AddProductActivity.class));
        });
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter();
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvProducts.setAdapter(adapter);

        adapter.setOnProductClickListener(product -> {
            android.content.Intent intent = new android.content.Intent(getContext(), AddProductActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
