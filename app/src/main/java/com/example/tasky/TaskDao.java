package com.example.tasky;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    void insert(TaskEntity task);

    @Update
    void update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    @Query("SELECT * FROM tasks ORDER BY id DESC")
    List<TaskEntity> getAllTasks();

    @Query("SELECT * FROM tasks WHERE id = :id")
    TaskEntity getTaskById(int id);

    @Query("UPDATE tasks SET status = :status WHERE id = :id")
    void updateStatus(int id, String status);
}