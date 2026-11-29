package com.synapse.domain;

import com.synapse.services.PasswordHasher;

import java.time.Duration;
import java.time.LocalDateTime;

public class User {

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCK_MINUTES = 10;
    private static final String EMAIL_PATTERN = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final String ROLL_PATTERN = "^\\d{2}[A-Za-z]-?\\d{4}$";

    private int userId;
    private String fullName;
    private final String rollNumber;
    private String email;
    private String passwordHash;
    private String section;
    private int failedLoginAttempts;
    private LocalDateTime lockedUntil;
    private final LocalDateTime createdAt;

    public User(String fullName, String rollNumber, String email, String passwordHash, String section) {
        validateName(fullName);
        validateEmail(email);
        ValidationException.check(rollNumber != null && rollNumber.trim().matches(ROLL_PATTERN),
                "Roll number must be in the university format, e.g. 23i0806 or 23I-0806.");
        this.fullName = fullName.trim();
        this.rollNumber = rollNumber.trim().toUpperCase();
        this.email = email.trim().toLowerCase();
        this.passwordHash = passwordHash;
        this.section = section == null ? "" : section.trim();
        this.createdAt = LocalDateTime.now();
    }

    public User(int userId, String fullName, String rollNumber, String email, String passwordHash, String section,
                int failedLoginAttempts, LocalDateTime lockedUntil, LocalDateTime createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.rollNumber = rollNumber;
        this.email = email;
        this.passwordHash = passwordHash;
        this.section = section;
        this.failedLoginAttempts = failedLoginAttempts;
        this.lockedUntil = lockedUntil;
        this.createdAt = createdAt;
    }

    public boolean verifyPassword(String rawPassword, PasswordHasher hasher) {
        return hasher.matches(rawPassword, passwordHash);
    }

    public void recordFailedLogin() {
        failedLoginAttempts++;
        if (failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
            lockedUntil = LocalDateTime.now().plusMinutes(LOCK_MINUTES);
            failedLoginAttempts = 0;
        }
    }

    public void resetFailedAttempts() {
        failedLoginAttempts = 0;
        lockedUntil = null;
    }

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    public long getMinutesUntilUnlock() {
        return isLocked() ? Duration.between(LocalDateTime.now(), lockedUntil).toMinutes() + 1 : 0;
    }

    public void updateProfile(String fullName, String email, String section) {
        validateName(fullName);
        validateEmail(email);
        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase();
        this.section = section == null ? "" : section.trim();
    }

    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    public static void validatePassword(String password, String confirmPassword) {
        ValidationException.check(password != null && password.length() >= 8,
                "Password must be at least 8 characters long.");
        ValidationException.check(password.matches(".*\\d.*") && password.matches(".*[A-Za-z].*"),
                "Password must contain both letters and numbers.");
        ValidationException.check(password.equals(confirmPassword), "Passwords do not match.");
    }

    private static void validateName(String fullName) {
        ValidationException.check(fullName != null && fullName.trim().length() >= 3,
                "Full name must be at least 3 characters.");
    }

    private static void validateEmail(String email) {
        ValidationException.check(email != null && email.trim().matches(EMAIL_PATTERN),
                "Please enter a valid email address.");
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public String getRollNumber() { return rollNumber; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getSection() { return section; }
    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public LocalDateTime getLockedUntil() { return lockedUntil; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return fullName + " (" + rollNumber + ")";
    }
}