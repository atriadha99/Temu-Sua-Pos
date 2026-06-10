package com.andika.temusuapos.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.database.AppDatabase;
import com.andika.temusuapos.database.InventoryDao;
import com.andika.temusuapos.model.InventoryItem;
import com.andika.temusuapos.model.StockLog;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InventoryRepository {
    private InventoryDao inventoryDao;
    private LiveData<List<InventoryItem>> allItems;
    private ExecutorService executorService;

    public InventoryRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        inventoryDao = db.inventoryDao();
        allItems = inventoryDao.getAllInventoryItems();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<InventoryItem>> getAllItems() {
        return allItems;
    }

    public void insertItem(InventoryItem item) {
        executorService.execute(() -> inventoryDao.insertItem(item));
    }

    public void updateItem(InventoryItem item) {
        executorService.execute(() -> inventoryDao.updateItem(item));
    }

    public void adjustStock(InventoryItem item, int newStock, String note) {
        executorService.execute(() -> {
            int difference = newStock - item.getStock();
            String type = difference >= 0 ? "IN" : "OUT";
            if (difference == 0) type = "ADJUSTMENT";
            
            StockLog log = new StockLog(item.getId(), "INVENTORY", "ADJUSTMENT", difference, note);
            inventoryDao.insertStockLog(log);
            
            item.setStock(newStock);
            inventoryDao.updateItem(item);
        });
    }

    public LiveData<List<StockLog>> getLogsForItem(int id) {
        return inventoryDao.getLogsForItem("INVENTORY", id);
    }
}
