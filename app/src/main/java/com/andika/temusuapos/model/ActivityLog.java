package com.andika.temusuapos.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import androidx.room.Ignore;

@Entity(tableName = "activity_logs")
public class ActivityLog {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String action; // LOGIN, LOGOUT, TRANSACTION, STOCK_ADJUSTMENT
    private String userName;
    private long timestamp;
    private String details;

    public ActivityLog() {}

    @Ignore
    public ActivityLog(String action, String userName, String details) {
        this.action = action;
        this.userName = userName;
        this.details = details;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
