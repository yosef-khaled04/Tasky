package com.example.tasky;

import android.content.Context;
import android.net.Uri;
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
    private final Context appContext;

    public TaskRepository(Context context) {
        appContext = context.getApplicationContext();
        taskDao = AppDatabase.getInstance(context).taskDao();
    }
    // بيجيب كل المهام (ولو القاعدة فاضية بيضيف بيانات تجريبية)
    public void loadTasks(Callback<List<TaskEntity>> callback) {
        executor.execute(() -> {                       // Background thread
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
    // إضافة مهمة جديدة
    public void insert(TaskEntity task, Runnable onDone) {
        executor.execute(() -> {          // Worker: الكتابة بالقاعدة
            taskDao.insert(task);
            mainHandler.post(onDone);     // Main: نخبر الشاشة إنه خلص
        });
    }

    // حفظ مهمة مع صورة: النسخ والحفظ كلهم بالخلفية
    public void insertWithImage(TaskEntity task, Uri imageUri, Runnable onDone) {
        executor.execute(() -> {
            if (imageUri != null) {
                task.setImagePath(ImageStorage.copyToInternal(appContext, imageUri));
            }
            taskDao.insert(task);
            mainHandler.post(onDone);
        });
    }

}