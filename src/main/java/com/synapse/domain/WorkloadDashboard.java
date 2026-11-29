package com.synapse.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkloadDashboard {

    private final LocalDate startDate;
    private final LocalDate endDate;
    private final List<MemberWorkload> rows = new ArrayList<>();

    public WorkloadDashboard(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void addRow(MemberWorkload row) {
        rows.add(row);
    }

    public double getCompletionRate() {
        int completed = 0;
        int total = 0;
        for (MemberWorkload row : rows) {
            completed += row.getCompletedTasks();
            total += row.getCompletedTasks() + row.getPendingTasks();
        }
        return total == 0 ? 0 : completed * 100.0 / total;
    }

    public double getTotalHours() {
        double total = 0;
        for (MemberWorkload row : rows) {
            total += row.getLoggedHours();
        }
        return total;
    }

    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public List<MemberWorkload> getRows() { return rows; }
}