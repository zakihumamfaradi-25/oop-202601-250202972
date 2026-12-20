# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Mengimplementasikan pola desain *Factory* pada kelas `AsetFactory.buat` dan pola *Strategy* pada kelas `LayananDenda`, serta menyusun rangkaian unit test mandiri di `AturanMahasiswaTest.java` yang mencakup validasi factory, pergantian strategi denda, kelayakan kondisi aset, jadwal non-bentrok di hari yang sama, siklus lengkap status peminjaman, dan tarif varian NIM. Selain itu, saya juga menuliskan laporan singkat pada `docs/laporan-minggu-10.md` sesuai template yang disediakan.

## Keputusan desain
- **Validasi Ketat di `AsetFactory.buat`**: Semua kesalahan parsing (seperti kapasitas bukan angka atau string tingkat risiko tidak dikenal) dibungkus ulang menjadi `IllegalArgumentException` dengan pesan yang informatif, sehingga pemanggil hanya perlu menangani satu jenis exception input tidak valid.
- **Prioritas Tes Mandiri (`AturanMahasiswaTest`)**: Memfokuskan 8 tes baru pada titik-titik yang paling rawan bug logika—yakni validasi batas input factory, pertukaran strategi `DendaFlat` vs `DendaProgresif`, kondisi `RUSAK_BERAT`, serta kelanjutan alur status hingga terminal—agar melengkapi tes asumsi sebelumnya (`BatasBentrokTest` dan `KeputusanMinggu09Test`).

## Kendala
Memastikan perhitungan jumlah `@Test` di paket `mahasiswa/` memenuhi syarat minimal dari `Minggu10PatternTest` tanpa menduplikasi kasus uji secara asal-asalan. Hal ini diatasi dengan memecah skenario uji berdasarkan aturan bisnis nyata di `docs/asumsi.md` dan `docs/aturan-bisnis.md`.

## Penggunaan AI
- Alat yang dipakai: Antigravity AI
- Bagian yang dibantu AI: Konsultasi struktur pola AAA (Arrange-Act-Assert) pada `AturanMahasiswaTest.java` dan pengecekan ulang penanganan `NumberFormatException` di `AsetFactory`.
- Prompt utama:
  1. "Bagaimana cara membungkus NumberFormatException dan IllegalArgumentException enum di Java switch expression agar pesan errornya seragam?"
  2. "Skenario unit test apa saja yang paling relevan untuk menguji Strategy pattern pada LayananDenda?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI menyarankan membuat *parameterized test* untuk seluruh kombinasi error input `AsetFactory`. Saya memilih menggunakan test method terpisah yang jelas dan ringkas agar mudah dibaca langsung serta sesuai dengan mekanisme penghitungan anotasi `@Test` oleh tes dosen.
- Satu hal yang saya pahami lebih baik sekarang: Pola *Strategy* lewat konstruktor (*constructor injection*) membuat kelas layanan sangat mudah diuji secara terisolasi, karena kita bisa menyuntikkan lambda tiruan maupun implementasi nyata tanpa mengubah kode `LayananDenda`.
