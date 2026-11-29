package com.synapse.services;

import com.synapse.domain.Session;
import com.synapse.domain.User;
import com.synapse.domain.ValidationException;

// Singleton: keeps track of who is logged in
public class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();
    private Session current;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public Session startSession(User user) {
        current = new Session(user);
        return current;
    }

    public User getCurrentUser() {
        ValidationException.check(current != null && !current.isExpired(),
                "Your session has expired. Please log in again.");
        current.touch();
        return current.getUser();
    }

    public void endSession() {
        if (current != null) {
            current.end();
            current = null;
        }
    }
}