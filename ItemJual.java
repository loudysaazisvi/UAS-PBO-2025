public abstract class ItemJual implements Operasional {
    protected int id;
    protected String nama;
    protected double harga;

    public ItemJual(int id, String nama, double harga) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
    }
}