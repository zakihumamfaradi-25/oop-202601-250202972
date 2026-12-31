# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Mengimplementasikan endpoint REST dasar pada `AsetController`, logika aplikasi pada `AsetService`, dan pemetaan error 404 pada `GlobalExceptionHandler` di modul `api/`. `AsetController` menangani `POST /api/aset`, `GET /api/aset`, `GET /api/aset/{kode}`, dan `DELETE /api/aset/{kode}` dengan meneruskan seluruh proses ke `AsetService`. Pada `AsetService`, pembuatan objek aset tetap memakai `AsetFactory.buat(...)` dari modul `core/`.

## Keputusan desain
- **Pemetaan `AsetRequest` ke `AsetFactory`**: Menambahkan helper `atributDari(AsetRequest)` di `AsetService` yang memetakan field berdasarkan `JenisAset`. Untuk `RUANG`, jika `kapasitas` bernilai `null`, service langsung melempar `IllegalArgumentException` daripada meneruskan `String.valueOf(null)` yang bisa membingungkan pesan errornya.
- **Pemisahan Tanggung Jawab Layer**: `AsetController` bebas dari logika bisnis dan hanya mengatur status HTTP (`201 Created`, `200 OK`, `204 No Content`), sedangkan `GlobalExceptionHandler` menerjemahkan `AsetTidakDitemukanException` menjadi respons `404` berbentuk `KesalahanApi`.

## Kendala
Memastikan kontrak multi-modul Maven antara `core/` dan `api/` berjalan lancar ketika menjalankan tes `SpringBootTest` di modul `api/` yang memanggil `AsetFactory` dari `core/`. Hal ini dipastikan dengan menjalankan pengujian dari root melalui `.\scripts\uji.ps1` sehingga kedua modul dikompilasi berurutan.

## Penggunaan AI
- Alat yang dipakai: Antigravity AI
- Bagian yang dibantu AI: Konsultasi pemetaan `ResponseEntity` untuk status HTTP `201` dan `204` di Spring Boot serta struktur `@RestControllerAdvice`.
- Prompt utama:
  1. "Bagaimana cara mengembalikan HTTP 201 Created dan 204 No Content secara bersih di Spring Boot controller?"
  2. "Bagaimana menangani field Integer kapasitas yang bernilai null pada record AsetRequest sebelum dikirim ke AsetFactory?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyarankan agar method `AsetController.buat` mengembalikan `Location` URI header menggunakan `ServletUriComponentsBuilder`. Saya menyederhanakannya dengan `ResponseEntity.status(HttpStatus.CREATED).body(...)` agar sesuai langsung dengan kontrak tes `Minggu12AsetApiTest` tanpa menambah kode yang tidak diperlukan.
- Satu hal yang saya pahami lebih baik sekarang: Alur kerja arsitektur berlapis (*Controller -> Service -> Repository*) dengan *Constructor Injection* di Spring Boot, serta bagaimana `@RestControllerAdvice` memisahkan penanganan error HTTP dari logika controller.
