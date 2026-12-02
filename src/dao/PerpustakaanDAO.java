package dao;

import config.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.ComboItem;
import util.PasswordUtil;
import util.Session;

public class PerpustakaanDAO {

    public boolean login(String username, String password) throws SQLException {
        String sql = "SELECT id_petugas, nama, username FROM petugas WHERE username = ? AND password_hash = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Session.idPetugas = rs.getInt("id_petugas");
                    Session.namaPetugas = rs.getString("nama");
                    Session.username = rs.getString("username");
                    return true;
                }
            }
        }
        return false;
    }

    public int[] getStatistikDashboard() throws SQLException {
        int[] stat = new int[4];
        try (Connection c = DatabaseConnection.getConnection(); Statement st = c.createStatement()) {
            ResultSet r1 = st.executeQuery("SELECT COUNT(*) FROM buku");
            if (r1.next()) stat[0] = r1.getInt(1);
            ResultSet r2 = st.executeQuery("SELECT COUNT(*) FROM anggota WHERE status='Aktif'");
            if (r2.next()) stat[1] = r2.getInt(1);
            ResultSet r3 = st.executeQuery("SELECT COUNT(*) FROM detail_peminjaman WHERE tgl_kembali IS NULL");
            if (r3.next()) stat[2] = r3.getInt(1);
            ResultSet r4 = st.executeQuery("SELECT COUNT(*) FROM peminjaman WHERE status='Dipinjam' AND tgl_jatuh_tempo < CURDATE()");
            if (r4.next()) stat[3] = r4.getInt(1);
        }
        return stat;
    }

    public List<ComboItem> getKategoriList() throws SQLException {
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT id_kategori, nama_kategori FROM kategori ORDER BY nama_kategori")) {
            while (rs.next()) list.add(new ComboItem(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }

    public void loadKategori(DefaultTableModel m) throws SQLException {
        m.setRowCount(0);
        try (Connection c = DatabaseConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT * FROM kategori ORDER BY id_kategori")) {
            while (rs.next()) m.addRow(new Object[]{rs.getInt(1), rs.getString(2)});
        }
    }

    public void simpanKategori(String nama) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO kategori (nama_kategori) VALUES (?)")) {
            ps.setString(1, nama);
            ps.executeUpdate();
        }
    }

    public void hapusKategori(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM kategori WHERE id_kategori=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void loadBuku(DefaultTableModel m, String keyword) throws SQLException {
        m.setRowCount(0);
        String sql = "SELECT b.id_buku, b.isbn, b.judul, b.pengarang, b.penerbit, b.tahun, b.stok, k.nama_kategori " +
                     "FROM buku b JOIN kategori k ON b.id_kategori = k.id_kategori " +
                     "WHERE b.judul LIKE ? OR b.pengarang LIKE ? OR b.isbn LIKE ? ORDER BY b.id_buku DESC";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            ps.setString(1, key); ps.setString(2, key); ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getInt(6), rs.getInt(7), rs.getString(8)});
                }
            }
        }
    }

    public void simpanBuku(String isbn, String judul, String pengarang, String penerbit, int tahun, int stok, int idKat) throws SQLException {
        String sql = "INSERT INTO buku (isbn, judul, pengarang, penerbit, tahun, stok, id_kategori) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, isbn); ps.setString(2, judul); ps.setString(3, pengarang);
            ps.setString(4, penerbit); ps.setInt(5, tahun); ps.setInt(6, stok); ps.setInt(7, idKat);
            ps.executeUpdate();
        }
    }

    public void ubahBuku(int id, String isbn, String judul, String pengarang, String penerbit, int tahun, int stok, int idKat) throws SQLException {
        String sql = "UPDATE buku SET isbn=?, judul=?, pengarang=?, penerbit=?, tahun=?, stok=?, id_kategori=? WHERE id_buku=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, isbn); ps.setString(2, judul); ps.setString(3, pengarang);
            ps.setString(4, penerbit); ps.setInt(5, tahun); ps.setInt(6, stok); ps.setInt(7, idKat); ps.setInt(8, id);
            ps.executeUpdate();
        }
    }

    public void hapusBuku(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM buku WHERE id_buku=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

        public String generateNoAnggota() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT MAX(id_anggota) FROM anggota")) {
            int next = (rs.next() ? rs.getInt(1) : 0) + 1;
            return String.format("AGT-%04d", next);
        }
    }

    public void loadAnggota(DefaultTableModel m, String keyword) throws SQLException {
        m.setRowCount(0);
        String sql = "SELECT * FROM anggota WHERE nama LIKE ? OR no_anggota LIKE ? ORDER BY id_anggota DESC";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            ps.setString(1, key); ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.addRow(new Object[]{rs.getInt("id_anggota"), rs.getString("no_anggota"), rs.getString("nama"),
                            rs.getString("jenis_kelamin"), rs.getString("alamat"), rs.getString("no_hp"),
                            rs.getString("status"), rs.getDate("tgl_daftar")});
                }
            }
        }
    }

    public void simpanAnggota(String noAgt, String nama, String jk, String alamat, String hp, String status) throws SQLException {
        String sql = "INSERT INTO anggota (no_anggota, nama, jenis_kelamin, alamat, no_hp, status, tgl_daftar) VALUES (?,?,?,?,?,?,CURDATE())";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noAgt); ps.setString(2, nama); ps.setString(3, jk);
            ps.setString(4, alamat); ps.setString(5, hp); ps.setString(6, status);
            ps.executeUpdate();
        }
    }

    public void ubahAnggota(int id, String nama, String jk, String alamat, String hp, String status) throws SQLException {
        String sql = "UPDATE anggota SET nama=?, jenis_kelamin=?, alamat=?, no_hp=?, status=? WHERE id_anggota=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama); ps.setString(2, jk); ps.setString(3, alamat);
            ps.setString(4, hp); ps.setString(5, status); ps.setInt(6, id);
            ps.executeUpdate();
        }
    }

    public void hapusAnggota(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id_anggota=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public String generateNoTransaksi() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT MAX(id_pinjam) FROM peminjaman")) {
            int next = (rs.next() ? rs.getInt(1) : 0) + 1;
            return String.format("PJM031-%04d", next);
        }
    }

    public List<ComboItem> getAnggotaAktifList() throws SQLException {
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT id_anggota, no_anggota, nama, status FROM anggota ORDER BY no_anggota")) {
            while (rs.next()) list.add(new ComboItem(rs.getInt(1), rs.getString(2) + " - " + rs.getString(3) + " [" + rs.getString(4) + "]"));
        }
        return list;
    }

    public List<ComboItem> getBukuTersediaList() throws SQLException {
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT id_buku, isbn, judul, stok FROM buku ORDER BY judul")) {
            while (rs.next()) list.add(new ComboItem(rs.getInt(1), rs.getString(2) + " | " + rs.getString(3) + " (Stok: " + rs.getInt(4) + ")"));
        }
        return list;
    }

    public void prosesPeminjaman(String noTrx, int idAnggota, List<Integer> listIdBuku) throws Exception {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                PreparedStatement psAgt = c.prepareStatement("SELECT status FROM anggota WHERE id_anggota=?");
                psAgt.setInt(1, idAnggota);
                ResultSet rAgt = psAgt.executeQuery();
                if (!rAgt.next() || !"Aktif".equalsIgnoreCase(rAgt.getString(1))) {
                    throw new Exception("Aturan P-08: Anggota berstatus Nonaktif tidak boleh meminjam buku!");
                }

                PreparedStatement psTelat = c.prepareStatement("SELECT COUNT(*) FROM peminjaman WHERE id_anggota=? AND status='Dipinjam' AND tgl_jatuh_tempo < CURDATE()");
                psTelat.setInt(1, idAnggota);
                ResultSet rTelat = psTelat.executeQuery();
                if (rTelat.next() && rTelat.getInt(1) > 0) {
                    throw new Exception("Aturan P-08: Anggota masih memiliki pinjaman terlambat yang belum dikembalikan!");
                }

                PreparedStatement psAktif = c.prepareStatement("SELECT COUNT(*) FROM detail_peminjaman dp JOIN peminjaman p ON dp.id_pinjam=p.id_pinjam WHERE p.id_anggota=? AND dp.tgl_kembali IS NULL");
                psAktif.setInt(1, idAnggota);
                ResultSet rAktif = psAktif.executeQuery();
                int sedangDipinjam = rAktif.next() ? rAktif.getInt(1) : 0;
                if (sedangDipinjam + listIdBuku.size() > 3) {
                    throw new Exception("Aturan P-08: Maksimal 3 buku per anggota! Saat ini anggota sudah meminjam " + sedangDipinjam + " buku.");
                }

                PreparedStatement psHdr = c.prepareStatement("INSERT INTO peminjaman (no_transaksi, id_anggota, id_petugas, tgl_pinjam, tgl_jatuh_tempo, status) VALUES (?,?,?,CURDATE(),DATE_ADD(CURDATE(), INTERVAL 7 DAY),'Dipinjam')", Statement.RETURN_GENERATED_KEYS);
                psHdr.setString(1, noTrx);
                psHdr.setInt(2, idAnggota);
                psHdr.setInt(3, Session.idPetugas);
                psHdr.executeUpdate();
                ResultSet keys = psHdr.getGeneratedKeys();
                keys.next();
                int idPinjam = keys.getInt(1);

                PreparedStatement psDet = c.prepareStatement("INSERT INTO detail_peminjaman (id_pinjam, id_buku) VALUES (?,?)");
                PreparedStatement psStok = c.prepareStatement("UPDATE buku SET stok = stok - 1 WHERE id_buku=? AND stok > 0");
                for (int idBuku : listIdBuku) {
                    psStok.setInt(1, idBuku);
                    if (psStok.executeUpdate() == 0) throw new Exception("Aturan P-08: Stok buku ID " + idBuku + " habis (0)!");
                    psDet.setInt(1, idPinjam);
                    psDet.setInt(2, idBuku);
                    psDet.executeUpdate();
                }
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void loadPinjamanAktif(DefaultTableModel m, String cari) throws SQLException {
        m.setRowCount(0);
        String sql = "SELECT dp.id_detail, p.no_transaksi, a.no_anggota, a.nama, b.judul, p.tgl_pinjam, p.tgl_jatuh_tempo " +
                     "FROM detail_peminjaman dp " +
                     "JOIN peminjaman p ON dp.id_pinjam = p.id_pinjam " +
                     "JOIN anggota a ON p.id_anggota = a.id_anggota " +
                     "JOIN buku b ON dp.id_buku = b.id_buku " +
                     "WHERE dp.tgl_kembali IS NULL AND (p.no_transaksi LIKE ? OR a.no_anggota LIKE ? OR a.nama LIKE ?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + cari + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate tempo = rs.getDate("tgl_jatuh_tempo").toLocalDate();
                    long telat = Math.max(0, ChronoUnit.DAYS.between(tempo, LocalDate.now()));
                    long denda = telat * 1000;
                    m.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3) + " - " + rs.getString(4),
                            rs.getString(5), rs.getDate(6), tempo, telat + " hari", denda});
                }
            }
        }
    }

    public long prosesPengembalian(int idDetail) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                PreparedStatement psInfo = c.prepareStatement("SELECT dp.id_pinjam, dp.id_buku, p.tgl_jatuh_tempo FROM detail_peminjaman dp JOIN peminjaman p ON dp.id_pinjam=p.id_pinjam WHERE dp.id_detail=?");
                psInfo.setInt(1, idDetail);
                ResultSet rs = psInfo.executeQuery();
                rs.next();
                int idPinjam = rs.getInt(1);
                int idBuku = rs.getInt(2);
                LocalDate tempo = rs.getDate(3).toLocalDate();
                long telat = Math.max(0, ChronoUnit.DAYS.between(tempo, LocalDate.now()));
                long denda = telat * 1000;

                PreparedStatement psUpd = c.prepareStatement("UPDATE detail_peminjaman SET tgl_kembali=CURDATE(), denda=? WHERE id_detail=?");
                psUpd.setLong(1, denda); psUpd.setInt(2, idDetail);
                psUpd.executeUpdate();

                PreparedStatement psStok = c.prepareStatement("UPDATE buku SET stok = stok + 1 WHERE id_buku=?");
                psStok.setInt(1, idBuku);
                psStok.executeUpdate();

                PreparedStatement psCekSisa = c.prepareStatement("SELECT COUNT(*) FROM detail_peminjaman WHERE id_pinjam=? AND tgl_kembali IS NULL");
                psCekSisa.setInt(1, idPinjam);
                ResultSet rSisa = psCekSisa.executeQuery();
                if (rSisa.next() && rSisa.getInt(1) == 0) {
                    PreparedStatement psSelesai = c.prepareStatement("UPDATE peminjaman SET status='Selesai' WHERE id_pinjam=?");
                    psSelesai.setInt(1, idPinjam);
                    psSelesai.executeUpdate();
                }
                c.commit();
                return denda;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }
}
