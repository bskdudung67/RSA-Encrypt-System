import java.util.Random;
import java.util.Scanner;

/*
    Anggota Kelompok (3):   1. Vinsensius Farrel Kelvin Dwiyanto - 6182501058
                            2. Aditiya Herdiansyah - 6182501061
                            3. Filbert Benedict - 6182501055
                            4. Yohan Wong - 6182501052
                            5. Muhammad Nabil AL-GHIFARI - 6182501014
                        
    MASALAH : Mengenkripsi dan mendeskripsi pesan berupa sebuah kalimat dengan algoritma RSA 
    IDE : Menggunakan algoritma RSA dengan membuat kunci publik dan kunci private dari 2 bilangan prima acak (P dan Q),
          lalu mengenkripsi tiap karakter ASCII dengan rumus dari RSA yaitu (c = m^E mod N) dan mendeskripsi dengan rumus
          dari RSA juga yaitu (m = c^D mod N) 
*/


// Class untuk mencari nilai P dan Q di dalam array nilai P dan Q yang sudah ditentukan.
class PQGenerator {
    private static final Random RANDOM = new Random();
    private static final NilaiPrima[] PQ_POOL = {
    // Nilai P dan Q dipilih dari kumpulan 20 pasangan prima yang telah ditentukan
    // sehingga n = P × Q berada pada rentang 323–9797. Batas bawah menjamin setiap
    // kode karakter ASCII (0–127) lebih kecil dari n, sesuai syarat RSA m < n,
    // sedangkan batas atas menjaga perhitungan tetap efisien.
            new NilaiPrima(17, 19), new NilaiPrima(17, 23), new NilaiPrima(19, 23), new NilaiPrima(23, 29),
            new NilaiPrima(29, 31), new NilaiPrima(31, 37), new NilaiPrima(37, 41), new NilaiPrima(41, 43),
            new NilaiPrima(43, 47), new NilaiPrima(47, 53), new NilaiPrima(53, 59), new NilaiPrima(59, 61),
            new NilaiPrima(61, 67), new NilaiPrima(67, 71), new NilaiPrima(71, 73), new NilaiPrima(73, 79),
            new NilaiPrima(79, 83), new NilaiPrima(83, 89), new NilaiPrima(89, 97), new NilaiPrima(97, 101)
    }; 

    public static NilaiPrima ambilAcak() {
        return PQ_POOL[RANDOM.nextInt(PQ_POOL.length)];
    }
}

// class untuk membuat kunci private dan kunci publik
class KunciRSA { 
    private long N;
    private long E;
    private long D;
    private long totienEuler;

    // construktor 
    public KunciRSA(NilaiPrima prima){
        // mencari nilai N dengan mengalikan bilangan P dengan Q
        this.N = prima.getP() * prima.getQ(); 

        // mencari Totien Euler dengan mengalikan bilangan P - 1 dengan Q - 1
        this.totienEuler = (prima.getP() - 1) * (prima.getQ() - 1);

        // mencari bilangan E terkecil yang relatif prima dengan Totien Euler
        long e = 2;
        while (FPB(e, this.totienEuler) != 1) { // jika FPB(E dengan Totien Euler) tidak sama dengan 1 maka nilai E akan bertambah 1
            e++;
        }

        this.E = e;

        // Mencari D dengan mencoba satu per satu sampai (E * D) mod totienEuler = 1
        long d = 1;
        while ((this.E * d) % this.totienEuler != 1) {
            d++;
        }

        this.D = d;
    }
    
    // method untuk mencari FPB, mengembalikan nilai a 
    private static long FPB(long a, long b){
        while (b != 0) {
            long sisa = a % b;
            a = b;
            b = sisa;
        }
        return a;
    }

    public long getN(){ // getter nilai N
        return this.N;
    }

    public long getD(){ // getter nilai D
        return this.D;
    }

    public long getE(){ // getter nilai E
        return this.E;
    }

    public long getTotienEuler(){
        return this.totienEuler;
    }

    // Method getter untuk mendapatkan kunci private.
    public KunciPrivate getKunciPrivate(){
        return new KunciPrivate(this.N, this.D);
    }

    // Method getter untuk mendapatkan kunci publik
    public KunciPublic getKunciPublic(){
        return new KunciPublic(this.N, this.E);
    }
}

// Kunci private (N, D): dirahasiakan, dipakai penerima untuk mendekripsi.
class KunciPrivate {
    private long N;
    private long D;

    public KunciPrivate(long N, long D){
        this.N = N;
        this.D = D;
    }

    public long getN(){
        return this.N;
    }
    
    public long getD(){
        return this.D;
    }
}

