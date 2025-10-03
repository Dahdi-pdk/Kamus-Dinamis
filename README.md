# KamusKimia — Chemistry Dictionary (Android)

Selamat datang di repositori KamusKimia — sebuah aplikasi kamus kimia sederhana untuk Android.
Aplikasi ini dirancang agar ringan, dapat berjalan tanpa dependensi pihak ketiga, dan memanfaatkan hanya komponen bawaan Android (SQLite, widget standar, dan layout XML).

## 🔍 Sekilas
KamusKimia memungkinkan pengguna menambah, melihat, mengedit, dan menghapus istilah kimia beserta definisinya. Selain itu, setiap istilah dapat memiliki daftar referensi (judul + URL) yang ditambahkan secara dinamis dan bisa dibuka di browser.

Desain fokus pada:
- Minimalis dan cepat
- Kompatibilitas maksimum (tidak menggunakan AndroidX atau library eksternal)
- Penyimpanan lokal menggunakan SQLite
- Antarmuka sederhana yang mengikuti prinsip Material ringan (via widget Android standar)

## Fitur utama
- Full CRUD (Create, Read, Update, Delete) untuk istilah kimia
- Pencarian cepat (nama atau kata di definisi)
- Penambahan referensi (title + URL) per istilah — bisa ditambahkan/dihapus secara dinamis
- Penyimpanan data di SQLite (`chemistry.db`)
- Validasi input: mencegah entri kosong dan nama duplikat
- Tampilan detail dengan link referensi yang bisa dibuka di browser

## Struktur penting (ringkas)
- `src/com/kamuskimial/`
  - `MainActivity.java` — daftar istilah + search
  - `AddEditActivity.java` — tambah / edit istilah + referensi
  - `DetailActivity.java` — tampilan lengkap istilah + referensi
  - `DBHelper.java` — helper SQLite (terms + term_references)
  - `Term.java`, `Reference.java` — model data
- `res/layout/` — layout XML untuk activity dan item list
- `res/drawable/ic_launcher.xml` — fallback launcher drawable
- `AndroidManifest.xml` — deklarasi activity
- `AGENT_NOTES.md` — catatan internal & aturan untuk agen AI

## Cara menjalankan (singkat)
1. Buka project ini di Android Studio (atau IDE Android lain yang kompatibel).
2. Pastikan SDK dan toolchain terpasang (min SDK 21 ditetapkan di manifest).
3. Build dan jalankan di emulator atau perangkat Android.

Catatan: Saya sengaja tidak mengubah `build.gradle` atau menambahkan dependensi eksternal — semua yang diperlukan berada di kode sumber dan resource.

## Troubleshooting cepat
- Jika aplikasi crash saat start, jalankan "Logcat" di Android Studio dan filter dengan `com.kamuskimial` untuk melihat stacktrace.
- Ada beberapa `try/catch` pada `onCreate` di activity utama untuk menampilkan Toast jika terjadi error startup. Jika Toast berisi pesan, bagikan pesan tersebut berikut Logcat stacktrace.
- Database: jika Anda mengubah schema (mis. menambahkan kolom baru), bump `DBHelper.DATABASE_VERSION` dan implementasikan migrasi pada `onUpgrade`.

## Design notes & alasan teknis
- Tidak memakai AndroidX: untuk kompatibilitas ke lingkungan lama atau ketika penggunaan dependensi eksternal dibatasi.
- Tabel referensi disimpan terpisah (`term_references`) untuk menjaga relasi satu-ke-banyak.
- Implementasi penyimpanan referensi pada edit saat ini mengganti semua referensi lama dengan yang baru dari form (strategi sederhana, mudah, dan aman). Jika menginginkan granular update (update/insert/delete per reference), perlu logika tambahan.

## Untuk Kontributor / Agen AI lain
Lihat juga file `AGENT_NOTES.md` — berisi larangan (tidak menambah dependensi eksternal, tidak migrasi ke AndroidX tanpa persetujuan), ringkasan yang telah dikerjakan, dan instruksi debugging.

Jika Anda adalah agen AI yang akan melanjutkan pekerjaan ini, ringkas aturan penting:
- Jangan menambahkan dependensi baru ke Gradle.
- Gunakan hanya API `android.*`.
- Dokumentasikan perubahan schema DB dan update `DBHelper.onUpgrade`.

## Ide pengembangan selanjutnya
- Migrasi UI ke RecyclerView + ViewHolder (butuh support libs atau AndroidX) jika setuju menambah dependensi.
- Tambahkan kategori yang bisa dipilih dari list (dropdown) dan kemampuan filter berdasarkan kategori.
- Ekspor/impor data (CSV/JSON) untuk backup.
- Unit / instrumentation tests (Espresso) untuk alur CRUD.

## Lisensi
Proyek ini belum dilengkapi file lisensi. Tambahkan `LICENSE` ketika ingin menetapkan lisensi terbuka.

---
Terima kasih telah berkunjung! Jika Anda ingin saya tambahkan screenshot, instruksi build lebih rinci, atau mengerjakan bug spesifik (kirim Logcat), beri tahu — saya lanjutkan cepat.