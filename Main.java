import java.util.*;

public class Main {
    static Scanner input = new Scanner(System.in);
    static List<Minuman> menuMinuman = new ArrayList<>();
    static List<Makanan> menuMakanan = new ArrayList<>();
    static List<ItemPesanan> daftarPesanan = new ArrayList<>();

    static DatabaseMember dbMember = new DatabaseMember();
    static Queue<Pelanggan> antrianPelanggan = new LinkedList<>();
    static PriorityQueue<ItemPesanan> antrianMakanan;
    static Stack<ItemPesanan> antrianMinuman = new Stack<>();

    public static void main(String[] args) {
        initMenu();

        antrianMakanan = new PriorityQueue<>((o1, o2) -> Integer.compare(o2.getMenu().getHarga(), o1.getMenu().getHarga()));

        System.out.println("=== SISTEM PEMESANAN KOHISOP ===");
        
        for (int i = 1; i <= 3; i++) {
            System.out.println("\n=================================");
            System.out.println("MELAYANI PELANGGAN KE-" + i);
            System.out.println("=================================");
            
            System.out.print("Masukkan Nama Pelanggan: ");
            String namaPelanggan = input.nextLine().trim();
            if (namaPelanggan.isEmpty()) namaPelanggan = "Pelanggan " + i;

            Member memberAktif = prosesMembership(namaPelanggan);

            daftarPesanan = new ArrayList<>();

            ambilPesanan("Minuman", 5, 3, memberAktif);
            ambilPesanan("Makanan", 5, 2, memberAktif);

            if (!daftarPesanan.isEmpty()) {
                tampilkanDetailAwal();
            } else {
                System.out.println("Pelanggan tidak memesan apapun. Lanjut ke pelanggan berikutnya.");
                continue;
            }

            double subtotal = 0;
            double totalPajak = 0;

            for (ItemPesanan ip : daftarPesanan) {
                subtotal += ip.getMenu().getHarga() * ip.getQty();
                totalPajak += ip.hitungPajak();
            }

            double totalSetelahPajak = subtotal + totalPajak;

            System.out.println("\n--- PEMBAYARAN ---");
            System.out.println("Subtotal: Rp " + subtotal);
            System.out.println("Total Pajak: Rp " + totalPajak);
            System.out.println("Total Tagihan Anda: Rp " + totalSetelahPajak);

            int poinSebelum = memberAktif.getPoin();
            double potonganPoinIDR = 0;
            int poinDigunakan = 0;

            System.out.println("\nPilih Mata Uang:");
            System.out.println("1. IDR");
            System.out.println("2. USD");
            System.out.println("3. JPY");
            System.out.println("4. MYR");
            System.out.println("5. EUR");
            System.out.print("Masukkan pilihan Anda: ");
            int pilihMU = inputIntAman("");

            MataUang mu;
            if (pilihMU == 2) mu = new USD();
            else if (pilihMU == 3) mu = new JPY();
            else if (pilihMU == 4) mu = new MYR();
            else if (pilihMU == 5) mu = new EUR();
            else mu = new IDR();

            if (mu.getKodeMataUang().equals("IDR") && poinSebelum > 0) {
                System.out.print("Anda memiliki " + poinSebelum + " poin. Gunakan poin sebagai pemotong? (Y/N): ");
                String opsiPoin = input.nextLine().trim().toUpperCase();
                if (opsiPoin.equals("Y")) {
                    double nilaiPoinIDR = poinSebelum * 2.0;
                    if (nilaiPoinIDR >= totalSetelahPajak) {
                        potonganPoinIDR = totalSetelahPajak;
                        poinDigunakan = (int) Math.ceil(totalSetelahPajak / 2.0);
                    } else {
                        potonganPoinIDR = nilaiPoinIDR;
                        poinDigunakan = poinSebelum;
                    }
                    memberAktif.kurangiPoin(poinDigunakan);
                    totalSetelahPajak -= potonganPoinIDR;
                    System.out.println("Poin digunakan! Tagihan berkurang sebesar Rp " + potonganPoinIDR);
                }
            }

            double totalDalamMU = mu.konversiDariIDR(totalSetelahPajak);

            System.out.println("\n--- KONVERSI MATA UANG ---");
            System.out.println("Mata Uang: " + mu.getNamaMataUang());
            System.out.println(mu.getRateInfo());
            System.out.printf("Total dalam %s: %.2f\n", mu.getKodeMataUang(), totalDalamMU);

            System.out.println("\nPilih Channel Pembayaran:");
            System.out.println("1. Tunai");
            System.out.println("2. QRIS (Diskon 5%)");
            System.out.println("3. eMoney (Diskon 7% + Admin Rp 20)");
            System.out.print("Masukkan pilihan Anda (1/2/3): ");
            int pilihan = inputIntAman("");
            ChannelPembayaran channel = null;

            if (pilihan == 1) {
                channel = new Tunai();
            } else if (pilihan == 2) {
                channel = new QRIS();
            } else if (pilihan == 3) {
                channel = new EMoney();
            }

            if (channel != null) {
                double tagihanAkhir = channel.hitungTotalAkhir(totalDalamMU);
                System.out.printf("\nTotal akhir yang harus dibayar dalam %s: %.2f\n", mu.getKodeMataUang(), tagihanAkhir);

                if (pilihan == 2 || pilihan == 3) {
                    boolean lunas = false;
                    while (!lunas) {
                        System.out.print("Masukkan nominal saldo Anda (" + mu.getKodeMataUang() + "): ");
                        double saldo = inputDoubleAman("");
                        
                        if (!channel.cekSaldo(saldo, tagihanAkhir)) {
                            System.out.println("Maaf, saldo anda kurang!");
                        } else {
                            System.out.println("Pembayaran berhasil!");
                            lunas = true;
                        }
                    }
                } else {
                    System.out.println("Pembayaran Tunai berhasil!");
                }

                prosesPoin(subtotal, memberAktif);

                cetakKuitansi(mu, pilihan, totalDalamMU, tagihanAkhir, memberAktif, poinSebelum, potonganPoinIDR);

                Pelanggan p = new Pelanggan(namaPelanggan, daftarPesanan, memberAktif);
                antrianPelanggan.add(p);

                for (ItemPesanan ip : daftarPesanan) {
                    if (ip.getMenu() instanceof Makanan) {
                        antrianMakanan.add(ip);
                    } else if (ip.getMenu() instanceof Minuman) {
                        antrianMinuman.push(ip);
                    }
                }

            } else {
                System.out.println("Pilihan channel pembayaran tidak valid.");
            }
        }

        prosesPesananDapur();
    }

