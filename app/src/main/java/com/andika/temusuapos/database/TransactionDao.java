package com.andika.temusuapos.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import com.andika.temusuapos.model.TransactionItem;
import java.util.List;

@Dao
public interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertTransaction(com.andika.temusuapos.model.Transaction transaction);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTransactionItems(List<TransactionItem> items);

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    LiveData<List<com.andika.temusuapos.model.Transaction>> getAllTransactions();

    @Query("SELECT * FROM transaction_items WHERE transactionId = :transactionId")
    LiveData<List<TransactionItem>> getItemsForTransaction(int transactionId);
}
