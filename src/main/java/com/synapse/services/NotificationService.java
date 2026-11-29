package com.synapse.services;

import com.synapse.domain.Notification;
import com.synapse.domain.NotificationType;
import com.synapse.domain.ProgressReport;
import com.synapse.domain.Project;
import com.synapse.domain.Task;
import com.synapse.domain.User;
import com.synapse.persistence.NotificationRepository;
import com.synapse.persistence.ProjectRepository;

public class NotificationService {

    private static final int REMINDER_DAYS = 2;

    private final NotificationRepository notifications;
    private final ProjectRepository projects;

    public NotificationService(NotificationRepository notifications, ProjectRepository projects) {
        this.notifications = notifications;
        this.projects = projects;
    }

    public Notification notify(User recipient, NotificationType type, Task task) {
        Notification notification = new Notification(recipient, type, task.getTaskId(), buildMessage(type, task));
        notifications.save(notification);
        return notification;
    }

    // Creates a reminder for each of the user's tasks due within 2 days (once per task)
    public int checkDeadlines(User user) {
        int created = 0;
        for (Project project : projects.findByMember(user.getUserId())) {
            for (Task task : project.getTasks()) {
                if (task.isAssignedTo(user) && task.isDueWithin(REMINDER_DAYS)
                        && !notifications.hasDeadlineReminder(user.getUserId(), task.getTaskId())) {
                    notify(user, NotificationType.DEADLINE_APPROACHING, task);
                    created++;
                }
            }
        }
        return created;
    }

    private String buildMessage(NotificationType type, Task task) {
        return switch (type) {
            case DEADLINE_APPROACHING -> "\"" + task.getTitle() + "\" is due on "
                    + task.getDeadline().format(ProgressReport.DATE_FORMAT);
            case NEW_ASSIGNMENT -> "You were assigned \"" + task.getTitle() + "\" in " + task.getProject().getTitle();
            case STATUS_CHANGE -> "\"" + task.getTitle() + "\" was moved to " + task.getStatus();
        };
    }
}