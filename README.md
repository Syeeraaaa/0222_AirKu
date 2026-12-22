## Progress Mingguan

### Minggu 15 (23 Desember 2026)

- **Tema Aplikasi AirKu** (`2cec3a6`, `7e8172c`): Mengganti tema bawaan menjadi `AirKuTheme` di `ui/theme/Theme.kt` dan menambahkan fungsi `skemaWarnaAirKu()` di `ui/theme/Color.kt` yang mengambil seluruh warna dari `res/values/colors.xml` melalui `colorResource()`, sehingga tidak ada warna yang di-hardcode di kode Kotlin.

- **Konfigurasi Gradle & Dependensi** (`7da0473`): Menambahkan dependensi `Retrofit` + `converter-kotlinx-serialization`, `OkHttp` + `logging-interceptor`, `Kotlinx Serialization`, `Navigation Compose`, `Lifecycle ViewModel Compose`, `DataStore Preferences`, dan `Coil` di `libs.versions.toml` dan `app/build.gradle.kts`, plugin `kotlin.serialization`, serta `buildConfigField BASE_URL` (`http://10.0.2.2:3000/`) dengan `buildConfig = true`.

- **Izin Internet & Network Security Config** (`f48dcb2`): Menambahkan izin `INTERNET`, mendaftarkan kelas aplikasi `.AirKuApp`, dan memasang `networkSecurityConfig` di `AndroidManifest.xml` agar aplikasi dapat mengakses backend lokal melalui `http://`.

- **Model Data Autentikasi & Respons API** (`ddf9c87`, `5bca696`, `0d6bd43`, `298628c`): Menambahkan `modeldata/DataLogin.kt` (`DataLogin`, `DataRegister`, `DataRefresh`, `DataLoginResponse`, `DataRefreshResponse`), `modeldata/DataUser.kt`, `modeldata/DataMessage.kt` untuk respons gagal (`message` dan `errors` per field), serta `modeldata/DataResponse.kt` untuk respons sukses generik `{ success, message, data }`. Seluruh model memakai `@Serializable` dan `@SerialName` untuk nama field snake_case dari backend.

### Minggu 12 (3 Desember 2026)

- **Inisialisasi Project Android** (`0fc37f6`): Membuat project Android Studio `0222_AirKu` dengan template Empty Activity (Jetpack Compose), Kotlin DSL, dan package `com.example.a0222_airku`.
