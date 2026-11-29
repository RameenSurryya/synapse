package com.synapse.application;

import com.synapse.domain.Notification;
import com.synapse.domain.Task;
import com.synapse.domain.User;
import com.synapse.domain.ValidationException;
import com.synapse.persistence.NotificationRepository;
import com.synapse.persistence.RepositoryFactory;
import com.synapse.persistence.TaskRepository;
import com.synapse.services.NotificationService;

import java.util.List;

// UC11 View Notifications
public class NotificationController extends UseCaseController {

    private final NotificationRepository notifications = RepositoryFactory.notifications();
    private final TaskRepository tasks = RepositoryFactory.tasks();
    private final NotificationService notifier = new NotificationService(notifications, projects);

    public List<Notification> openNotifications() {
        User user = currentUser();
        notifier.checkDeadlines(user);
        return notifications.findByRecipient(user);
    }

    public Task selectNotification(int notificationId) {
        User user = currentUser();
        Notification notification = notifications.findById(notificationId);
        ValidationException.check(notification != null && notification.getRecipient().getUserId() == user.getUserId(),
                "Notification not found.");
        notification.markAsRead();
        notifications.update(notification);
        Task task = notification.getRelatedTaskId() == 0 ? null : tasks.findById(notification.getRelatedTaskId());
        ValidationException.check(task != null && task.getProject().isMember(user),
                "The related task or project is no longer available.");
        return task;
    }

    public void markAllAsRead() {
        notifications.markAllAsRead(currentUser().getUserId());
    }

    public int getUnreadCount() {
        return notifications.countUnread(currentUser().getUserId());
    }
}