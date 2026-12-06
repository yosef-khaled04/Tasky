package com.example.tasky;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private TaskRepository repository;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        repository = new TaskRepository(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(task -> {
            Intent intent = new Intent(this, TaskDetailActivity.class);
            intent.putExtra("EXTRA_TASK", task);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
        findViewById(R.id.fabAddTask).setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));

    }

    @Override
    protected void onResume() {
        super.onResume();
        // كل ما نرجع للشاشة بنجيب البيانات من جديد من القاعدة
        repository.loadTasks(tasks -> {
            adapter.setTasks(tasks);
            findViewById(R.id.tvEmpty).setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}