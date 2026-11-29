package com.synapse.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractSqliteRepository<T> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    protected interface RowMapper<R> {
        R map(ResultSet rs) throws SQLException;
    }

    protected interface SqlWork {
        void run();
    }

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected Connection connection() {
        return DatabaseConnection.getInstance().getConnection();
    }

    protected <R> List<R> query(String sql, RowMapper<R> mapper, Object... params) {
        List<R> results = new ArrayList<>();
        try (PreparedStatement ps = prepare(sql, params); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapper.map(rs));
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read data from the database.", e);
        }
    }

    protected List<T> queryList(String sql, Object... params) {
        return query(sql, this::mapRow, params);
    }

    protected T queryOne(String sql, Object... params) {
        List<T> results = queryList(sql, params);
        return results.isEmpty() ? null : results.get(0);
    }

    protected int queryInt(String sql, Object... params) {
        List<Integer> results = query(sql, rs -> rs.getInt(1), params);
        return results.isEmpty() ? 0 : results.get(0);
    }

    protected int insert(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save data to the database.", e);
        }
        return queryInt("SELECT last_insert_rowid()");
    }

    protected void execute(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the database.", e);
        }
    }

    // Runs several statements as one unit: either all are saved or none
    protected void inTransaction(SqlWork work) {
        Connection connection = connection();
        try {
            connection.setAutoCommit(false);
            work.run();
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
            }
            throw e instanceof DataAccessException dae ? dae
                    : new DataAccessException("Could not save changes to the database.", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = connection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }

    protected static String text(LocalDate date) {
        return date == null ? null : date.toString();
    }

    protected static String text(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATE_TIME);
    }

    protected static LocalDate toDate(String text) {
        return text == null ? null : LocalDate.parse(text);
    }

    protected static LocalDateTime toDateTime(String text) {
        return text == null ? null : LocalDateTime.parse(text, DATE_TIME);
    }
}