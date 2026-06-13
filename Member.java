public class Member {
    private String kodeMember;
    private String nama;
    private int poin;

    public Member(String kodeMember, String nama, int poin) {
        this.kodeMember = kodeMember;
        this.nama = nama;
        this.poin = poin;
    }

    public String getKodeMember() { return kodeMember; }
    public String getNama() { return nama; }
    public int getPoin() { return poin; }

    public void tambahPoin(int poinTambahan) { this.poin += poinTambahan; }
    public void kurangiPoin(int poinDikurangi) { this.poin -= poinDikurangi; }

    public boolean mengandungHurufA() {
        return kodeMember.toUpperCase().contains("A");
    }
}