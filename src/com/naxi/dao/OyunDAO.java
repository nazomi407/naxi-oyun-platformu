package com.naxi.dao;

import com.naxi.model.Kullanici;
import com.naxi.model.Oyun;
import com.naxi.model.SepetOgesi;
import com.naxi.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OyunDAO {

    private static Oyun satirToOyun(ResultSet rs) throws SQLException {
        String mod = rs.getString("player_mode");
        return new Oyun(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("category"),
            rs.getDouble("price"),
            rs.getString("image_path"),
            rs.getBoolean("is_monthly_discount"),
            mod == null ? "Tek Oyunculu" : mod
        );
    }

    public static List<Oyun> oyunlariAra(String arama, String kategori) {
        return oyunlariAra(arama, kategori, "Varsayılan");
    }

    public static List<Oyun> oyunlariAra(String arama, String kategori, String siralama) {
        List<Oyun> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM games WHERE title LIKE ?");
        boolean kategoriFiltresi = kategori != null && !kategori.equals("Tümü");
        if (kategoriFiltresi) {
            sql.append(" AND category = ?");
        }
        if ("Fiyat: Artan".equals(siralama)) sql.append(" ORDER BY price ASC");
        else if ("Fiyat: Azalan".equals(siralama)) sql.append(" ORDER BY price DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, "%" + (arama == null ? "" : arama.trim()) + "%");
            if (kategoriFiltresi) ps.setString(2, kategori);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(satirToOyun(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    private static void oynandiSutunuHazirla(Connection conn) throws SQLException {
        ResultSet rs = conn.getMetaData().getColumns(null, null, "user_library", "has_played");
        if (!rs.next()) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE user_library ADD COLUMN has_played BOOLEAN DEFAULT FALSE");
            }
        }
    }

    public static void oyunOynandiIsaretle(int kullaniciId, int oyunId) {
        String sql = "UPDATE user_library SET has_played = TRUE WHERE user_id = ? AND game_id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            oynandiSutunuHazirla(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, kullaniciId);
                ps.setInt(2, oyunId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Oyun İadesi: Sadece oynanmamış oyunlar iade edilebilir
    public static boolean oyunIadeEt(Kullanici k, Oyun o) {
        String silSql = "DELETE FROM user_library WHERE user_id = ? AND game_id = ? AND has_played = FALSE";
        String bakiyeSql = "UPDATE users SET naxi_para = naxi_para + ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            oynandiSutunuHazirla(conn);
            conn.setAutoCommit(false);
            try (PreparedStatement psSil = conn.prepareStatement(silSql);
                 PreparedStatement psBak = conn.prepareStatement(bakiyeSql)) {
                psSil.setInt(1, k.getId());
                psSil.setInt(2, o.getId());
                int silinen = psSil.executeUpdate();
                if (silinen == 0) {
                    conn.rollback();
                    return false;
                }
                psBak.setDouble(1, o.getFiyat());
                psBak.setInt(2, k.getId());
                psBak.executeUpdate();
                conn.commit();
                k.setNaxiPara(k.getNaxiPara() + o.getFiyat());
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    // Kütüphanedeki oyunları (varsa hediye eden kişiyle birlikte) getirir
    public static List<Oyun> kutuphaneGetir(int kullaniciId) {
        List<Oyun> liste = new ArrayList<>();
        String sql = "SELECT g.*, u.username AS hediye_eden, ul.has_played FROM games g " +
                     "JOIN user_library ul ON g.id = ul.game_id " +
                     "LEFT JOIN users u ON ul.gifted_by = u.id " +
                     "WHERE ul.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            oynandiSutunuHazirla(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, kullaniciId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Oyun o = satirToOyun(rs);
                    o.setHediyeEden(rs.getString("hediye_eden"));
                    o.setOynandiMi(rs.getBoolean("has_played"));
                    liste.add(o);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // Arkadaşlara gönderilen hediyeleri listeler
    public static List<String> gonderilenHediyelerGetir(int gonderenId) {
        List<String> liste = new ArrayList<>();
        String sql = "SELECT g.title, u.username FROM user_library ul " +
                     "JOIN games g ON ul.game_id = g.id " +
                     "JOIN users u ON ul.user_id = u.id " +
                     "WHERE ul.gifted_by = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gonderenId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(rs.getString("title") + " -> " + rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public static boolean oyunaSahipMi(int kullaniciId, int oyunId) {
        String sql = "SELECT 1 FROM user_library WHERE user_id = ? AND game_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ps.setInt(2, oyunId);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            return false;
        }
    }

    // İstek Listesi
    public static List<Oyun> istekListesiGetir(int kullaniciId) {
        List<Oyun> liste = new ArrayList<>();
        String sql = "SELECT g.* FROM games g JOIN wishlist w ON g.id = w.game_id WHERE w.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(satirToOyun(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public static void istekListesineEkle(int kullaniciId, int oyunId) {
        String sql = "INSERT IGNORE INTO wishlist (user_id, game_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ps.setInt(2, oyunId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void istekListesindenCikar(int kullaniciId, int oyunId) {
        String sql = "DELETE FROM wishlist WHERE user_id = ? AND game_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ps.setInt(2, oyunId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Kalıcı Sepet İşlemleri
    public static List<SepetOgesi> sepetiGetir(int kullaniciId) {
        List<SepetOgesi> liste = new ArrayList<>();
        String sql = "SELECT g.*, u.id AS gid, u.username AS gname, u.naxi_para AS gnaxi " +
                     "FROM cart c JOIN games g ON c.game_id = g.id " +
                     "LEFT JOIN users u ON c.gift_to_user_id = u.id WHERE c.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Oyun o = satirToOyun(rs);
                Kullanici hediye = null;
                if (rs.getObject("gid") != null) {
                    hediye = new Kullanici(rs.getInt("gid"), rs.getString("gname"), "", rs.getDouble("gnaxi"));
                }
                liste.add(new SepetOgesi(o, hediye));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public static void sepeteEkleDB(int kullaniciId, int oyunId, Integer hediyeKisiId) {
        String sql = "INSERT INTO cart (user_id, game_id, gift_to_user_id) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ps.setInt(2, oyunId);
            if (hediyeKisiId == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, hediyeKisiId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void sepettenCikarDB(int kullaniciId, int oyunId, Integer hediyeKisiId) {
        String sql = hediyeKisiId == null
            ? "DELETE FROM cart WHERE user_id = ? AND game_id = ? AND gift_to_user_id IS NULL LIMIT 1"
            : "DELETE FROM cart WHERE user_id = ? AND game_id = ? AND gift_to_user_id = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ps.setInt(2, oyunId);
            if (hediyeKisiId != null) ps.setInt(3, hediyeKisiId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Siparişi Tamamla (Kütüphaneye ekler, Naxi Para günceller, sepeti temizler)
    public static boolean siparisTamamla(Kullanici alici, List<SepetOgesi> sepet,
                                         double odenenTutar, double kullanilanNaxiPara, double kazanilanNaxiPara) {
        String libSql = "INSERT IGNORE INTO user_library (user_id, game_id, gifted_by) VALUES (?, ?, ?)";
        String bakiyeSql = "UPDATE users SET naxi_para = naxi_para - ? + ? WHERE id = ?";
        String siparisSql = "INSERT INTO orders (user_id, total_paid, naxi_para_used, naxi_para_earned) VALUES (?, ?, ?, ?)";
        String sepetSilSql = "DELETE FROM cart WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psLib = conn.prepareStatement(libSql);
                 PreparedStatement psBak = conn.prepareStatement(bakiyeSql);
                 PreparedStatement psSip = conn.prepareStatement(siparisSql);
                 PreparedStatement psSepSil = conn.prepareStatement(sepetSilSql)) {

                for (SepetOgesi oge : sepet) {
                    int hedefId = oge.isHediyeMi() ? oge.getHediyeKisi().getId() : alici.getId();
                    psLib.setInt(1, hedefId);
                    psLib.setInt(2, oge.getOyun().getId());
                    if (oge.isHediyeMi()) {
                        psLib.setInt(3, alici.getId());
                    } else {
                        psLib.setNull(3, Types.INTEGER);
                        istekListesindenCikar(alici.getId(), oge.getOyun().getId());
                    }
                    psLib.addBatch();
                }
                psLib.executeBatch();

                psBak.setDouble(1, kullanilanNaxiPara);
                psBak.setDouble(2, kazanilanNaxiPara);
                psBak.setInt(3, alici.getId());
                psBak.executeUpdate();

                psSip.setInt(1, alici.getId());
                psSip.setDouble(2, odenenTutar);
                psSip.setDouble(3, kullanilanNaxiPara);
                psSip.setDouble(4, kazanilanNaxiPara);
                psSip.executeUpdate();

                psSepSil.setInt(1, alici.getId());
                psSepSil.executeUpdate();

                conn.commit();
                alici.setNaxiPara(alici.getNaxiPara() - kullanilanNaxiPara + kazanilanNaxiPara);
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Yorum & Yıldız Puanı
    public static void yorumEkle(int oyunId, int kullaniciId, int puan, String yorum) {
        String sql = "INSERT INTO reviews (game_id, user_id, rating, comment) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE rating = VALUES(rating), comment = VALUES(comment)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, oyunId);
            ps.setInt(2, kullaniciId);
            ps.setInt(3, puan);
            ps.setString(4, yorum);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<String> yorumlariGetir(int oyunId) {
        List<String> liste = new ArrayList<>();
        String sql = "SELECT u.avatar, u.username, r.rating, r.comment FROM reviews r " +
                     "JOIN users u ON r.user_id = u.id WHERE r.game_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, oyunId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String yildiz = "★".repeat(rs.getInt("rating")) + "☆".repeat(5 - rs.getInt("rating"));
                liste.add(rs.getString("avatar") + " " + rs.getString("username") + " [" + yildiz + "]: " + rs.getString("comment"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public static double ortalamaPuanGetir(int oyunId) {
        String sql = "SELECT AVG(rating) FROM reviews WHERE game_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, oyunId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // Sipariş Geçmişi
    public static List<String> siparisGecmisiGetir(int kullaniciId) {
        List<String> liste = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(order_date, '%d.%m.%Y %H:%i') as tarih, total_paid, naxi_para_used, naxi_para_earned " +
                     "FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(String.format("%s  |  Ödenen: %.2f TL  |  Kullanılan Naxi: %.2f TL  |  Kazanılan: +%.2f TL",
                    rs.getString("tarih"), rs.getDouble("total_paid"),
                    rs.getDouble("naxi_para_used"), rs.getDouble("naxi_para_earned")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // Başarım Rozetleri
    public static List<String> basarimlarGetir(int kullaniciId, double naxiPara) {
        List<String> rozetler = new ArrayList<>();
        int oyunSayisi = kutuphaneGetir(kullaniciId).size();
        int hediyeSayisi = gonderilenHediyelerGetir(kullaniciId).size();

        if (oyunSayisi >= 1) rozetler.add("🎮 İlk Adım (İlk oyununu aldın!)");
        if (oyunSayisi >= 5) rozetler.add("📚 Naxi Koleksiyoneri (5+ oyun)");
        if (hediyeSayisi >= 1) rozetler.add("🎁 Cömert Arkadaş (Hediye gönderdin)");
        if (naxiPara >= 100) rozetler.add("💰 Naxi Para Biriktirici (100+ TL bakiye)");
        if (rozetler.isEmpty()) rozetler.add("Henüz rozet kazanmadın. Mağazadan ilk oyununu alarak başlayabilirsin!");
        return rozetler;
    }

    // Admin: Yeni Oyun Ekleme ve Fiyat Güncelleme
    public static boolean yeniOyunEkle(String ad, String aciklama, String kategori, double fiyat,
                                       String gorselYolu, boolean aylikIndirim, String oyuncuModu) {
        String sql = "INSERT INTO games (title, description, category, price, image_path, is_monthly_discount, player_mode) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad);
            ps.setString(2, aciklama);
            ps.setString(3, kategori);
            ps.setDouble(4, fiyat);
            ps.setString(5, gorselYolu);
            ps.setBoolean(6, aylikIndirim);
            ps.setString(7, oyuncuModu);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean oyunFiyatGuncelle(int oyunId, double yeniFiyat, boolean aylikIndirim) {
        String sql = "UPDATE games SET price = ?, is_monthly_discount = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, yeniFiyat);
            ps.setBoolean(2, aylikIndirim);
            ps.setInt(3, oyunId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // Skor Tablosu (Leaderboard)
    private static void skorTablosuHazirla(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS scores (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                     "user_id INT NOT NULL, " +
                     "game_title VARCHAR(100) NOT NULL, " +
                     "high_score INT DEFAULT 0, " +
                     "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                     "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, " +
                     "UNIQUE KEY unique_user_game_score (user_id, game_title))";
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }

    public static void skorKaydet(int kullaniciId, String oyunAdi, int skor) {
        if (kullaniciId <= 0 || skor <= 0) return;
        String sql = "INSERT INTO scores (user_id, game_title, high_score) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE high_score = GREATEST(high_score, VALUES(high_score))";
        try (Connection conn = DatabaseConnection.getConnection()) {
            skorTablosuHazirla(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, kullaniciId);
                ps.setString(2, oyunAdi);
                ps.setInt(3, skor);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<String> enYuksekSkorlariGetir(String oyunAdi) {
        List<String> liste = new ArrayList<>();
        String sql = "SELECT u.avatar, u.username, s.high_score FROM scores s " +
                     "JOIN users u ON s.user_id = u.id WHERE s.game_title = ? " +
                     "ORDER BY s.high_score DESC LIMIT 10";
        try (Connection conn = DatabaseConnection.getConnection()) {
            skorTablosuHazirla(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, oyunAdi);
                ResultSet rs = ps.executeQuery();
                int sira = 1;
                while (rs.next()) {
                    String madalya = sira == 1 ? "🥇" : sira == 2 ? "🥈" : sira == 3 ? "🥉" : sira + ".";
                    liste.add(String.format("%s  %s %s  —  %d Puan",
                        madalya, rs.getString("avatar"), rs.getString("username"), rs.getInt("high_score")));
                    sira++;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }
}