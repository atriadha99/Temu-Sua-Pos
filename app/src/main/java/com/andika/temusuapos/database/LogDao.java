package com.andika.temusuapos.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.andika.temusuapos.model.ActivityLog;
import java.util.List;

@Dao
public interface LogDao {
    @Insert
    void insert(ActivityLog log);

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    LiveData<List<ActivityLog>> getAllLogs();
}
