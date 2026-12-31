# Catatan Minggu 11: Persistensi Data (DAO dan JDBC)

## Yang saya kerjakan
Mengimplementasikan lapisan akses data JDBC pada `JdbcAsetDAO` dan `JdbcPeminjamanDAO` di modul `core`. Seluruh operasi database (`simpan`, `cariByKode`, `semua`, `perbarui`, `hapus`, `cariById`, dan `perbaruiStatus`) ditulis menggunakan `PreparedStatement`, `try-with-resources`, serta membungkus `SQLException` ke dalam `DataAksesException`. Saat merekonstruksi objek `Aset` dari `ResultSet`, saya memanfaatkan `AsetFactory.buat(...)` dan memulihkan status serta kondisinya. Selain itu, saya menyusun laporan singkat pada `docs/laporan-minggu-11.md`.

## Keputusan desain
- **Pemetaan Tabel Tunggal (`aset`)**: Mempertahankan skema *Single Table Inheritance* bawaan di `sql/schema.sql` karena sederhana, menghindari `JOIN` tambahan saat mengambil daftar aset, dan memudahkan pembacaan oleh `AsetFactory`. Kolom khusus yang tidak relevan bagi jenis aset tertentu diset `NULL` secara eksplisit.
- **Query `JOIN` pada `JdbcPeminjamanDAO.cariById`**: Memilih `JOIN` dengan tabel `peminjam` untuk mengambil `peminjam_nama` dalam satu round-trip query, lalu mendelegasikan pemuatan objek `Aset` kepada `asetDao.cariByKode(...)`.

## Kendala
Menjaga kode `INSERT` dan `UPDATE` pada `JdbcAsetDAO` tidak duplikatif ketika mengisi 5 kolom atribut khusus (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`). Masalah ini diselesaikan dengan mengekstrak method helper privat `isiAtributKhusus` yang menangani `setNull` default dan pengisian nilai berdasarkan tipe `instanceof` pattern matching.

## Penggunaan AI
- Alat yang dipakai: Antigravity AI
- Bagian yang dibantu AI: Konsultasi struktur helper `isiAtributKhusus` pada `PreparedStatement` dan konversi `LocalDateTime` dengan `java.sql.Timestamp`.
- Prompt utama:
  1. "Bagaimana cara paling bersih mengisi kolom opsional NULL di PreparedStatement untuk Single Table Inheritance di JDBC?"
  2. "Apakah java.sql.Timestamp.valueOf(LocalDateTime) dan getTimestamp().toLocalDateTime() aman dipakai untuk kolom TIMESTAMP PostgreSQL?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan membuat 3 query `INSERT` terpisah untuk tiap jenis aset. Saya menolaknya dan memilih satu query `INSERT` seragam dengan helper `isiAtributKhusus` supaya struktur SQL tetap tunggal dan mudah dirawat.
- Satu hal yang saya pahami lebih baik sekarang: Penggunaan `PreparedStatement` bukan sekadar mencegah *SQL injection*, tetapi juga menjaga keamanan tipe data (seperti `Timestamp` dan `NULL` berjenis `Types.INTEGER`/`VARCHAR`) serta membuat kode DAO lebih terstruktur dengan `try-with-resources`.
