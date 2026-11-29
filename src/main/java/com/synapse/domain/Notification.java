package com.synapse.domain;

import java.time.LocalDateTime;

public class Notification {

    private int notificationId;
    private final User recipient;
    private final NotificationType type;
    private final int relatedTaskId;
    private final String message;
    private boolean read;
    private final LocalDateTime createdAt;

    public Notification(User recipient, NotificationType type, int relatedTaskId, String message) {
        this.recipient = recipient;
        this.type = type;
        this.relatedTaskId = relatedTaskId;
        this.message = message;
        this.read = false;
        this.createdAt = LocalDateTime.now();
    }

    public Notification(int notificationId, User recipient, NotificationType type, int relatedTaskId, String message,
                        boolean read, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.recipient = recipient;
        this.type = type;
        this.relatedTaskId = relatedTaskId;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public void markAsRead() {
        read = true;
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }
    public User getRecipient() { return recipient; }
    public NotificationType getType() { return type; }
    public int getRelatedTaskId() { return relatedTaskId; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}