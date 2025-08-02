import java.sql.*;
import java.util.*;

class EntityBioskop {
    protected String id;
    protected String nama;

    public EntityBioskop(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public void tampilkan() {
        System.out.println("[" + id + "] " + nama);
    }
}

class Film extends EntityBioskop {
    String genre, sinopsis;
    int durasi;

    public Film(String idFilm, String namaFilm, String genre, String sinopsis, int durasi) {
        super(idFilm, namaFilm);
        this.genre = genre;
        this.sinopsis = sinopsis;
        this.durasi = durasi;
    }

    @Override
    public void tampilkan() {
        System.out.println("[" + id + "] " + nama + " - " + genre + " (" + durasi + " menit)");
    }
}

class Jadwal extends EntityBioskop {
    String tanggal, jamMulai;
    double harga;
    Film film;

    public Jadwal(String idJadwal, String tanggal, String jamMulai, double harga, Film film) {
        super(idJadwal, film.nama);  // id = idJadwal, nama = namaFilm
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.harga = harga;
        this.film = film;
    }

    @Override
    public void tampilkan() {
        System.out.println("[" + id + "] " + nama + " - " + tanggal + " " + jamMulai + " | Rp" + harga);
    }
}

public class BioskopApp {
    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        int pilihan = 0;
        while (pilihan != 13) {
            System.out.println("\nMenu:");
            System.out.println("1. Tambah Film");
            System.out.println("2. Tambah Jadwal");
            System.out.println("3. Lihat Film");
            System.out.println("4. Lihat Jadwal");
            System.out.println("5. Pesan Tiket");
            System.out.println("6. Tambah Kursi");
            System.out.println("7. Edit Film");
            System.out.println("8. Hapus Film");
            System.out.println("9. Hapus Jadwal");
            System.out.println("10. Tambah Ruangan");
            System.out.println("11. Lihat Ruangan");
            System.out.println("12. Hapus Ruangan");
            System.out.println("13. Keluar");
            System.out.print("Pilih: ");
            pilihan = input.nextInt();
            input.nextLine();
            switch (pilihan) {
                case 1 -> tambahFilm();
                case 2 -> tambahJadwal();
                case 3 -> lihatFilm();
                case 4 -> lihatJadwal();
                case 5 -> pesanTiket();
                case 6 -> tambahKursi();
                case 7 -> editFilm();
                case 8 -> hapusFilm();
                case 9 -> hapusJadwal();
                case 10 -> tambahRuangan();
                case 11 -> lihatRuangan();
                case 12 -> hapusRuangan();
                case 13 -> System.out.println("Terima kasih.");
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    static void tambahFilm() {
    System.out.print("Nama Film: ");
    String nama = input.nextLine();
    System.out.print("Genre: ");
    String genre = input.nextLine();
    System.out.print("Sinopsis: ");
    String sinopsis = input.nextLine();
    System.out.print("Durasi (menit): ");
    int durasi = input.nextInt();
    input.nextLine();

    try (Connection conn = KoneksiDB.getConnection()) {
        String sql = "INSERT INTO film (nama_film, genre, sinopsis, durasi) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, nama);
        ps.setString(2, genre);
        ps.setString(3, sinopsis);
        ps.setInt(4, durasi);
        ps.executeUpdate();
        System.out.println("Film berhasil ditambahkan.");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}


    static void lihatFilm() {
        try (Connection conn = KoneksiDB.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM film");
            while (rs.next()) {
                Film film = new Film(
                    rs.getString("id_film"),
                    rs.getString("nama_film"),
                    rs.getString("genre"),
                    rs.getString("sinopsis"),
                    rs.getInt("durasi")
                );
                film.tampilkan();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void tambahJadwal() {
        lihatFilm();
        System.out.print("ID Film: ");
        String idFilm = input.nextLine();

        lihatRuangan();
        System.out.print("Nomor Ruangan: ");
        int ruangan = input.nextInt();
        input.nextLine();
        System.out.print("Tanggal (yyyy-mm-dd): ");
        String tanggal = input.nextLine();
        System.out.print("Jam Mulai (HH:mm): ");
        String jam = input.nextLine();
        System.out.print("Harga: ");
        double harga = input.nextDouble();
        input.nextLine();

        try (Connection conn = KoneksiDB.getConnection()) {
            String sql = "INSERT INTO jadwal (id_film, nomor_ruangan, tanggal, jam_mulai, status, harga) VALUES (?, ?, ?, ?, 'aktif', ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idFilm);
            ps.setInt(2, ruangan);
            ps.setString(3, tanggal);
            ps.setString(4, jam);
            ps.setDouble(5, harga);
            ps.executeUpdate();
            System.out.println("Jadwal berhasil ditambahkan.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void lihatJadwal() {
        try (Connection conn = KoneksiDB.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT j.id_jadwal, f.nama_film, j.tanggal, j.jam_mulai, j.harga FROM jadwal j JOIN film f ON j.id_film = f.id_film WHERE j.status = 'aktif'");
            while (rs.next()) {
                Film film = new Film("0", rs.getString("nama_film"), "", "", 0); // Dummy film
                Jadwal jadwal = new Jadwal(
                    rs.getString("id_jadwal"),
                    rs.getString("tanggal"),
                    rs.getString("jam_mulai"),
                    rs.getDouble("harga"),
                    film
                );
                jadwal.tampilkan();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void pesanTiket() {
        try (Connection conn = KoneksiDB.getConnection()) {
            System.out.println("Daftar Jadwal Film Aktif:");
            Statement stmt = conn.createStatement();
            ResultSet rsJadwal = stmt.executeQuery(
                "SELECT j.id_jadwal, f.nama_film, j.tanggal, j.jam_mulai, j.harga " +
                "FROM jadwal j JOIN film f ON j.id_film = f.id_film WHERE j.status = 'aktif'"
            );

            boolean adaJadwal = false;
            while (rsJadwal.next()) {
                System.out.println("[" + rsJadwal.getString("id_jadwal") + "] " +
                    rsJadwal.getString("nama_film") + " - " +
                    rsJadwal.getString("tanggal") + " " +
                    rsJadwal.getString("jam_mulai") + " | Rp" +
                    rsJadwal.getDouble("harga"));
                adaJadwal = true;
            }

            if (!adaJadwal) {
                System.out.println("Belum ada jadwal film yang tersedia.");
                return;
            }

            System.out.print("Masukkan ID Jadwal: ");
            String idJadwal = input.nextLine();

            PreparedStatement kursiStmt = conn.prepareStatement(
                "SELECT id_kursi, no_kursi FROM detail_ruangan WHERE status = 'tersedia' AND nomor_ruangan IN " +
                "(SELECT nomor_ruangan FROM jadwal WHERE id_jadwal = ?)"
            );
            kursiStmt.setString(1, idJadwal);
            ResultSet rsKursi = kursiStmt.executeQuery();

            System.out.println("Kursi Tersedia:");
            boolean adaKursi = false;
            while (rsKursi.next()) {
                System.out.println("- ID: " + rsKursi.getInt("id_kursi") + ", Kursi: " + rsKursi.getString("no_kursi"));
                adaKursi = true;
            }

            if (!adaKursi) {
                System.out.println("Tidak ada kursi tersedia untuk jadwal ini.");
                return;
            }

            System.out.print("Masukkan ID Kursi yang ingin dipesan: ");
            int idKursi = input.nextInt();
            input.nextLine();

            PreparedStatement ps = conn.prepareStatement("SELECT status FROM detail_ruangan WHERE id_kursi = ?");
            ps.setInt(1, idKursi);
            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getString("status").equalsIgnoreCase("tersedia")) {
                PreparedStatement update = conn.prepareStatement("UPDATE detail_ruangan SET status = 'terisi' WHERE id_kursi = ?");
                update.setInt(1, idKursi);
                update.executeUpdate();

                PreparedStatement insert = conn.prepareStatement("INSERT INTO pesanan (id_jadwal, id_kursi) VALUES (?, ?)");
                insert.setString(1, idJadwal);
                insert.setInt(2, idKursi);
                insert.executeUpdate();

                System.out.println("Pesanan berhasil disimpan.");
            } else {
                System.out.println("Kursi tidak tersedia.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void tambahRuangan() {
    try (Connection conn = KoneksiDB.getConnection()) {
        System.out.print("Masukkan Nomor Ruangan: ");
        int nomorRuangan = input.nextInt();
        input.nextLine(); // buang newline

        System.out.print("Masukkan deskripsi Ruangan: ");
        String deskripsi = input.nextLine();

        String sql = "INSERT INTO ruangan (nomor_ruangan, deskripsi) VALUES (?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, nomorRuangan);
        ps.setString(2, deskripsi);
        ps.executeUpdate();

        System.out.println("Ruangan berhasil ditambahkan.");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}


static void lihatRuangan() {
    try (Connection conn = KoneksiDB.getConnection()) {
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM ruangan ORDER BY nomor_ruangan");

        System.out.println("Daftar Ruangan:");
        boolean ada = false;
        while (rs.next()) {
            System.out.println("[" + rs.getInt("nomor_ruangan") + "]: " + rs.getString("deskripsi"));
            ada = true;
        }

        if (!ada) {
            System.out.println("Belum ada ruangan.");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

static void hapusRuangan() {
    lihatRuangan();
    System.out.print("Masukkan Nomor Ruangan yang ingin dihapus: ");
    int nomorRuangan = input.nextInt();
    input.nextLine();

    try (Connection conn = KoneksiDB.getConnection()) {
        // Cek apakah ruangan ada
        PreparedStatement cek = conn.prepareStatement("SELECT * FROM ruangan WHERE nomor_ruangan = ?");
        cek.setInt(1, nomorRuangan);
        ResultSet rs = cek.executeQuery();

        if (!rs.next()) {
            System.out.println("Ruangan tidak ditemukan.");
            return;
        }

        // Hapus detail kursi yang terkait dulu
        PreparedStatement deleteKursi = conn.prepareStatement("DELETE FROM detail_ruangan WHERE nomor_ruangan = ?");
        deleteKursi.setInt(1, nomorRuangan);
        deleteKursi.executeUpdate();

        // Hapus jadwal yang terkait
        PreparedStatement deleteJadwal = conn.prepareStatement("DELETE FROM jadwal WHERE nomor_ruangan = ?");
        deleteJadwal.setInt(1, nomorRuangan);
        deleteJadwal.executeUpdate();

        // Hapus ruangan
        PreparedStatement deleteRuangan = conn.prepareStatement("DELETE FROM ruangan WHERE nomor_ruangan = ?");
        deleteRuangan.setInt(1, nomorRuangan);
        int affected = deleteRuangan.executeUpdate();

        if (affected > 0) {
            System.out.println("Ruangan berhasil dihapus.");
        } else {
            System.out.println("Ruangan tidak ditemukan.");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}


    static void tambahKursi() {
    try (Connection conn = KoneksiDB.getConnection()) {
        System.out.println("Daftar Nomor Ruangan yang Tersedia:");
        Statement stmt = conn.createStatement();
        // Ganti query ke tabel ruangan
        ResultSet rs = stmt.executeQuery("SELECT nomor_ruangan, deskripsi FROM ruangan ORDER BY nomor_ruangan");

        boolean adaRuangan = false;
        while (rs.next()) {
            System.out.println("[" + rs.getInt("nomor_ruangan") + "]  - " + rs.getString("deskripsi"));
            adaRuangan = true;
        }

        if (!adaRuangan) {
            System.out.println("Belum ada ruangan yang terdaftar di sistem.");
            return;
        }

        System.out.print("Pilih Nomor Ruangan: ");
        int nomorRuangan = input.nextInt();
        input.nextLine();

        System.out.print("Nomor Kursi (misal A1): ");
        String noKursi = input.nextLine();

        String sql = "INSERT INTO detail_ruangan (nomor_ruangan, no_kursi, status) VALUES (?, ?, 'tersedia')";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, nomorRuangan);
        ps.setString(2, noKursi);
        ps.executeUpdate();

        System.out.println("Kursi berhasil ditambahkan ke Ruangan " + nomorRuangan + ".");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}



static void editFilm() {
    lihatFilm();
    System.out.print("Masukkan ID Film yang ingin diedit: ");
    String id = input.nextLine();

    try (Connection conn = KoneksiDB.getConnection()) {
        PreparedStatement ps = conn.prepareStatement("SELECT * FROM film WHERE id_film = ?");
        ps.setString(1, id);
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            System.out.println("Film dengan ID tersebut tidak ditemukan.");
            return;  // keluar dari fungsi, tidak keluar dari program
        }

        System.out.print("Nama Film baru: ");
        String nama = input.nextLine();
        System.out.print("Genre baru: ");
        String genre = input.nextLine();
        System.out.print("Sinopsis baru: ");
        String sinopsis = input.nextLine();
        System.out.print("Durasi baru (menit): ");
        int durasi = input.nextInt();
        input.nextLine();

        PreparedStatement update = conn.prepareStatement(
            "UPDATE film SET nama_film = ?, genre = ?, sinopsis = ?, durasi = ? WHERE id_film = ?"
        );
        update.setString(1, nama);
        update.setString(2, genre);
        update.setString(3, sinopsis);
        update.setInt(4, durasi);
        update.setString(5, id);
        update.executeUpdate();

        System.out.println("Film berhasil diperbarui.");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

static void hapusFilm() {
    lihatFilm();
    System.out.print("Masukkan ID Film yang ingin dihapus: ");
    String id = input.nextLine();

    try (Connection conn = KoneksiDB.getConnection()) {
        // Cek dulu apakah film ada
        PreparedStatement cek = conn.prepareStatement("SELECT * FROM film WHERE id_film = ?");
        cek.setString(1, id);
        ResultSet rs = cek.executeQuery();

        if (!rs.next()) {
            System.out.println("Film dengan ID tersebut tidak ditemukan.");
            return;
        }

        // Hapus jadwal terkait (jika ada)
        PreparedStatement deleteJadwal = conn.prepareStatement("DELETE FROM jadwal WHERE id_film = ?");
        deleteJadwal.setString(1, id);
        deleteJadwal.executeUpdate();

        // Hapus film
        PreparedStatement deleteFilm = conn.prepareStatement("DELETE FROM film WHERE id_film = ?");
        deleteFilm.setString(1, id);
        int affected = deleteFilm.executeUpdate();

        if (affected > 0) {
            System.out.println("Film berhasil dihapus.");
        } else {
            System.out.println("Film tidak ditemukan.");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

static void hapusJadwal() {
    lihatJadwal();
    System.out.print("Masukkan ID Jadwal yang ingin dihapus: ");
    String idJadwal = input.nextLine();

    try (Connection conn = KoneksiDB.getConnection()) {
        // Cek apakah jadwal ada
        PreparedStatement cek = conn.prepareStatement("SELECT * FROM jadwal WHERE id_jadwal = ?");
        cek.setString(1, idJadwal);
        ResultSet rs = cek.executeQuery();

        if (!rs.next()) {
            System.out.println("Jadwal dengan ID tersebut tidak ditemukan.");
            return;
        }

        // Hapus pesanan terkait
        PreparedStatement deletePesanan = conn.prepareStatement("DELETE FROM pesanan WHERE id_jadwal = ?");
        deletePesanan.setString(1, idJadwal);
        deletePesanan.executeUpdate();

        // Hapus jadwal
        PreparedStatement delete = conn.prepareStatement("DELETE FROM jadwal WHERE id_jadwal = ?");
        delete.setString(1, idJadwal);
        int affected = delete.executeUpdate();

        if (affected > 0) {
            System.out.println("Jadwal berhasil dihapus.");
        } else {
            System.out.println("Jadwal tidak ditemukan.");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}



    
}
