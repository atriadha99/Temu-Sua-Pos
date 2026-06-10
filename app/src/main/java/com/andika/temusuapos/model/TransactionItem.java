package com.andika.temusuapos.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transaction_items")
public class TransactionItem {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int transactionId;
    private int productId;
    private String productName;
    private int quantity;
    private double price;

    public TransactionItem() {}

    public TransactionItem(int transactionId, Product product, int quantity) {
        this.transactionId = transactionId;
        this.productId = product.getId();
        this.productName = product.getName();
        this.quantity = quantity;
        this.price = product.getSalePrice();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
