# SuitTest

Aplikasi Android Kotlin berbasis XML View (`minSdk 21`, `targetSdk 34`) dengan 3 layar untuk tes magang Suitmedia.

## Tampilan UI

![Preview UI SuitTest (First Screen, Second Screen, Third Screen)](docs/screenshots/ui_overview.png)

> *Gambar di atas merupakan preview visual yang dibuat sesuai palet warna, layout XML, font **Poppins**, dan data contoh pada project ini.*

### Penjelasan Desain per Layar
- **First Screen:** Menggunakan latar gradasi teal/slate dengan ikon lingkaran bergaya glassmorphism, judul aplikasi, serta form **Name** dan **Palindrome** di dalam kartu putih membulat. Tombol **Check Palindrome** memakai gaya *outlined* (aksi sekunder), sedangkan tombol **Next** memakai gaya *solid* (aksi utama).
- **Second Screen:** Menampilkan kartu sapaan **WELCOME** beserta nama yang diinput dari Layar 1, area fokus **SELECTED USER** dalam kartu berwarna teal lembut (`#EBF3F5`) yang menampilkan nama user terpilih, serta tombol **Choose a User** di bagian bawah.
- **Third Screen:** Menampilkan daftar user dalam bentuk *floating card* terpisah dengan jarak rapi, avatar bulat ber-ring halus (pada aplikasi Android asli memuat foto `avatar` dari API ReqRes menggunakan Coil), nama lengkap, email, dan ikon panah kanan sebagai penanda item dapat diklik.

## Fitur Utama

### 1. First Screen (`FirstActivity`)
- Input **Name** dan **Palindrome** dengan validasi input kosong.
- Tombol **CHECK** untuk memeriksa apakah teks pada kolom **Palindrome** merupakan palindrome (mengabaikan spasi, tanda baca, dan huruf besar/kecil), lalu menampilkan dialog:
  - `"kasur rusak"` → `isPalindrome`
  - `"step on no pets"` → `isPalindrome`
  - `"put it up"` → `isPalindrome`
  - `"suitmedia"` → `not palindrome`
- Tombol **NEXT** untuk mengirim **Name** ke Layar 2.

### 2. Second Screen (`SecondActivity`)
- Menampilkan sapaan **Welcome** beserta nama yang diinput dari Layar 1.
- Menampilkan label **Selected User Name** yang akan diganti dengan nama user pilihan dari Layar 3 (kembali ke instance `SecondActivity` yang sama, tanpa membuat layar baru).
- Mempertahankan nama user terpilih saat rotasi layar melalui `onSaveInstanceState`.
- Tombol **Choose a User** untuk membuka Layar 3.

### 3. Third Screen (`ThirdActivity`)
- Menampilkan daftar user menggunakan `RecyclerView` (avatar bulat, nama lengkap, dan email).
- Mengambil data dari API ReqRes:
  ```text
  GET https://reqres.in/api/users?page=1&per_page=10
  Header: x-api-key: <REQRES_API_KEY>
  ```
- Field yang dipetakan: `id`, `email`, `first_name`, `last_name`, dan `avatar`.
- Mendukung:
  - **Pull to refresh** (`SwipeRefreshLayout`)
  - **Pagination** saat scroll mendekati akhir daftar (`page` & `per_page`), termasuk otomatis memuat halaman berikutnya jika isi layar belum penuh
  - **Empty state** jika data kosong atau gagal dimuat (dengan pesan tarik ke bawah untuk mencoba lagi)
- Klik salah satu item user akan mengirim `fullName` kembali ke Layar 2 dan mengganti teks **Selected User Name**.

## Teknologi yang Digunakan
- **Bahasa:** Kotlin
- **UI:** XML View + ViewBinding + font **Poppins** (`res/font/poppins.xml`)
- **Arsitektur:** `ViewModel` + `LiveData` (`UserViewModel`)
- **Networking:** Retrofit 2.11.0 + Gson Converter
- **Image Loading:** Coil 2.7.0
- **Komponen UI:** Material Components 1.12.0, RecyclerView 1.3.2, SwipeRefreshLayout 1.1.0

