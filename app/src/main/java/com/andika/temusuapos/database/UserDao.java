package com.andika.temusuapos.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.andika.temusuapos.model.User;
import java.util.List;

import androidx.annotation.NonNull;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users ORDER BY username ASC")
    LiveData<List<User>> getAllUsers();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(@NonNull User user);

    @Update
    void update(@NonNull User user);
}