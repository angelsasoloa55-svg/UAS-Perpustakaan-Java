package view;

import config.DatabaseConnection;
import dao.PerpustakaanDAO;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.ComboItem;
import util.CetakUtil;
import util.Session;

public class MainFrame extends JFrame {
    private final PerpustakaanDAO dao = new PerpustakaanDAO();
    private final JLabel lblStatBuku = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblStatAgt = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblStatPinjam = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblStatTelat = new JLabel("0", SwingConstants.CENTER);

    private DefaultTableModel modelKat, modelBuku, modelAgt, modelKeranjang, modelKembali, modelLap;
    private JComboBox<ComboItem> cbKategoriBuku, cbAnggotaPinjam, cbBukuPinjam;
    private JTextField txtNoAgt, txtNoTrx;
    private int selectedIdBuku = -1, selectedIdAgt = -1;

    public MainFrame() {
        setTitle("Aplikasi Perpustakaan Kampus - 25210031 Angelica Sasoloa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 64, 124));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel lblInfo = new JLabel("Petugas: " + Session.namaPetugas + "  |  NIM: 25210031 - Angelica Sasoloa");
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> { Session.clear(); dispose(); new LoginFrame().setVisible(true); });
        topBar.add(lblInfo, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", buatPanelDashboard());
        tabs.addTab("Master Kategori", buatPanelKategori());
        tabs.addTab("Master Buku", buatPanelBuku());
        tabs.addTab("Master Anggota", buatPanelAnggota());
        tabs.addTab("Transaksi Peminjaman", buatPanelPeminjaman());
        tabs.addTab("Transaksi Pengembalian", buatPanelPengembalian());
        tabs.addTab("Laporan & Cetak PDF", buatPanelLaporan());
        add(tabs, BorderLayout.CENTER);

        refreshSemuaData();
    }

    private void refreshSemuaData() {
        try {
            int[] st = dao.getStatistikDashboard();
            lblStatBuku.setText(String.valueOf(st[0]));
            lblStatAgt.setText(String.valueOf(st[1]));
            lblStatPinjam.setText(String.valueOf(st[2]));
            lblStatTelat.setText(String.valueOf(st[3]));

            dao.loadKategori(modelKat);
            cbKategoriBuku.removeAllItems();
            for (ComboItem item : dao.getKategoriList()) cbKategoriBuku.addItem(item);

            dao.loadBuku(modelBuku, "");
            dao.loadAnggota(modelAgt, "");
            txtNoAgt.setText(dao.generateNoAnggota());

            txtNoTrx.setText(dao.generateNoTransaksi());
            cbAnggotaPinjam.removeAllItems();
            for (ComboItem item : dao.getAnggotaAktifList()) cbAnggotaPinjam.addItem(item);
            cbBukuPinjam.removeAllItems();
            for (ComboItem item : dao.getBukuTersediaList()) cbBukuPinjam.addItem(item);

            dao.loadPinjamanAktif(modelKembali, "");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error refresh: " + ex.getMessage());
        }
    }

    private JPanel buatPanelDashboard() {
        JPanel p = new JPanel(new GridLayout(2, 2, 20, 20));
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        p.add(buatKartuStat("Total Judul Buku", lblStatBuku, new Color(41, 128, 185)));
        p.add(buatKartuStat("Anggota Aktif", lblStatAgt, new Color(39, 174, 96)));
        p.add(buatKartuStat("Buku Sedang Dipinjam", lblStatPinjam, new Color(243, 156, 18)));
        p.add(buatKartuStat("Pinjaman Terlambat", lblStatTelat, new Color(192, 57, 43)));
        return p;
    }

    private JPanel buatKartuStat(String judul, JLabel lblAngka, Color warna) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(warna);
        JLabel t = new JLabel(judul, SwingConstants.CENTER);
        t.setForeground(Color.WHITE); t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        t.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        lblAngka.setForeground(Color.WHITE); lblAngka.setFont(new Font("Segoe UI", Font.BOLD, 44));
        card.add(t, BorderLayout.NORTH); card.add(lblAngka, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelKategori() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtKat = new JTextField(20);
        JButton btnSimpan = new JButton("Tambah Kategori");
        JButton btnHapus = new JButton("Hapus Terpilih");
        atas.add(new JLabel("Nama Kategori:")); atas.add(txtKat); atas.add(btnSimpan); atas.add(btnHapus);

        modelKat = new DefaultTableModel(new String[]{"ID Kategori", "Nama Kategori"}, 0);
        JTable tbl = new JTable(modelKat);

        btnSimpan.addActionListener(e -> {
            try {
                if (txtKat.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Nama kategori wajib diisi!"); return; }
                dao.simpanKategori(txtKat.getText().trim());
                txtKat.setText(""); refreshSemuaData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnHapus.addActionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r >= 0) try { dao.hapusKategori((int) modelKat.getValueAt(r, 0)); refreshSemuaData(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Gagal hapus (masih dipakai buku): " + ex.getMessage()); }
        });

        p.add(atas, BorderLayout.NORTH); p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }


        private JPanel buatPanelBuku() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel form = new JPanel(new GridLayout(9, 2, 5, 5));
        form.setPreferredSize(new Dimension(340, 0));
        JTextField txtIsbn = new JTextField(), txtJudul = new JTextField(), txtPeng = new JTextField(),
                   txtPen = new JTextField(), txtTahun = new JTextField("2026"), txtStok = new JTextField("5");
        cbKategoriBuku = new JComboBox<>();

        form.add(new JLabel("ISBN:")); form.add(txtIsbn);
        form.add(new JLabel("Judul:")); form.add(txtJudul);
        form.add(new JLabel("Pengarang:")); form.add(txtPeng);
        form.add(new JLabel("Penerbit:")); form.add(txtPen);
        form.add(new JLabel("Tahun (4 digit):")); form.add(txtTahun);
        form.add(new JLabel("Stok (>=0):")); form.add(txtStok);
        form.add(new JLabel("Kategori:")); form.add(cbKategoriBuku);

        JButton btnSimpan = new JButton("Simpan"), btnUbah = new JButton("Ubah"),
                btnHapus = new JButton("Hapus"), btnBaru = new JButton("Reset");
        form.add(btnSimpan); form.add(btnUbah); form.add(btnHapus); form.add(btnBaru);

        JPanel kanan = new JPanel(new BorderLayout(5, 5));
        JPanel cariBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtCari = new JTextField(20);
        JButton btnCari = new JButton("Cari Buku");
        cariBar.add(new JLabel("Cari Judul/Pengarang/ISBN:")); cariBar.add(txtCari); cariBar.add(btnCari);

        modelBuku = new DefaultTableModel(new String[]{"ID", "ISBN", "Judul", "Pengarang", "Penerbit", "Tahun", "Stok", "Kategori"}, 0);
        JTable tbl = new JTable(modelBuku);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r >= 0) {
                selectedIdBuku = (int) modelBuku.getValueAt(r, 0);
                txtIsbn.setText(modelBuku.getValueAt(r, 1).toString());
                txtJudul.setText(modelBuku.getValueAt(r, 2).toString());
                txtPeng.setText(modelBuku.getValueAt(r, 3).toString());
                txtPen.setText(modelBuku.getValueAt(r, 4).toString());
                txtTahun.setText(modelBuku.getValueAt(r, 5).toString());
                txtStok.setText(modelBuku.getValueAt(r, 6).toString());
            }
        });

        btnSimpan.addActionListener(e -> {
            try {
                int thn = Integer.parseInt(txtTahun.getText().trim());
                int stk = Integer.parseInt(txtStok.getText().trim());
                if (txtIsbn.getText().isEmpty() || txtJudul.getText().isEmpty() || txtTahun.getText().length() != 4 || stk < 0)
                    throw new Exception("Validasi P-04: Data wajib diisi, tahun 4 digit, dan stok >= 0!");
                ComboItem kat = (ComboItem) cbKategoriBuku.getSelectedItem();
                dao.simpanBuku(txtIsbn.getText(), txtJudul.getText(), txtPeng.getText(), txtPen.getText(), thn, stk, kat.getId());
                refreshSemuaData(); JOptionPane.showMessageDialog(this, "Buku berhasil disimpan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnUbah.addActionListener(e -> {
            try {
                if (selectedIdBuku < 0) return;
                ComboItem kat = (ComboItem) cbKategoriBuku.getSelectedItem();
                dao.ubahBuku(selectedIdBuku, txtIsbn.getText(), txtJudul.getText(), txtPeng.getText(), txtPen.getText(),
                        Integer.parseInt(txtTahun.getText()), Integer.parseInt(txtStok.getText()), kat.getId());
                refreshSemuaData(); JOptionPane.showMessageDialog(this, "Buku berhasil diubah!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnHapus.addActionListener(e -> {
            try { if (selectedIdBuku >= 0) { dao.hapusBuku(selectedIdBuku); selectedIdBuku = -1; refreshSemuaData(); } }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage()); }
        });
        btnBaru.addActionListener(e -> { selectedIdBuku = -1; txtIsbn.setText(""); txtJudul.setText(""); txtPeng.setText(""); txtPen.setText(""); });
        btnCari.addActionListener(e -> { try { dao.loadBuku(modelBuku, txtCari.getText()); } catch (Exception ex) {} });

        kanan.add(cariBar, BorderLayout.NORTH); kanan.add(new JScrollPane(tbl), BorderLayout.CENTER);
        p.add(form, BorderLayout.WEST); p.add(kanan, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatPanelAnggota() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel form = new JPanel(new GridLayout(9, 2, 5, 5));
        form.setPreferredSize(new Dimension(340, 0));
        txtNoAgt = new JTextField(); txtNoAgt.setEditable(false);
        JTextField txtNama = new JTextField(), txtAlamat = new JTextField(), txtHp = new JTextField();
        JComboBox<String> cbJk = new JComboBox<>(new String[]{"Perempuan", "Laki-laki"});
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Aktif", "Nonaktif"});

        form.add(new JLabel("No Anggota (Auto):")); form.add(txtNoAgt);
        form.add(new JLabel("Nama Lengkap:")); form.add(txtNama);
        form.add(new JLabel("Jenis Kelamin:")); form.add(cbJk);
        form.add(new JLabel("Alamat:")); form.add(txtAlamat);
        form.add(new JLabel("No HP (Angka):")); form.add(txtHp);
        form.add(new JLabel("Status:")); form.add(cbStatus);

        JButton btnSimpan = new JButton("Simpan"), btnUbah = new JButton("Ubah"),
                btnHapus = new JButton("Hapus"), btnKartu = new JButton("Cetak Kartu (P-06)");
        form.add(btnSimpan); form.add(btnUbah); form.add(btnHapus); form.add(btnKartu);

        modelAgt = new DefaultTableModel(new String[]{"ID", "No Anggota", "Nama", "JK", "Alamat", "No HP", "Status", "Tgl Daftar"}, 0);
        JTable tbl = new JTable(modelAgt);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r >= 0) {
                selectedIdAgt = (int) modelAgt.getValueAt(r, 0);
                txtNoAgt.setText(modelAgt.getValueAt(r, 1).toString());
                txtNama.setText(modelAgt.getValueAt(r, 2).toString());
                cbJk.setSelectedItem(modelAgt.getValueAt(r, 3).toString());
                txtAlamat.setText(modelAgt.getValueAt(r, 4).toString());
                txtHp.setText(modelAgt.getValueAt(r, 5).toString());
                cbStatus.setSelectedItem(modelAgt.getValueAt(r, 6).toString());
            }
        });

        btnSimpan.addActionListener(e -> {
            try {
                if (txtNama.getText().isEmpty() || !txtHp.getText().matches("\\d{10,15}"))
                    throw new Exception("Validasi P-05: Nama wajib diisi & No HP harus 10-15 digit angka!");
                dao.simpanAnggota(txtNoAgt.getText(), txtNama.getText(), cbJk.getSelectedItem().toString(),
                        txtAlamat.getText(), txtHp.getText(), cbStatus.getSelectedItem().toString());
                refreshSemuaData(); JOptionPane.showMessageDialog(this, "Anggota tersimpan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnUbah.addActionListener(e -> {
            try {
                if (selectedIdAgt < 0) return;
                dao.ubahAnggota(selectedIdAgt, txtNama.getText(), cbJk.getSelectedItem().toString(),
                        txtAlamat.getText(), txtHp.getText(), cbStatus.getSelectedItem().toString());
                refreshSemuaData(); JOptionPane.showMessageDialog(this, "Data anggota diubah!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnHapus.addActionListener(e -> {
            try { if (selectedIdAgt >= 0) { dao.hapusAnggota(selectedIdAgt); selectedIdAgt = -1; refreshSemuaData(); } }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnKartu.addActionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r < 0) { JOptionPane.showMessageDialog(this, "Pilih anggota di tabel terlebih dahulu!"); return; }
            String html = "<html><body style='font-family:sans-serif;padding:20px;border:2px solid #1e407c;'>" +
                    "<h2 style='text-align:center;color:#1e407c;'>KARTU ANGGOTA PERPUSTAKAAN</h2><hr>" +
                    "<p><b>No. Anggota :</b> " + modelAgt.getValueAt(r, 1) + "</p>" +
                    "<p><b>Nama Lengkap:</b> " + modelAgt.getValueAt(r, 2) + "</p>" +
                    "<p><b>Alamat      :</b> " + modelAgt.getValueAt(r, 4) + "</p>" +
                    "<p><b>Status      :</b> " + modelAgt.getValueAt(r, 6) + "</p>" +
                    "<p><b>Tgl Daftar  :</b> " + modelAgt.getValueAt(r, 7) + "</p><hr>" +
                    "<small>Dicetak oleh: 25210031 - Angelica Sasoloa</small></body></html>";
            CetakUtil.tampilkanPratinjau(this, "Kartu Anggota - " + modelAgt.getValueAt(r, 1), html);
        });

        p.add(form, BorderLayout.WEST); p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }


        private JPanel buatPanelPeminjaman() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel atas = new JPanel(new GridLayout(4, 2, 8, 8));
        txtNoTrx = new JTextField(); txtNoTrx.setEditable(false);
        cbAnggotaPinjam = new JComboBox<>();
        cbBukuPinjam = new JComboBox<>();
        JButton btnTambahKeranjang = new JButton("+ Tambah ke Keranjang (Maks 3)");
        JButton btnSimpanPinjam = new JButton("Simpan Transaksi & Cetak Bukti (P-09)");

        atas.add(new JLabel("No Transaksi (Kode NIM 031):")); atas.add(txtNoTrx);
        atas.add(new JLabel("Pilih Anggota:")); atas.add(cbAnggotaPinjam);
        atas.add(new JLabel("Pilih Buku:")); atas.add(cbBukuPinjam);
        atas.add(btnTambahKeranjang); atas.add(btnSimpanPinjam);

        modelKeranjang = new DefaultTableModel(new String[]{"ID Buku", "Detail Buku"}, 0);
        JTable tblKeranjang = new JTable(modelKeranjang);

        btnTambahKeranjang.addActionListener(e -> {
            ComboItem b = (ComboItem) cbBukuPinjam.getSelectedItem();
            if (b == null) return;
            if (modelKeranjang.getRowCount() >= 3) {
                JOptionPane.showMessageDialog(this, "Maksimal 3 buku dalam keranjang peminjaman!"); return;
            }
            modelKeranjang.addRow(new Object[]{b.getId(), b.toString()});
        });

        btnSimpanPinjam.addActionListener(e -> {
            try {
                if (modelKeranjang.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Keranjang buku masih kosong!"); return; }
                ComboItem agt = (ComboItem) cbAnggotaPinjam.getSelectedItem();
                List<Integer> ids = new ArrayList<>();
                StringBuilder daftarHtml = new StringBuilder("<ul>");
                for (int i = 0; i < modelKeranjang.getRowCount(); i++) {
                    ids.add((int) modelKeranjang.getValueAt(i, 0));
                    daftarHtml.append("<li>").append(modelKeranjang.getValueAt(i, 1)).append("</li>");
                }
                daftarHtml.append("</ul>");
                String noTrx = txtNoTrx.getText();
                dao.prosesPeminjaman(noTrx, agt.getId(), ids);
                modelKeranjang.setRowCount(0);
                refreshSemuaData();

                String html = "<html><body style='font-family:sans-serif;padding:20px;'>" +
                        "<h2>BUKTI PEMINJAMAN BUKU PERPUSTAKAAN</h2><hr>" +
                        "<p><b>No. Transaksi :</b> " + noTrx + "</p>" +
                        "<p><b>Anggota       :</b> " + agt.toString() + "</p>" +
                        "<p><b>Tgl Pinjam    :</b> " + LocalDate.now() + "</p>" +
                        "<p><b>Jatuh Tempo   :</b> " + LocalDate.now().plusDays(7) + "</p>" +
                        "<p><b>Petugas       :</b> " + Session.namaPetugas + "</p>" +
                        "<p><b>Daftar Buku   :</b></p>" + daftarHtml + "</body></html>";
                CetakUtil.tampilkanPratinjau(this, "Bukti Peminjaman - " + noTrx, html);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Peminjaman", JOptionPane.WARNING_MESSAGE); }
        });

        p.add(atas, BorderLayout.NORTH); p.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        return p;
    }

    private JPanel buatPanelPengembalian() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtCari = new JTextField(18);
        JButton btnCari = new JButton("Cari Transaksi/Anggota");
        JButton btnKembali = new JButton("Proses Pengembalian & Cetak Bukti (P-11)");
        atas.add(new JLabel("Cari No Transaksi / Anggota:")); atas.add(txtCari); atas.add(btnCari); atas.add(btnKembali);

        modelKembali = new DefaultTableModel(new String[]{"ID Detail", "No Transaksi", "Anggota", "Judul Buku", "Tgl Pinjam", "Jatuh Tempo", "Terlambat", "Denda (Rp)"}, 0);
        JTable tbl = new JTable(modelKembali);

        btnCari.addActionListener(e -> { try { dao.loadPinjamanAktif(modelKembali, txtCari.getText()); } catch (Exception ex) {} });
        btnKembali.addActionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r < 0) { JOptionPane.showMessageDialog(this, "Pilih baris buku yang akan dikembalikan!"); return; }
            try {
                int idDetail = (int) modelKembali.getValueAt(r, 0);
                String noTrx = modelKembali.getValueAt(r, 1).toString();
                String agt = modelKembali.getValueAt(r, 2).toString();
                String judul = modelKembali.getValueAt(r, 3).toString();
                String telat = modelKembali.getValueAt(r, 6).toString();
                long denda = dao.prosesPengembalian(idDetail);
                refreshSemuaData();

                String html = "<html><body style='font-family:sans-serif;padding:20px;'>" +
                        "<h2>BUKTI PENGEMBALIAN BUKU & DENDA</h2><hr>" +
                        "<p><b>No. Transaksi   :</b> " + noTrx + "</p>" +
                        "<p><b>Anggota         :</b> " + agt + "</p>" +
                        "<p><b>Judul Buku      :</b> " + judul + "</p>" +
                        "<p><b>Tgl Kembali     :</b> " + LocalDate.now() + "</p>" +
                        "<p><b>Keterlambatan   :</b> " + telat + "</p>" +
                        "<p><b>Total Denda     :</b> Rp " + denda + "</p><hr>" +
                        "<small>Petugas: 25210031 - Angelica Sasoloa</small></body></html>";
                CetakUtil.tampilkanPratinjau(this, "Bukti Pengembalian - " + noTrx, html);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        p.add(atas, BorderLayout.NORTH); p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private JPanel buatPanelLaporan() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtDari = new JTextField("2026-11-01", 9), txtSampai = new JTextField("2026-12-31", 9);
        JButton btnLapPinjam = new JButton("1. Laporan Peminjaman (P-12)");
        JButton btnLapDenda = new JButton("2. Laporan Terlambat & Denda (P-13)");
        JButton btnLapBuku = new JButton("3. Laporan Data Buku (P-14)");
        JButton btnCetak = new JButton("Cetak / Simpan PDF");

        atas.add(new JLabel("Periode:")); atas.add(txtDari); atas.add(new JLabel("s/d")); atas.add(txtSampai);
        atas.add(btnLapPinjam); atas.add(btnLapDenda); atas.add(btnLapBuku); atas.add(btnCetak);

        modelLap = new DefaultTableModel();
        JTable tbl = new JTable(modelLap);
        final String[] judulLapAktif = {"LAPORAN PERPUSTAKAAN"};

        btnLapPinjam.addActionListener(e -> {
            judulLapAktif[0] = "LAPORAN PEMINJAMAN PERIODE " + txtDari.getText() + " s/d " + txtSampai.getText();
            modelLap.setColumnIdentifiers(new String[]{"No Transaksi", "Anggota", "Judul Buku", "Tgl Pinjam", "Jatuh Tempo", "Status"});
            modelLap.setRowCount(0);
            String sql = "SELECT p.no_transaksi, a.nama, b.judul, p.tgl_pinjam, p.tgl_jatuh_tempo, p.status FROM peminjaman p JOIN anggota a ON p.id_anggota=a.id_anggota JOIN detail_peminjaman dp ON p.id_pinjam=dp.id_pinjam JOIN buku b ON dp.id_buku=b.id_buku WHERE p.tgl_pinjam BETWEEN ? AND ?";
            try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, txtDari.getText()); ps.setString(2, txtSampai.getText());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) modelLap.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getDate(4), rs.getDate(5), rs.getString(6)});
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnLapDenda.addActionListener(e -> {
            judulLapAktif[0] = "LAPORAN KETERLAMBATAN & DENDA BUKU";
            modelLap.setColumnIdentifiers(new String[]{"No Transaksi", "Anggota", "Judul Buku", "Jatuh Tempo", "Hari Telat", "Perkiraan Denda (Rp)"});
            modelLap.setRowCount(0);
            String sql = "SELECT p.no_transaksi, a.nama, b.judul, p.tgl_jatuh_tempo, DATEDIFF(CURDATE(), p.tgl_jatuh_tempo) AS telat FROM peminjaman p JOIN anggota a ON p.id_anggota=a.id_anggota JOIN detail_peminjaman dp ON p.id_pinjam=dp.id_pinjam JOIN buku b ON dp.id_buku=b.id_buku WHERE dp.tgl_kembali IS NULL AND p.tgl_jatuh_tempo < CURDATE()";
            try (Connection c = DatabaseConnection.getConnection(); ResultSet rs = c.createStatement().executeQuery(sql)) {
                while (rs.next()) {
                    long telat = rs.getLong("telat");
                    modelLap.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getDate(4), telat + " hari", telat * 1000});
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnLapBuku.addActionListener(e -> {
            judulLapAktif[0] = "LAPORAN DATA KOLEKSI BUKU";
            modelLap.setColumnIdentifiers(new String[]{"ISBN", "Judul Buku", "Pengarang", "Kategori", "Tahun", "Stok"});
            modelLap.setRowCount(0);
            String sql = "SELECT b.isbn, b.judul, b.pengarang, k.nama_kategori, b.tahun, b.stok FROM buku b JOIN kategori k ON b.id_kategori=k.id_kategori";
            try (Connection c = DatabaseConnection.getConnection(); ResultSet rs = c.createStatement().executeQuery(sql)) {
                while (rs.next()) modelLap.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5), rs.getInt(6)});
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnCetak.addActionListener(e -> {
            if (modelLap.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Tampilkan salah satu laporan dulu!"); return; }
            StringBuilder html = new StringBuilder("<html><body style='font-family:sans-serif;'><h3>" + judulLapAktif[0] + "</h3><table border='1' cellspacing='0' cellpadding='5' width='100%'><tr>");
            for (int c = 0; c < modelLap.getColumnCount(); c++) html.append("<th>").append(modelLap.getColumnName(c)).append("</th>");
            html.append("</tr>");
            for (int r = 0; r < modelLap.getRowCount(); r++) {
                html.append("<tr>");
                for (int c = 0; c < modelLap.getColumnCount(); c++) html.append("<td>").append(modelLap.getValueAt(r, c)).append("</td>");
                html.append("</tr>");
            }
            html.append("</table><p><small>25210031 - Angelica Sasoloa</small></p></body></html>");
            CetakUtil.tampilkanPratinjau(this, judulLapAktif[0], html.toString());
        });

        p.add(atas, BorderLayout.NORTH); p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }
}
