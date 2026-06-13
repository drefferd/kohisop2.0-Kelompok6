public class ItemPesanan {
    private Menu menu;
    private int qty;
    private boolean bebasPajak;
    public ItemPesanan(Menu menu, int qty) {
        this.menu = menu;
        this.qty = qty;
        this.bebasPajak = false;
    }

    public Menu getMenu() { return menu; }
    public int getQty() { return qty; }

    public void setBebasPajak(boolean bebasPajak) {
        this.bebasPajak = bebasPajak;
    }

    public double hitungPajak() {
        if (bebasPajak) {
            return 0.0;
        }
        double persen = menu.hitungPajak();
        return menu.getHarga() * persen * qty;
    }

    public double hitungSubtotal() {
        return menu.getHarga() * qty;
    }
}