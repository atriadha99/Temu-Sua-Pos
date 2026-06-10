package com.andika.temusuapos.ui.products;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.databinding.ActivityAddProductBinding;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.viewmodel.ProductViewModel;

public class AddProductActivity extends AppCompatActivity {
    private ActivityAddProductBinding binding;
    private ProductViewModel viewModel;
    private String[] categories = {"Coffee", "Non Coffee", "Food", "Snack"};
    private Product existingProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        setupToolbar();
        setupCategoryDropdown();

        if (getIntent().hasExtra("product_id")) {
            // This is simplified, usually we'd get the product from VM by ID
            // For now, I'll assume we pass the basic info or handle it as "Add" if not found
            getSupportActionBar().setTitle("Edit Product");
            binding.btnSave.setText("UPDATE PRODUCT");
        }

        binding.btnSave.setOnClickListener(v -> saveProduct());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        binding.actCategory.setAdapter(adapter);
    }

    private void saveProduct() {
        String name = binding.etName.getText().toString().trim();
        String sku = binding.etSku.getText().toString().trim();
        String barcode = binding.etBarcode.getText().toString().trim();
        String category = binding.actCategory.getText().toString().trim();
        String costPriceStr = binding.etCostPrice.getText().toString().trim();
        String salePriceStr = binding.etSalePrice.getText().toString().trim();
        String stockStr = binding.etStock.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();

        if (name.isEmpty() || sku.isEmpty() || category.isEmpty() || costPriceStr.isEmpty() || salePriceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Product product = new Product();
        product.setName(name);
        product.setSku(sku);
        product.setBarcode(barcode);
        product.setCategory(category);
        product.setCostPrice(Double.parseDouble(costPriceStr));
        product.setSalePrice(Double.parseDouble(salePriceStr));
        product.setStock(Integer.parseInt(stockStr));
        product.setDescription(description);

        viewModel.insert(product);
        Toast.makeText(this, "Product saved successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}
