# Aplikasi Kasir dan Stok Kedai Kopi

Proyek Akhir Praktikum Pemrograman II

> Lengkapi bagian bertanda `[isi ...]` berdasarkan kasus yang disetujui dosen dan informasi kelompok. Jangan memasukkan kredensial asli ke repositori.

## Identitas Kelompok

- Nama aplikasi: Aplikasi Kasir dan Stok Kedai Kopi
- Kelas praktikum: [isi kelas]
- Kasus yang disetujui: Kasir dan stok kedai kopi
- Anggota:
  - Azriel Mulqie Hakim — 243040016
  - Try Noer Arreva — 243040073
  - Vicka Aulia Shafira Nurwina — 243040067
  - Salwa Alya — 243040081

## Teknologi

- Java SE / JDK: JDK 21 (lingkungan pengembangan saat ini memakai Eclipse Temurin 21.0.13+1)
- IDE: Visual Studio Code — [isi versi]
- Laragon: [isi versi]
- MySQL: [isi versi]
- MySQL Connector/J: 26.10.0, tersedia di `Source\lib\mysql-connector-j-26.10.0.jar`

VS Code sudah dikonfigurasi untuk menambahkan Connector/J ke Java classpath melalui `.vscode\settings.json`. Pasang Extension Pack for Java agar proyek Java dapat dikenali dan dijalankan dari VS Code.

## Fitur Wajib

Pastikan implementasi dan bukti uji mencakup semua fitur berikut:

1. Login yang memvalidasi username dan kata sandi ke basis data; kata sandi tidak disimpan sebagai teks biasa. Jelaskan peran pengguna jika ada.
2. Sedikitnya empat proses bisnis yang saling terkait dan berdampak pada data, bukan empat CRUD untuk satu tabel.
3. Basis data relasional dengan sedikitnya empat tabel yang terhubung melalui primary key dan foreign key, termasuk tabel transaksi.
4. Validasi field wajib, format, batas nilai, dan data ganda dengan pesan yang jelas.
5. Pencarian atau filter yang membaca data dari basis data.
6. Laporan berparameter melalui DAO, menampilkan judul, parameter, data, dan total yang relevan, dengan pratinjau dan fasilitas cetak Swing.

## Alur Bisnis Kelompok

Empat proses inti yang ditetapkan kelompok:

1. **Pembelian bahan baku:** catat pembelian dan tambahkan jumlahnya ke stok bahan baku.
2. **Pengelolaan resep menu:** kelola menu, bahan baku yang digunakan, dan takaran setiap bahan.
3. **Penjualan:** catat transaksi, hitung total pembayaran, dan kurangi stok bahan baku berdasarkan resep menu yang terjual.
4. **Stok opname:** bandingkan stok sistem dengan hasil hitung fisik, catat selisih, lalu sesuaikan stok bahan baku.

Fitur tambahan tidak menggantikan empat proses inti. Kelompok juga menyebut pencatatan produksi terpisah untuk mengelola stok produk siap jual. Aturan hubungan produksi dengan resep, penjualan, dan pengurangan stok bahan baku perlu disepakati agar bahan tidak terpotong dua kali.

Contoh fitur tambahan yang dapat dipertimbangkan: retur bahan ke pemasok mengurangi stok dan mengoreksi pembelian; pembatalan penjualan mengembalikan stok bahan hanya jika pesanan belum dibuat; bahan rusak atau kedaluwarsa dicatat sebagai waste dan mengurangi stok aktif. Tetapkan aturan final sebelum implementasi dan pengujian.

## Arsitektur dan Keamanan

- Buat aplikasi desktop Java dengan Java Swing dan navigasi antar-form yang jelas.
- Pisahkan model, GUI, dan akses data. Gunakan interface DAO beserta implementasinya; GUI tidak boleh menjalankan query SQL langsung.
- Gunakan `PreparedStatement` untuk query yang menerima masukan.
- Baca pengaturan basis data dari `config\db.properties`. File yang dikumpulkan hanya `config\db.properties.example`, tanpa kata sandi asli.
- Jalankan akses data yang berpotensi lambat melalui `SwingWorker`; baca dan perbarui komponen GUI pada EDT.
- Terapkan enkapsulasi, pewarisan, abstraksi, interface, dan polimorfisme secara bermakna. Jelaskan lokasi dan perannya dalam laporan.

## Menyiapkan Lingkungan

1. Buka folder proyek ini di VS Code.
2. Jalankan MySQL melalui Laragon.
3. Salin `config\db.properties.example` menjadi `config\db.properties`, lalu isi dengan kredensial lokal. File asli tersebut diabaikan Git.
4. Setelah skema dan data uji dibuat oleh kelompok, impor file SQL dari folder `database` ke MySQL dan siapkan akun dummy untuk pengujian.
5. Lengkapi langkah build dan run di bagian ini setelah kelas utama aplikasi dan skema basis data tersedia.

> Status saat ini: source Java dan file SQL aplikasi belum tersedia di folder proyek. Karena ketentuan tugas membatasi penggunaan AI untuk dokumentasi, kode program dan skema aplikasi harus ditulis sendiri oleh anggota kelompok.

## Pengujian dan Berkas Pengumpulan

Siapkan sedikitnya 12 kasus uji yang mencakup F1–F6, termasuk kondisi normal, masukan salah, batas, dan alur lintas modul. Catat input, hasil yang diharapkan, hasil aktual, status, bukti, versi kode, dan lingkungan uji.

Lengkapi berkas pengumpulan kelompok sesuai ketentuan:

- Laporan desain dan implementasi, termasuk analisis kebutuhan, diagram kelas, ERD, rancangan antarmuka, dan bukti uji.
- Skema serta data uji `.sql` yang dapat diimpor.
- Bukti uji minimal 12 kasus.
- Backlog dan log kontribusi dengan tanggal, anggota, pekerjaan, dan tautan commit.
- Refleksi individu (maksimal satu halaman per anggota).
- Ekspor riwayat Git, presentasi, dan tautan video demo berdurasi 10–20 menit.

Lakukan commit bertahap dengan akun masing-masing anggota; ketentuan proyek meminta minimal 10 commit per anggota. Pesan commit harus menjelaskan perubahan yang dilakukan.

## Catatan Penggunaan AI

Ketentuan proyek memperbolehkan AI untuk dokumentasi, misalnya petunjuk build/run di README, tetapi tidak untuk menulis kode program. Kode, bukti uji, dan tangkapan layar harus merupakan hasil kerja kelompok sendiri.
