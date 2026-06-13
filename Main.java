import java.util.*;

public class Main {
    static Scanner input = new Scanner(System.in);
    static List<Minuman> menuMinuman = new ArrayList<>();
    static List<Makanan> menuMakanan = new ArrayList<>();
    static List<ItemPesanan> daftarPesanan = new ArrayList<>();
    
    static DatabaseMember dbMember = new DatabaseMember();

    public static void main(String[] args) {
        initMenu();
        System.out.println("=== SISTEM PEMESANAN KOHISOP ===");
        
        System.out.print("\nApakah Anda sudah memiliki kode member? (Y/N): ");
        String ans = input.nextLine().trim().toUpperCase();
        Member memberAktif = null;
        
        if (ans.equals("Y")) {
            System.out.print("Masukkan kode member Anda: ");
            String kode = input.nextLine().trim();
            memberAktif = dbMember.cariMember(kode);
            if (memberAktif != null) {
                System.out.println("Member ditemukan! Selamat datang kembali, " + memberAktif.getNama());
            } else {
                System.out.println("Kode tidak ditemukan. Otomatis mendaftarkan sebagai member baru.");
            }
        }
        
        if (memberAktif == null) {
            System.out.print("Masukkan Nama Anda untuk pendaftaran member: ");
            String namaBaru = input.nextLine().trim();
            if (namaBaru.isEmpty()) namaBaru = "Pelanggan Anonim";
            
            String kodeBaru = dbMember.buatKodeMember();
            memberAktif = new Member(kodeBaru, namaBaru, 0);
            dbMember.tambahMember(memberAktif);
            System.out.println("Registrasi Member Sukses! Kode Member Baru Anda: " + kodeBaru);
        }

        ambilPesanan("Minuman", 5, 3, memberAktif);
        ambilPesanan("Makanan", 5, 2, memberAktif);

        if (!daftarPesanan.isEmpty()) {
            tampilkanDetailAwal();
        } else {
            System.out.println("Tidak ada pesanan. Program selesai.");
            return;
        }

        double subtotal = 0;
        double totalPajak = 0;

        for (ItemPesanan ip : daftarPesanan) {
            subtotal += ip.hitungSubtotal();
            totalPajak += ip.hitungPajak();
        }

        double totalSetelahPajak = subtotal + totalPajak;

        System.out.println("\n--- PEMBAYARAN ---");
        System.out.println("Subtotal: Rp " + subtotal);
        System.out.println("Total Pajak: Rp " + totalPajak);
        System.out.println("Total Tagihan Anda: Rp " + totalSetelahPajak);

        MataUang mu = new IDR();
        ChannelPembayaran channel = new Tunai();
        double tagihanAkhir = channel.hitungTotalAkhir(totalSetelahPajak);

        System.out.println("\nPembayaran Tunai berhasil!");

        int poinSebelum = memberAktif.getPoin();
        int poinBaru = (int) (subtotal / 10);
        if (memberAktif.mengandungHurufA()) {
            poinBaru *= 2;
            System.out.println("[BONUS FERDY] Kode Member mengandung 'A', perolehan poin digandakan!");
        }
        memberAktif.tambahPoin(poinBaru);

        cetakKuitansi(mu, poinSebelum, memberAktif, subtotal, totalPajak, tagihanAkhir);
    }

    static void ambilPesanan(String tipe, int limitJenis, int limitQty, Member member) {
        System.out.println("\n=== MENU " + tipe.toUpperCase() + " ===");
        
        if (tipe.equals("Minuman")) {
            Collections.sort(menuMinuman, (m1, m2) -> Integer.compare(m1.getHarga(), m2.getHarga()));
            for (Minuman m : menuMinuman) System.out.println(m.getKode() + " - " + m.getNama() + " (" + m.getHarga() + ")");
        } else {
            Collections.sort(menuMakanan, (m1, m2) -> Integer.compare(m1.getHarga(), m2.getHarga()));
            for (Makanan m : menuMakanan) System.out.println(m.getKode() + " - " + m.getNama() + " (" + m.getHarga() + ")");
        }

        int count = 0;
        while (count < limitJenis) {
            System.out.print("\nMasukkan Kode (0 lanjut / CC batal): ");
            String k = input.nextLine().trim().toUpperCase();
            
            if (k.equals("CC")) { 
                System.out.println("Pesanan dibatalkan. Program berhenti."); 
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
                System.out.println("Error: Kode salah / tidak valid!");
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

    static void cetakKuitansi(MataUang mu, int poinSebelum, Member member, double subtotalGlobal, double pajakGlobal, double totalAkhir) {
        System.out.println("\n=======================================================");
        System.out.println("                  KUITANSI PEMBAYARAN                  ");
        System.out.println("=======================================================");
        System.out.println("Nama Member : " + member.getNama());
        System.out.println("Kode Member : " + member.getKodeMember());

        List<ItemPesanan> listMakanan = new ArrayList<>();
        List<ItemPesanan> listMinuman = new ArrayList<>();

        for (ItemPesanan ip : daftarPesanan) {
            if (ip.getMenu() instanceof Makanan) listMakanan.add(ip);
            if (ip.getMenu() instanceof Minuman) listMinuman.add(ip);
        }

        System.out.println("\n>>> KATEGORI MAKANAN:");
        for (ItemPesanan ip : listMakanan) {
            double sub = ip.hitungSubtotal();
            System.out.printf("- [%s] %-20s (Rp %d)\n", ip.getMenu().getKode(), ip.getMenu().getNama(), ip.getMenu().getHarga());
            System.out.printf("  Qty: %d | Total: Rp %.2f | Pajak: Rp %.2f\n", ip.getQty(), sub, ip.hitungPajak());
        }

        System.out.println("\n>>> KATEGORI MINUMAN:");
        for (ItemPesanan ip : listMinuman) {
            double sub = ip.hitungSubtotal();
            System.out.printf("- [%s] %-20s (Rp %d)\n", ip.getMenu().getKode(), ip.getMenu().getNama(), ip.getMenu().getHarga());
            System.out.printf("  Qty: %d | Total: Rp %.2f | Pajak: Rp %.2f\n", ip.getQty(), sub, ip.hitungPajak());
        }

        System.out.println("-------------------------------------------------------");
        System.out.printf("Total Tagihan Awal Belanja (IDR)       : Rp %.2f\n", subtotalGlobal);
        System.out.printf("Total Pengenaan Pajak (IDR)            : Rp %.2f\n", pajakGlobal);
        System.out.println("-------------------------------------------------------");
        System.out.println("STATUS PEROLEHAN POIN MEMBER:");
        System.out.println(" - Jumlah Poin Sebelum Transaksi       : " + poinSebelum);
        System.out.println(" - Jumlah Poin Setelah Transaksi       : " + member.getPoin());
        System.out.println("-------------------------------------------------------");
        System.out.printf("TOTAL TAGIHAN AKHIR (%s)            : %.2f\n", mu.getKodeMataUang(), totalAkhir);
        System.out.println("=======================================================");
        System.out.println("        Terima kasih dan silakan datang kembali        ");
        System.out.println("=======================================================");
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