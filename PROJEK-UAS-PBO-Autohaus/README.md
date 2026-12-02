# Program Pemesanan Kendaraan (JavaFX + PostgreSQL)

Aplikasi desktop JavaFX untuk mengelola Seller, Buyer, Produk, dan Penjualan (Surat Pemesanan Kendaraan / SPK)
dengan arsitektur **Model – DAO – Controller – View (FXML + CSS)** dan database **PostgreSQL**.

## Struktur proyek

```text
src/
  App.java                      titik masuk program
  model/                        Person (abstract), Seller, Buyer, Produk, Penjualan, Cetak (interface)
  util/PasswordUtil.java        pembungkus jBCrypt (hash dan verifikasi password)
  database/                     PostgreSQLConnection, PersonDAO, SellerDAO, BuyerDAO, ProdukDAO, PenjualanDAO
  controller/                   DashboardController, Seller/Buyer/Produk/PenjualanController, AlertHelper
  view/Main.java                kelas JavaFX Application
  resources/                    *.fxml (layout) dan css/style.css
sql/
  01_create_tables.sql          membuat tabel
  02_sample_data.sql            data contoh (dari data/*.txt)
data/                           file txt versi lama (hanya referensi, tidak dipakai lagi)
```

## Primary key tiap class

| Class | Tabel | Primary key |
|---|---|---|
| Person (abstract) | `person` | `id` (SERIAL, variabel `id` ditambahkan di class) |
| Seller extends Person | `seller` | `id` (FK ke `person.id`), kode `id_seller` unik; kolom `username` dan `password` (hash BCrypt) |
| Buyer extends Person | `buyer` | `id` (FK ke `person.id`), `no_ktp` unik |
| Produk | `produk` | `kode_produk` |
| Penjualan | `penjualan` | `no_spk` (FK: `seller_id`, `buyer_id`, `kode_produk`) |
| (catatan pembatalan) | `pembatalan` | `no_spk` |

`Cetak` adalah interface sehingga tidak punya tabel.

## Menyiapkan database di pgAdmin

1. Buka **pgAdmin**, sambungkan ke server PostgreSQL (masukkan password `postgres`).
2. Klik kanan **Databases → Create → Database…**, isi nama `uas`, **Save**.
3. Klik kanan database baru → **Query Tool**.
4. Klik ikon **Open File**, pilih `sql/01_create_tables.sql`, tekan **F5** (Execute).
5. Buka `sql/02_sample_data.sql` dengan cara yang sama lalu **F5**.
6. Cek hasil: `SELECT * FROM penjualan;` atau klik kanan tabel → **View/Edit Data → All Rows**.
7. Buka `src/database/PostgreSQLConnection.java`, sesuaikan `URL`, `USER`, dan `PASSWORD`.

## Keamanan password (jBCrypt)

- Password seller **tidak disimpan sebagai teks asli**. Saat seller disimpan, `PasswordUtil.hash()` memanggil
  `BCrypt.hashpw(password, BCrypt.gensalt(12))`; yang masuk ke kolom `seller.password` adalah hash 60 karakter.
- Saat login, `LoginController` mencari seller berdasarkan username lalu memanggil
  `BCrypt.checkpw(passwordYangDiketik, hashDiDatabase)`.
- Saat mengubah seller, kolom password boleh dikosongkan; hash lama dipertahankan.
- Setup jar: unduh `jbcrypt-0.4.jar` dari materi TM14, letakkan di `C:\javafx-sdk-27\lib` (atau folder `lib/` proyek),
  lalu pastikan terdaftar di Referenced Libraries (sudah ada di `.vscode/settings.json`).
- Akun contoh dari `02_sample_data.sql`: username `cipa@mail.com`, password `Password123`.

## Menjalankan

1. Pastikan database `UAS` dan tabel yang dibutuhkan sudah tersedia di PostgreSQL.
2. Pastikan `C:\javafx-sdk-27\lib` berisi JavaFX SDK 27 serta file `postgresql-42.7.14.jar` dan `jbcrypt-0.4.jar` (atau tempatkan jar dependensi pada `lib/` proyek).
3. Buka folder proyek ini langsung di VS Code (folder yang berisi `src` dan `.vscode`).
4. Buka **Run and Debug** → pilih **App** → F5. Aplikasi langsung menampilkan halaman login seller; koneksi database digunakan ketika proses login dilakukan.

Seluruh layar memakai tema hijau tua dan krem, termasuk login, dashboard, formulir pengelolaan, tabel data, dan transaksi. Konfigurasi lokal `.vscode/launch.json` menyimpan kredensial PostgreSQL agar tidak ada prompt password saat menjalankan aplikasi. Jangan membagikan file tersebut ke publik; hapus atau ganti nilai password bila membagikan proyek.
