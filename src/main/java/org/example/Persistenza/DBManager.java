package org.example.Persistenza;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBManager {

    private static final String URL = "jdbc:sqlite:pokedex.db";
    private static DBManager Database;

    private DBManager() {
        inizializeDB();
    }

    public static DBManager GetDB() {
        if (Database == null) {
            Database = new DBManager();
        }
        return Database;
    }

    // Apre una nuova connessione quando serve
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    private void inizializeDB() {
        String sql = """
                CREATE TABLE IF NOT EXISTS pokemon (
                    id    INTEGER PRIMARY KEY,
                    nome  TEXT NOT NULL UNIQUE,
                    tipo1 TEXT NOT NULL,
                    tipo2 TEXT
                )
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}