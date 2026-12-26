## Progress Mingguan

### Minggu 15 (21 Desember 2026 - 27 Desember 2026)

- **Tema Aplikasi AirKu** (`2cec3a6`, `7e8172c`): Mengganti tema bawaan menjadi `AirKuTheme` di `ui/theme/Theme.kt` dan menambahkan fungsi `skemaWarnaAirKu()` di `ui/theme/Color.kt` yang mengambil seluruh warna dari `res/values/colors.xml` melalui `colorResource()`, sehingga tidak ada warna yang di-hardcode di kode Kotlin.

- **Konfigurasi Gradle & Dependensi** (`7da0473`, `2b906cd`, `7a259a9`): Menambahkan dependensi `Retrofit` + `converter-kotlinx-serialization`, `OkHttp` + `logging-interceptor`, `Kotlinx Serialization`, `Navigation Compose`, `Lifecycle ViewModel Compose`, `DataStore Preferences`, dan `Coil` di `libs.versions.toml` dan `app/build.gradle.kts`, plugin `kotlin.serialization`, serta library `material-icons-core` untuk ikon menu bawah.

- **Akses Backend Lokal** (`f48dcb2`, `b78d329`): Menambahkan izin `INTERNET` dan mendaftarkan kelas aplikasi `.AirKuApp` di `AndroidManifest.xml`, lalu mengganti network security config dengan `android:usesCleartextTraffic="true"` agar aplikasi dapat mengakses backend lokal melalui `http://`.

- **Resource Teks, Warna & Ukuran** (`b061ad0`, `b63624d`, `ed9cb4f`, `9a1ba4b`, `6637874`): Menambahkan `colors.xml`, `dimens.xml`, dan `strings.xml` berisi seluruh teks (label, judul halaman, menu bawah, pesan validasi berbahasa Indonesia), ukuran (padding, jarak, tombol, kartu, foto, label status, riwayat status), dan warna aplikasi, sehingga tidak ada teks, ukuran, atau warna yang di-hardcode.

- **Tipografi** (`3a54a52`, `8393ccd`): Merapikan `ui/theme/Type.kt` menjadi `Typography()` bawaan Material 3 tanpa ukuran huruf hardcode.

- **Konfigurasi API** (`f585271`, `2a3ef88`, `a7f0a5e`): Memindahkan `BASE_URL` dari Gradle ke `apiservice/ApiConfig.kt`, menambahkan pengaturan `JsonAirKu` (`ignoreUnknownKeys`, `explicitNulls = false`), fungsi `buatService()` untuk membuat Retrofit + OkHttp, serta `urlFoto()` untuk menampilkan foto dari folder `uploads` backend.

- **Model Data Autentikasi & Respons API** (`ddf9c87`, `5bca696`, `0d6bd43`, `298628c`, `b7ff9d7`, `9e25f8d`): Menambahkan `DataLogin.kt` (`DataLogin`, `DataRegister`, `DataRefresh`, `DataLoginResponse`, `DataRefreshResponse`), `DataUser.kt` beserta konstanta `PERAN_ADMIN` dan `STATUS_AKTIF`, `DataMessage.kt` untuk respons gagal (`message` dan `errors` per field), `DataResponse.kt` untuk respons sukses `{ success, message, data }`, serta `Hasil.kt` (`Sukses` / `Gagal`).

- **Endpoint & Repository Autentikasi** (`a26d7d1`, `697891e`, `a12db24`): Menambahkan endpoint `auth/register`, `auth/login`, `auth/refresh`, dan `auth/logout` di `ApiService.kt`, fungsi `panggilApi()` di `repository/PanggilApi.kt` untuk menangani respons sukses, error validasi, dan gagal koneksi, serta fungsi register, login, cek sesi, dan logout di `RepositoryAirKu.kt`.

- **Token & Sesi Login** (`9479da0`, `18736c4`, `094637d`, `3c0bf8c`): Menambahkan `AuthInterceptor` untuk menempelkan access token di setiap request, `SessionManager` untuk menyimpan access token, refresh token, dan data user di DataStore, serta `TokenAuthenticator` yang otomatis meminta access token baru saat backend menjawab 401 dan mengarahkan ke Login bila refresh token tidak valid (REQ-AUT-06).

- **Container & Kelas Aplikasi** (`ceb5fac`, `6b9e94d`): Menambahkan `ContainerApp` (penyedia `SessionManager` dan `RepositoryAirKu`) dan kelas aplikasi `AirKuApp`, serta memperbaiki nama package di `ContainerApp.kt`.

- **Validasi & ViewModel Autentikasi** (`18212d6`, `6f92ba5`, `64375b7`): Menambahkan `PesanError.kt` berisi aturan validasi yang sama dengan backend (wajib isi, format email, no. HP 10–15 digit, password minimal 8 karakter), `SplashViewModel`, `SesiViewModel`, `LoginViewModel`, `RegisterViewModel`, dan `PenyediaViewModel`.

- **Komponen UI & Halaman Autentikasi** (`cbf923a`, `d5cddac`, `88834ad`, `768ed33`): Menambahkan `view/KomponenAirKu.kt` (top app bar, field teks dengan pesan error di bawah field, field password, tombol utama dengan loading, layar memuat, layar gagal), serta `HalamanSplash`, `HalamanLogin`, dan `HalamanRegister`.

- **Destinasi Navigasi** (`0809696`, `83a1a96`, `2ff9995`): Menambahkan destinasi Splash, Login, Register, dan Beranda per peran, `DestinasiMenu.kt` untuk halaman menu bawah Admin dan Pelanggan serta Profil, dan `DestinasiFitur.kt` untuk halaman detail dan form semua fitur beserta argumen `id`.

- **Endpoint & Repository Semua Fitur** (`40d39b2`, `3cf502b`): Menambahkan endpoint dan fungsi repository CRUDS untuk produk, alamat, pelanggan, pesanan, dan langganan, upload foto (`POST /upload`), ubah status pesanan (`PATCH /pesanan/{id}/status`), ubah profil, serta Pesan Sekarang dari langganan.

- **Penyimpanan Foto Lokal** (`5a3d8a5`): Menambahkan `repository/PenyimpananFoto.kt` yang menyalin foto dari galeri atau kamera ke folder aplikasi, membatasi format JPG/PNG dan ukuran maksimal 2 MB, lalu file salinan dipakai untuk pratinjau dan diunggah ke server (REQ-FIL-01 s.d. REQ-FIL-03).

- **Model Data Fitur** (`aab2ee7`, `d5f8625`, `8af36d7`, `6106f3a`, `c547ac4`, `82e9e20`, `22131c0`): Menambahkan `DataPilihan.kt` (nilai jenis produk, status pesanan, frekuensi, hari, dan status langganan sesuai ENUM database), `DataRingkas.kt`, `DataProduk.kt`, `DataAlamat.kt`, `DataPelanggan.kt`, `DataPesanan.kt` (termasuk riwayat status), dan `DataLangganan.kt` (termasuk penanda jatuh tempo).

- **README** (`e40c000`): Menambahkan README dan progress mingguan.

### Minggu 12 (3 Desember 2026)

- **Inisialisasi Project Android** (`0fc37f6`): Membuat project Android Studio `0222_AirKu` dengan template Empty Activity (Jetpack Compose), Kotlin DSL, dan package `com.example.a0222_airku`.
