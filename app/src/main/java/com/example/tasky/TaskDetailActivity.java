package com.example.tasky;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.io.File;

public class TaskDetailActivity extends AppCompatActivity {

    private TaskRepository repository;
    private TaskEntity task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        repository = new TaskRepository(this);
        task = (TaskEntity) getIntent().getSerializableExtra("EXTRA_TASK");

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        Button btnInProgress = findViewById(R.id.btnMarkInProgress);
        Button btnCompleted = findViewById(R.id.btnMarkCompleted);

        if (task != null) {
            tvTitle.setText(task.getTitle());
            tvLocation.setText(getString(R.string.detail_location, task.getLocation()));
            tvStatus.setText(getString(R.string.detail_status,
                    StatusUtils.toDisplay(this, task.getStatus())));
            ImageView ivDetailImage = findViewById(R.id.ivDetailImage);
            if (task.getImagePath() != null) {
                ivDetailImage.setVisibility(View.VISIBLE);
                Glide.with(this)
                        .load(new File(task.getImagePath()))
                        .centerCrop()
                        .into(ivDetailImage);
            }
        }

        btnInProgress.setOnClickListener(v -> changeStatus("In Progress"));
        btnCompleted.setOnClickListener(v -> changeStatus("Completed"));
    }

    private void changeStatus(String newStatus) {
        if (task == null) return;
        repository.updateStatus(task.getId(), newStatus, () -> {
            Toast.makeText(this, getString(R.string.label_status,
                    StatusUtils.toDisplay(this, newStatus)), Toast.LENGTH_SHORT).show();
            finish();   // رجوع للليستة، وonResume بيحدّثها
        });
    }

}