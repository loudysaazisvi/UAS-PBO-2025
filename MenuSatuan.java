import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MenuSatuan extends ItemJual {
    private int stok; 
    private Connection conn;

    public MenuSatuan(int id, String nama, double harga, int stok, Connection conn) {
        super(id, nama, harga);
        this.stok = stok;
        this.conn = conn;
    }

    @Override
    public void cetakStruk() {
        System.out.printf("ITEM : %-20s | Rp%,.0f\n", nama.toUpperCase(), harga);
    }

    @Override
    public void kurangiStok() {
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE menu SET stok = stok - 1 WHERE id = ?")) {
            stmt.setInt(1, this.id);
            stmt.executeUpdate();

            this.stok = this.stok - 1;
            System.out.println("-> Stok [" + nama + "] berhasil dikurangi. Sisa: " + this.stok);
        } catch (SQLException e) {
            System.out.println("Error update stok: " + e.getMessage());
        }
    }   
    public int getId() { return id; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }
    public String getNama() { return nama; }
}