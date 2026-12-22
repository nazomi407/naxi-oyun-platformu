package com.naxi.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String USER = "root";

    private static String dosyaOku(String dosyaAdi, String varsayilan) {
        try {
            Path p = Path.of(dosyaAdi);
            if (Files.exists(p)) {
                String icerik = Files.readString(p).trim();
                if (!icerik.isEmpty()) return icerik;
            }
        } catch (Exception ignored) {}
        return varsayilan;
    }

    public static Connection getConnection() throws SQLException {
        String host = dosyaOku("db_host.txt", "localhost");
        String password = dosyaOku("db_pass.txt", ""); // Yerel db_pass.txt dosyasından okunur
        String url = "jdbc:mysql://" + host + ":3308/naxi_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        return DriverManager.getConnection(url, USER, password);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Başarili Naxi veritabanina 3308 portundan bağlanildi.");
        } catch (SQLException e) {
            System.out.println("Bağlanti hatasi: " + e.getMessage());
        }
    }
}
