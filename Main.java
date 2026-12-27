import java.util.Scanner;

/*
 * TUGAS BESAR ALGORITMA PEMROGRAMAN (JAVA - GABREM)
 * Studi Kasus No. 1 : Manajemen Inventaris Toko Elektronik
 * Kompilasi & jalankan: javac Main.java && java Main
 *
 * Aturan yang dipenuhi:
 *  - Data disimpan di class sederhana + array statis (NMAX), tanpa ArrayList/HashMap
 *  - Search & sort ditulis sendiri (tanpa Arrays.sort, indexOf, contains, dll.)
 *  - Tanggal memakai class Tanggal sendiri (tanpa java.time)
 *  - Antarmuka CLI dengan System.out.printf dan warna ANSI
 */

// ======================= CLASS SEDERHANA (pengganti struct) =======================

class Tanggal {
    int hari, bulan, tahun;

    Tanggal(int hari, int bulan, int tahun) {
        this.hari = hari;
        this.bulan = bulan;
        this.tahun = tahun;
    }
}

class Produk {
    String kode, nama, merek, kategori;
    int harga, stok;

    Produk(String kode, String nama, String merek, String kategori, int harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.merek = merek;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
    }
}

class Transaksi {
    String kodeProduk, namaProduk;
    int jumlah, totalHarga;
    Tanggal tanggal;

    Transaksi(String kodeProduk, String namaProduk, int jumlah, int totalHarga, Tanggal tanggal) {
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.jumlah = jumlah;
        this.totalHarga = totalHarga;
        this.tanggal = tanggal;
    }
}

public class Main {

    // ======================= DATA GLOBAL =======================
    static final int NMAX = 100;
    static final int STOK_MENIPIS = 5;

    static Produk[] dataProduk = new Produk[NMAX];
    static int nProduk = 0;

    static Transaksi[] dataTransaksi = new Transaksi[NMAX];
    static int nTransaksi = 0;

    static Scanner sc = new Scanner(System.in);

    // Kode warna ANSI
    static final String RESET = "\u001B[0m";
    static final String MERAH = "\u001B[31m";
    static final String HIJAU = "\u001B[32m";
    static final String KUNING = "\u001B[33m";
    static final String BIRU = "\u001B[36m";

    // ======================= MAIN =======================
    public static void main(String[] args) {
        isiDataDummy();
        tampilSplash();
        int pilihan;
        do {
            tampilMenu();
            pilihan = bacaInt("Pilih menu", 0, 10);
            switch (pilihan) {
                case 1:  tambahProduk(); 
				break;
                case 2:  editProduk(); 
				break;
                case 3:  hapusProduk(); 
				break;
                case 4:  menuCari(); 
				break;
                case 5:  tampilSemuaProduk();
				break;
                case 6:  menuUrutHarga(); 
				break;
                case 7:  menuUrutNamaMerek(); 
				break;
                case 8:  jualProduk(); 
				break;
                case 9:  tampilTransaksi(); 
				break;
                case 10: laporanStok();
				break;
                default: break;
            }
            if (pilihan != 0) {
                tekanEnter();
            }
        } while (pilihan != 0);
        System.out.println(HIJAU + "\nTerima kasih telah menggunakan sistem ini. Sampai jumpa!" + RESET);
    }

    // ======================= DATA DUMMY =======================

    // I.S.: array dataProduk kosong (nProduk = 0)
    // F.S.: dataProduk berisi 10 produk contoh, nProduk = 10
    static void isiDataDummy() {
        tambahDataLangsung("E001", "Laptop Ideapad 3", "Lenovo", "Laptop", 7500000, 12);
        tambahDataLangsung("E002", "Galaxy A15", "Samsung", "Smartphone", 2900000, 25);
        tambahDataLangsung("E003", "Smart TV 43 Inch", "Xiaomi", "Televisi", 4200000, 3);
        tambahDataLangsung("E004", "Headset WH-CH520", "Sony", "Audio", 650000, 0);
        tambahDataLangsung("E005", "Mouse Wireless M331", "Logitech", "Aksesoris", 180000, 50);
    }

