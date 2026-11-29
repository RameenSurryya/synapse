package com.synapse.application;

import com.synapse.domain.Project;
import com.synapse.domain.ValidationException;
import com.synapse.domain.WorkloadDashboard;

import java.time.LocalDate;

// UC10 View Workload Dashboard
public class DashboardController extends UseCaseController {

    private Project currentProject;

    public WorkloadDashboard openWorkloadDashboard(int projectId) {
        currentProject = loadProjectForMember(projectId);
        return currentProject.computeWorkload(null, null, null);
    }

    public WorkloadDashboard filterDashboard(LocalDate startDate, LocalDate endDate, Integer memberId) {
        ValidationException.check(currentProject != null, "Please open a project first.");
        ValidationException.check(startDate == null || endDate == null || !endDate.isBefore(startDate),
                "The end date cannot be before the start date.");
        currentProject = loadProjectForMember(currentProject.getProjectId());
        return currentProject.computeWorkload(startDate, endDate, memberId);
    }

    public Project getCurrentProject() {
        return currentProject;
    }
}