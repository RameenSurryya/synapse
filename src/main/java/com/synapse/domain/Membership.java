package com.synapse.domain;

import java.time.LocalDateTime;

public class Membership {

    private final User member;
    private final Role role;
    private final LocalDateTime joinedAt;

    public Membership(User member, Role role, LocalDateTime joinedAt) {
        this.member = member;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public boolean isLeader() {
        return role == Role.LEADER;
    }

    public User getMember() { return member; }
    public Role getRole() { return role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}