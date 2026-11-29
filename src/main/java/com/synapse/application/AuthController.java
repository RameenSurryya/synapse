package com.synapse.application;

import com.synapse.domain.User;
import com.synapse.domain.ValidationException;
import com.synapse.persistence.NotificationRepository;
import com.synapse.persistence.RepositoryFactory;
import com.synapse.persistence.UserRepository;
import com.synapse.services.BCryptPasswordHasher;
import com.synapse.services.NotificationService;
import com.synapse.services.PasswordHasher;

// UC1 Register Account, UC2 Log In
public class AuthController extends UseCaseController {

    private static final String INVALID_LOGIN = "Invalid login ID or password.";

    private final UserRepository users = RepositoryFactory.users();
    private final NotificationRepository notifications = RepositoryFactory.notifications();
    private final PasswordHasher hasher = new BCryptPasswordHasher();
    private final NotificationService notifier = new NotificationService(notifications, projects);

    public void requestRegistration() {
        session.endSession();
    }

    public boolean register(String fullName, String rollNumber, String email, String password, String confirmPassword) {
        User.validatePassword(password, confirmPassword);
        User user = new User(fullName, normalizeRoll(rollNumber), email, hasher.hash(password), "");
        ValidationException.check(!users.existsByRollOrEmail(user.getRollNumber(), user.getEmail()),
                "An account with this roll number or email already exists.");
        users.save(user);
        return true;
    }

    public HomeSummary login(String loginId, String password) {
        ValidationException.check(loginId != null && !loginId.isBlank() && password != null && !password.isEmpty(),
                "Please enter your login ID and password.");
        User user = users.findByLoginId(normalizeRoll(loginId));
        ValidationException.check(user != null, INVALID_LOGIN);
        ValidationException.check(!user.isLocked(),
                "Too many failed attempts. Try again in " + user.getMinutesUntilUnlock() + " minute(s).");
        if (!user.verifyPassword(password, hasher)) {
            user.recordFailedLogin();
            users.update(user);
            ValidationException.check(!user.isLocked(), "Too many failed attempts. Login is disabled for 10 minutes.");
            throw new ValidationException(INVALID_LOGIN);
        }
        user.resetFailedAttempts();
        users.update(user);
        session.startSession(user);
        notifier.checkDeadlines(user);
        return getHomeSummary();
    }

    public HomeSummary getHomeSummary() {
        User user = currentUser();
        return new HomeSummary(projects.findByMember(user.getUserId()), notifications.countUnread(user.getUserId()));
    }

    public void logout() {
        session.endSession();
    }

    // Accepts 23i0806 or 23I-0806 and stores/looks up the same form: 23I-0806
    private static String normalizeRoll(String value) {
        if (value == null) {
            return null;
        }
        String text = value.trim().toUpperCase();
        if (text.matches("\\d{2}[A-Z]\\d{4}")) {
            return text.substring(0, 3) + "-" + text.substring(3);
        }
        return text.contains("@") ? value.trim() : text;
    }
}