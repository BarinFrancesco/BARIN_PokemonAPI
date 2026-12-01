package org.example.Persistenza;

import org.example.Modello.Pokemon;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBManager {

    private static String URL = "jdbc:sqlite:pokedex.db";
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
    //crea db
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

    //salvataggio nel db
    public void salva(Pokemon p) {
        String sql = "INSERT OR IGNORE INTO pokemon (id, nome, tipo1, tipo2) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getId());
            ps.setString(2, p.getNome());
            ps.setString(3, p.getTipo1());
            ps.setString(4, p.getTipo2()); // se null, SQLite salva NULL

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Pokemon cerca(String input) {
        input = input.trim().toLowerCase();

        String sql;
        boolean perId;

        try {
            Integer.parseInt(input);
            perId = true;
            sql = "SELECT id, nome, tipo1, tipo2 FROM pokemon WHERE id = ?";
        } catch (NumberFormatException e) {
            perId = false;
            sql = "SELECT id, nome, tipo1, tipo2 FROM pokemon WHERE nome = ?";
        }

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (perId) {
                ps.setInt(1, Integer.parseInt(input));
            } else {
                ps.setString(1, input);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pokemon(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("tipo1"),
                            rs.getString("tipo2")); // null se la colonna è NULL
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null; // non trovato
    }

}