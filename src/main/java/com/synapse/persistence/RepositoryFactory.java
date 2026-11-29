package com.synapse.persistence;

// Creates one instance of each repository; the rest of the app only sees the interfaces
public class RepositoryFactory {

    private static final UserRepository USERS = new SqliteUserRepository();
    private static final ProjectRepository PROJECTS = new SqliteProjectRepository(USERS);
    private static final TaskRepository TASKS = new SqliteTaskRepository(PROJECTS);
    private static final ContributionRepository CONTRIBUTIONS = new SqliteContributionRepository();
    private static final NotificationRepository NOTIFICATIONS = new SqliteNotificationRepository(USERS);
    private static final ReportRepository REPORTS = new SqliteReportRepository();

    private RepositoryFactory() {
    }

    public static UserRepository users() { return USERS; }
    public static ProjectRepository projects() { return PROJECTS; }
    public static TaskRepository tasks() { return TASKS; }
    public static ContributionRepository contributions() { return CONTRIBUTIONS; }
    public static NotificationRepository notifications() { return NOTIFICATIONS; }
    public static ReportRepository reports() { return REPORTS; }
}