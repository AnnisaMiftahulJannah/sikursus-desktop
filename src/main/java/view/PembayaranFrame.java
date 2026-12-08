package view;

import config.Database;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import report.ReportService;

public class PembayaranFrame extends JFrame {

    private static final Color MAROON = new Color(128, 0, 64);
    private static final Color MAROON_DARK = new Color(96, 0, 48);
    private static final Color BG_OUTER = new Color(245, 248, 250);
    private static final Color BORDER_SOFT = new Color(200, 215, 230);
    private static final Color BTN_NEUTRAL = new Color(110, 118, 129);
    private static final Color BTN_DANGER = new Color(185, 45, 55);

    private static class PendaftarItem {
        private final int idPendaftaran;
        private final String label;

        public PendaftarItem(int idPendaftaran, String label) {
            this.idPendaftaran = idPendaftaran;
            this.label = label;
        }

        public int getIdPendaftaran() {
            return idPendaftaran;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private Integer selectedIdPembayaran = null;

    private JComboBox<PendaftarItem> cmbPendaftar;
    private JTextField txtTanggalBayar;
    private JTextField txtNominal;
    private JComboBox<String> cmbMetode;
    private JComboBox<String> cmbStatus;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnCetakSemua;
    private JButton btnCetakKuitansi;

    private JTextField txtCari;
    private JButton btnCari;
    private JTextField txtTanggalAwal;
    private JTextField txtTanggalAkhir;
    private JButton btnCetakPeriode;

    private JTable tblPembayaran;
    private DefaultTableModel tableModel;

    public PembayaranFrame() {
        initComponents();
        loadComboPendaftar();
        resetForm();
        loadDataPembayaran(null);
    }

    private void initComponents() {
        setTitle("Transaksi Pembayaran - SIKURSUS Desktop");
        setSize(980, 680);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_OUTER);

        // Header Maroon Atas (Senada dengan Menu Bar Dashboard)
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(MAROON);
        panelHeader.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel lblJudulHeader = new JLabel("Transaksi Pembayaran", JLabel.CENTER);
        lblJudulHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblJudulHeader.setForeground(Color.WHITE);
        panelHeader.add(lblJudulHeader, BorderLayout.CENTER);
        add(panelHeader, BorderLayout.NORTH);

        // Outer Wrapper Senada Dashboard
        JPanel panelOuterWrapper = new JPanel(new BorderLayout());
        panelOuterWrapper.setBackground(BG_OUTER);
        panelOuterWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12),
                BorderFactory.createLineBorder(BORDER_SOFT)
        ));

        // Panel Konten Utama (Putih)
        JPanel panelUtama = new JPanel();
        panelUtama.setLayout(new BoxLayout(panelUtama, BoxLayout.Y_AXIS));
        panelUtama.setBackground(Color.WHITE);
        panelUtama.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // 1. Bagian Form Pembayaran
        JPanel panelFormWrapper = new JPanel(new BorderLayout());
        panelFormWrapper.setBackground(Color.WHITE);
        panelFormWrapper.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                "Form Pembayaran"
        ));

        JPanel panelFormGrid = new JPanel(new GridBagLayout());
        panelFormGrid.setBackground(Color.WHITE);
        panelFormGrid.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbPendaftar = new JComboBox<>();
        txtTanggalBayar = new JTextField();
        txtNominal = new JTextField();
        cmbMetode = new JComboBox<>(new String[]{"QRIS", "TRANSFER", "TUNAI"});
        cmbStatus = new JComboBox<>(new String[]{"LUNAS", "BELUM LUNAS"});

        Font inputFont = new Font("Segoe UI", Font.BOLD, 12);
        cmbPendaftar.setFont(inputFont);
        txtTanggalBayar.setFont(inputFont);
        txtNominal.setFont(inputFont);
        cmbMetode.setFont(inputFont);
        cmbStatus.setFont(inputFont);

        addFormRow(panelFormGrid, gbc, 0, "Pendaftar", cmbPendaftar);
        addFormRow(panelFormGrid, gbc, 1, "Tanggal Bayar (yyyy-MM-dd)", txtTanggalBayar);
        addFormRow(panelFormGrid, gbc, 2, "Nominal", txtNominal);
        addFormRow(panelFormGrid, gbc, 3, "Metode", cmbMetode);
        addFormRow(panelFormGrid, gbc, 4, "Status", cmbStatus);

        panelFormWrapper.add(panelFormGrid, BorderLayout.CENTER);

        // Baris Tombol Aksi Form
        JPanel panelTombolForm = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panelTombolForm.setBackground(Color.WHITE);

        btnSimpan = buatTombol("Simpan", MAROON, Color.WHITE);
        btnUbah = buatTombol("Ubah", MAROON_DARK, Color.WHITE);
        btnHapus = buatTombol("Hapus", BTN_DANGER, Color.WHITE);
        btnReset = buatTombol("Reset", BTN_NEUTRAL, Color.WHITE);
        btnCetakSemua = buatTombol("Cetak Semua", MAROON, Color.WHITE);
        btnCetakKuitansi = buatTombol("Cetak Kuitansi", MAROON_DARK, Color.WHITE);

        panelTombolForm.add(btnSimpan);
        panelTombolForm.add(btnUbah);
        panelTombolForm.add(btnHapus);
        panelTombolForm.add(btnReset);
        panelTombolForm.add(btnCetakSemua);
        panelTombolForm.add(btnCetakKuitansi);

        panelFormWrapper.add(panelTombolForm, BorderLayout.SOUTH);
        panelUtama.add(panelFormWrapper);

        // Jarak antar section
        JPanel spacer = new JPanel();
        spacer.setBackground(Color.WHITE);
        spacer.setPreferredSize(new Dimension(10, 10));
        spacer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        panelUtama.add(spacer);

        // 2. Bagian Data Pembayaran
        JPanel panelDataWrapper = new JPanel(new BorderLayout(0, 8));
        panelDataWrapper.setBackground(Color.WHITE);
        panelDataWrapper.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                "Data Pembayaran"
        ));

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelFilter.setBackground(Color.WHITE);

        txtCari = new JTextField(14);
        btnCari = buatTombol("Cari", MAROON, Color.WHITE);
        txtTanggalAwal = new JTextField(LocalDate.now().toString(), 10);
        txtTanggalAkhir = new JTextField(LocalDate.now().toString(), 10);
        btnCetakPeriode = buatTombol("Cetak Periode", MAROON, Color.WHITE);

        panelFilter.add(new JLabel("Cari"));
        panelFilter.add(txtCari);
        panelFilter.add(btnCari);
        panelFilter.add(new JLabel("Awal"));
        panelFilter.add(txtTanggalAwal);
        panelFilter.add(new JLabel("Akhir"));
        panelFilter.add(txtTanggalAkhir);
        panelFilter.add(btnCetakPeriode);

        panelDataWrapper.add(panelFilter, BorderLayout.NORTH);

        String[] kolom = {
            "ID", "Pendaftaran", "Peserta", "Kelas",
            "Tanggal", "Nominal", "Metode", "Status"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPembayaran = new JTable(tableModel);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.setRowHeight(22);
        tblPembayaran.setSelectionBackground(MAROON);
        tblPembayaran.setSelectionForeground(Color.WHITE);
        tblPembayaran.getTableHeader().setBackground(BG_OUTER);
        tblPembayaran.getTableHeader().setForeground(MAROON);
        tblPembayaran.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblPembayaran.getTableHeader().setReorderingAllowed(false);

        // Sorting saat header kolom diklik (dengan comparator angka untuk ID, Pendaftaran, Nominal)
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        Comparator<Object> numberComparator = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return -1;
            if (b == null) return 1;
            BigDecimal bdA = (a instanceof BigDecimal)
                    ? (BigDecimal) a
                    : new BigDecimal(a.toString().trim());
            BigDecimal bdB = (b instanceof BigDecimal)
                    ? (BigDecimal) b
                    : new BigDecimal(b.toString().trim());
            return bdA.compareTo(bdB);
        };
        sorter.setComparator(0, numberComparator); // ID
        sorter.setComparator(1, numberComparator); // Pendaftaran
        sorter.setComparator(5, numberComparator); // Nominal
        tblPembayaran.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(tblPembayaran);
        scrollPane.setPreferredSize(new Dimension(820, 210));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panelDataWrapper.add(scrollPane, BorderLayout.CENTER);

        panelUtama.add(panelDataWrapper);
        panelOuterWrapper.add(panelUtama, BorderLayout.CENTER);
        add(panelOuterWrapper, BorderLayout.CENTER);

        // Event Listeners
        tblPembayaran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        btnSimpan.addActionListener(e -> simpanPembayaran());
        btnUbah.addActionListener(e -> ubahPembayaran());
        btnHapus.addActionListener(e -> hapusPembayaran());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadDataPembayaran(txtCari.getText().trim()));
        txtCari.addActionListener(e -> loadDataPembayaran(txtCari.getText().trim()));
        btnCetakSemua.addActionListener(e -> cetakSemuaPembayaran());
        btnCetakPeriode.addActionListener(e -> cetakPeriodePembayaran());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansiTerpilih());
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.22;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.78;
        panel.add(field, gbc);
    }

    private JButton buatTombol(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return btn;
    }

    private void loadComboPendaftar() {
        cmbPendaftar.removeAllItems();
        String sql = "SELECT df.id_pendaftaran, ps.nama AS nama_peserta, kl.nama_kelas "
                   + "FROM pendaftaran df "
                   + "INNER JOIN peserta ps ON df.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kl ON df.id_kelas = kl.id_kelas "
                   + "ORDER BY df.id_pendaftaran DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idDaftar = rs.getInt("id_pendaftaran");
                String label = "#" + idDaftar + " - " + rs.getString("nama_peserta") + " / " + rs.getString("nama_kelas");
                cmbPendaftar.addItem(new PendaftarItem(idDaftar, label));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat daftar pendaftar: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadDataPembayaran(String keyword) {
        tableModel.setRowCount(0);

        StringBuilder sql = new StringBuilder(
                "SELECT p.id_pembayaran, p.id_pendaftaran, ps.nama AS nama_peserta, "
                + "kl.nama_kelas, p.tanggal_bayar, p.nominal, p.metode, p.status "
                + "FROM pembayaran p "
                + "INNER JOIN pendaftaran df ON p.id_pendaftaran = df.id_pendaftaran "
                + "INNER JOIN peserta ps ON df.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kl ON df.id_kelas = kl.id_kelas "
        );

        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        if (hasKeyword) {
            sql.append("WHERE CAST(p.id_pembayaran AS CHAR) LIKE ? "
                     + "OR CAST(p.id_pendaftaran AS CHAR) LIKE ? "
                     + "OR ps.nama LIKE ? "
                     + "OR kl.nama_kelas LIKE ? "
                     + "OR p.metode LIKE ? "
                     + "OR p.status LIKE ? ");
        }
        sql.append("ORDER BY p.id_pembayaran DESC");

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (hasKeyword) {
                String pattern = "%" + keyword + "%";
                for (int i = 1; i <= 6; i++) {
                    ps.setString(i, pattern);
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("id_pembayaran"),
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nama_peserta"),
                        rs.getString("nama_kelas"),
                        rs.getDate("tanggal_bayar"),
                        rs.getBigDecimal("nominal"),
                        rs.getString("metode"),
                        rs.getString("status")
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data pembayaran: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void isiFormDariTabel() {
        int row = tblPembayaran.getSelectedRow();
        if (row == -1) {
            return;
        }

        int modelRow = tblPembayaran.convertRowIndexToModel(row);
        selectedIdPembayaran = Integer.valueOf(tableModel.getValueAt(modelRow, 0).toString());
        int idPendaftaran = Integer.parseInt(tableModel.getValueAt(modelRow, 1).toString());

        for (int i = 0; i < cmbPendaftar.getItemCount(); i++) {
            PendaftarItem item = cmbPendaftar.getItemAt(i);
            if (item.getIdPendaftaran() == idPendaftaran) {
                cmbPendaftar.setSelectedIndex(i);
                break;
            }
        }

        txtTanggalBayar.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
        txtNominal.setText(String.valueOf(tableModel.getValueAt(modelRow, 5)));
        cmbMetode.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 6)));
        cmbStatus.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 7)));
    }

    private void resetForm() {
        selectedIdPembayaran = null;
        tblPembayaran.clearSelection();
        if (cmbPendaftar.getItemCount() > 0) {
            cmbPendaftar.setSelectedIndex(0);
        }
        txtTanggalBayar.setText(LocalDate.now().toString());
        txtNominal.setText("");
        cmbMetode.setSelectedItem("QRIS");
        cmbStatus.setSelectedItem("LUNAS");
    }

    private void simpanPembayaran() {
        PendaftarItem pendaftar = (PendaftarItem) cmbPendaftar.getSelectedItem();
        if (pendaftar == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pendaftar terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date tanggalBayar;
        BigDecimal nominal;
        try {
            tanggalBayar = Date.valueOf(txtTanggalBayar.getText().trim());
            nominal = new BigDecimal(txtNominal.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Periksa format Tanggal Bayar (yyyy-MM-dd) dan Nominal angka.",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pendaftar.getIdPendaftaran());
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, cmbMetode.getSelectedItem().toString());
            ps.setString(5, cmbStatus.getSelectedItem().toString());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data pembayaran berhasil disimpan.");
            loadDataPembayaran(txtCari.getText().trim());
            resetForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pembayaran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahPembayaran() {
        if (selectedIdPembayaran == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pembayaran pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PendaftarItem pendaftar = (PendaftarItem) cmbPendaftar.getSelectedItem();
        if (pendaftar == null) {
            return;
        }

        Date tanggalBayar;
        BigDecimal nominal;
        try {
            tanggalBayar = Date.valueOf(txtTanggalBayar.getText().trim());
            nominal = new BigDecimal(txtNominal.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Periksa format Tanggal Bayar (yyyy-MM-dd) dan Nominal angka.",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sql = "UPDATE pembayaran SET id_pendaftaran = ?, tanggal_bayar = ?, nominal = ?, metode = ?, status = ? WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pendaftar.getIdPendaftaran());
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, cmbMetode.getSelectedItem().toString());
            ps.setString(5, cmbStatus.getSelectedItem().toString());
            ps.setInt(6, selectedIdPembayaran);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data pembayaran berhasil diubah.");
            loadDataPembayaran(txtCari.getText().trim());
            resetForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah pembayaran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusPembayaran() {
        if (selectedIdPembayaran == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pembayaran pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus data pembayaran dengan ID " + selectedIdPembayaran + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selectedIdPembayaran);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data pembayaran berhasil dihapus.");
            loadDataPembayaran(txtCari.getText().trim());
            resetForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus pembayaran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakSemuaPembayaran() {
        String reportPath = "/report/laporan_pembayaran.jasper";
        try (Connection conn = Database.getConnection();
             java.io.InputStream reportStream = getClass().getResourceAsStream(reportPath)) {

            if (reportStream == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "File laporan tidak ditemukan: " + reportPath,
                        "Error Report",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_TANGGAL_AWAL", Date.valueOf("1970-01-01"));
            params.put("P_TANGGAL_AKHIR", Date.valueOf("2999-12-31"));

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportStream, params, conn);
            if (jasperPrint.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ada data pembayaran untuk dicetak.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JasperViewer.viewReport(jasperPrint, false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak semua pembayaran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakPeriodePembayaran() {
        try {
            Date awal = Date.valueOf(txtTanggalAwal.getText().trim());
            Date akhir = Date.valueOf(txtTanggalAkhir.getText().trim());
            if (awal.after(akhir)) {
                JOptionPane.showMessageDialog(this, "Tanggal awal tidak boleh lebih besar dari tanggal akhir.", "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ReportService.cetakPembayaran(awal, akhir);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd.", "Format Tanggal Salah", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cetakKuitansiTerpilih() {
        int selectedRow = tblPembayaran.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu baris pembayaran pada tabel terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            int modelRow = tblPembayaran.convertRowIndexToModel(selectedRow);
            int idPembayaran = Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString());
            ReportService.cetakKuitansiPembayaran(idPembayaran);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mencetak kuitansi: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}