// Kunci publik (N, E): boleh disebarkan, dipakai pengirim untuk mengenkripsi.
class KunciPublic {
    private long N;
    private long E;

    public KunciPublic(long N, long E){
        this.N = N;
        this.E = E;
    }

    public long getN(){
        return this.N;
    }
    
    public long getE(){
        return this.E;
    }
}
// Class menyimpan pasangan Nilai Prima yaitu P dan Q untuk enkripsi dan dekripsi RSA.
class NilaiPrima {
    // Asumsi bahwa batas enkripsi dan deskripsi untuk program ini hanya untuk character ASCII saja. Sehingga tidak ada pengecekan nilai prima yang melebihi n > 255.
    private long P;
    private long Q;
     
    public NilaiPrima(long P, long Q){
        if (!isPrime(P) || !isPrime(Q)) {
            throw new IllegalArgumentException("P dan Q harus bilangan prima: " + P + ", " + Q);
        }
        if (P == Q){ // Untuk kebenaran dari nilai totien euler dimana nilai P dan Q tidak boleh sama
            throw new IllegalArgumentException("P dan Q tidak boleh sama: " + P);
        }
        
        this.P = P;
        this.Q = Q;
    }

    // Uji keprimaan dengan pembagian percobaan sampai akar n.
    public static boolean isPrime(long n) {
        if (n < 2)
            return false;
        for (long i = 2; i * i <= n; i++) {
            if (n % i == 0)
                return false;
        }
        return true;
    }
    
    public long getP(){ 
        return this.P;
    }

    public long getQ(){
        return this.Q;
    }
}

class EnkripsiRSA {
    private KunciPublic kuncipublic;
    private String katainput; // kata-kata yang ingin di enkripsi dengan RSA dalam bentuk String.
    private String hasilinput; // hasil kata yang sudah menjadi angka dalam bentuk ciphertext String.

    public EnkripsiRSA(KunciPublic kunciPublic){
        this.kuncipublic = kunciPublic;
    }

    // Mengenkripsi pesan per karakter: c = m^E mod N.
    // Setiap c ditulis sebagai blok angka dengan lebar tetap (diberi nol di depan),
    // dan lebarnya mengikuti jumlah digit (N - 1), yaitu nilai c terbesar yang mungkin.
    public String enkripsi(String katainput){
        this.katainput = katainput;
        int lebarblok = String.valueOf(kuncipublic.getN() - 1).length(); // untuk mencari ukuran blok yang dibutuhkan dengan melihat nilai mod n, dimana ukuran blok ditentukan dengan panjang digit dari nilai N
        
        StringBuilder hasil = new StringBuilder();
        for (char karakter : katainput.toCharArray()) { // Mengubah katainput menjadi array yang berisi masing-masing karakter katainput secara terpisah
            long m = karakter; // Otomatis mengubah menjadi Nilai ASCII dari karakter plaintext
            long c = hitungPangkat(m, kuncipublic.getE());
            hasil.append(String.format("%0" + lebarblok + "d", c)); // %0 + lebar blok + d untuk menambahkan leading zero di depan sesuai ukuran maksimal panjang lebar blok, jika nilai d masih kurang dari lebar blok.
        }

        this.hasilinput = hasil.toString();
        return this.hasilinput;
    }

    // Method divide and conquer untuk menghitung pangkat dengan cara menghitung secara terpisah-pisah lalu diambil sisa modulonya.
    private long hitungPangkat(long basis, long pangkat){
        if (pangkat == 0){
            return 1;
        }
        else {
            long Setengah = hitungPangkat(basis, pangkat / 2);

            long Hasil = (Setengah * Setengah) % kuncipublic.getN(); 

            // Jika ternyata sekarang pangkat adalah ganjil, maka ada pangkat yang hilang karena pembagian floor
            if (pangkat % 2 == 1){
                Hasil = (Hasil * basis) % kuncipublic.getN();
            }

            return Hasil;
        }
    }
}

class DekripsiRSA {
    private KunciPrivate kunciPrivate;
    private String katainput;
    private String hasilinput;

    public DekripsiRSA(KunciPrivate kunciPrivate){
        this.kunciPrivate = kunciPrivate;
    }

    private long hitungPangkat(long basis, long pangkat){
        if (pangkat == 0){
            return 1;
        }
        else {
            long Setengah = hitungPangkat(basis, pangkat / 2);

            long Hasil = (Setengah * Setengah) % kunciPrivate.getN(); 

            // Jika ternyata sekarang pangkat adalah ganjil, maka ada pangkat yang hilang karena pembagian floor
            if (pangkat % 2 == 1){
                Hasil = (Hasil * basis) % kunciPrivate.getN();
            }

            return Hasil;
        }
    }

