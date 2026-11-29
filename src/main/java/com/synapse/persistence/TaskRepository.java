package com.synapse.persistence;

import com.synapse.domain.StatusChange;
import com.synapse.domain.Task;

import java.util.List;

public interface TaskRepository extends Repository<Task> {
    Task findById(int taskId);

    List<Task> findByProject(int projectId);

    void update(Task task);

    void saveStatusChange(StatusChange change);
}