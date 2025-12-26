import java.sql.*;
import java.util.*;
import java.util.Date;
import java.text.SimpleDateFormat;

public class ParisFriedChickenApp {
    static final String DB_URL = "jdbc:mysql://localhost:3306/db_parisfc";
    static final String USER = "root";
    static final String PASS = ""; 
    
    static Connection conn;
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);

            // LOGIN ADMIN
            if (loginAdmin()) {
                boolean running = true;
                while (running) {
                    System.out.println("\n");
                    System.out.println("+----------------------------------------------------+");
                    System.out.println("|      DASHBOARD ADMIN - PARIS FRIED CHICKEN         |");
                    System.out.println("+----------------------------------------------------+");
                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy HH:mm");
                    System.out.printf("| Waktu : %-42s |\n", sdf.format(new Date()));
                    System.out.println("| User  : Admin (Loudysa)                            |");
                    System.out.println("+----------------------------------------------------+");
                    System.out.println("| [1] KASIR (Transaksi)    | [4] HAPUS MENU          |");
                    System.out.println("| [2] CEK STOK GUDANG      | [5] TAMBAH MENU BARU    |");
                    System.out.println("| [3] UPDATE STOK          | [6] RIWAYAT TRANSAKSI   |");
                    System.out.println("+----------------------------------------------------+");
                    System.out.println("| [7] LOGOUT / KELUAR                                |");
                    System.out.println("+----------------------------------------------------+");
                    System.out.print(">> Pilih Menu (1-7): ");

                    if (scanner.hasNextInt()) {
                        int menu = scanner.nextInt();
                        scanner.nextLine(); 

                        switch (menu) {
                            case 1: try { modeTransaksi(); } catch (SQLException e) { e.printStackTrace(); } break;
                            case 2: try { showMenu(); } catch (SQLException e) { e.printStackTrace(); } break;
                            case 3: try { updateStok(); } catch (SQLException e) { e.printStackTrace(); } break;
                            case 4: try { deleteMenu(); } catch (SQLException e) { e.printStackTrace(); } break;
                            case 5: try { createMenu(); } catch (SQLException e) { e.printStackTrace(); } break;
                            case 6: try { lihatRiwayat(); } catch (SQLException e) { e.printStackTrace(); } break;
                            case 7: 
                                System.out.println("\n>> Logout berhasil. Sampai jumpa!");
                                running = false; 
                                break;
                            default: System.out.println("\n[!] Pilihan tidak tersedia, coba lagi.");
                        }
                    } else {
                        System.out.println("\n[!] Input harus berupa angka!");
                        scanner.next();
                    }
                }
            } else {
                System.out.println("\n[!] Akses ditolak. Aplikasi ditutup.");
            }
            conn.close();
        } catch (SQLException e) {
            System.err.println("Gagal Koneksi Database: " + e.getMessage());
        }
    }

    // LOGIN 
    static boolean loginAdmin() {
        System.out.println("\n+==========================================+");
        System.out.println("|   SISTEM MANAJEMEN PARIS FRIED CHICKEN   |");
        System.out.println("+==========================================+");
        while (true) {
            System.out.println("Silakan Login Admin.");
            System.out.print("Username : ");
            String user = scanner.nextLine();
            System.out.print("Password : ");
            String pass = scanner.nextLine();

            if (user.equals("Loudysa") && pass.equals("123")) {
                System.out.println("\n>> LOGIN BERHASIL! Selamat Datang, " + user + ".");
                return true; 
            } else {
                System.out.println("\n[!] Login Gagal! Username/Password salah.");
                System.out.print("Coba lagi? (y/n): ");
                if (scanner.nextLine().equalsIgnoreCase("n")) return false; 
                System.out.println("");
            }
        }
    }

    // TRANSAKSI 
    static void modeTransaksi() throws SQLException {
        List<MenuSatuan> listMenu = new ArrayList<>();
        
        System.out.println("\n");
        System.out.println("==========================================");
        System.out.println("           MENU KASIR (PENJUALAN)         ");
        System.out.println("==========================================");

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM menu")) {

            // HEADER TABEL KASIR
            System.out.println("+----+----------------------+-------------+-------+");
            System.out.println("| ID | NAMA MENU            | HARGA       | STOK  |");
            System.out.println("+----+----------------------+-------------+-------+");

            while (rs.next()) {
                MenuSatuan m = new MenuSatuan(
                    rs.getInt("id"), rs.getString("nama_menu"), 
                    rs.getDouble("harga"), rs.getInt("stok"), conn
                );
                listMenu.add(m);
                // FORMAT TABEL
                System.out.printf("| %-2d | %-20s | %,10.0f  | %-5d |\n", 
                    m.getId(), m.getNama(), m.getHarga(), m.getStok());
            }
            System.out.println("+----+----------------------+-------------+-------+");
        }
        System.out.println("| 99 | PAKET KENYANG (Paha Bawah+Nasi+Teh)|");
        System.out.println("+----+------------------------------------+");

        System.out.print("\n>> Masukkan ID Menu (pisahkan koma jika banyak, cth: 1,3): ");
        String input = scanner.nextLine().trim();

        // SKENARIO 1: PAKET HEMAT 
        if (input.equals("99")) {
            MenuPaket paket = new MenuPaket("Paket Kenyang", 17000);
            for (MenuSatuan m : listMenu) {
                if (m.getNama().contains("Paha Bawah") || m.getNama().contains("Nasi") || m.getNama().contains("Teh")) {
                    paket.tambahItem(m);
                }
            }
            System.out.println("\n--- STRUK PEMBELIAN ---");
            paket.cetakStruk();
            System.out.println("-----------------------");
            paket.kurangiStok(); 
            System.out.println("\n>> Transaksi Paket Berhasil!");
            
            catatRiwayat("Paket Kenyang (Bundling)", 17000); 

        // SKENARIO 2: SATUAN / BANYAK ITEM
        } else {
            String[] idArray = input.split(",");
            double total = 0;
            StringBuilder itemNames = new StringBuilder(); 
            boolean foundAny = false;

            System.out.println("\n--- STRUK PEMBELIAN ---");
            for (String idStr : idArray) {
                try {
                    int id = Integer.parseInt(idStr.trim());
                    boolean found = false;
                    for (MenuSatuan m : listMenu) {
                        if (m.getId() == id) {
                            m.cetakStruk();
                            m.kurangiStok();
                            total += m.getHarga();
                            
                            if (itemNames.length() > 0) itemNames.append(", ");
                            itemNames.append(m.getNama());
                            
                            found = true;
                            foundAny = true;
                            break;
                        }
                    }
                    if (!found) System.out.println("[!] ID salah/tidak ditemukan: " + id);
                } catch (NumberFormatException e) {
                    System.out.println("[!] Input salah: " + idStr);
                }
            }
            if(foundAny) {
                System.out.println("-----------------------");
                System.out.printf("TOTAL BAYAR : Rp%,.0f\n", total);
                catatRiwayat(itemNames.toString(), total);
            }
        }
        
        System.out.println("\nTekan ENTER untuk kembali ke menu...");
        scanner.nextLine();
    }

    // RIWAYAT
    static void catatRiwayat(String keterangan, double total) {
        String sql = "INSERT INTO riwayat_transaksi (keterangan, total_bayar) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, keterangan);
            ps.setDouble(2, total);
            ps.executeUpdate();
            System.out.println(">> [Sistem] Riwayat transaksi tersimpan.");
        } catch (SQLException e) {
            System.out.println(">> [Error] Gagal simpan riwayat: " + e.getMessage());
        }
    }

    static void lihatRiwayat() throws SQLException {
        String sql = "SELECT * FROM riwayat_transaksi ORDER BY tanggal DESC"; 
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n");
            System.out.println("+==========================================================================+");
            System.out.println("|                           RIWAYAT PENJUALAN                              |");
            System.out.println("+==========================================================================+");
            System.out.printf("| %-4s | %-16s | %-32s | %-12s |\n", "ID", "TANGGAL", "ITEM TERJUAL", "TOTAL");
            System.out.println("+------+------------------+----------------------------------+-------------+");

            double omzet = 0;
            boolean adaData = false;

            while (rs.next()) {
                adaData = true;
                int id = rs.getInt("id");
                Timestamp tgl = rs.getTimestamp("tanggal");
                String ket = rs.getString("keterangan");
                double total = rs.getDouble("total_bayar");
                omzet += total;

                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm");
                String tglStr = sdf.format(tgl);

                if (ket.length() > 30) ket = ket.substring(0, 27) + "...";

                System.out.printf("| %-4d | %-16s | %-32s | %,11.0f |\n", id, tglStr, ket, total);
            }
            System.out.println("+------+------------------+----------------------------------+-------------+");
            
            if (adaData) {
                System.out.printf("| TOTAL OMZET KESELURUHAN : Rp%,38.0f |\n", omzet);
            } else {
                System.out.println("|                        Belum ada riwayat transaksi.                      |");
            }
            System.out.println("+==========================================================================+");
            
            System.out.println("\nTekan ENTER untuk kembali...");
            scanner.nextLine();
        }
    }

    // READ MENU
    static void showMenu() throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM menu")) {
            
            System.out.println("\n");
            System.out.println("+=============================================================+");
            System.out.println("|                   STOK GUDANG SAAT INI                      |");
            System.out.println("+====+======================+=============+=======+===========+");
            System.out.println("| ID | NAMA MENU            | HARGA       | STOK  | STATUS    |");
            System.out.println("+----+----------------------+-------------+-------+-----------+");
            
            while(rs.next()){
                int stok = rs.getInt("stok");
                String status;
                
                // LOGIKA PERINGATAN
                if (stok == 0) {
                    status = "HABIS!";   
                } else if (stok < 10) {
                    status = "KRITIS!"; 
                } else {
                    status = "AMAN";   
                }

                System.out.printf("| %-2d | %-20s | %,10.0f  | %-5d | %-9s |\n", 
                    rs.getInt("id"), 
                    rs.getString("nama_menu"), 
                    rs.getDouble("harga"), 
                    stok,
                    status);
            }
            System.out.println("+----+----------------------+-------------+-------+-----------+");
        }
    }
    // UPDATE STOK
    static void updateStok() throws SQLException {
        System.out.println("\n--- MENU UPDATE STOK ---");
        showMenu(); 
        
        System.out.print("\n>> Masukkan ID Menu yang akan ditambah: ");
        int id = scanner.nextInt();
        
        int stokLama = 0;
        String namaMenu = "";
        
        try(PreparedStatement psCek = conn.prepareStatement("SELECT nama_menu, stok FROM menu WHERE id=?")){
            psCek.setInt(1, id);
            ResultSet rs = psCek.executeQuery();
            if(rs.next()) {
                stokLama = rs.getInt("stok");
                namaMenu = rs.getString("nama_menu");
            } else { 
                System.out.println("[!] ID tidak ditemukan."); 
                return; 
            }
        }

        System.out.print(">> Masukkan jumlah tambahan stok (+): ");
        int tambah = scanner.nextInt();
        scanner.nextLine(); // clear buffer

        try (PreparedStatement ps = conn.prepareStatement("UPDATE menu SET stok = ? WHERE id = ?")) {
            ps.setInt(1, stokLama + tambah);
            ps.setInt(2, id);
            if(ps.executeUpdate() > 0) {
                System.out.println(">> Berhasil! Stok [" + namaMenu + "] bertambah dari " + stokLama + " menjadi " + (stokLama+tambah));
            }
        }
    }

    // CREATE MENU
    static void createMenu() throws SQLException {
        System.out.println("\n--- TAMBAH MENU BARU ---");
        System.out.print("Nama Menu : ");
        String nama = scanner.nextLine();
        System.out.print("Harga     : ");
        double harga = scanner.nextDouble();
        System.out.print("Stok Awal : ");
        int stok = scanner.nextInt();
        scanner.nextLine();

        String sql = "INSERT INTO menu (nama_menu, harga, stok) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setDouble(2, harga);
            ps.setInt(3, stok);
            if(ps.executeUpdate() > 0) System.out.println(">> Menu baru berhasil disimpan ke database.");
        }
    }

    // DELETE MENU
    static void deleteMenu() throws SQLException {
        System.out.println("\n--- HAPUS MENU ---");
        showMenu();
        System.out.print("\n>> Masukkan ID Menu yang akan dihapus: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        
        // Konfirmasi keamanan
        System.out.print("Apakah anda yakin ingin menghapus ID " + id + "? (y/n): ");
        String confirm = scanner.nextLine();
        
        if(confirm.equalsIgnoreCase("y")) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM menu WHERE id = ?")) {
                ps.setInt(1, id);
                if(ps.executeUpdate() > 0) System.out.println(">> Menu berhasil dihapus.");
                else System.out.println("[!] Gagal hapus. ID tidak ditemukan.");
            }
        } else {
            System.out.println(">> Penghapusan dibatalkan.");
        }
    }
}