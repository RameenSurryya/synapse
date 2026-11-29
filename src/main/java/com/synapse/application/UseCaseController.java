package com.synapse.application;

import com.synapse.domain.Project;
import com.synapse.domain.User;
import com.synapse.domain.ValidationException;
import com.synapse.persistence.ProjectRepository;
import com.synapse.persistence.RepositoryFactory;
import com.synapse.services.SessionManager;

// Parent of all GRASP controllers: gives them the logged-in user and access checks
public abstract class UseCaseController {

    protected final SessionManager session = SessionManager.getInstance();
    protected final ProjectRepository projects = RepositoryFactory.projects();

    protected User currentUser() {
        return session.getCurrentUser();
    }

    protected Project loadProjectForMember(int projectId) {
        Project project = projects.findById(projectId);
        ValidationException.check(project != null, "Project not found.");
        ValidationException.check(project.isMember(currentUser()), "You are not a member of this project.");
        return project;
    }

    protected Project loadProjectForLeader(int projectId) {
        Project project = loadProjectForMember(projectId);
        ValidationException.check(project.isLeader(currentUser()), "Only the project leader can do this.");
        return project;
    }
}