package com.synapse.domain;

import java.time.LocalDateTime;

public class StatusChange {

    private final Task task;
    private final TaskStatus fromStatus;
    private final TaskStatus toStatus;
    private final User changedBy;
    private final LocalDateTime changedAt;

    StatusChange(Task task, TaskStatus fromStatus, TaskStatus toStatus, User changedBy) {
        this.task = task;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.changedAt = LocalDateTime.now();
    }

    public Task getTask() { return task; }
    public TaskStatus getFromStatus() { return fromStatus; }
    public TaskStatus getToStatus() { return toStatus; }
    public User getChangedBy() { return changedBy; }
    public LocalDateTime getChangedAt() { return changedAt; }
}