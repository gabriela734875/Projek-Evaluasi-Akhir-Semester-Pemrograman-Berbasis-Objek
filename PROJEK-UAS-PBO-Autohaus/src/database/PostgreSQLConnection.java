package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class PostgreSQLConnection {
    private static final String URL = setting("PGURL", "jdbc:postgresql://localhost:5432/uas");
    private static final String USER = setting("PGUSER", "gabriel");
    private static final String PASSWORD = setting("PGPASSWORD", "Gabriella1313");

    private PostgreSQLConnection() { }

    private static String setting(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        if (PASSWORD.isBlank() || PASSWORD.equals("ISI_PASSWORD_POSTGRES_ANDA")) {
            throw new SQLException("Isi password PostgreSQL milik Anda pada .vscode/launch.json (PGPASSWORD).");
        }
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver tidak ditemukan. Letakkan file driver di folder lib/.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
