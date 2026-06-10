package com.andika.temusuapos.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.model.InventoryItem;
import com.andika.temusuapos.model.StockLog;
import com.andika.temusuapos.repository.InventoryRepository;
import java.util.List;

public class InventoryViewModel extends AndroidViewModel {
    private InventoryRepository repository;
    private LiveData<List<InventoryItem>> allItems;

    public InventoryViewModel(@NonNull Application application) {
        super(application);
        repository = new InventoryRepository(application);
        allItems = repository.getAllItems();
    }

    public LiveData<List<InventoryItem>> getAllItems() {
        return allItems;
    }

    public void insertItem(InventoryItem item) {
        repository.insertItem(item);
    }

    public void updateItem(InventoryItem item) {
        repository.updateItem(item);
    }

    public void adjustStock(InventoryItem item, int newStock, String note) {
        repository.adjustStock(item, newStock, note);
    }

    public LiveData<List<StockLog>> getLogsForItem(int id) {
        return repository.getLogsForItem(id);
    }
}
