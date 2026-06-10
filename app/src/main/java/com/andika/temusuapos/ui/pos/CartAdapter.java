package com.andika.temusuapos.ui.pos;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.andika.temusuapos.databinding.ItemCartBinding;
import com.andika.temusuapos.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<Product> products = new ArrayList<>();
    private Map<Product, Integer> cart;
    private OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onQuantityChange(Product product, int newQuantity);
    }

    public CartAdapter(Map<Product, Integer> cart, OnCartChangeListener listener) {
        this.cart = cart;
        this.listener = listener;
        updateList();
    }

    public void updateList() {
        this.products = new ArrayList<>(cart.keySet());
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product product = products.get(position);
        int quantity = cart.get(product);

        holder.binding.tvName.setText(product.getName());
        holder.binding.tvPrice.setText("Rp " + String.format("%,.0f", product.getSalePrice() * quantity));
        holder.binding.tvQuantity.setText(String.valueOf(quantity));

        holder.binding.btnPlus.setOnClickListener(v -> listener.onQuantityChange(product, quantity + 1));
        holder.binding.btnMinus.setOnClickListener(v -> listener.onQuantityChange(product, quantity - 1));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ItemCartBinding binding;
        public CartViewHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