    static Member prosesMembership(String nama) {
        System.out.print("Apakah Anda sudah memiliki kode member? (Y/N): ");
        String ans = input.nextLine().trim().toUpperCase();
        if (ans.equals("Y")) {
            System.out.print("Masukkan kode member Anda: ");
            String kode = input.nextLine().trim();
            Member m = dbMember.cariMember(kode);
            if (m != null) {
                System.out.println("Member ditemukan! Selamat datang kembali, " + m.getNama());
                return m;
            } else {
                System.out.println("Kode tidak ditemukan. Otomatis mendaftarkan member baru.");
            }
        }
        String kodeBaru = dbMember.buatKodeMember();
        Member memberBaru = new Member(kodeBaru, nama, 0);
        dbMember.tambahMember(memberBaru);
        System.out.println("Registrasi Member Sukses! Kode Member Anda: " + kodeBaru);
        return memberBaru;
    }

    static void prosesPoin(double subtotalIDR, Member member) {
        int poinBaru = (int) (subtotalIDR / 10);
        if (member.mengandungHurufA()) {
            poinBaru *= 2;
            System.out.println("[BONUS MEMBER] Kode Member mengandung 'A'. Perolehan poin digandakan!");
        }
        member.tambahPoin(poinBaru);
    }

    static void cetakKuitansi(MataUang mu, int pilihanChannel, double totalSetelahPajakMU, double totalAkhirMU, 
                              Member member, int poinSebelum, double potonganPoinIDR) {
        System.out.println("\n=======================================================");
        System.out.println("                  KUITANSI PEMBAYARAN                  ");
        System.out.println("=======================================================");
        System.out.println("Nama Member   : " + member.getNama());
        System.out.println("Kode Member   : " + member.getKodeMember());

        double subtotalKeseluruhan = 0;

        List<ItemPesanan> listMakanan = new ArrayList<>();
        List<ItemPesanan> listMinuman = new ArrayList<>();

        for (ItemPesanan ip : daftarPesanan) {
            if (ip.getMenu() instanceof Makanan) listMakanan.add(ip);
            if (ip.getMenu() instanceof Minuman) listMinuman.add(ip);
        }

        System.out.println("\n>>> KATEGORI MAKANAN:");
        for (ItemPesanan ip : listMakanan) {
            double sub = ip.getMenu().getHarga() * ip.getQty();
            subtotalKeseluruhan += sub;
            System.out.printf("- [%s] %-20s (Rp %d)\n", ip.getMenu().getKode(), ip.getMenu().getNama(), ip.getMenu().getHarga());
            System.out.printf("   Qty: %d | Total: Rp %.2f | Pajak: Rp %.2f\n", ip.getQty(), sub, ip.hitungPajak());
        }

        double subtotalMinuman = 0;
        double pajakMinuman = 0;

        System.out.println("\n>>> KATEGORI MINUMAN:");
        for (ItemPesanan ip : listMinuman) {
            double sub = ip.getMenu().getHarga() * ip.getQty();
            double pjk = ip.hitungPajak();
            subtotalMinuman += sub;
            pajakMinuman += pjk;
            subtotalKeseluruhan += sub;
            
            System.out.printf("- [%s] %-20s (Rp %d)\n", ip.getMenu().getKode(), ip.getMenu().getNama(), ip.getMenu().getHarga());
            System.out.printf("   Qty: %d | Total: Rp %.2f | Pajak: Rp %.2f\n", ip.getQty(), sub, pjk);
        }

        System.out.println("-------------------------------------------------------");
        System.out.printf("Total Minuman (Tanpa Pajak)           : Rp %.2f\n", subtotalMinuman);
        System.out.printf("Total Minuman (Dengan Pajak)          : Rp %.2f\n", (subtotalMinuman + pajakMinuman));
        if (potonganPoinIDR > 0) {
            System.out.printf("Potongan Poin Member (IDR)            : Rp %.2f\n", potonganPoinIDR);
        }
        System.out.println("-------------------------------------------------------");

        double diskonMU = 0;
        double adminMU = 0;

        if (pilihanChannel == 2) { 
            diskonMU = totalSetelahPajakMU * 0.05;
        } else if (pilihanChannel == 3) { 
            diskonMU = totalSetelahPajakMU * 0.07;
            adminMU = 20; 
        }

        double totalSebelumPajakDiskonAdminMU = mu.konversiDariIDR(subtotalKeseluruhan);
        System.out.printf("Total Tagihan Awal (%s)             : %.2f (Sebelum Pajak & Diskon)\n", mu.getKodeMataUang(), totalSebelumPajakDiskonAdminMU);
        
        System.out.printf("Diskon Pembayaran (%s)              : %.2f\n", mu.getKodeMataUang(), diskonMU);
        if (adminMU > 0) {
            System.out.printf("Biaya Admin (%s)                    : %.2f\n", mu.getKodeMataUang(), adminMU);
        }

        System.out.println("POIN STATUS:");
        System.out.println(" - Poin Sebelum Transaksi           : " + poinSebelum);
        System.out.println(" - Poin Setelah Transaksi           : " + member.getPoin());

        System.out.println("-------------------------------------------------------");
        System.out.printf("TOTAL TAGIHAN AKHIR (%s)            : %.2f\n", mu.getKodeMataUang(), totalAkhirMU);
        System.out.println("=======================================================");
        System.out.println("        Terima kasih dan silakan datang kembali        ");
        System.out.println("=======================================================");
    }

