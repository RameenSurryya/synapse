package com.synapse.persistence;

import com.synapse.domain.User;

public interface UserRepository extends Repository<User> {
    User findById(int userId);

    User findByLoginId(String loginId);

    boolean existsByRollOrEmail(String rollNumber, String email);

    boolean emailTakenByOther(String email, int userId);

    void update(User user);
}