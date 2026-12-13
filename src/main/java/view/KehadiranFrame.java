package view;

import dao.KehadiranDAO;
import dao.KehadiranDAO.PendaftarOption;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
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
import model.Kehadiran;

public class KehadiranFrame extends JFrame {

    private static final Color MAROON = new Color(128, 0, 64);
    private static final Color MAROON_DARK = new Color(96, 0, 48);
    private static final Color BG_OUTER = new Color(245, 248, 250);
    private static final Color BORDER_SOFT = new Color(200, 215, 230);
    private static final Color BTN_NEUTRAL = new Color(110, 118, 129);
    private static final Color BTN_DANGER = new Color(185, 45, 55);

    private final KehadiranDAO kehadiranDAO = new KehadiranDAO();
    private Integer selectedIdKehadiran = null;

    private JComboBox<PendaftarOption> cmbPendaftar;
    private JTextField txtPertemuan;
    private JTextField txtTanggal;
    private JComboBox<String> cmbStatus;
    private JTextField txtKeterangan;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;

    private JTextField txtCari;
    private JButton btnCari;

    private JTable tblKehadiran;
    private DefaultTableModel tableModel;

    public KehadiranFrame() {
        initComponents();
        loadComboPendaftar();
        resetForm();
        loadData(null);
    }

    private void initComponents() {
        setTitle("Modul Kehadiran - SIKURSUS Desktop");
        setSize(960, 660);
        setMinimumSize(new Dimension(840, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_OUTER);

        // Header Maroon
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(MAROON);
        panelHeader.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel lblJudul = new JLabel("Data Kehadiran Peserta", JLabel.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblJudul.setForeground(Color.WHITE);
        panelHeader.add(lblJudul, BorderLayout.CENTER);
        add(panelHeader, BorderLayout.NORTH);

        // Outer Wrapper
        JPanel panelOuter = new JPanel(new BorderLayout());
        panelOuter.setBackground(BG_OUTER);
        panelOuter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12),
                BorderFactory.createLineBorder(BORDER_SOFT)
        ));

