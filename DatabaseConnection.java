package org.example.providersystem.db;

import org.example.providersystem.util.PasswordUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Подключение к PostgreSQL. */
public final class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/kyrsach";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "Pokcuk.0606";

    private static final String URL = setting("DB_URL", "db.url", DEFAULT_URL);
    private static final String USER = setting("DB_USER", "db.user", DEFAULT_USER);
    private static final String PASSWORD = setting("DB_PASSWORD", "db.password", DEFAULT_PASSWORD);

    static {
        // Не зависаем навсегда, если сервер БД недоступен
        DriverManager.setLoginTimeout(5);
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
            return false;
        }
    }

    /** Добавляет в requests столбец equipment_id, если его нет. */
    public static void ensureRequestEquipmentColumn() {
        if (equipmentColumnReady) {
            return;
        }
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE requests ADD COLUMN IF NOT EXISTS equipment_id integer");
            equipmentColumnReady = true;
        } catch (SQLException e) {
            System.err.println("Не удалось добавить столбец equipment_id в requests: " + e.getMessage());
        }
    }

    private static boolean equipmentColumnReady = false;

    /** Расширяет password и переводит старые пароли в хеши. */
    public static void ensureUsersPasswordStorage() {
        if (passwordStorageReady) {
            return;
        }
        try (Connection conn = getConnection()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE users ALTER COLUMN password TYPE varchar(255)");
            }
            migratePlaintextPasswords(conn);
            passwordStorageReady = true;
        } catch (SQLException e) {
            System.err.println("Не удалось перевести пароли в хеши: " + e.getMessage());
        }
    }

    private static void migratePlaintextPasswords(Connection conn) throws SQLException {
        List<Object[]> plain = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, password FROM users")) {
            while (rs.next()) {
                String stored = rs.getString(2);
                if (stored != null && !PasswordUtil.isHashed(stored)) {
                    plain.add(new Object[]{rs.getInt(1), stored});
                }
            }
        }
        if (plain.isEmpty()) {
            return;
        }
        try (PreparedStatement update = conn.prepareStatement(
                "UPDATE users SET password = ? WHERE id = ?")) {
            for (Object[] row : plain) {
                update.setString(1, PasswordUtil.hash((String) row[1]));
                update.setInt(2, (Integer) row[0]);
                update.addBatch();
            }
            update.executeBatch();
        }
        System.out.println("Пароли переведены в хеши: " + plain.size());
    }

    private static boolean passwordStorageReady = false;

    private static String setting(String envName, String propertyName, String fallback) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            value = System.getenv(envName);
        }
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
