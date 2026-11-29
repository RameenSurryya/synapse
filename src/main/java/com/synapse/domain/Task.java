package com.synapse.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Task {

    private int taskId;
    private final Project project;
    private final String title;
    private final String description;
    private final Priority priority;
    private final LocalDate deadline;
    private TaskStatus status;
    private User assignee;
    private final LocalDateTime createdAt;
    private LocalDateTime statusUpdatedAt;
    private final List<StatusChange> history = new ArrayList<>();
    private final List<Contribution> contributions = new ArrayList<>();

    Task(Project project, String title, String description, Priority priority, LocalDate deadline, User assignee) {
        ValidationException.check(title != null && !title.isBlank(), "Task title is required.");
        ValidationException.check(priority != null, "Please choose a priority.");
        ValidationException.check(deadline != null, "Please choose a deadline.");
        ValidationException.check(!deadline.isBefore(LocalDate.now()), "The task deadline cannot be in the past.");
        this.project = project;
        this.title = title.trim();
        this.description = description == null ? "" : description.trim();
        this.priority = priority;
        this.deadline = deadline;
        this.assignee = assignee;
        this.status = TaskStatus.TO_DO;
        this.createdAt = LocalDateTime.now();
        this.statusUpdatedAt = createdAt;
    }

    public Task(int taskId, Project project, String title, String description, Priority priority, LocalDate deadline,
                TaskStatus status, User assignee, LocalDateTime createdAt, LocalDateTime statusUpdatedAt) {
        this.taskId = taskId;
        this.project = project;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
        this.assignee = assignee;
        this.createdAt = createdAt;
        this.statusUpdatedAt = statusUpdatedAt;
    }

    public boolean isAssignedTo(User user) {
        return assignee != null && assignee.getUserId() == user.getUserId();
    }

    public boolean canBeChangedBy(User user) {
        return isAssignedTo(user) || project.isLeader(user);
    }

    public List<TaskStatus> getAllowedNextStatuses() {
        return status.nextStatuses();
    }

    public StatusChange changeStatus(TaskStatus newStatus, User changedBy) {
        ValidationException.check(canBeChangedBy(changedBy),
                "Only the assigned member or the project leader can change this task.");
        ValidationException.check(status.canMoveTo(newStatus),
                "A task in " + status + " can only move to: " + status.nextStatuses());
        StatusChange change = new StatusChange(this, status, newStatus, changedBy);
        history.add(change);
        status = newStatus;
        statusUpdatedAt = LocalDateTime.now();
        return change;
    }

    public Contribution logContribution(User author, LocalDate workDate, int minutes, String description) {
        ValidationException.check(project.isMember(author), "Only project members can log work on this task.");
        Contribution contribution = new Contribution(this, author, workDate, minutes, description);
        contributions.add(contribution);
        return contribution;
    }

    public void attachContribution(Contribution contribution) {
        contributions.add(contribution);
    }

    public int getTotalLoggedMinutes() {
        int total = 0;
        for (Contribution c : contributions) {
            total += c.getDurationMinutes();
        }
        return total;
    }

    public int getLoggedMinutesBetween(LocalDate start, LocalDate end) {
        int total = 0;
        for (Contribution c : contributions) {
            if (c.isWithin(start, end)) {
                total += c.getDurationMinutes();
            }
        }
        return total;
    }

    public int getLoggedMinutesFor(User member, LocalDate start, LocalDate end) {
        int total = 0;
        for (Contribution c : contributions) {
            if (c.getAuthor().getUserId() == member.getUserId() && c.isWithin(start, end)) {
                total += c.getDurationMinutes();
            }
        }
        return total;
    }

    public boolean isDueWithin(int days) {
        LocalDate today = LocalDate.now();
        return status != TaskStatus.DONE && !deadline.isBefore(today) && !deadline.isAfter(today.plusDays(days));
    }

    public void unassign() {
        assignee = null;
    }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }
    public Project getProject() { return project; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public LocalDate getDeadline() { return deadline; }
    public TaskStatus getStatus() { return status; }
    public User getAssignee() { return assignee; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getStatusUpdatedAt() { return statusUpdatedAt; }
    public List<StatusChange> getHistory() { return history; }
    public List<Contribution> getContributions() { return contributions; }

    @Override
    public String toString() {
        return title;
    }
}