## Struktur Project
```text
app/src/main/
├── assets/
│   └── users.json               # Data contoh offline (fallback jika API key kosong)
├── java/com/example/suittest/
│   ├── Api.kt                   # Model User, UserResponse, dan Retrofit client
│   ├── FirstActivity.kt         # Layar 1 (Input Name & cek Palindrome)
│   ├── SecondActivity.kt        # Layar 2 (Welcome & Selected User Name)
│   ├── ThirdActivity.kt         # Layar 3 (List user, refresh, pagination, empty state)
│   ├── UserAdapter.kt           # ListAdapter RecyclerView untuk item user
│   └── UserViewModel.kt         # State management & pemanggilan API / fallback
└── res/
    ├── drawable/                # Background gradasi, input, ikon
    ├── font/                    # Font Poppins (Regular, Medium, SemiBold, Bold)
    ├── layout/                  # Layout 3 activity, item_user, dan toolbar
    └── values/styles.xml        # Tema AppTheme (Poppins) & style Btn/Input
```

## Konfigurasi API Key (ReqRes)

API key **tidak disimpan di kode** dan **tidak di-commit ke Git** (file `local.properties` sudah ada di `.gitignore`).

1. Login/daftar di https://app.reqres.in.
2. Buka halaman **https://app.reqres.in/api-keys**.
3. Pada bagian **Project API keys**, salin **Public key** (badge hijau `BROWSER-SAFE`, berawalan **`pub_...`**).  
   Jangan menggunakan **Manage key** (`pro_...`) di aplikasi Android karena itu khusus untuk server/admin.
4. Buka atau buat file `local.properties` di root folder project, lalu tambahkan:
   ```properties
   REQRES_API_KEY=pub_xxxxxxxxxxxx
   sdk.dir=/path/ke/Android/sdk
   ```
   > Pastikan hanya nilainya saja (tanpa tanda kutip dan tanpa awalan `x-api-key: `).

5. `app/build.gradle.kts` akan otomatis membaca `REQRES_API_KEY` ke `BuildConfig.API_KEY`.

**Mode Fallback (Tanpa API Key):**  
Jika `REQRES_API_KEY` dikosongkan, aplikasi otomatis memuat 10 user contoh dari `app/src/main/assets/users.json` (1 halaman).

## Cara Menjalankan Project

### Di Android Studio
1. Buka **Android Studio** → **File → Open** → pilih folder `SuitTest`.
2. Jika muncul prompt **Please Select Gradle JVM to Import Project**, pilih **Use JVM 21** (atau atur ke **JDK 17**). Gradle 8.7 tidak kompatibel dengan JVM 25.
3. Klik **Sync Project with Gradle Files** dan tunggu selesai.
4. Pilih emulator atau perangkat Android (minimal **API 21** / Android 5.0), lalu klik **Run (▶)**.

### Melalui Terminal (Build APK Debug)
Pastikan `ANDROID_HOME` atau `sdk.dir` di `local.properties` sudah sesuai, lalu jalankan:
```bash
./gradlew assembleDebug
```
Output APK akan berada di:
```text
app/build/outputs/apk/debug/app-debug.apk
```

## Troubleshooting Singkat
- **`Gagal memuat data: HTTP 403` (`invalid_api_key`)**: Pastikan `REQRES_API_KEY` di `local.properties` adalah **Public key** aktif yang berawalan `pub_...` tanpa spasi atau awalan `x-api-key: `. Setelah diperbarui, lakukan **Sync Gradle → Build → Rebuild Project**.
- **`Gradle 8.7 is incompatible with the Gradle JVM version 25`**: Ubah Gradle JVM ke **JVM 21** atau **JDK 17** melalui *Settings → Build, Execution, Deployment → Build Tools → Gradle*.
