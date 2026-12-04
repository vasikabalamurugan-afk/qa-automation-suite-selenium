package com.qa.suite.db;

import com.qa.suite.config.ConfigReader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Thin JDBC helper. Uses in-memory H2 seeded from schema.sql so the suite is self-contained.
 * To point at MySQL/Postgres: change db.url/db.user/db.password and add the driver dependency.
 */
public final class DbUtil {

    private static boolean seeded = false;
    private static IllegalStateException seedFailure = null;

    private DbUtil() {}

    public static Connection getConnection() throws SQLException {
        ensureSeeded();
        return open();
    }

    private static Connection open() throws SQLException {
        return DriverManager.getConnection(
                ConfigReader.get("db.url"), ConfigReader.get("db.user"), ConfigReader.get("db.password"));
    }

    /**
     * Seeds the in-memory DB once. If seeding fails, the original error is rethrown on every call
     * (a failing static initializer would instead give a confusing NoClassDefFoundError afterwards).
     */
    private static synchronized void ensureSeeded() {
        if (seedFailure != null) throw seedFailure;
        if (seeded) return;
        try {
            if (ConfigReader.get("db.url").startsWith("jdbc:h2:mem")) {
                seedH2();
            }
            seeded = true;
        } catch (RuntimeException e) {
            seedFailure = new IllegalStateException("DB seeding failed: " + e.getMessage(), e);
            throw seedFailure;
        }
    }

    /** SELECT -> list of rows; column names are lower-cased. */
    public static List<Map<String, Object>> query(String sql, Object... params) {
        try (Connection c = getConnection()) {
            return query(c, sql, params);
        } catch (SQLException e) {
            throw new RuntimeException("Query failed: " + sql, e);
        }
    }

    public static List<Map<String, Object>> query(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                List<Map<String, Object>> rows = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        row.put(md.getColumnLabel(i).toLowerCase(), rs.getObject(i));
                    }
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    public static Map<String, Object> queryOne(String sql, Object... params) {
        List<Map<String, Object>> rows = query(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** INSERT / UPDATE / DELETE -> affected rows. */
    public static int update(String sql, Object... params) {
        try (Connection c = getConnection()) {
            return update(c, sql, params);
        } catch (SQLException e) {
            throw new RuntimeException("Update failed: " + sql, e);
        }
    }

    public static int update(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    private static void seedH2() {
        try (InputStream in = DbUtil.class.getResourceAsStream("/schema.sql");
             BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
             Connection c = open();
             Statement st = c.createStatement()) {
            String script = br.lines().collect(Collectors.joining("\n"));
            for (String stmt : script.split(";")) {
                if (stmt.isBlank()) continue;
                try {
                    st.execute(stmt);
                } catch (SQLException e) {
                    throw new IllegalStateException("schema.sql statement failed: " + stmt.strip(), e);
                }
            }
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Failed to seed H2", e);
        }
    }
}