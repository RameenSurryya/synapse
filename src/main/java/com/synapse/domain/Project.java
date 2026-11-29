package com.synapse.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Project {

    private int projectId;
    private String title;
    private final String description;
    private final String projectCode;
    private LocalDate deadline;
    private Course course;
    private final LocalDateTime createdAt;
    private final List<Membership> memberships = new ArrayList<>();
    private final List<Task> tasks = new ArrayList<>();

    public Project(String title, String description, Course course, LocalDate deadline, String projectCode) {
        validateSettings(title, course, deadline);
        this.title = title.trim();
        this.description = description == null ? "" : description.trim();
        this.course = course;
        this.deadline = deadline;
        this.projectCode = projectCode;
        this.createdAt = LocalDateTime.now();
    }

    public Project(int projectId, String title, String description, String projectCode, LocalDate deadline,
                   Course course, LocalDateTime createdAt) {
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.projectCode = projectCode;
        this.deadline = deadline;
        this.course = course;
        this.createdAt = createdAt;
    }

    public Membership addMember(User user, Role role) {
        ValidationException.check(!isMember(user), "You are already a member of this project.");
        Membership membership = new Membership(user, role, LocalDateTime.now());
        memberships.add(membership);
        return membership;
    }

    public void attachMembership(Membership membership) {
        memberships.add(membership);
    }

    public void removeMember(User member) {
        ValidationException.check(isMember(member), "This user is not a member of the project.");
        ValidationException.check(!isLeader(member), "The project leader cannot be removed from the project.");
        memberships.removeIf(m -> m.getMember().getUserId() == member.getUserId());
        for (Task task : tasks) {
            if (task.isAssignedTo(member) && task.getStatus() != TaskStatus.DONE) {
                task.unassign();
            }
        }
    }

    public boolean isMember(User user) {
        for (Membership m : memberships) {
            if (m.getMember().getUserId() == user.getUserId()) {
                return true;
            }
        }
        return false;
    }

    public boolean isLeader(User user) {
        for (Membership m : memberships) {
            if (m.isLeader() && m.getMember().getUserId() == user.getUserId()) {
                return true;
            }
        }
        return false;
    }

    public User getLeader() {
        for (Membership m : memberships) {
            if (m.isLeader()) {
                return m.getMember();
            }
        }
        return null;
    }

    public List<User> getMembers() {
        List<User> members = new ArrayList<>();
        for (Membership m : memberships) {
            members.add(m.getMember());
        }
        return members;
    }

    public User findMember(int userId) {
        for (User member : getMembers()) {
            if (member.getUserId() == userId) {
                return member;
            }
        }
        throw new ValidationException("The selected user is not a member of this project.");
    }

    public Task findTask(int taskId) {
        for (Task task : tasks) {
            if (task.getTaskId() == taskId) {
                return task;
            }
        }
        throw new ValidationException("Task not found in this project.");
    }

    public Task createTask(String title, String description, Priority priority, LocalDate deadline, User assignee) {
        ValidationException.check(assignee == null || isMember(assignee), "Tasks can only be assigned to members.");
        Task task = new Task(this, title, description, priority, deadline, assignee);
        tasks.add(task);
        return task;
    }

    public void attachTask(Task task) {
        tasks.add(task);
    }

    public void updateSettings(String title, Course course, LocalDate deadline) {
        validateSettings(title, course, deadline);
        this.title = title.trim();
        this.course = course;
        this.deadline = deadline;
    }

    public WorkloadDashboard computeWorkload(LocalDate start, LocalDate end, Integer memberId) {
        WorkloadDashboard dashboard = new WorkloadDashboard(start, end);
        for (User member : getMembers()) {
            if (memberId != null && member.getUserId() != memberId) {
                continue;
            }
            MemberWorkload row = new MemberWorkload(member);
            for (Task task : tasks) {
                row.addMinutes(task.getLoggedMinutesFor(member, start, end));
                if (task.isAssignedTo(member)) {
                    row.addTask(task);
                }
            }
            dashboard.addRow(row);
        }
        return dashboard;
    }

    public ProgressReport createReport(ReportType type, List<User> members, LocalDate start, LocalDate end,
                                       User generatedBy) {
        ValidationException.check(type != null, "Please choose a report type.");
        if (type == ReportType.PROJECT_PROGRESS) {
            return new ProjectProgressReport(this, start, end, generatedBy);
        }
        return new IndividualContributionReport(this, members, start, end, generatedBy);
    }

    private static void validateSettings(String title, Course course, LocalDate deadline) {
        ValidationException.check(title != null && title.trim().length() >= 3,
                "Project title must be at least 3 characters.");
        ValidationException.check(course != null, "Course is required.");
        ValidationException.check(deadline != null, "Please choose a deadline.");
        ValidationException.check(!deadline.isBefore(LocalDate.now()), "The deadline cannot be in the past.");
    }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getProjectCode() { return projectCode; }
    public LocalDate getDeadline() { return deadline; }
    public Course getCourse() { return course; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Membership> getMemberships() { return memberships; }
    public List<Task> getTasks() { return tasks; }

    @Override
    public String toString() {
        return title;
    }
}