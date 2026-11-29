package com.synapse.application;

import com.synapse.domain.User;
import com.synapse.domain.ValidationException;
import com.synapse.persistence.RepositoryFactory;
import com.synapse.persistence.UserRepository;
import com.synapse.services.BCryptPasswordHasher;
import com.synapse.services.PasswordHasher;

// UC3 Manage Profile
public class ProfileController extends UseCaseController {

    private final UserRepository users = RepositoryFactory.users();
    private final PasswordHasher hasher = new BCryptPasswordHasher();

    public User openProfile() {
        return currentUser();
    }

    public User updateProfile(String fullName, String email, String section) {
        User user = currentUser();
        ValidationException.check(email != null && !users.emailTakenByOther(email, user.getUserId()),
                "This email already belongs to another account.");
        user.updateProfile(fullName, email, section);
        users.update(user);
        return user;
    }

    public void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        User user = currentUser();
        ValidationException.check(user.verifyPassword(currentPassword, hasher), "Your current password is wrong.");
        User.validatePassword(newPassword, confirmPassword);
        user.changePassword(hasher.hash(newPassword));
        users.update(user);
    }
}