import java.util.List;

public class Pelanggan {
    private String nama;
    private List<ItemPesanan> pesanan;
    private Member member;

    public Pelanggan(String nama, List<ItemPesanan> pesanan, Member member) {
        this.nama = nama;
        this.pesanan = pesanan;
        this.member = member;
    }

    public String getNama() { return nama; }
    public List<ItemPesanan> getPesanan() { return pesanan; }
    public Member getMember() { return member; }
}