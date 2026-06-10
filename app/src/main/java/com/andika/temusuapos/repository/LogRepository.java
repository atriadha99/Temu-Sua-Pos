package com.andika.temusuapos.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.andika.temusuapos.database.AppDatabase;
import com.andika.temusuapos.database.LogDao;
import com.andika.temusuapos.model.ActivityLog;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LogRepository {
    private LogDao logDao;
    private LiveData<List<ActivityLog>> allLogs;
    private ExecutorService executorService;

    public LogRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        logDao = db.logDao();
        allLogs = logDao.getAllLogs();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<ActivityLog>> getAllLogs() {
        return allLogs;
    }

    public void insert(ActivityLog log) {
        executorService.execute(() -> logDao.insert(log));
    }
}
