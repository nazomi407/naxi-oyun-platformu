# Naxi - Java Masaüstü Oyun Satış ve Sosyal Platformu

**Naxi**, Java 17 (Swing & Graphics2D) ve MySQL 8 (JDBC) kullanılarak geliştirilmiş Steam benzeri bir masaüstü oyun satış, kütüphane ve sosyal etkileşim platformudur.

## Özellikler
- **Kullanıcı & Güvenlik:** Kayıt ol, giriş yap, SHA-256 şifre özetleme, e-posta doğrulama koduyla "Şifremi Unuttum", çevrimiçi/çevrimdışı durum takibi.
- **Mağaza & Kampanyalar:** 20 oyunluk katalog, arama, kategori filtresi, fiyata göre sıralama, Kış Vitrini ve tarih bazlı indirimler (28 Aralık–7 Ocak %25 Kış İndirimi; her ayın 12 ve 24'ünde seçili oyunlarda %30 Ayın Fırsatı).
- **Ekonomi & Sepet:** Kalıcı sepet (`cart`), kupon kodları (`NAXI10`, `HOSGELDIN`, `KIS20`), her 100 TL'ye 10 TL **Naxi Para** kazanımı, Naxi Para ile ödeme, günlük şans çarkı ve oynanmamış oyunlar için iade (Refund) sistemi.
- **Sosyal Özellikler:** Arkadaş ekleme, arkadaşa oyun hediye etme, canlı otomatik sohbet + bildirim sesi, oyun yorumları & 1–5 yıldız puanlama, skor tablosu (Leaderboard), başarım rozetleri ve 2D çizim avatar galerisi.
- **Admin Paneli:** Uygulama içinden yeni oyun ekleme ve fiyat/indirim güncelleme.
- **2 Adet Oynanabilir 2D Java Oyunu:**
  - **Cymax 2077:** 5 seviyeli çok odalı siber soygun, güvenlik kartlı kapılar, lazer tuzakları, dronelar ve akan harflerle Matrix Hack mini oyunu.
  - **Kafe İşletmecisi:** Üstten görünümlü kafe, özel piksel çizimler, tezgah/masa servisi ve JLayer MP3 radyo + canlı ses kontrolü.

## Mimari (OOP & Katmanlı Yapı)
- `com.naxi.model` — Kapsülleme (`Kullanici`, `Oyun`, `SepetOgesi`)
- `com.naxi.service` — Interface & Polimorfizm (`IndirimKurali`, `KisIndirimi`, `AylikIndirim`, `KampanyaServisi`)
- `com.naxi.dao` — JDBC, `PreparedStatement` ve ödeme `Transaction` (`commit`/`rollback`)
- `com.naxi.util` — MySQL bağlantısı (`DatabaseConnection`) ve SHA-256 (`GuvenlikUtil`)
- `com.naxi.ui` — Java Swing ekranları ve `Graphics2D` çizimleri
- `com.naxi.games` — Oynanabilir 2D oyunlar (`CymaxOyunu`, `KafeOyunu`)

## Kurulum ve Çalıştırma
1. MySQL 8 üzerinde `naxi_db` veritabanını oluşturun (`port: 3308`).
2. `src/com/naxi/util/DatabaseConnection.java` dosyasındaki MySQL şifrenizi düzenleyin.
3. Derleme ve çalıştırma (Java 17):
   ```powershell
   javac --release 17 -encoding UTF-8 -cp "lib/*" -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
   java -cp "out;lib/*" com.naxi.Main
   ```
