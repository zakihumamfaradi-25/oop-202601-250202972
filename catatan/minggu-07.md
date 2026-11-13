# Catatan Minggu 07: Koleksi (Collections Framework)

## Yang saya kerjakan
Mengembangkan fungsionalitas manajemen jadwal peminjaman aset pada kelas `JadwalPeminjaman` dengan memanfaatkan Java Collections Framework dan Stream API. Saya mengimplementasikan algoritma deteksi bentrok reservasi waktu (`bentrok`), pengurutan kronologis peminjaman menggunakan `Comparator.comparing` (`semuaUrutMulai`), pengelompokan riwayat peminjaman berdasarkan entitas kode aset ke dalam struktur `Map` menggunakan `Collectors.groupingBy` (`perAset`), serta mekanisme penghapusan rekaman peminjaman berdasarkan ID (`hapus`). Selain itu, saya merumuskan keputusan ambigu terkait batas waktu peminjaman pada `docs/asumsi.md` dan membuktikannya melalui pengujian unit mandiri pada `BatasBentrokTest.java`.

## Keputusan desain
- **Struktur Data Internal**: Saya memutuskan untuk tetap menggunakan `List<Peminjaman>` internal (berupa `ArrayList`) sebagai penyimpanan utama di memori, daripada memecahnya ke dalam struktur `Map` atau `Set` permanen. Pendekatan ini menjaga kesederhanaan dan performa penambahan data ($O(1)$) tanpa menimbulkan risiko inkonsistensi sinkronisasi antar-koleksi jika terjadi mutasi atau penghapusan data. Struktur `Map` pada metode `perAset()` cukup dibentuk secara dinamis (*on-demand*) saat metode tersebut dipanggil menggunakan Stream API.
- **Konvensi Batas Waktu Bentrok (A-01)**: Menetapkan bahwa peminjaman yang waktu mulainya bertepatan persis dengan waktu selesainya peminjaman lain pada aset yang sama diklasifikasikan sebagai **tidak bentrok**. Sistem memandang rentang waktu sebagai interval setengah terbuka $[mulai, selesai)$, merefleksikan alur dunia nyata di mana momen pergantian jam merupakan waktu serah terima fasilitas. Rumus tumpang tindih waktu dirancang secara elegan: `baru.getMulai().isBefore(lama.getSelesai()) && lama.getMulai().isBefore(baru.getSelesai())`.

## Kendala
Merumuskan logika pengecekan bentrok waktu yang ringkas namun mampu mencakup seluruh variasi kasus secara akurat (tumpang tindih sebagian, terkandung penuh, terpisah jauh, dan batas waktu bersentuhan). Kendala ini terselesaikan dengan menerapkan logika boolean dua arah yang membandingkan titik awal dan titik akhir kedua interval.

## Penggunaan AI
- Alat yang dipakai: Antigravity AI
- Bagian yang dibantu AI: Sekadar konsultasi referensi sintaksis `Collectors.groupingBy` pada Stream API dan konfirmasi perilaku metode `isBefore()` pada kelas `LocalDateTime` saat menangani batas waktu yang identik.
- Prompt utama:
  1. "Bagaimana sintaks yang paling idiomatis di Java 21 untuk mengelompokkan List<Peminjaman> menjadi Map<String, List<Peminjaman>> berdasarkan getter kode aset menggunakan Stream API?"
  2. "Bagaimana formulasi kondisi boolean sederhana untuk mendeteksi tumpang tindih antara dua rentang LocalDateTime jika batas waktu selesai yang persis sama dengan waktu mulai dianggap tidak beririsan?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan untuk mengimplementasikan struktur data *Interval Tree* atau menggunakan library eksternal (seperti Guava RangeMap) untuk optimasi pencarian jadwal. Saya menolak saran tersebut dan tetap mempertahankan `ArrayList` standar dengan pemfilteran Stream, karena ukuran data peminjaman masih dalam skala in-memory dan pendekatan ini menjaga kode tetap bersih, mudah dibaca, serta mematuhi prinsip *Keep It Simple, Stupid* (KISS).
- Satu hal yang saya pahami lebih baik sekarang: Pemahaman praktis mengenai kekuatan Stream API dalam menyederhanakan operasi manipulasi koleksi data (seperti pengurutan dan pengelompokan Map bertingkat) secara deklaratif tanpa memerlukan loop imperatif manual yang rentan terhadap kesalahan indeks.