    public String dekripsi(String katainput) {
        this.katainput = katainput;
        int lebarblok = String.valueOf(kunciPrivate.getN() - 1).length(); // lebar blok harus sama dengan saat enkripsi, dihitung dari N yang sama

        // Panjang ciphertext harus kelipatan lebar blok, jika tidak berarti ciphertext rusak atau kuncinya salah
        if (katainput.length() % lebarblok != 0) {
            throw new IllegalArgumentException("Panjang ciphertext (" + katainput.length() + ") bukan kelipatan lebar blok (" + lebarblok + ")");
        }

        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < katainput.length(); i += lebarblok) { // Memotong ciphertext setiap lebarblok digit
            String blok = katainput.substring(i, i + lebarblok); // contoh: "021"
            long c = Long.parseLong(blok); // "021" menjadi 21, nol di depan otomatis hilang
            long m = hitungPangkat(c, kunciPrivate.getD()); // m = c^D mod N
            hasil.append((char) m); // mengubah kode ASCII kembali menjadi karakter
        }

        this.hasilinput = hasil.toString();
        return this.hasilinput;
    }
}

public class RSASTRUKTURDISKRET {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean berjalan = true;

        while (berjalan) {
            System.out.println();
            System.out.println("========== PROGRAM RSA ==========");
            System.out.println("1. Pembuatan kunci publik dan kunci private");
            System.out.println("2. Enkripsi pesan dengan kunci publik");
            System.out.println("3. Dekripsi pesan dengan kunci private");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");
            String pilihan = sc.nextLine().trim();

            if (pilihan.equals("1")) {
                NilaiPrima prima = PQGenerator.ambilAcak();
                KunciRSA kunci = new KunciRSA(prima);

                System.out.println("\n--- Pembuatan Kunci ---");
                System.out.println("P            = " + prima.getP());
                System.out.println("Q            = " + prima.getQ());
                System.out.println("N = P x Q    = " + kunci.getN());
                System.out.println("Totien Euler = " + kunci.getTotienEuler());
                System.out.println("E            = " + kunci.getE());
                System.out.println("D            = " + kunci.getD());
                System.out.println("Kunci publik  (N, E) = (" + kunci.getN() + ", " + kunci.getE() + ")");
                System.out.println("Kunci private (N, D) = (" + kunci.getN() + ", " + kunci.getD() + ")");
                System.out.println("Simpan kedua kunci ini. Kunci publik dipakai di menu 2, kunci private di menu 3.");
                berjalan = false;

            } else if (pilihan.equals("2")) {
                System.out.println("\n--- Enkripsi Pesan ---");
                System.out.println("Masukkan kunci publik (N, E):");
                long n = bacaLong(sc, "N = ");
                long e = bacaLong(sc, "E = ");
                if (n <= 127) {
                    System.out.println("N harus lebih besar dari 127 agar semua karakter ASCII bisa dienkripsi.");
                    continue; // kembali ke menu
                }
                KunciPublic kunciPublic = new KunciPublic(n, e);

                System.out.print("Masukkan pesan (plaintext): ");
                String pesan = sc.nextLine();

                EnkripsiRSA enkripsi = new EnkripsiRSA(kunciPublic);
                System.out.println("Ciphertext: " + enkripsi.enkripsi(pesan));
                berjalan = false;

            } else if (pilihan.equals("3")) {
                System.out.println("\n--- Dekripsi Pesan ---");
                System.out.println("Masukkan kunci private (N, D):");
                long n = bacaLong(sc, "N = ");
                long d = bacaLong(sc, "D = ");
                if (n <= 127) {
                    System.out.println("N harus lebih besar dari 127.");
                    continue;
                }
                KunciPrivate kunciPrivate = new KunciPrivate(n, d);

                System.out.print("Masukkan ciphertext: ");
                String ciphertext = sc.nextLine().trim();
                berjalan = false;

                try {
                    DekripsiRSA dekripsi = new DekripsiRSA(kunciPrivate);
                    System.out.println("Plaintext: " + dekripsi.dekripsi(ciphertext));
                } catch (IllegalArgumentException ex) { // termasuk NumberFormatException jika ciphertext bukan angka
                    System.out.println("Dekripsi gagal: " + ex.getMessage());
                }

            } else if (pilihan.equals("0")) {
                berjalan = false;
                System.out.println("Program selesai.");

            } else {
                System.out.println("Pilihan tidak valid, masukkan angka 0 sampai 3.");
            }

        }

        sc.close();
    }

    // Membaca angka dari input, mengulang sampai input yang dimasukkan valid.
    private static long bacaLong(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Long.parseLong(sc.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Input harus berupa angka bulat.");
            }
        }
    }
}