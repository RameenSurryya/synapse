package com.synapse.domain;

public class MemberWorkload {

    private final User member;
    private int loggedMinutes;
    private int completedTasks;
    private int pendingTasks;

    public MemberWorkload(User member) {
        this.member = member;
    }

    public void addMinutes(int minutes) {
        loggedMinutes += minutes;
    }

    public void addTask(Task task) {
        if (task.getStatus() == TaskStatus.DONE) {
            completedTasks++;
        } else {
            pendingTasks++;
        }
    }

    public double getLoggedHours() {
        return loggedMinutes / 60.0;
    }

    public User getMember() { return member; }
    public int getLoggedMinutes() { return loggedMinutes; }
    public int getCompletedTasks() { return completedTasks; }
    public int getPendingTasks() { return pendingTasks; }
}