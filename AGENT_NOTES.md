# AGENT NOTES

Tujuan
- File ini dibuat untuk agen AI lain yang mungkin melanjutkan pekerjaan pada proyek "kamuskimia".
- Berisi larangan (do/don't), ringkasan perubahan yang telah dilakukan, struktur file penting, dan langkah debugging singkat.

PENTING - Larangan dan batasan
- Jangan menambahkan atau mengandalkan library eksternal pihak ketiga (tidak ada dependency baru di Gradle).
- Jangan migrasi atau mengaktifkan AndroidX. Gunakan hanya API `android.*` dan komponen bawaan.
- Jangan modifikasi berkas Gradle (`build.gradle`, `settings.gradle`, dll.) tanpa persetujuan eksplisit pemilik proyek.
- Jangan menghapus file asli tanpa mencatat perubahan di sini.

Ringkasan perubahan (yang telah dikerjakan)
- Ditambahkan model data dan helper database:
  - `src/com/kamuskimial/Term.java` (model term)
  - `src/com/kamuskimial/Reference.java` (model reference)
  - `src/com/kamuskimial/DBHelper.java` (SQLiteOpenHelper; DATABASE_VERSION dinaikkan menjadi 2; tabel `terms` dan `term_references` ditambahkan; CRUD untuk terms & references)

- UI/layouts ditambahkan/diubah:
  - `res/layout/activity_main.xml` (list + SearchView + Add button)
  - `res/layout/item_term.xml` (list item)
  - `res/layout/activity_add_edit.xml` (form tambah/edit + dinamic references area)
  - `res/layout/ref_item.xml` (row input reference: title + url + remove)
  - `res/layout/activity_detail.xml` (detail view + references list)
  - `res/drawable/ic_launcher.xml` (fallback launcher drawable supaya manifest tidak error)

- Activities & Adapter:
  - `src/com/kamuskimial/MainActivity.java` (list, search, navigation)
  - `src/com/kamuskimial/TermAdapter.java` (adapter ListView)
  - `src/com/kamuskimial/AddEditActivity.java` (add/edit term; dukungan input referensi dinamis; simpan references ke DB)
  - `src/com/kamuskimial/DetailActivity.java` (tampilkan term + clickable references; delete term dan associated references)

- AndroidManifest:
  - `AndroidManifest.xml` diperbarui untuk mendaftarkan `AddEditActivity` dan `DetailActivity`.
  - Manifest menggunakan `android:icon="@drawable/ic_launcher"` yang sekarang tersedia.

- Notes teknis penting
  - Database: `chemistry.db` pada INTERNAL storage. Versi DB dinaikkan ke 2; onUpgrade menambahkan tabel `term_references` bila perlu.
  - Nama tabel referensi adalah `term_references` (bukan kata reservasi seperti `references`).
  - Referensi disimpan dengan kolom `(id, term_id, title, url)`.
  - Saat mengedit term, implementasi saat ini menghapus semua referensi lama untuk term tersebut dan menambah referensi baru dari form (sederhana dan aman). Jika ingin perbarui granular (update/insert/delete per reference), perlu perubahan logika.

Langkah debugging bila aplikasi crash saat runtime
1. Jalankan aplikasi di device/emulator.
2. Buka Logcat dan filter berdasarkan package `com.kamuskimial` atau lihat pesan FATAL EXCEPTION.
3. Jika aplikasi force-close sebelum UI muncul, periksa Toast startup: beberapa activity dibungkus try/catch dan akan menampilkan Toast "Startup error: ...".
4. Laporkan stacktrace lengkap (Logcat) ke pengembang/agen berikutnya. Sertakan pesan Toast jika muncul.

Instruksi ringkas untuk agen selanjutnya
- Jangan ubah Gradle. Gunakan API Android bawaan.
- Jika akan menambah fitur UI baru, tambahkan resource XML dan registrasi activities di `AndroidManifest.xml`.
- Jika memodifikasi schema DB lebih jauh, bump `DATABASE_VERSION` dan implementasikan migrasi di `DBHelper.onUpgrade` (hindari DROP TABLE yang menghapus data tanpa migrasi).
- Untuk menambahkan ikon asli: file PNG ada di folder nested `kamuskimia5/kamuskimia5/res/drawable-*` — agen dapat menyalin PNG tersebut ke root `res/drawable-*` jika ingin konsisten icon di launcher.

Checklist status (per 2025-10-03)
- [x] Model & DB helper dibuat
- [x] Layouts dasar dibuat
- [x] CRUD term & reference di-implementasi
- [x] Navigation & UI dasar selesai
- [ ] Testing manual menyeluruh (beberapa langkah masih perlu diverifikasi di device)

Kontak & catatan tambahan
- Jika menemukan error runtime, sertakan Logcat output FATAL EXCEPTION.
- Untuk perubahan besar (migrasi, integrasi SDK eksternal), minta persetujuan pemilik proyek.

---
File ini dibuat otomatis oleh agen yang mengerjakan fitur CRUD dan referensi dinamis.
