class Makanan extends Menu {
    public Makanan(String kode, String nama, int harga) {
        super(kode, nama, harga);
    }

    @Override
    public double hitungPajak() {
        if (this.harga > 50) {
            return 0.08;
        } else {
            return 0.11;
        }
    }
}