    // I.S.: nProduk < NMAX
    // F.S.: satu produk ditambahkan di akhir array, nProduk bertambah 1
    static void tambahDataLangsung(String kode, String nama, String merek, String kategori, int harga, int stok) {
        dataProduk[nProduk] = new Produk(kode, nama, merek, kategori, harga, stok);
        nProduk++;
    }

    // ======================= TAMPILAN =======================

    static void tampilSplash() {
        System.out.println(BIRU);
        System.out.println("        ______________________");
        System.out.println("       |  __________________  |");
        System.out.println("       | |                  | |");
        System.out.println("       | |   INVENTARIS     | |");
        System.out.println("       | |   ELEKTRONIK     | |");
        System.out.println("       | |__________________| |");
        System.out.println("       |______________________|");
        System.out.println(RESET);
        System.out.println("      Tugas Besar Algoritma Pemrograman (Java)");
        System.out.println("      Kelompok : (1.Muhammad Febryan Akbar  )");
        System.out.println();
        tekanEnter();
    }

    // I.S.: sembarang
    // F.S.: menu utama tercetak
    static void tampilMenu() {
        String garis = "+" + ulang('=', 46) + "+";
        System.out.println();
        System.out.println(BIRU + garis);
        System.out.printf("|%-46s|%n", "      SISTEM INVENTARIS TOKO ELEKTRONIK");
        System.out.println(garis + RESET);
        System.out.printf("| %-22s %-21s |%n", "1. Tambah Produk", "6. Urutkan Harga");
        System.out.printf("| %-22s %-21s |%n", "2. Edit Produk", "7. Urutkan Nama/Merek");
        System.out.printf("| %-22s %-21s |%n", "3. Hapus Produk", "8. Jual Produk");
        System.out.printf("| %-22s %-21s |%n", "4. Cari Produk", "9. Riwayat Transaksi");
        System.out.printf("| %-22s %-21s |%n", "5. Tampilkan Produk", "10. Laporan Stok");
        System.out.printf("| %-22s %-21s |%n", "0. Keluar", "");
        System.out.println(BIRU + garis + RESET);
    }

    // Mengembalikan string berisi karakter c sebanyak n kali
    static String ulang(char c, int n) {
        String hasil = "";
        for (int i = 0; i < n; i++) {
            hasil += c;
        }
        return hasil;
    }

    // Memotong teks agar tidak melebihi lebar kolom
    static String potong(String teks, int lebar) {
        if (teks.length() <= lebar) {
            return teks;
        }
        return teks.substring(0, lebar - 2) + "..";
    }

    static void pesanSukses(String pesan) {
        System.out.println(HIJAU + "[BERHASIL] " + pesan + RESET);
    }

    static void pesanError(String pesan) {
        System.out.println(MERAH + "[GAGAL] " + pesan + RESET);
    }

    static void pesanInfo(String pesan) {
        System.out.println(KUNING + "[INFO] " + pesan + RESET);
    }

    static void tekanEnter() {
        System.out.print("Tekan Enter untuk melanjutkan...");
        sc.nextLine();
    }

    static String formatTanggal(Tanggal t) {
        return String.format("%02d-%02d-%04d", t.hari, t.bulan, t.tahun);
    }

