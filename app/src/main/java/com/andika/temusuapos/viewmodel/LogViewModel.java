package com.andika.temusuapos.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.model.ActivityLog;
import com.andika.temusuapos.repository.LogRepository;
import java.util.List;

public class LogViewModel extends AndroidViewModel {
    private LogRepository repository;
    private LiveData<List<ActivityLog>> allLogs;

    public LogViewModel(@NonNull Application application) {
        super(application);
        repository = new LogRepository(application);
        allLogs = repository.getAllLogs();
    }

    public LiveData<List<ActivityLog>> getAllLogs() {
        return allLogs;
    }

    public void insert(ActivityLog log) {
        repository.insert(log);
    }
}
