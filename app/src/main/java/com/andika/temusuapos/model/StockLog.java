package com.andika.temusuapos.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import androidx.room.Ignore;

@Entity(tableName = "stock_logs")
public class StockLog {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int referenceId; // Product ID or Inventory Item ID
    private String referenceType; // PRODUCT or INVENTORY
    private String type; // IN, OUT, ADJUSTMENT
    private int quantity;
    private long timestamp;
    private String note;

    public StockLog() {}

    @Ignore
    public StockLog(int referenceId, String referenceType, String type, int quantity, String note) {
        this.referenceId = referenceId;
        this.referenceType = referenceType;
        this.type = type;
        this.quantity = quantity;
        this.timestamp = System.currentTimeMillis();
        this.note = note;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getReferenceId() { return referenceId; }
    public void setReferenceId(int referenceId) { this.referenceId = referenceId; }
    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
