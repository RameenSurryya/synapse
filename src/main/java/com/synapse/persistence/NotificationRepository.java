package com.synapse.persistence;

import com.synapse.domain.Notification;
import com.synapse.domain.User;

import java.util.List;

public interface NotificationRepository extends Repository<Notification> {
    Notification findById(int notificationId);

    List<Notification> findByRecipient(User recipient);

    int countUnread(int userId);

    boolean hasDeadlineReminder(int userId, int taskId);

    void update(Notification notification);

    void markAllAsRead(int userId);
}