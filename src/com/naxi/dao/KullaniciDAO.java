package com.naxi.dao;

import com.naxi.model.Kullanici;
import com.naxi.util.DatabaseConnection;
import com.naxi.util.GuvenlikUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KullaniciDAO {

    public static Kullanici girisYap(String kullaniciAdi, String sifre) {
        String hash = GuvenlikUtil.sha256(sifre);
        String sql = "SELECT id, username, password, naxi_para, avatar, is_admin FROM users WHERE username = ? AND (password = ? OR password = ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kullaniciAdi);
            ps.setString(2, hash);
            ps.setString(3, sifre); // Eski test hesapları için uyumluluk
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                durumGuncelle(id, true);
                return new Kullanici(
                    id,
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getDouble("naxi_para"),
                    true,
                    rs.getString("avatar"),
                    rs.getBoolean("is_admin")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void durumGuncelle(int kullaniciId, boolean cevrimici) {
        String sql = "UPDATE users SET is_online = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, cevrimici);
            ps.setInt(2, kullaniciId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void avatarGuncelle(int kullaniciId, String yeniAvatar) {
        String sql = "UPDATE users SET avatar = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, yeniAvatar);
            ps.setInt(2, kullaniciId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean kayitOl(String kullaniciAdi, String sifre, String email) {
        String sql = "INSERT INTO users (username, password, email, naxi_para) VALUES (?, ?, ?, 0.00)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kullaniciAdi);
            ps.setString(2, GuvenlikUtil.sha256(sifre));
            ps.setString(3, email);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean epostaVarMi(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean sifreGuncelle(String email, String yeniSifre) {
        String sql = "UPDATE users SET password = ? WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, GuvenlikUtil.sha256(yeniSifre));
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static List<Kullanici> arkadaslariGetir(int kullaniciId) {
        List<Kullanici> liste = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.password, u.naxi_para, u.is_online, u.avatar, u.is_admin " +
                     "FROM users u JOIN friends f ON u.id = f.friend_id WHERE f.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Kullanici(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getDouble("naxi_para"),
                    rs.getBoolean("is_online"),
                    rs.getString("avatar"),
                    rs.getBoolean("is_admin")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public static String arkadasEkle(int benimId, String hedefKullaniciAdi) {
        String bulSql = "SELECT id FROM users WHERE username = ?";
        String ekleSql = "INSERT IGNORE INTO friends (user_id, friend_id, status) VALUES (?, ?, 'ACCEPTED')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psBul = conn.prepareStatement(bulSql)) {
            psBul.setString(1, hedefKullaniciAdi);
            ResultSet rs = psBul.executeQuery();
            if (!rs.next()) return "Bu isimde bir kullanıcı bulunamadı.";
            int arkadasId = rs.getInt("id");
            if (arkadasId == benimId) return "Kendini arkadaş olarak ekleyemezsin.";

            try (PreparedStatement psEkle = conn.prepareStatement(ekleSql)) {
                psEkle.setInt(1, benimId);
                psEkle.setInt(2, arkadasId);
                psEkle.executeUpdate();
                psEkle.setInt(1, arkadasId);
                psEkle.setInt(2, benimId);
                psEkle.executeUpdate();
            }
            return "Başarılı: " + hedefKullaniciAdi + " arkadaşlarına eklendi!";
        } catch (SQLException e) {
            return "Hata oluştu: " + e.getMessage();
        }
    }

    public static void mesajGonder(int gonderenId, int aliciId, String mesaj) {
        String sql = "INSERT INTO messages (sender_id, receiver_id, message) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gonderenId);
            ps.setInt(2, aliciId);
            ps.setString(3, mesaj);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<String> mesajlariGetir(int benId, int arkadasId) {
        List<String> mesajlar = new ArrayList<>();
        String sql = "SELECT u.username, m.message, DATE_FORMAT(m.sent_at, '%H:%i') as saat " +
                     "FROM messages m JOIN users u ON m.sender_id = u.id " +
                     "WHERE (m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?) " +
                     "ORDER BY m.sent_at ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, benId);
            ps.setInt(2, arkadasId);
            ps.setInt(3, arkadasId);
            ps.setInt(4, benId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                mesajlar.add("[" + rs.getString("saat") + "] " + rs.getString("username") + ": " + rs.getString("message"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mesajlar;
    }

    // Anlık mesaj bildirimi için toplam gelen mesaj sayısı
    public static int toplamGelenMesajSayisi(int benimId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, benimId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Günlük Çark için sütun kontrolü ve ödül işlemleri
    private static void carkSutunuHazirla(Connection conn) throws SQLException {
        ResultSet rs = conn.getMetaData().getColumns(null, null, "users", "last_spin_date");
        if (!rs.next()) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE users ADD COLUMN last_spin_date DATE NULL");
            }
        }
    }

    public static boolean carkCevirebilirMi(int kullaniciId) {
        String sql = "SELECT last_spin_date = CURDATE() AS bugun_cevrildi FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            carkSutunuHazirla(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, kullaniciId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return !rs.getBoolean("bugun_cevrildi");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void carkOduluVer(int kullaniciId, double odul) {
        String sql = "UPDATE users SET naxi_para = naxi_para + ?, last_spin_date = CURDATE() WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            carkSutunuHazirla(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, odul);
                ps.setInt(2, kullaniciId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