        JPanel panelUtama = new JPanel();
        panelUtama.setLayout(new BoxLayout(panelUtama, BoxLayout.Y_AXIS));
        panelUtama.setBackground(Color.WHITE);
        panelUtama.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // 1. Form Kehadiran
        JPanel panelFormWrapper = new JPanel(new BorderLayout());
        panelFormWrapper.setBackground(Color.WHITE);
        panelFormWrapper.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                "Form Kehadiran"
        ));

        JPanel panelFormGrid = new JPanel(new GridBagLayout());
        panelFormGrid.setBackground(Color.WHITE);
        panelFormGrid.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbPendaftar = new JComboBox<>();
        txtPertemuan = new JTextField();
        txtTanggal = new JTextField();
        cmbStatus = new JComboBox<>(new String[]{"HADIR", "IZIN", "SAKIT", "ALPA"});
        txtKeterangan = new JTextField();

        Font inputFont = new Font("Segoe UI", Font.BOLD, 12);
        cmbPendaftar.setFont(inputFont);
        txtPertemuan.setFont(inputFont);
        txtTanggal.setFont(inputFont);
        cmbStatus.setFont(inputFont);
        txtKeterangan.setFont(inputFont);

        addFormRow(panelFormGrid, gbc, 0, "Peserta / Pendaftaran", cmbPendaftar);
        addFormRow(panelFormGrid, gbc, 1, "Pertemuan", txtPertemuan);
        addFormRow(panelFormGrid, gbc, 2, "Tanggal (yyyy-MM-dd)", txtTanggal);
        addFormRow(panelFormGrid, gbc, 3, "Status", cmbStatus);
        addFormRow(panelFormGrid, gbc, 4, "Keterangan", txtKeterangan);

        panelFormWrapper.add(panelFormGrid, BorderLayout.CENTER);

        // Tombol CRUD + Reset
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panelTombol.setBackground(Color.WHITE);

        btnSimpan = buatTombol("Simpan", MAROON, Color.WHITE);
        btnUbah = buatTombol("Ubah", MAROON_DARK, Color.WHITE);
        btnHapus = buatTombol("Hapus", BTN_DANGER, Color.WHITE);
        btnReset = buatTombol("Reset", BTN_NEUTRAL, Color.WHITE);

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        panelFormWrapper.add(panelTombol, BorderLayout.SOUTH);
        panelUtama.add(panelFormWrapper);

        // Spacer
        JPanel spacer = new JPanel();
        spacer.setBackground(Color.WHITE);
        spacer.setPreferredSize(new Dimension(10, 10));
        spacer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        panelUtama.add(spacer);

        // 2. Tabel Daftar Kehadiran
        JPanel panelDataWrapper = new JPanel(new BorderLayout(0, 8));
        panelDataWrapper.setBackground(Color.WHITE);
        panelDataWrapper.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                "Data Kehadiran"
        ));

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelFilter.setBackground(Color.WHITE);
        txtCari = new JTextField(18);
        btnCari = buatTombol("Cari", MAROON, Color.WHITE);
        panelFilter.add(new JLabel("Cari"));
        panelFilter.add(txtCari);
        panelFilter.add(btnCari);
        panelDataWrapper.add(panelFilter, BorderLayout.NORTH);

        String[] kolom = {
            "ID", "ID Daftar", "Peserta / Kelas", "Pertemuan",
            "Tanggal", "Status", "Keterangan"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKehadiran = new JTable(tableModel);
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKehadiran.setRowHeight(22);
        tblKehadiran.setSelectionBackground(MAROON);
        tblKehadiran.setSelectionForeground(Color.WHITE);
        tblKehadiran.getTableHeader().setBackground(BG_OUTER);
        tblKehadiran.getTableHeader().setForeground(MAROON);
        tblKehadiran.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblKehadiran.getTableHeader().setReorderingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        Comparator<Object> intComparator = (a, b) -> {
            int valA = Integer.parseInt(String.valueOf(a).trim());
            int valB = Integer.parseInt(String.valueOf(b).trim());
            return Integer.compare(valA, valB);
        };
        sorter.setComparator(0, intComparator); // ID
        sorter.setComparator(1, intComparator); // ID Daftar
        sorter.setComparator(3, intComparator); // Pertemuan
        tblKehadiran.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(tblKehadiran);
        scrollPane.setPreferredSize(new Dimension(820, 200));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panelDataWrapper.add(scrollPane, BorderLayout.CENTER);

        panelUtama.add(panelDataWrapper);
        panelOuter.add(panelUtama, BorderLayout.CENTER);
        add(panelOuter, BorderLayout.CENTER);

        // Event Listeners
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        btnSimpan.addActionListener(e -> simpanData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadData(txtCari.getText().trim()));
        txtCari.addActionListener(e -> loadData(txtCari.getText().trim()));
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
        try {
            List<PendaftarOption> items = kehadiranDAO.getDaftarPendaftaran();
            for (PendaftarOption item : items) {
                cmbPendaftar.addItem(item);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat daftar pendaftaran: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Kehadiran> list = kehadiranDAO.getAll(keyword);
            for (Kehadiran k : list) {
                tableModel.addRow(new Object[]{
                    k.getIdKehadiran(),
                    k.getIdPendaftaran(),
                    k.getInfoPendaftar(),
                    k.getPertemuan(),
                    k.getTanggal(),
                    k.getStatus(),
                    k.getKeterangan()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data kehadiran: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void isiFormDariTabel() {
        int row = tblKehadiran.getSelectedRow();
        if (row == -1) {
            return;
        }

        int modelRow = tblKehadiran.convertRowIndexToModel(row);
        selectedIdKehadiran = Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 0)));
        int idPendaftaran = Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 1)));

        for (int i = 0; i < cmbPendaftar.getItemCount(); i++) {
            if (cmbPendaftar.getItemAt(i).getIdPendaftaran() == idPendaftaran) {
                cmbPendaftar.setSelectedIndex(i);
                break;
            }
        }

        txtPertemuan.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
        txtTanggal.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
        cmbStatus.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 5)));
        Object ket = tableModel.getValueAt(modelRow, 6);
        txtKeterangan.setText(ket != null ? ket.toString() : "");
    }

    private void resetForm() {
        selectedIdKehadiran = null;
        tblKehadiran.clearSelection();
        if (cmbPendaftar.getItemCount() > 0) {
            cmbPendaftar.setSelectedIndex(0);
        }
        txtPertemuan.setText("1");
        txtTanggal.setText(LocalDate.now().toString());
        cmbStatus.setSelectedItem("HADIR");
        txtKeterangan.setText("");
    }

    private Kehadiran ambilInputForm(Integer idKehadiran) {
        PendaftarOption selected = (PendaftarOption) cmbPendaftar.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih peserta/pendaftaran terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int pertemuan;
        Date tanggal;
        try {
            pertemuan = Integer.parseInt(txtPertemuan.getText().trim());
            if (pertemuan <= 0) {
                throw new NumberFormatException();
            }
            tanggal = Date.valueOf(txtTanggal.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pastikan Pertemuan berupa angka positif dan Tanggal berformat yyyy-MM-dd.",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        Kehadiran k = new Kehadiran();
        if (idKehadiran != null) {
            k.setIdKehadiran(idKehadiran);
        }
        k.setIdPendaftaran(selected.getIdPendaftaran());
        k.setPertemuan(pertemuan);
        k.setTanggal(tanggal);
        k.setStatus(cmbStatus.getSelectedItem().toString());
        k.setKeterangan(txtKeterangan.getText().trim());
        return k;
    }

    private void simpanData() {
        Kehadiran k = ambilInputForm(null);
        if (k == null) {
            return;
        }

        try {
            if (kehadiranDAO.insert(k)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil disimpan.");
                loadData(txtCari.getText().trim());
                resetForm();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan kehadiran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahData() {
        if (selectedIdKehadiran == null) {
            JOptionPane.showMessageDialog(this, "Pilih data kehadiran pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kehadiran k = ambilInputForm(selectedIdKehadiran);
        if (k == null) {
            return;
        }

        try {
            if (kehadiranDAO.update(k)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil diubah.");
                loadData(txtCari.getText().trim());
                resetForm();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah kehadiran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedIdKehadiran == null) {
            JOptionPane.showMessageDialog(this, "Pilih data kehadiran pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus data kehadiran dengan ID " + selectedIdKehadiran + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (kehadiranDAO.delete(selectedIdKehadiran)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil dihapus.");
                loadData(txtCari.getText().trim());
                resetForm();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus kehadiran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}