    static void tampilkanDetailAwal() {
        System.out.println("\n--- DETAIL PESANAN ---");
        System.out.printf("%-25s %-5s %-10s\n", "Nama", "Qty", "Harga");
        
        int tempTotal = 0;
        for (ItemPesanan ip : daftarPesanan) {
            int subtotal = ip.getMenu().getHarga() * ip.getQty();
            System.out.printf("%-25s %-5d %-10d\n", 
                ip.getMenu().getNama(), ip.getQty(), subtotal);
            tempTotal += subtotal;
        }
        System.out.printf("Total Sementara (IDR): Rp %d.0\n", tempTotal);
    }

    static void ambilPesanan(String tipe, int limitJenis, int limitQty, Member member) {
        System.out.println("\n=== MENU " + tipe.toUpperCase() + " ===");
        if (tipe.equals("Minuman")) {
            for (Minuman m : menuMinuman) System.out.println(m.getKode() + " - " + m.getNama() + " (" + m.getHarga() + ")");
        } else {
            for (Makanan m : menuMakanan) System.out.println(m.getKode() + " - " + m.getNama() + " (" + m.getHarga() + ")");
        }

        int count = 0;
        while (count < limitJenis) {
            System.out.print("\nMasukkan Kode (0 lanjut / CC batal): ");
            String k = input.nextLine().trim().toUpperCase();
            
            if (k.equals("CC")) { 
                System.out.println("Batal."); 
                System.exit(0); 
            }
            if (k.equals("0")) break;

            Menu dipilih = null;
            if (tipe.equals("Minuman")) {
                for (Minuman m : menuMinuman) if (m.getKode().equals(k)) dipilih = m;
            } else {
                for (Makanan m : menuMakanan) if (m.getKode().equals(k)) dipilih = m;
            }

            if (dipilih != null) {
                int q = inputQty(limitQty);
                if (q > 0) {
                    ItemPesanan ip = new ItemPesanan(dipilih, q);
                    if (member.mengandungHurufA()) {
                        ip.setBebasPajak(true);
                    }
                    daftarPesanan.add(ip);
                    count++;
                    tampilkanDetailAwal();
                }
            } else {
                System.out.println("Kode salah!");
            }
        }
    }

