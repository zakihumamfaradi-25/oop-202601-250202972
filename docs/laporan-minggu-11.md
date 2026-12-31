# Laporan Singkat Minggu 11: Persistensi Data (DAO dan JDBC)

1. **Tujuan dan ruang lingkup**:  
   Minggu ini mengimplementasikan pola *Data Access Object* (DAO) menggunakan JDBC (`JdbcAsetDAO` dan `JdbcPeminjamanDAO`) untuk menyimpan, mencari, memperbarui, dan menghapus data aset serta peminjaman ke database PostgreSQL tanpa mencampurkan query SQL ke dalam logika bisnis.

2. **Desain**:  
   - **`JdbcAsetDAO`**: memetakan seluruh hierarki `Aset` (`Ruang`, `Laptop`, `AlatLab`) ke satu tabel `aset` (*Single Table Inheritance*), di mana kolom khusus jenis lain diisi `NULL` sesuai tipe aset yang disimpan. Saat membaca baris `ResultSet`, pembuatan objek dilakukan melalui `AsetFactory.buat(...)` lalu status dan kondisinya dipulihkan.
   - **`JdbcPeminjamanDAO`**: menggunakan `JOIN` antara tabel `peminjaman` dan `peminjam` pada `cariById` untuk memuat nama peminjam dalam satu query, sementara objek `Aset` dimuat melalui `AsetDAO` yang disuntikkan lewat konstruktor.

3. **Hasil**:  
   Seluruh operasi CRUD dan penanganan kesalahan SQL (`DataAksesException`) terimplementasi menggunakan `PreparedStatement` dan `try-with-resources`, serta lulus uji pada CI GitHub Actions dengan PostgreSQL 16.

4. **Keputusan dan asumsi**:  
   Menggunakan skema tabel tunggal `aset` yang sudah disediakan di `sql/schema.sql` serta melakukan `JOIN` tabel `peminjam` di `JdbcPeminjamanDAO.cariById` agar lebih efisien dibanding query terpisah.

5. **Kendala dan solusi**:  
   Menangani kolom khusus yang bernilai `NULL` pada tabel tunggal `aset` saat proses `INSERT` dan `UPDATE`. Diatasi dengan membuat helper `isiAtributKhusus` yang terlebih dahulu men-set `ps.setNull(...)` untuk kelima kolom opsional sebelum mengisi atribut sesuai jenis subclass-nya.

6. **Refleksi**:  
   Memisahkan akses data ke kelas DAO membuat logika bisnis di paket `jadwal`, `denda`, dan `model` tetap bersih dari detail SQL. Jika mengulang dari awal, saya juga akan menambahkan method `semua()` atau `cariByPeminjam()` pada `PeminjamanDAO` sejak awal jika nantinya dibutuhkan oleh service layer.
