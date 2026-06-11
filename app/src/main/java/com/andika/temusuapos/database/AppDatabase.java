package com.andika.temusuapos.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.andika.temusuapos.model.ActivityLog;
import com.andika.temusuapos.model.Category;
import com.andika.temusuapos.model.InventoryItem;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.model.StockLog;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.model.TransactionItem;
import com.andika.temusuapos.model.User;

@Database(entities = {Product.class, Category.class, InventoryItem.class, StockLog.class, Transaction.class, TransactionItem.class, ActivityLog.class, User.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract ProductDao productDao();
    public abstract InventoryDao inventoryDao();
    public abstract TransactionDao transactionDao();
    public abstract LogDao logDao();
    public abstract UserDao userDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "temu_sua_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
