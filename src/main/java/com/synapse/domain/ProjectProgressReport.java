package com.synapse.domain;

import java.time.LocalDate;

public class ProjectProgressReport extends ProgressReport {

    public ProjectProgressReport(Project project, LocalDate startDate, LocalDate endDate, User generatedBy) {
        super(ReportType.PROJECT_PROGRESS, project, startDate, endDate, generatedBy);
    }

    @Override
    public void build() {
        rows.clear();
        for (Task task : project.getTasks()) {
            String assignee = task.getAssignee() == null ? "Unassigned" : task.getAssignee().getFullName();
            rows.add(new String[] {
                    task.getTitle(), assignee, task.getStatus().toString(), task.getPriority().toString(),
                    task.getDeadline().format(DATE_FORMAT), hours(task.getLoggedMinutesBetween(startDate, endDate))
            });
        }
    }

    @Override
    public String getTitle() {
        return "Project Progress Report";
    }

    @Override
    public String[] getHeaders() {
        return new String[] {"Task", "Assigned To", "Status", "Priority", "Deadline", "Hours"};
    }

    @Override
    public String getSummary() {
        WorkloadDashboard dashboard = project.computeWorkload(startDate, endDate, null);
        return String.format("Tasks: %d | Completion: %.0f%% | Hours logged: %.1f",
                project.getTasks().size(), dashboard.getCompletionRate(), dashboard.getTotalHours());
    }
}