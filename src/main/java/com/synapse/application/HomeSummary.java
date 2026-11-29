package com.synapse.application;

import com.synapse.domain.Project;

import java.util.List;

public class HomeSummary {

    private final List<Project> projectList;
    private final int unreadNotificationCount;

    public HomeSummary(List<Project> projectList, int unreadNotificationCount) {
        this.projectList = projectList;
        this.unreadNotificationCount = unreadNotificationCount;
    }

    public List<Project> getProjectList() { return projectList; }
    public int getUnreadNotificationCount() { return unreadNotificationCount; }
}