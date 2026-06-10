package com.andika.temusuapos.ui.pos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.andika.temusuapos.databinding.DialogCheckoutBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class CheckoutDialogFragment extends BottomSheetDialogFragment {
    private DialogCheckoutBinding binding;
    private double subtotal;
    private OnCheckoutListener listener;
    private String selectedPayment = "CASH";

    public interface OnCheckoutListener {
        void onConfirm(double discount, double tax, String paymentMethod);
    }

    public static CheckoutDialogFragment newInstance(double subtotal, OnCheckoutListener listener) {
        CheckoutDialogFragment fragment = new CheckoutDialogFragment();
        fragment.subtotal = subtotal;
        fragment.listener = listener;
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCheckoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        updateTotal();

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateTotal();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etDiscount.addTextChangedListener(watcher);
        binding.etTax.addTextChangedListener(watcher);

        binding.togglePayment.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == binding.btnCash.getId()) selectedPayment = "CASH";
                else if (checkedId == binding.btnQris.getId()) selectedPayment = "QRIS";
                else if (checkedId == binding.btnDebit.getId()) selectedPayment = "DEBIT";
            }
        });

        binding.btnConfirm.setOnClickListener(v -> {
            double discount = 0;
            double taxPercent = 0;
            try {
                if (!binding.etDiscount.getText().toString().isEmpty())
                    discount = Double.parseDouble(binding.etDiscount.getText().toString());
                if (!binding.etTax.getText().toString().isEmpty())
                    taxPercent = Double.parseDouble(binding.etTax.getText().toString());
            } catch (Exception e) {}

            listener.onConfirm(discount, taxPercent, selectedPayment);
            dismiss();
        });
    }

    private void updateTotal() {
        double discount = 0;
        double taxPercent = 0;
        try {
            if (!binding.etDiscount.getText().toString().isEmpty())
                discount = Double.parseDouble(binding.etDiscount.getText().toString());
            if (!binding.etTax.getText().toString().isEmpty())
                taxPercent = Double.parseDouble(binding.etTax.getText().toString());
        } catch (Exception e) {}

        double taxableAmount = subtotal - discount;
        double tax = taxableAmount * (taxPercent / 100);
        double total = taxableAmount + tax;

        binding.tvTotalValue.setText("Rp " + String.format("%,.0f", total));
    }
}
