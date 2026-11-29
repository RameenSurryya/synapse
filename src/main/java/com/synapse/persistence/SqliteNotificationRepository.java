package com.synapse.persistence;

import com.synapse.domain.Notification;
import com.synapse.domain.NotificationType;
import com.synapse.domain.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SqliteNotificationRepository extends AbstractSqliteRepository<Notification>
        implements NotificationRepository {

    private final UserRepository users;

    public SqliteNotificationRepository(UserRepository users) {
        this.users = users;
    }

    @Override
    protected Notification mapRow(ResultSet rs) throws SQLException {
        return new Notification(rs.getInt("notification_id"), users.findById(rs.getInt("user_id")),
                NotificationType.valueOf(rs.getString("type")), rs.getInt("task_id"), rs.getString("message"),
                rs.getInt("is_read") == 1, toDateTime(rs.getString("created_at")));
    }

    @Override
    public Notification findById(int notificationId) {
        return queryOne("SELECT * FROM NOTIFICATIONS WHERE notification_id = ?", notificationId);
    }

    @Override
    public List<Notification> findByRecipient(User recipient) {
        return queryList("SELECT * FROM NOTIFICATIONS WHERE user_id = ? ORDER BY created_at DESC",
                recipient.getUserId());
    }

    @Override
    public int countUnread(int userId) {
        return queryInt("SELECT COUNT(*) FROM NOTIFICATIONS WHERE user_id = ? AND is_read = 0", userId);
    }

    @Override
    public boolean hasDeadlineReminder(int userId, int taskId) {
        return queryInt("SELECT COUNT(*) FROM NOTIFICATIONS WHERE user_id = ? AND task_id = ? AND type = ?",
                userId, taskId, NotificationType.DEADLINE_APPROACHING.name()) > 0;
    }

    @Override
    public void save(Notification n) {
        Integer taskId = n.getRelatedTaskId() == 0 ? null : n.getRelatedTaskId();
        int id = insert("INSERT INTO NOTIFICATIONS (user_id, task_id, type, message, is_read, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                n.getRecipient().getUserId(), taskId, n.getType().name(), n.getMessage(), n.isRead() ? 1 : 0,
                text(n.getCreatedAt()));
        n.setNotificationId(id);
    }

    @Override
    public void update(Notification n) {
        execute("UPDATE NOTIFICATIONS SET is_read = ? WHERE notification_id = ?",
                n.isRead() ? 1 : 0, n.getNotificationId());
    }

    @Override
    public void markAllAsRead(int userId) {
        execute("UPDATE NOTIFICATIONS SET is_read = 1 WHERE user_id = ?", userId);
    }
}