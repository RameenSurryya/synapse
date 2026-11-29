package com.synapse.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Contribution {

    private static final int MAX_MINUTES_PER_DAY = 24 * 60;

    private int contributionId;
    private final Task task;
    private final User author;
    private final LocalDate workDate;
    private final int durationMinutes;
    private final String description;
    private final LocalDateTime loggedAt;

    Contribution(Task task, User author, LocalDate workDate, int durationMinutes, String description) {
        ValidationException.check(workDate != null, "Please choose the work date.");
        ValidationException.check(!workDate.isAfter(LocalDate.now()), "The work date cannot be in the future.");
        ValidationException.check(durationMinutes > 0, "Duration must be more than 0 minutes.");
        ValidationException.check(durationMinutes <= MAX_MINUTES_PER_DAY,
                "Duration cannot be more than 24 hours for one day.");
        ValidationException.check(description != null && !description.isBlank(), "Please describe the work done.");
        this.task = task;
        this.author = author;
        this.workDate = workDate;
        this.durationMinutes = durationMinutes;
        this.description = description.trim();
        this.loggedAt = LocalDateTime.now();
    }

    public Contribution(int contributionId, Task task, User author, LocalDate workDate, int durationMinutes,
                        String description, LocalDateTime loggedAt) {
        this.contributionId = contributionId;
        this.task = task;
        this.author = author;
        this.workDate = workDate;
        this.durationMinutes = durationMinutes;
        this.description = description;
        this.loggedAt = loggedAt;
    }

    // A null start or end date means "no limit" on that side
    public boolean isWithin(LocalDate start, LocalDate end) {
        return (start == null || !workDate.isBefore(start)) && (end == null || !workDate.isAfter(end));
    }

    public int getContributionId() { return contributionId; }
    public void setContributionId(int contributionId) { this.contributionId = contributionId; }
    public Task getTask() { return task; }
    public User getAuthor() { return author; }
    public LocalDate getWorkDate() { return workDate; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getDescription() { return description; }
    public LocalDateTime getLoggedAt() { return loggedAt; }
}