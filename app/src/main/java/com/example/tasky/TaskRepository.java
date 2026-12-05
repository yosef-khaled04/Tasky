package com.example.tasky;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    public interface Callback<T> { void onResult(T result); }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final TaskDao taskDao;

    public TaskRepository(Context context) {
        taskDao = AppDatabase.getInstance(context).taskDao();
    }

    // بيجيب كل المهام (ولو القاعدة فاضية بيضيف بيانات تجريبية)
    public void loadTasks(Callback<List<TaskEntity>> callback) {
        executor.execute(() -> {                       // Background thread
            if (taskDao.getAllTasks().isEmpty()) {
                taskDao.insert(new TaskEntity("Fiber Node Failure", "Zone 4, Street 10", "Pending"));
                taskDao.insert(new TaskEntity("Substation Backup Offline", "Main Substation B", "In Progress"));
                taskDao.insert(new TaskEntity("Optical Splitter Re-patch", "Industrial Sector 9", "Pending"));
            }
            List<TaskEntity> tasks = taskDao.getAllTasks();
            mainHandler.post(() -> callback.onResult(tasks));   // رجوع للـ Main thread
        });
    }

    // تحديث الحالة (المطلوب بالواجب)
    public void updateStatus(int id, String status, Runnable onDone) {
        executor.execute(() -> {
            taskDao.updateStatus(id, status);
            mainHandler.post(onDone);
        });
    }
}