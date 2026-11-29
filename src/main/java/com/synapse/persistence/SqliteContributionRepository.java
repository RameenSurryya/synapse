package com.synapse.persistence;

import com.synapse.domain.Contribution;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SqliteContributionRepository extends AbstractSqliteRepository<Integer> implements ContributionRepository {

    @Override
    protected Integer mapRow(ResultSet rs) throws SQLException {
        return rs.getInt("contribution_id");
    }

    @Override
    public void save(Contribution c) {
        int id = insert("INSERT INTO CONTRIBUTIONS (task_id, user_id, work_date, duration_minutes, description, logged_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                c.getTask().getTaskId(), c.getAuthor().getUserId(), text(c.getWorkDate()), c.getDurationMinutes(),
                c.getDescription(), text(c.getLoggedAt()));
        c.setContributionId(id);
    }
}