    static int inputQty(int max) {
        while (true) {
            try {
                System.out.print("Jumlah (max " + max + ", S=skip, enter=1): ");
                String in = input.nextLine().trim().toUpperCase();
                
                if (in.equals("CC")) { 
                    System.out.println("Batal."); 
                    System.exit(0); 
                }
                if (in.equals("S") || in.equals("0")) return 0;
                if (in.isEmpty()) return 1;

                int q = Integer.parseInt(in);
                if (q >= 1 && q <= max) return q;
                
                System.out.println("Maksimal " + max + "!");
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka!");
            }
        }
    }

    static void prosesPesananDapur() {
        System.out.println("\n=======================================================");
        System.out.println("            PROSES PENYIAPAN PESANAN TIM DAPUR         ");
        System.out.println("=======================================================");
        
        System.out.println("\n>>> [DAPUR MAKANAN] - Berdasarkan Harga Tertinggi (PriorityQueue):");
        if (antrianMakanan.isEmpty()) {
            System.out.println("Tidak ada pesanan makanan.");
        } else {
            while (!antrianMakanan.isEmpty()) {
                ItemPesanan makananDiproses = antrianMakanan.poll();
                System.out.printf("Memproses Makanan: %-30s | Harga: Rp %d | Qty: %d\n", 
                    makananDiproses.getMenu().getNama(), makananDiproses.getMenu().getHarga(), makananDiproses.getQty());
            }
        }

        System.out.println("\n>>> [DAPUR MINUMAN] - Aturan Last-Ordered-First-Served (Stack):");
        if (antrianMinuman.isEmpty()) {
            System.out.println("Tidak ada pesanan minuman.");
        } else {
            while (!antrianMinuman.isEmpty()) {
                ItemPesanan minumanDiproses = antrianMinuman.pop();
                System.out.printf("Memproses Minuman: %-30s | Harga: Rp %d | Qty: %d\n", 
                    minumanDiproses.getMenu().getNama(), minumanDiproses.getMenu().getHarga(), minumanDiproses.getQty());
            }
        }
        System.out.println("\nSemua antrian dapur untuk 3 pelanggan selesai diproses!");
    }

    static int inputIntAman(String pesan) {
        while (true) {
            try {
                if(!pesan.isEmpty()) System.out.print(pesan);
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Masukkan angka pilihan yang valid!");
            }
        }
    }

    static double inputDoubleAman(String pesan) {
        while (true) {
            try {
                if(!pesan.isEmpty()) System.out.print(pesan);
                return Double.parseDouble(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Masukkan nilai nominal angka/desimal yang valid!");
            }
        }
    }

    static void initMenu() {
        menuMinuman.add(new Minuman("A1", "Caffe Latte", 46));
        menuMinuman.add(new Minuman("A2", "Cappuccino", 46));
        menuMinuman.add(new Minuman("E1", "Caffe Americano", 37));
        menuMinuman.add(new Minuman("E2", "Caffe Mocha", 55));
        menuMinuman.add(new Minuman("E3", "Caramel Macchiato", 59));
        menuMinuman.add(new Minuman("E4", "Asian Dolce Latte", 55));
        menuMinuman.add(new Minuman("E5", "Double Shots Iced Shaken Espresso", 50));
        menuMinuman.add(new Minuman("B1", "Freshly Brewed Coffee", 23));
        menuMinuman.add(new Minuman("B2", "Vanilla Sweet Cream Cold Brew", 50));
        menuMinuman.add(new Minuman("B3", "Cold Brew", 44));
        
        menuMakanan.add(new Makanan("M1", "Petemania Pizza", 112));
        menuMakanan.add(new Makanan("M2", "Mie Rebus Super Mario", 35));
        menuMakanan.add(new Makanan("M3", "Ayam Bakar Goreng Rebus Spesial", 72));
        menuMakanan.add(new Makanan("M4", "Soto Kambing Iga Guling", 124));
        menuMakanan.add(new Makanan("S1", "Singkong Bakar A La Carte", 37));
        menuMakanan.add(new Makanan("S2", "Ubi Cilembu Bakar Arang", 58));
        menuMakanan.add(new Makanan("S3", "Tempe Mendoan", 18));
        menuMakanan.add(new Makanan("S4", "Tahu Bakso Extra Telur", 28));
    }
}