package com.example.tasky;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener { void onTaskClick(TaskEntity task); }

    private List<TaskEntity> tasks = new ArrayList<>();
    private final OnTaskClickListener listener;

    public TaskAdapter(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<TaskEntity> newTasks) {
        tasks = newTasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskEntity task = tasks.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvTitle.setText(task.getTitle());
        holder.tvLocation.setText(ctx.getString(R.string.label_site, task.getLocation()));
        holder.tvStatus.setText(ctx.getString(R.string.label_status,
                StatusUtils.toDisplay(ctx, task.getStatus())));
        holder.tvStatus.setTextColor(StatusUtils.toColor(task.getStatus()));

        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));

        if (task.getImagePath() != null) {
            Glide.with(holder.itemView)
                    .load(new File(task.getImagePath()))
                    .centerCrop()
                    .into(holder.ivThumb);
        } else {
            Glide.with(holder.itemView).clear(holder.ivThumb);
        }
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvLocation, tvStatus;
        final ImageView ivThumb;                                   // ← هون مكانه

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            ivThumb = itemView.findViewById(R.id.ivThumb);         // ← وهون بنعرّفه
        }
    }
}