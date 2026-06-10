package com.andika.temusuapos.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.model.TransactionItem;
import com.andika.temusuapos.repository.TransactionRepository;
import java.util.List;

public class TransactionViewModel extends AndroidViewModel {
    private TransactionRepository repository;
    private LiveData<List<Transaction>> allTransactions;

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
        allTransactions = repository.getAllTransactions();
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return allTransactions;
    }

    public void saveTransaction(Transaction transaction, List<TransactionItem> items, List<Product> productsToUpdate) {
        repository.saveTransaction(transaction, items, productsToUpdate);
    }

    public LiveData<List<TransactionItem>> getItemsForTransaction(int transactionId) {
        return repository.getItemsForTransaction(transactionId);
    }
}
