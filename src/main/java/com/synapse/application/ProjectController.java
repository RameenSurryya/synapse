package com.synapse.application;

import com.synapse.domain.Course;
import com.synapse.domain.Membership;
import com.synapse.domain.Project;
import com.synapse.domain.Role;
import com.synapse.domain.User;
import com.synapse.domain.ValidationException;
import com.synapse.services.ProjectCodeGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;

// UC4 Create Project, UC5 Join Project, UC6 Configure Project Settings
public class ProjectController extends UseCaseController {

    private static final int MAX_WRONG_CODES = 3;

    private final ProjectCodeGenerator codeGenerator = new ProjectCodeGenerator(projects);
    private int wrongCodes;
    private LocalDateTime joinBlockedUntil;

    public void requestNewProject() {
        currentUser();
    }

    public Project createProject(String title, String description, String courseCode, String courseName,
                                 LocalDate deadline) {
        User leader = currentUser();
        Course course = new Course(courseCode, courseName);
        Project project = new Project(title, description, course, deadline, codeGenerator.generateUniqueCode());
        project.addMember(leader, Role.LEADER);
        projects.save(project);
        return project;
    }

    public void requestJoinProject() {
        currentUser();
    }

    public Project joinProject(String projectCode) {
        User user = currentUser();
        ValidationException.check(joinBlockedUntil == null || LocalDateTime.now().isAfter(joinBlockedUntil),
                "Too many invalid codes. Please wait a few seconds and try again.");
        ValidationException.check(projectCode != null && !projectCode.isBlank(), "Please enter a project code.");
        Project project = projects.findByCode(projectCode);
        if (project == null) {
            wrongCodes++;
            if (wrongCodes >= MAX_WRONG_CODES) {
                joinBlockedUntil = LocalDateTime.now().plusSeconds(30);
                wrongCodes = 0;
            }
            throw new ValidationException("This project code is invalid.");
        }
        wrongCodes = 0;
        Membership membership = project.addMember(user, Role.MEMBER);
        projects.saveMembership(project, membership);
        return project;
    }

    public Project openProject(int projectId) {
        return loadProjectForMember(projectId);
    }

    public Project openSettings(int projectId) {
        return loadProjectForLeader(projectId);
    }

    public Project updateSettings(int projectId, String title, String course, LocalDate deadline) {
        Project project = loadProjectForLeader(projectId);
        project.updateSettings(title, Course.parse(course), deadline);
        projects.update(project);
        return project;
    }

    public Project removeMember(int projectId, int memberId) {
        Project project = loadProjectForLeader(projectId);
        User member = project.findMember(memberId);
        project.removeMember(member);
        projects.removeMember(project, member);
        return project;
    }
}