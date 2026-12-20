# Laporan Singkat Minggu 10: Design Pattern dan Testing

1. **Tujuan dan ruang lingkup**:  
   Minggu ini berfokus pada penerapan dua pola desain (*Factory* pada `AsetFactory` dan *Strategy* pada `LayananDenda`) serta penulisan unit test mandiri di paket `id.ac.upb.asetpinjam.mahasiswa` untuk mengawal aturan bisnis dan asumsi sistem Aset-Pinjam.

2. **Desain**:  
   - **`AsetFactory`**: menyediakan satu pintu statis `buat(JenisAset, kode, nama, atribut...)` untuk membentuk objek `Ruang`, `Laptop`, maupun `AlatLab` sekaligus memvalidasi jumlah argumen, format angka, dan nilai enum agar tidak tersebar di banyak tempat.
   - **`LayananDenda`**: bertindak sebagai konteks pola *Strategy* yang menerima abstraksi `AturanDenda` melalui konstruktor (*dependency injection*), sehingga strategi perhitungan denda (`DendaFlat`, `DendaProgresif`, atau aturan baru) dapat ditukar tanpa mengubah kode layanan.

3. **Hasil**:  
   Seluruh tes bawaan (`Minggu01Test` sampai `Minggu10PatternTest`) dan 11 tes mandiri di folder `mahasiswa/` (`BatasBentrokTest`, `KeputusanMinggu09Test`, dan `AturanMahasiswaTest`) berhasil lulus dengan `BUILD SUCCESS` melalui `.\scripts\uji.ps1`.

4. **Keputusan dan asumsi**:  
   Tes yang dianggap paling penting untuk mengawal aturan bisnis merujuk pada `docs/asumsi.md`, terutama:
   - **Batas waktu bentrok (`A-01`)** dan **penggunaan ulang slot status `DITOLAK`/`DIBATALKAN` (`A-07`)**, karena kesalahan kecil di logika interval waktu langsung berdampak pada pemblokiran jadwal atau bentrok ganda.
   - **Validasi status aset rusak (`bisaDipinjam`)** dan **transisi status peminjaman**, untuk menjamin aset `RUSAK_BERAT` tidak lolos peminjaman dan status akhir tidak bisa diubah lagi.
   - **Konsistensi tarif `Varian.aktif()` dan `DendaProgresif` (`A-08`)**, untuk memastikan rumus denda sesuai spesifikasi NIM dan tidak menghasilkan nilai negatif atau lebih kecil dari denda flat.

5. **Kendala dan solusi**:  
   Pada awalnya argumen `tingkatRisiko` di `AsetFactory` sensitif terhadap huruf kecil/spasi. Masalah ini diselesaikan dengan melakukan normalisasi `.trim().toUpperCase()` sebelum `TingkatRisiko.valueOf(...)` dan membungkus error parsing menjadi `IllegalArgumentException` yang konsisten.

6. **Refleksi**:  
   Manfaat testing yang paling terasa adalah rasa aman saat melakukan perubahan: setiap kali logika jadwal atau strategi denda disentuh, rangkaian unit test langsung memberi umpan balik dalam hitungan detik apakah aturan bisnis lama masih terjaga atau ada regresi. Jika mengulang dari awal, saya akan menulis unit test untuk tiap asumsi bersamaan saat kelasnya dibuat, bukan menunggu di akhir minggu.
