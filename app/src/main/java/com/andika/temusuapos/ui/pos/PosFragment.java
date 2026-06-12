package com.andika.temusuapos.ui.pos;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.andika.temusuapos.databinding.FragmentPosBinding;
import com.andika.temusuapos.model.ActivityLog;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.model.TransactionItem;
import com.andika.temusuapos.ui.products.ProductAdapter;
import com.andika.temusuapos.utils.PrinterHelper;
import com.andika.temusuapos.utils.ReceiptUtils;
import com.andika.temusuapos.viewmodel.AuthViewModel;
import com.andika.temusuapos.viewmodel.LogViewModel;
import com.andika.temusuapos.viewmodel.ProductViewModel;
import com.andika.temusuapos.viewmodel.TransactionViewModel;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.Locale;

public class PosFragment extends Fragment {
    private FragmentPosBinding binding;
    private ProductViewModel productViewModel;
    private TransactionViewModel transactionViewModel;
    private LogViewModel logViewModel;
    private AuthViewModel authViewModel;
    private ProductAdapter productAdapter;
    private CartAdapter cartAdapter;
    private final Map<Product, Integer> cart = new HashMap<>();

    private final ActivityResultLauncher<Intent> barcodeLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    String barcode = result.getData().getStringExtra("barcode");
                    if (barcode != null) {
                        searchProductByBarcode(barcode);
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Intent intent = new Intent(getContext(), BarcodeScannerActivity.class);
                    barcodeLauncher.launch(intent);
                } else {
                    Toast.makeText(getContext(), "Camera permission required", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        logViewModel = new ViewModelProvider(this).get(LogViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupProductList();
        setupCart();

        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> productAdapter.setProducts(products));

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                productViewModel.searchProducts(s.toString()).observe(getViewLifecycleOwner(), products -> productAdapter.setProducts(products));
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnScan.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Intent intent = new Intent(getContext(), BarcodeScannerActivity.class);
                barcodeLauncher.launch(intent);
            } else {
                requestPermissionLauncher.launch(android.Manifest.permission.CAMERA);
            }
        });

        binding.btnCheckout.setOnClickListener(v -> {
            if (cart.isEmpty()) {
                Toast.makeText(getContext(), "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            showCheckoutDialog();
        });
    }

    private void searchProductByBarcode(String barcode) {
        productViewModel.searchProducts(barcode).observe(getViewLifecycleOwner(), products -> {
            if (products != null && !products.isEmpty()) {
                Product product = products.get(0);
                addProductToCart(product);
            } else {
                Toast.makeText(getContext(), "Product not found: " + barcode, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addProductToCart(Product product) {
        if (product.getStock() <= 0) {
            Toast.makeText(getContext(), "Out of stock", Toast.LENGTH_SHORT).show();
            return;
        }
        Integer currentQtyInt = cart.getOrDefault(product, 0);
        int currentQty = currentQtyInt != null ? currentQtyInt : 0;
        if (currentQty < product.getStock()) {
            cart.put(product, currentQty + 1);
            updateCartUI();
        } else {
            Toast.makeText(getContext(), "Not enough stock", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupProductList() {
        productAdapter = new ProductAdapter();
        binding.rvProducts.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvProducts.setAdapter(productAdapter);

        productAdapter.setOnProductClickListener(this::addProductToCart);
    }

    private void setupCart() {
        cartAdapter = new CartAdapter(cart, (product, newQuantity) -> {
            if (newQuantity <= 0) {
                cart.remove(product);
            } else if (newQuantity <= product.getStock()) {
                cart.put(product, newQuantity);
            } else {
                Toast.makeText(getContext(), "Not enough stock", Toast.LENGTH_SHORT).show();
            }
            updateCartUI();
        });
        binding.rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCart.setAdapter(cartAdapter);
    }

    private void updateCartUI() {
        cartAdapter.updateList();
        double subtotal = 0;
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            subtotal += entry.getKey().getSalePrice() * entry.getValue();
        }
        binding.tvSubtotal.setText(String.format(Locale.getDefault(), "Rp %,.0f", subtotal));
        binding.tvTotal.setText(String.format(Locale.getDefault(), "Rp %,.0f", subtotal));
    }

    private void showCheckoutDialog() {
        double subtotal = 0;
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            subtotal += entry.getKey().getSalePrice() * entry.getValue();
        }

        final double finalSubtotal = subtotal;
        CheckoutDialogFragment dialog = CheckoutDialogFragment.newInstance(subtotal, (discount, taxPercent, paymentMethod) -> {
            double taxableAmount = finalSubtotal - discount;
            double tax = taxableAmount * (taxPercent / 100);
            double total = taxableAmount + tax;

            Transaction transaction = new Transaction();
            transaction.setSubtotal(finalSubtotal);
            transaction.setDiscount(discount);
            transaction.setTax(tax);
            transaction.setTotal(total);
            transaction.setPaymentMethod(paymentMethod);

            List<TransactionItem> items = new ArrayList<>();
            List<Product> productsToUpdate = new ArrayList<>();

            for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
                items.add(new TransactionItem(0, entry.getKey(), entry.getValue()));
                Product p = entry.getKey();
                p.setStock(p.getStock() - entry.getValue());
                productsToUpdate.add(p);
            }

            transactionViewModel.saveTransaction(transaction, items, productsToUpdate);

            logViewModel.insert(new ActivityLog("TRANSACTION", authViewModel.getUserRole(), "Transaction #" + transaction.getId() + " completed"));

            File receipt = ReceiptUtils.generateReceiptPdf(getContext(), transaction, items);
            if (receipt != null) {
                ReceiptUtils.shareReceipt(getContext(), receipt);
            }

            // Bluetooth Printing
            PrinterHelper.printReceipt(getContext(), transaction, items);

            cart.clear();
            updateCartUI();
            Toast.makeText(getContext(), "Payment Successful", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getChildFragmentManager(), "checkout");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}