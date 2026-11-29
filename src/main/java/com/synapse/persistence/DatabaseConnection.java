package com.synapse.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

// Singleton: the whole app shares one SQLite connection
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private final Connection connection;

    private DatabaseConnection() {
        try {
            Properties properties = new Properties();
            try (InputStream in = getClass().getResourceAsStream("/db.properties")) {
                properties.load(in);
            }
            connection = DriverManager.getConnection(properties.getProperty("db.url"));
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            if (!tableExists("USERS")) {
                runScript("/db/schema.sql");
                runScript("/db/seed.sql");
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Could not open the database: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private boolean tableExists(String table) throws SQLException {
        try (ResultSet rs = connection.getMetaData().getTables(null, null, table, null)) {
            return rs.next();
        }
    }

    private void runScript(String path) throws IOException, SQLException {
        String script;
        try (InputStream in = getClass().getResourceAsStream(path)) {
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Statement statement = connection.createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }
}