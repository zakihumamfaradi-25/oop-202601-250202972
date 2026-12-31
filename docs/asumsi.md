# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok (diizinkan).
- Alasan: Menggunakan konvensi interval waktu setengah terbuka [mulai, selesai), di mana waktu selesai menandakan akhir sesi sekaligus momen serah terima atau perpindahan penggunaan. Dengan pendekatan ini, aset dapat langsung dimanfaatkan oleh peminjam berikutnya tanpa jeda kosong yang mengurangi utilitas aset kampus.
- Dampak ke kode: `id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman.bentrok(Peminjaman)`. Formula tumpang tindih waktu: `baru.getMulai().isBefore(lama.getSelesai()) && lama.getMulai().isBefore(baru.getSelesai())`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest.selesaiSamaDenganMulai`.

## A-07: status DIAJUKAN dalam kuota dan DITOLAK/DIBATALKAN pada jadwal
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: Peminjaman berstatus `DITOLAK` atau `DIBATALKAN` tidak lagi menempati jadwal (tidak menyebabkan bentrok), sedangkan status `DIAJUKAN` tidak dihitung dalam kuota laptop.
- Alasan: Peminjaman yang sudah ditolak atau dibatalkan berarti aset tidak jadi dipakai pada jam tersebut sehingga slot waktunya harus terbuka kembali bagi peminjam lain. Sementara itu, kuota laptop hanya menghitung peminjaman yang sudah aktif disetujui atau sedang dipinjam (`DISETUJUI` atau `DIPINJAM`) sesuai aturan bisnis agar pengajuan yang masih menunggu tidak langsung memblokir kuota sebelum disetujui petugas.
- Dampak ke kode: `id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman.bentrok(Peminjaman)` dan `id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman.ajukan(Peminjaman)`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.mahasiswa.KeputusanMinggu09Test`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-08: Rumus denda progresif (Minggu 5)
- Pertanyaan: Bagaimana formula perhitungan denda progresif pada implementasi `AturanDenda`?
- Keputusan: Denda progresif dihitung dengan formula `dendaFlat + (hariTerlambat * (hariTerlambat - 1) / 2) * (dendaSatuHari / 10)`.
- Alasan: Memastikan bahwa pada hari ke-0 denda bernilai 0, hari ke-1 identik dengan denda flat, hari-hari berikutnya tidak pernah lebih murah dari denda flat dan selalu monotonik naik (tidak pernah turun), serta pada hari ke-30 beban denda terbukti lebih berat dibanding denda flat secara proporsional terhadap tarif jenis aset.
- Dampak ke kode: `id.ac.upb.asetpinjam.denda.DendaProgresif.hitung(Aset, int)`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`.

## A-09: Pemetaan `AsetRequest` ke `AsetFactory` (Minggu 12)
- Pertanyaan: Bagaimana cara memetakan field opsional pada `AsetRequest` ke parameter varargs `AsetFactory.buat(...)` termasuk saat bernilai `null`?
- Keputusan: `AsetService.atributDari` memeriksa `jenis` terlebih dahulu; untuk `RUANG`, jika `kapasitas == null` langsung melempar `IllegalArgumentException`, sedangkan untuk `LAPTOP` dan `ALAT_LAB` field diteruskan ke `AsetFactory` untuk divalidasi oleh konstruktor masing-masing atau `TingkatRisiko.valueOf`.
- Alasan: Mencegah konversi `"null"` dari `String.valueOf(null)` pada `Integer kapasitas` sehingga pesan error tetap jelas dan konsisten.
- Dampak ke kode: `id.ac.upb.asetpinjam.api.aset.AsetService.buat(AsetRequest)`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.api.Minggu12AsetApiTest`.
