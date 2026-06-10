package com.andika.temusuapos.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.database.AppDatabase;
import com.andika.temusuapos.database.ProductDao;
import com.andika.temusuapos.database.TransactionDao;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.model.TransactionItem;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionRepository {
    private TransactionDao transactionDao;
    private ProductDao productDao;
    private ExecutorService executorService;

    public TransactionRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        transactionDao = db.transactionDao();
        productDao = db.productDao();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    public void saveTransaction(Transaction transaction, List<TransactionItem> items, List<Product> productsToUpdate) {
        executorService.execute(() -> {
            long transactionId = transactionDao.insertTransaction(transaction);
            for (TransactionItem item : items) {
                item.setTransactionId((int) transactionId);
            }
            transactionDao.insertTransactionItems(items);

            // Update Stock
            for (Product product : productsToUpdate) {
                productDao.update(product);
            }
        });
    }

    public LiveData<List<TransactionItem>> getItemsForTransaction(int transactionId) {
        return transactionDao.getItemsForTransaction(transactionId);
    }
}
