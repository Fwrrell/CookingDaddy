# CookingDaddy

Aplikasi web berbasis Spring Boot dengan database PostgreSQL 18 yang dijalankan melalui Docker.

## Persiapan

- JDK 25 dan `JAVA_HOME` sudah dikonfigurasi.
- Docker Desktop sudah berjalan dan Docker Compose tersedia.
- Koneksi internet untuk mengunduh image dan dependensi saat pertama kali dijalankan.
- Port `5432` (database) dan `8080` (aplikasi) tersedia.

Jalankan semua perintah dari folder utama proyek.

## 1. Jalankan PostgreSQL

```sh
docker compose up -d
docker compose exec postgres pg_isready -U postgres -d CookingDaddy
```

Jika database belum siap, ulangi perintah `pg_isready` sampai muncul `accepting connections`.

Konfigurasi database sudah sesuai dengan `compose.yml` dan `src/main/resources/application.properties`:

| Pengaturan | Nilai |
| --- | --- |
| Host | `localhost` |
| Port | `5432` |
| Database | `CookingDaddy` |
| Username | `postgres` |
| Password | `postgres` |

## 2. Siapkan tabel dan data awal

Jalankan sekali saat pertama kali menyiapkan database. File `schema.sql` berada di folder utama proyek dan perlu diimpor secara manual.

**Perhatian:** menjalankan ulang skrip ini akan menghapus tabel aplikasi beserta datanya, lalu mengisi ulang data contoh.

```sh
docker compose cp schema.sql postgres:/tmp/schema.sql
docker compose exec postgres psql -v ON_ERROR_STOP=1 -U postgres -d CookingDaddy -f /tmp/schema.sql
```

## 3. Jalankan aplikasi

Windows (PowerShell):

```powershell
.\gradlew.bat bootRun
```

Linux/macOS:

```sh
sh ./gradlew bootRun
```

Setelah aplikasi berjalan, buka [http://localhost:8080/home](http://localhost:8080/home). Buat akun melalui [halaman registrasi](http://localhost:8080/register).

Untuk menjalankan kembali di lain waktu, cukup jalankan `docker compose up -d`, tunggu database siap, lalu jalankan `bootRun`.

## Menghentikan aplikasi

Tekan `Ctrl+C` pada terminal aplikasi, lalu hentikan PostgreSQL:

```sh
docker compose down
```

Data database tetap tersimpan dalam volume Docker.

Jika PostgreSQL gagal berjalan atau koneksi gagal, periksa log dengan `docker compose logs postgres` dan pastikan port `5432` tidak digunakan layanan lain.
