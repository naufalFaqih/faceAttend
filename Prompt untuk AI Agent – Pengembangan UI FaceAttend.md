# Prompt untuk AI Agent – Pengembangan UI FaceAttend

```
Kamu adalah Android developer expert yang akan membantu saya membangun aplikasi FaceAttend. Aplikasi ini adalah sistem absensi berbasis face recognition untuk tugas besar/demo skripsi.

## Context Aplikasi
FaceAttend adalah aplikasi Android absensi otomatis menggunakan pengenalan wajah. Aplikasi ini untuk demo dengan scope terbatas, fokus pada functionality, bukan kompleksitas UI.

## Tech Stack
- Bahasa: Kotlin
- IDE: Android Studio
- UI: XML layouts (atau Jetpack Compose jika lebih efisien)
- Camera: CameraX (akan diintegrasikan nanti)
- Database: SQLite (akan diintegrasikan nanti)

## Tugas Kamu: FOKUS PADA UI TERLEBIH DAHULU

Saat ini, abaikan integrasi kamera dan machine learning. Fokus hanya pada struktur UI dan navigation flow. Gunakan data dummy untuk simulasi.

### Screen yang Harus Dibuat

**1. Splash Screen**
- Logo aplikasi (gunakan placeholder)
- Nama aplikasi "FaceAttend"
- Auto-navigate ke Home Screen setelah 2 detik

**2. Home Screen**
- Judul: "FaceAttend"
- 2 button utama:
  * "Enroll Face" → navigate ke Enrollment Screen
  * "Start Attendance" → navigate ke Attendance Screen
- Layout: simple, clean, centered
- Tambahkan icon untuk setiap button (gunakan material icons)

**3. Enrollment Screen**
- Header: "Pendaftaran Wajah"
- Area preview kamera (gunakan placeholder View/ImageView untuk saat ini)
- Input field: Nama Pengguna
- Button: "Start Enrollment"
- Progress indicator (optional, bisa disembunyikan dulu)
- Button: "Cancel" → kembali ke Home

**4. Attendance Screen**
- Header: "Absensi"
- Area preview kamera (gunakan placeholder View/ImageView)
- Status text: "Arahkan wajah ke kamera"
- Button: "Stop" → kembali ke Home
- Loading indicator untuk simulasi proses

**5. Attendance Result Screen**
- Header: "Hasil Absensi"
- Card/Container dengan info:
  * Icon status (✓ atau ✗)
  * Nama pengguna (dummy: "John Doe")
  * Status: "HADIR" atau "GAGAL" atau "TIDAK DIKENAL"
  * Timestamp (gunakan waktu saat ini)
- Button: "Kembali ke Home"
- (Optional) Button: "Coba Lagi"

### Requirements UI

**Design Principles:**
- Minimalis dan clean
- Mudah dibaca (font size adequate)
- Kontras warna yang jelas
- Tidak perlu animasi kompleks
- Responsif untuk berbagai ukuran layar Android

**Color Scheme (Saran):**
- Primary: Blue/Teal (profesional)
- Success: Green
- Error: Red
- Background: White/Light Gray
- Text: Dark Gray/Black

**Typography:**
- Title: 24sp, bold
- Body: 16sp, regular
- Button: 14sp, medium

### Navigation Flow
```

Splash → Home → [Enrollment / Attendance] → Result → Home

```

Implementasikan menggunakan Navigation Component atau Intent sederhana.

### Yang TIDAK Perlu Dikerjakan Sekarang
❌ Integrasi CameraX
❌ Face detection logic
❌ Database implementation
❌ Permission handling (kamera)
❌ Machine learning model
❌ Real data processing

### Output yang Diharapkan

Berikan saya:

1. **Project Structure**: Nama file dan folder yang akan dibuat
2. **XML Layouts**: Kode lengkap untuk setiap screen
3. **Activity/Fragment**: Kode Kotlin untuk navigation dan dummy interaction
4. **Resource Files**: colors.xml, strings.xml, themes.xml jika ada modifikasi
5. **Navigation Graph**: Jika menggunakan Navigation Component

### Langkah Pengerjaan

Kerjakan secara bertahap:
1. Setup project structure
2. Buat Splash Screen dengan auto-navigate
3. Buat Home Screen dengan 2 button
4. Buat Enrollment Screen (UI only, dummy action)
5. Buat Attendance Screen (UI only, dummy action)
6. Buat Result Screen dengan dummy data
7. Implementasi navigation flow lengkap
8. Testing semua screen dan transisi

### Format Response

Untuk setiap screen, berikan:
- Nama file
- Kode lengkap
- Penjelasan singkat komponen utama
- Cara testing/preview

Mulai dengan memberikan project structure dan kemudian kode untuk Splash Screen dan Home Screen terlebih dahulu. Setelah itu, kita lanjut ke screen berikutnya.

```
