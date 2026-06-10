package com.andika.temusuapos.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.andika.temusuapos.model.InventoryItem;
import com.andika.temusuapos.model.StockLog;
import java.util.List;

@Dao
public interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY name ASC")
    LiveData<List<InventoryItem>> getAllInventoryItems();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertItem(InventoryItem item);

    @Update
    void updateItem(InventoryItem item);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStockLog(StockLog log);

    @Query("SELECT * FROM stock_logs WHERE referenceType = :type AND referenceId = :id ORDER BY timestamp DESC")
    LiveData<List<StockLog>> getLogsForItem(String type, int id);
}
