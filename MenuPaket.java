import java.util.ArrayList;
import java.util.List;

public class MenuPaket extends ItemJual {
    private List<MenuSatuan> isiPaket = new ArrayList<>();

    public MenuPaket(String nama, double hargaDiskon) {
        super(0, nama, hargaDiskon); // ID 0 karena paket virtual
    }

    public void tambahItem(MenuSatuan item) {
        isiPaket.add(item);
    }

    @Override
    public void cetakStruk() {
        System.out.printf("PAKET: %-20s | Rp%,.0f (Hemat)\n", nama.toUpperCase(), harga);
        System.out.println("   Isi Paket:");
        for(MenuSatuan m : isiPaket) {
            System.out.println("   - " + m.getNama());
        }
    }

    @Override
    public void kurangiStok() {
        System.out.println("Memproses stok paket...");
        for (MenuSatuan item : isiPaket) {
            item.kurangiStok();
        }
    }
}