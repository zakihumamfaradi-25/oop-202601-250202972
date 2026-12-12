# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Mengimplementasikan mekanisme penanganan pengecualian (*exception handling*) domain pada modul `core` agar kesalahan alur bisnis tertangkap secara jelas dan status objek tetap konsisten. Saya memperbarui konstruktor `PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException` untuk menyertakan konteks informasi yang relevan (kode aset, ID peminjam beserta kuota, serta status asal dan tujuan). Selain itu, saya mengimplementasikan validasi transisi status pada `Peminjaman.ubahStatus` dan pemeriksaan bentrok jadwal serta kuota laptop pada `JadwalPeminjaman.ajukan`, ditambah pengujian unit mandiri di `KeputusanMinggu09Test.java`.

## Keputusan desain
- **Validasi Transisi Status (`Peminjaman.ubahStatus`)**: Menggunakan `EnumSet` di dalam `switch` untuk memetakan setiap status asal ke himpunan status tujuan yang sah sesuai `docs/aturan-bisnis.md`. Pengecekan dilakukan sebelum mutasi atribut `status`, sehingga jika terjadi perpindahan yang tidak sah dan `StatusTidakSahException` dilempar, status peminjaman tetap aman pada nilai sebelumnya.
- **Status `DITOLAK`/`DIBATALKAN` dan `DIAJUKAN` (A-07)**: Memutuskan bahwa peminjaman berstatus `DITOLAK` dan `DIBATALKAN` tidak lagi menempati slot jadwal (dikecualikan pada `JadwalPeminjaman.bentrok`), sedangkan status `DIAJUKAN` tidak dihitung dalam kuota laptop. Kuota hanya menghitung status `DISETUJUI` dan `DIPINJAM` milik peminjam yang sama.

## Kendala
Menjaga urutan validasi pada `JadwalPeminjaman.ajukan` agar tidak terjadi perubahan parsial pada daftar jadwal ketika exception dilempar. Masalah ini diatasi dengan melakukan seluruh validasi (null check, cek bentrok, dan cek kuota) terlebih dahulu sebelum memanggil `daftar.add(baru)`.

## Penggunaan AI
- Alat yang dipakai: Antigravity AI
- Bagian yang dibantu AI: Konsultasi struktur `EnumSet` pada validasi transisi status dan pengecekan ulang skenario edge-case pada kuota serta jadwal.
- Prompt utama:
  1. "Bagaimana cara membuat tabel transisi enum yang ringkas di Java 21 menggunakan switch dan EnumSet?"
  2. "Apakah status DITOLAK dan DIBATALKAN sebaiknya difilter di dalam method bentrok atau hanya saat ajukan?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan membuat satu kelas validator terpisah hanya untuk mengecek status `Peminjaman`. Saya memilih tetap meletakkan logika transisi di dalam `Peminjaman.ubahStatus` agar tetap selaras dengan struktur kelas yang sudah ditentukan dosen dan menjaga kohesi entitas.
- Satu hal yang saya pahami lebih baik sekarang: Pentingnya menjaga *state consistency* saat melempar exception—validasi harus selesai sebelum mutasi data dilakukan supaya objek tidak berakhir dalam kondisi setengah berubah.
