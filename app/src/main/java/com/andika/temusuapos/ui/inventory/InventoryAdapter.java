package com.andika.temusuapos.ui.inventory;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.andika.temusuapos.databinding.ItemInventoryBinding;
import com.andika.temusuapos.model.InventoryItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {
    private List<InventoryItem> items = new ArrayList<>();
    private Map<Integer, Integer> actualQuantities = new HashMap<>();

    public void setItems(List<InventoryItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    public Map<Integer, Integer> getActualQuantities() {
        return actualQuantities;
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInventoryBinding binding = ItemInventoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new InventoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        InventoryItem item = items.get(position);
        holder.binding.tvName.setText(item.getName() + " (" + item.getUnit() + ")");
        holder.binding.tvCurrentStock.setText("System Qty: " + item.getStock());

        holder.binding.etActualQty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    int actual = Integer.parseInt(s.toString());
                    int diff = actual - item.getStock();
                    holder.binding.tvDifference.setText("Difference: " + diff);
                    actualQuantities.put(item.getId(), actual);
                } else {
                    holder.binding.tvDifference.setText("Difference: 0");
                    actualQuantities.remove(item.getId());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class InventoryViewHolder extends RecyclerView.ViewHolder {
        ItemInventoryBinding binding;
        public InventoryViewHolder(ItemInventoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