    // I.S.: indeks[0..jumlah-1] berisi indeks produk di dataProduk
    // F.S.: tabel produk untuk indeks-indeks tersebut tercetak
    static void tampilkanTabel(int[] indeks, int jumlah) {
        if (jumlah == 0) {
            pesanInfo("Tidak ada data untuk ditampilkan.");
            return;
        }
        String garis = "+" + ulang('-', 6) + "+" + ulang('-', 8) + "+" + ulang('-', 22) + "+"
                + ulang('-', 14) + "+" + ulang('-', 14) + "+" + ulang('-', 14) + "+" + ulang('-', 8) + "+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-6s | %-20s | %-12s | %-12s | %12s | %6s |%n",
                "No", "Kode", "Nama", "Merek", "Kategori", "Harga (Rp)", "Stok");
        System.out.println(garis);
        for (int i = 0; i < jumlah; i++) {
            Produk p = dataProduk[indeks[i]];
            System.out.printf("| %-4d | %-6s | %-20s | %-12s | %-12s | %,12d | %6d |%n",
                    i + 1, p.kode, potong(p.nama, 20), potong(p.merek, 12), potong(p.kategori, 12), p.harga, p.stok);
        }
        System.out.println(garis);
        System.out.println("Total: " + jumlah + " produk");
    }

    // I.S.: dataProduk berisi nProduk data
    // F.S.: seluruh produk tercetak dalam bentuk tabel
    static void tampilSemuaProduk() {
        int[] semua = new int[NMAX];
        for (int i = 0; i < nProduk; i++) {
            semua[i] = i;
        }
        System.out.println("\n=== DAFTAR PRODUK ===");
        tampilkanTabel(semua, nProduk);
    }

    // ======================= INPUT & VALIDASI =======================

    // Mengembalikan true jika s hanya berisi digit (1-9 karakter)
    static boolean isAngka(String s) {
        if (s.length() == 0 || s.length() > 9) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    // Membaca angka bulat dalam rentang [min, max]; mengulang sampai valid
    static int bacaInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + ": ");
            String s = sc.nextLine().trim();
            if (!isAngka(s)) {
                pesanError("Input harus berupa angka bulat tanpa tanda/huruf.");
                continue;
            }
            int nilai = Integer.parseInt(s);
            if (nilai < min || nilai > max) {
                pesanError("Nilai harus antara " + min + " dan " + max + ".");
                continue;
            }
            return nilai;
        }
    }

    // Membaca teks tidak kosong; mengulang sampai valid
    static String bacaString(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String s = sc.nextLine().trim();
            if (s.length() == 0) {
                pesanError("Input tidak boleh kosong.");
                continue;
            }
            return s;
        }
    }

    // Membaca teks; jika dikosongkan, mengembalikan nilai lama
    static String bacaStringOpsional(String prompt, String lama) {
        System.out.print(prompt + " [" + lama + "] (Enter = tetap): ");
        String s = sc.nextLine().trim();
        if (s.length() == 0) {
            return lama;
        }
        return s;
    }

    // Membaca angka; jika dikosongkan, mengembalikan nilai lama
    static int bacaIntOpsional(String prompt, int lama, int min, int max) {
        while (true) {
            System.out.print(prompt + " [" + lama + "] (Enter = tetap): ");
            String s = sc.nextLine().trim();
            if (s.length() == 0) {
                return lama;
            }
            if (!isAngka(s)) {
                pesanError("Input harus berupa angka bulat.");
                continue;
            }
            int nilai = Integer.parseInt(s);
            if (nilai < min || nilai > max) {
                pesanError("Nilai harus antara " + min + " dan " + max + ".");
                continue;
            }
            return nilai;
        }
    }

    static boolean konfirmasi(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String s = sc.nextLine().trim();
            if (s.equalsIgnoreCase("y")) {
                return true;
            }
            if (s.equalsIgnoreCase("n")) {
                return false;
            }
            pesanError("Ketik y atau n.");
        }
    }

    static int hariDalamBulan(int bulan, int tahun) {
        if (bulan == 2) {
            boolean kabisat = (tahun % 4 == 0 && tahun % 100 != 0) || (tahun % 400 == 0);
            return kabisat ? 29 : 28;
        }
        if (bulan == 4 || bulan == 6 || bulan == 9 || bulan == 11) {
            return 30;
        }
        return 31;
    }

    // Membaca tanggal yang valid dan mengembalikannya sebagai objek Tanggal
    static Tanggal bacaTanggal() {
        int tahun = bacaInt("Tahun (2000-2100)", 2000, 2100);
        int bulan = bacaInt("Bulan (1-12)", 1, 12);
        int hari = bacaInt("Hari (1-" + hariDalamBulan(bulan, tahun) + ")", 1, hariDalamBulan(bulan, tahun));
        return new Tanggal(hari, bulan, tahun);
    }

    // ======================= ALGORITMA PENCARIAN (ditulis sendiri) =======================

    // Sequential search berdasarkan kode
    // Mengembalikan indeks produk, atau -1 jika tidak ditemukan
    static int sequentialSearchKode(String kode) {
        for (int i = 0; i < nProduk; i++) {
            if (dataProduk[i].kode.equalsIgnoreCase(kode)) {
                return i;
            }
        }
        return -1;
    }

    // Binary search berdasarkan kode. SYARAT: dataProduk sudah terurut naik menurut kode
    // Mengembalikan indeks produk, atau -1 jika tidak ditemukan
    static int binarySearchKode(String kode) {
        int kiri = 0;
        int kanan = nProduk - 1;
        while (kiri <= kanan) {
            int tengah = (kiri + kanan) / 2;
            int banding = dataProduk[tengah].kode.compareToIgnoreCase(kode);
            if (banding == 0) {
                return tengah;
            } else if (banding < 0) {
                kiri = tengah + 1;
            } else {
                kanan = tengah - 1;
            }
        }
        return -1;
    }

    // Pengganti String.contains(): true jika 'kata' ada di dalam 'teks' (tanpa membedakan huruf)
    static boolean cocokSebagian(String teks, String kata) {
        String t = teks.toLowerCase();
        String k = kata.toLowerCase();
        for (int i = 0; i + k.length() <= t.length(); i++) {
            int j = 0;
            while (j < k.length() && t.charAt(i + j) == k.charAt(j)) {
                j++;
            }
            if (j == k.length()) {
                return true;
            }
        }
        return false;
    }

    // Sequential search sebagian teks. field: 1 = nama, 2 = merek, 3 = kategori
    // F.S.: hasil[] berisi indeks produk yang cocok; mengembalikan jumlah yang cocok
    static int sequentialSearchTeks(int field, String kata, int[] hasil) {
        int jumlah = 0;
        for (int i = 0; i < nProduk; i++) {
            String target;
            if (field == 1) {
                target = dataProduk[i].nama;
            } else if (field == 2) {
                target = dataProduk[i].merek;
            } else {
                target = dataProduk[i].kategori;
            }
            if (cocokSebagian(target, kata)) {
                hasil[jumlah] = i;
                jumlah++;
            }
        }
        return jumlah;
    }

    // ======================= ALGORITMA PENGURUTAN (ditulis sendiri) =======================

    static void tukar(int a, int b) {
        Produk temp = dataProduk[a];
        dataProduk[a] = dataProduk[b];
        dataProduk[b] = temp;
    }

    // Selection sort berdasarkan harga. asc = true menaik, false menurun
    // F.S.: dataProduk terurut menurut harga
    static void selectionSortHarga(boolean asc) {
        for (int i = 0; i < nProduk - 1; i++) {
            int idx = i;
            for (int j = i + 1; j < nProduk; j++) {
                boolean lebihBaik;
                if (asc) {
                    lebihBaik = dataProduk[j].harga < dataProduk[idx].harga;
                } else {
                    lebihBaik = dataProduk[j].harga > dataProduk[idx].harga;
                }
                if (lebihBaik) {
                    idx = j;
                }
            }
            if (idx != i) {
                tukar(i, idx);
            }
        }
    }

    // Selection sort berdasarkan merek. asc = true menaik, false menurun
    static void selectionSortMerek(boolean asc) {
        for (int i = 0; i < nProduk - 1; i++) {
            int idx = i;
            for (int j = i + 1; j < nProduk; j++) {
                int banding = dataProduk[j].merek.compareToIgnoreCase(dataProduk[idx].merek);
                boolean lebihBaik = asc ? banding < 0 : banding > 0;
                if (lebihBaik) {
                    idx = j;
                }
            }
            if (idx != i) {
                tukar(i, idx);
            }
        }
    }

    // Insertion sort berdasarkan nama. asc = true menaik, false menurun
    static void insertionSortNama(boolean asc) {
        for (int i = 1; i < nProduk; i++) {
            Produk temp = dataProduk[i];
            int j = i - 1;
            while (j >= 0) {
                int banding = dataProduk[j].nama.compareToIgnoreCase(temp.nama);
                boolean geser = asc ? banding > 0 : banding < 0;
                if (!geser) {
                    break;
                }
                dataProduk[j + 1] = dataProduk[j];
                j--;
            }
            dataProduk[j + 1] = temp;
        }
    }

    // Insertion sort berdasarkan kode (menaik) -- dipakai sebelum binary search
    static void insertionSortKode() {
        for (int i = 1; i < nProduk; i++) {
            Produk temp = dataProduk[i];
            int j = i - 1;
            while (j >= 0 && dataProduk[j].kode.compareToIgnoreCase(temp.kode) > 0) {
                dataProduk[j + 1] = dataProduk[j];
                j--;
            }
            dataProduk[j + 1] = temp;
        }
    }

    // ======================= FITUR CRUD =======================

    // I.S.: nProduk bisa saja = NMAX
    // F.S.: jika array belum penuh dan input valid, satu produk baru ditambahkan
    static void tambahProduk() {
        System.out.println("\n=== TAMBAH PRODUK ===");
        if (nProduk >= NMAX) {
            pesanError("Kapasitas penuh! Maksimal " + NMAX + " produk.");
            return;
        }
        String kode;
        while (true) {
            kode = bacaString("Kode produk (contoh E011)").toUpperCase();
            if (sequentialSearchKode(kode) != -1) {
                pesanError("Kode " + kode + " sudah dipakai produk lain.");
            } else {
                break;
            }
        }
        String nama = bacaString("Nama produk");
        String merek = bacaString("Merek");
        String kategori = bacaString("Kategori");
        int harga = bacaInt("Harga (Rp)", 1, 999999999);
        int stok = bacaInt("Jumlah stok", 0, 999999);
        tambahDataLangsung(kode, nama, merek, kategori, harga, stok);
        pesanSukses("Produk " + nama + " berhasil ditambahkan.");
    }

    // I.S.: dataProduk berisi nProduk data
    // F.S.: atribut produk dengan kode yang dicari diperbarui (jika ditemukan)
    static void editProduk() {
        System.out.println("\n=== EDIT PRODUK ===");
        String kode = bacaString("Masukkan kode produk yang diedit").toUpperCase();
        int idx = sequentialSearchKode(kode);
        if (idx == -1) {
            pesanError("Data dengan kode " + kode + " tidak ditemukan.");
            return;
        }
        Produk p = dataProduk[idx];
        int[] satu = {idx};
        tampilkanTabel(satu, 1);
        System.out.println("Kosongkan isian (Enter) bila tidak ingin mengubah.");
        p.nama = bacaStringOpsional("Nama", p.nama);
        p.merek = bacaStringOpsional("Merek", p.merek);
        p.kategori = bacaStringOpsional("Kategori", p.kategori);
        p.harga = bacaIntOpsional("Harga", p.harga, 1, 999999999);
        p.stok = bacaIntOpsional("Stok", p.stok, 0, 999999);
        pesanSukses("Data produk " + p.kode + " berhasil diperbarui.");
    }

    // I.S.: dataProduk berisi nProduk data
    // F.S.: produk dihapus dengan menggeser elemen setelahnya; nProduk berkurang 1
    static void hapusProduk() {
        System.out.println("\n=== HAPUS PRODUK ===");
        String kode = bacaString("Masukkan kode produk yang dihapus").toUpperCase();
        int idx = sequentialSearchKode(kode);
        if (idx == -1) {
            pesanError("Data dengan kode " + kode + " tidak ditemukan.");
            return;
        }
        int[] satu = {idx};
        tampilkanTabel(satu, 1);
        if (!konfirmasi("Yakin ingin menghapus produk ini?")) {
            pesanInfo("Penghapusan dibatalkan.");
            return;
        }
        for (int i = idx; i < nProduk - 1; i++) {
            dataProduk[i] = dataProduk[i + 1];
        }
        dataProduk[nProduk - 1] = null;
        nProduk--;
        pesanSukses("Produk " + kode + " berhasil dihapus.");
    }

    // ======================= MENU CARI & URUT =======================

    static void menuCari() {
        System.out.println("\n=== CARI PRODUK ===");
        System.out.println("1. Berdasarkan Nama     (sequential search)");
        System.out.println("2. Berdasarkan Merek    (sequential search)");
        System.out.println("3. Berdasarkan Kategori (sequential search)");
        System.out.println("4. Berdasarkan Kode     (binary search)");
        int pilih = bacaInt("Pilih", 1, 4);
        if (pilih == 4) {
            String kode = bacaString("Masukkan kode produk").toUpperCase();
            insertionSortKode(); // binary search wajib pada data terurut menurut kunci yang sama
            pesanInfo("Data diurutkan menurut kode terlebih dahulu (syarat binary search).");
            int idx = binarySearchKode(kode);
            if (idx == -1) {
                pesanError("Data dengan kode " + kode + " tidak ditemukan.");
            } else {
                int[] satu = {idx};
                tampilkanTabel(satu, 1);
            }
        } else {
            String[] namaField = {"", "nama", "merek", "kategori"};
            String kata = bacaString("Masukkan " + namaField[pilih] + " yang dicari");
            int[] hasil = new int[NMAX];
            int jumlah = sequentialSearchTeks(pilih, kata, hasil);
            if (jumlah == 0) {
                pesanError("Produk dengan " + namaField[pilih] + " \"" + kata + "\" tidak ditemukan.");
            } else {
                pesanSukses("Ditemukan " + jumlah + " produk.");
                tampilkanTabel(hasil, jumlah);
            }
        }
    }

    static void menuUrutHarga() {
        System.out.println("\n=== URUTKAN BERDASARKAN HARGA (Selection Sort) ===");
        System.out.println("1. Termurah ke termahal (menaik)");
        System.out.println("2. Termahal ke termurah (menurun)");
        int pilih = bacaInt("Pilih", 1, 2);
        selectionSortHarga(pilih == 1);
        pesanSukses("Data berhasil diurutkan menurut harga.");
        tampilSemuaProduk();
    }

    static void menuUrutNamaMerek() {
        System.out.println("\n=== URUTKAN BERDASARKAN NAMA / MEREK ===");
        System.out.println("1. Nama  (Insertion Sort)");
        System.out.println("2. Merek (Selection Sort)");
        int kriteria = bacaInt("Pilih kriteria", 1, 2);
        System.out.println("1. A - Z (menaik)");
        System.out.println("2. Z - A (menurun)");
        int arah = bacaInt("Pilih arah", 1, 2);
        if (kriteria == 1) {
            insertionSortNama(arah == 1);
        } else {
            selectionSortMerek(arah == 1);
        }
        pesanSukses("Data berhasil diurutkan.");
        tampilSemuaProduk();
    }

    // ======================= TRANSAKSI & LAPORAN =======================

    // I.S.: dataProduk dan dataTransaksi terdefinisi
    // F.S.: jika stok cukup, stok berkurang dan transaksi dicatat; jika tidak, ditolak
    static void jualProduk() {
        System.out.println("\n=== TRANSAKSI PENJUALAN ===");
        if (nTransaksi >= NMAX) {
            pesanError("Riwayat transaksi penuh! Maksimal " + NMAX + " transaksi.");
            return;
        }
        String kode = bacaString("Masukkan kode produk").toUpperCase();
        int idx = sequentialSearchKode(kode);
        if (idx == -1) {
            pesanError("Data dengan kode " + kode + " tidak ditemukan.");
            return;
        }
        Produk p = dataProduk[idx];
        int[] satu = {idx};
        tampilkanTabel(satu, 1);
        if (p.stok == 0) {
            pesanError("Transaksi ditolak: stok " + p.nama + " habis.");
            return;
        }
        int jumlah = bacaInt("Jumlah dibeli", 1, 999999);
        if (jumlah > p.stok) {
            pesanError("Transaksi ditolak: stok tidak cukup (tersisa " + p.stok + ").");
            return;
        }
        System.out.println("Tanggal transaksi:");
        Tanggal tgl = bacaTanggal();
        int total = jumlah * p.harga;
        p.stok -= jumlah;
        dataTransaksi[nTransaksi] = new Transaksi(p.kode, p.nama, jumlah, total, tgl);
        nTransaksi++;

        String garis = "+" + ulang('-', 40) + "+";
        System.out.println(garis);
        System.out.printf("|%-40s|%n", "              STRUK PENJUALAN");
        System.out.println(garis);
        System.out.printf("| %-12s: %-24s |%n", "Tanggal", formatTanggal(tgl));
        System.out.printf("| %-12s: %-24s |%n", "Produk", potong(p.nama, 24));
        System.out.printf("| %-12s: %-24d |%n", "Jumlah", jumlah);
        System.out.printf("| %-12s: Rp %-21s |%n", "Harga Satuan", String.format("%,d", p.harga));
        System.out.printf("| %-12s: Rp %-21s |%n", "TOTAL", String.format("%,d", total));
        System.out.println(garis);
        pesanSukses("Transaksi berhasil. Sisa stok " + p.nama + ": " + p.stok);
    }

    // I.S.: dataTransaksi berisi nTransaksi data
    // F.S.: riwayat transaksi dan total pendapatan tercetak
    static void tampilTransaksi() {
        System.out.println("\n=== RIWAYAT TRANSAKSI ===");
        if (nTransaksi == 0) {
            pesanInfo("Belum ada transaksi.");
            return;
        }
        String garis = "+" + ulang('-', 6) + "+" + ulang('-', 12) + "+" + ulang('-', 8) + "+"
                + ulang('-', 22) + "+" + ulang('-', 8) + "+" + ulang('-', 16) + "+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-10s | %-6s | %-20s | %6s | %14s |%n",
                "No", "Tanggal", "Kode", "Produk", "Jumlah", "Total (Rp)");
        System.out.println(garis);
        int pendapatan = 0;
        for (int i = 0; i < nTransaksi; i++) {
            Transaksi t = dataTransaksi[i];
            System.out.printf("| %-4d | %-10s | %-6s | %-20s | %6d | %,14d |%n",
                    i + 1, formatTanggal(t.tanggal), t.kodeProduk, potong(t.namaProduk, 20), t.jumlah, t.totalHarga);
            pendapatan += t.totalHarga;
        }
        System.out.println(garis);
        System.out.printf("Total pendapatan: Rp %,d%n", pendapatan);
    }

    // I.S.: dataProduk berisi nProduk data
    // F.S.: laporan stok terkini, nilai inventaris, dan produk terlaris tercetak
    static void laporanStok() {
        System.out.println("\n=== LAPORAN STOK TERKINI ===");
        if (nProduk == 0) {
            pesanInfo("Belum ada produk.");
            return;
        }
        String garis = "+" + ulang('-', 8) + "+" + ulang('-', 22) + "+" + ulang('-', 8) + "+"
                + ulang('-', 16) + "+" + ulang('-', 12) + "+";
        System.out.println(garis);
        System.out.printf("| %-6s | %-20s | %6s | %14s | %-10s |%n",
                "Kode", "Nama", "Stok", "Nilai (Rp)", "Status");
        System.out.println(garis);
        long totalNilai = 0;
        int jumlahMenipis = 0;
        for (int i = 0; i < nProduk; i++) {
            Produk p = dataProduk[i];
            String status;
            String warna;
            if (p.stok == 0) {
                status = "HABIS";
                warna = MERAH;
                jumlahMenipis++;
            } else if (p.stok < STOK_MENIPIS) {
                status = "MENIPIS";
                warna = KUNING;
                jumlahMenipis++;
            } else {
                status = "AMAN";
                warna = HIJAU;
            }
            long nilai = (long) p.harga * p.stok;
            totalNilai += nilai;
            System.out.printf("| %-6s | %-20s | %6d | %,14d | %s |%n",
                    p.kode, potong(p.nama, 20), p.stok, nilai, warna + String.format("%-10s", status) + RESET);
        }
        System.out.println(garis);
        System.out.printf("Total nilai inventaris : Rp %,d%n", totalNilai);
        if (jumlahMenipis > 0) {
            pesanInfo(jumlahMenipis + " produk perlu restock (stok habis / kurang dari " + STOK_MENIPIS + ").");
        }
        tampilProdukTerlaris();
    }

    // I.S.: dataTransaksi berisi nTransaksi data
    // F.S.: produk dengan total penjualan terbanyak tercetak (jika ada transaksi)
    static void tampilProdukTerlaris() {
        if (nTransaksi == 0) {
            return;
        }
        int terbaik = -1;
        int jumlahTerbaik = 0;
        for (int i = 0; i < nProduk; i++) {
            int terjual = 0;
            for (int j = 0; j < nTransaksi; j++) {
                if (dataTransaksi[j].kodeProduk.equalsIgnoreCase(dataProduk[i].kode)) {
                    terjual += dataTransaksi[j].jumlah;
                }
            }
            if (terjual > jumlahTerbaik) {
                jumlahTerbaik = terjual;
                terbaik = i;
            }
        }
        if (terbaik != -1) {
            System.out.println(BIRU + "Produk terlaris : " + dataProduk[terbaik].nama
                    + " (" + jumlahTerbaik + " unit terjual)" + RESET);
        }
    }
}
