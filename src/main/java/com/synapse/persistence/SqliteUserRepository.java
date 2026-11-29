package com.synapse.persistence;

import com.synapse.domain.User;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SqliteUserRepository extends AbstractSqliteRepository<User> implements UserRepository {

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("roll_number"),
                rs.getString("email"), rs.getString("password_hash"), rs.getString("section"),
                rs.getInt("failed_login_attempts"), toDateTime(rs.getString("locked_until")),
                toDateTime(rs.getString("created_at")));
    }

    @Override
    public User findById(int userId) {
        return queryOne("SELECT * FROM USERS WHERE user_id = ?", userId);
    }

    @Override
    public User findByLoginId(String loginId) {
        String id = loginId.trim();
        return queryOne("SELECT * FROM USERS WHERE LOWER(email) = LOWER(?) OR UPPER(roll_number) = UPPER(?)", id, id);
    }

    @Override
    public boolean existsByRollOrEmail(String rollNumber, String email) {
        return queryInt("SELECT COUNT(*) FROM USERS WHERE UPPER(roll_number) = UPPER(?) OR LOWER(email) = LOWER(?)",
                rollNumber.trim(), email.trim()) > 0;
    }

    @Override
    public boolean emailTakenByOther(String email, int userId) {
        return queryInt("SELECT COUNT(*) FROM USERS WHERE LOWER(email) = LOWER(?) AND user_id <> ?",
                email.trim(), userId) > 0;
    }

    @Override
    public void save(User user) {
        int id = insert("INSERT INTO USERS (full_name, roll_number, email, password_hash, section, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                user.getFullName(), user.getRollNumber(), user.getEmail(), user.getPasswordHash(),
                user.getSection(), text(user.getCreatedAt()));
        user.setUserId(id);
    }

    @Override
    public void update(User user) {
        execute("UPDATE USERS SET full_name = ?, email = ?, password_hash = ?, section = ?, "
                        + "failed_login_attempts = ?, locked_until = ? WHERE user_id = ?",
                user.getFullName(), user.getEmail(), user.getPasswordHash(), user.getSection(),
                user.getFailedLoginAttempts(), text(user.getLockedUntil()), user.getUserId());
    }
}