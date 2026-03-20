package com.Jorm.Dal.Mysql;

/**
 * Central JDBC configuration.
 *
 * Change these values before running against your own database,
 * or load them from environment variables in your app bootstrap.
 */
public final class JormConfig {
    private static String jdbcUrl = "jdbc:mysql://localhost:3306/chat?serverTimezone=UTC";
    private static String username = "root";
    private static String password = "YourPassword";

    private JormConfig() {
    }

    public static String getJdbcUrl() {
        return jdbcUrl;
    }

    public static String getUsername() {
        return username;
    }

    public static String getPassword() {
        return password;
    }

    public static void configure(String jdbcUrl, String username, String password) {
        JormConfig.jdbcUrl = jdbcUrl;
        JormConfig.username = username;
        JormConfig.password = password;
    }
}
