package com.andika.temusuapos.network;

import com.andika.temusuapos.model.Product;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.model.User;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.POST;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    @GET("health")
    Call<Void> checkHealth();

    @POST("auth/login")
    Call<User> login(@Body LoginRequest request);

    // Products
    @GET("products")
    Call<List<Product>> getProducts();

    @POST("products")
    Call<Product> createProduct(@Body Product product);

    @PUT("products/{id}")
    Call<Product> updateProduct(@Path("id") int id, @Body Product product);

    @DELETE("products/{id}")
    Call<Void> deleteProduct(@Path("id") int id);

    // Transactions
    @GET("transactions")
    Call<List<Transaction>> getTransactions();

    @POST("transactions")
    Call<Transaction> createTransaction(@Body Transaction transaction);
}
