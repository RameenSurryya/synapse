package com.synapse.domain;

import java.util.List;

public enum TaskStatus {
    TO_DO("To-Do"), IN_PROGRESS("In Progress"), REVIEW("Review"), DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    // Workflow: To-Do -> In Progress -> Review -> Done (a task can also be sent one step back)
    public List<TaskStatus> nextStatuses() {
        return switch (this) {
            case TO_DO -> List.of(IN_PROGRESS);
            case IN_PROGRESS -> List.of(TO_DO, REVIEW);
            case REVIEW -> List.of(IN_PROGRESS, DONE);
            case DONE -> List.of();
        };
    }

    public boolean canMoveTo(TaskStatus newStatus) {
        return nextStatuses().contains(newStatus);
    }

    @Override
    public String toString() {
        return label;
    }
}