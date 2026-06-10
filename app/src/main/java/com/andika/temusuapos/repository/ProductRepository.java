package com.andika.temusuapos.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.database.AppDatabase;
import com.andika.temusuapos.database.ProductDao;
import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.network.ApiService;
import com.andika.temusuapos.network.RetrofitClient;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductRepository {
    private ProductDao productDao;
    private ApiService apiService;
    private LiveData<List<Product>> allProducts;
    private ExecutorService executorService;

    public ProductRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        productDao = db.productDao();
        apiService = RetrofitClient.getApiService();
        allProducts = productDao.getAllProducts();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<Product>> getAllProducts() {
        refreshProducts(); // Optional: trigger sync when requested
        return allProducts;
    }

    private void refreshProducts() {
        apiService.getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executorService.execute(() -> {
                        for (Product product : response.body()) {
                            productDao.insert(product);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                // Handle error
            }
        });
    }

    public LiveData<List<Product>> searchProducts(String query) {
        return productDao.searchProducts("%" + query + "%");
    }

    public LiveData<List<Product>> getProductsByCategory(String category) {
        return productDao.getProductsByCategory(category);
    }

    public void insert(Product product) {
        // Local first
        executorService.execute(() -> productDao.insert(product));
        
        // Then Remote
        apiService.createProduct(product).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful()) {
                    // Update local if server returns something important (like a real ID)
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {}
        });
    }

    public void update(Product product) {
        executorService.execute(() -> productDao.update(product));
        apiService.updateProduct(product.getId(), product).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {}
            @Override
            public void onFailure(Call<Product> call, Throwable t) {}
        });
    }

    public void delete(Product product) {
        executorService.execute(() -> productDao.delete(product));
        apiService.deleteProduct(product.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {}
            @Override
            public void onFailure(Call<Void> call, Throwable t) {}
        });
    }
}
