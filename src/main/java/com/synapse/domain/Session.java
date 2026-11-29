package com.synapse.domain;

import java.time.LocalDateTime;

public class Session {

    private static final int TIMEOUT_MINUTES = 30;

    private final User user;
    private final LocalDateTime startedAt;
    private LocalDateTime lastActivityAt;
    private boolean active;

    public Session(User user) {
        this.user = user;
        this.startedAt = LocalDateTime.now();
        this.lastActivityAt = startedAt;
        this.active = true;
    }

    public void touch() {
        lastActivityAt = LocalDateTime.now();
    }

    public boolean isExpired() {
        return !active || lastActivityAt.plusMinutes(TIMEOUT_MINUTES).isBefore(LocalDateTime.now());
    }

    public void end() {
        active = false;
    }

    public User getUser() { return user; }
    public LocalDateTime getStartedAt() { return startedAt; }
}