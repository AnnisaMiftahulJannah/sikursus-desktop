package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class KursusFrame extends JFrame {
    private JTextField txtKode, txtNamaKursus, txtDurasi, txtBiaya, txtPencarian;
    private JComboBox<String> cmbKategori, cmbLevel;
    private JTextArea txtDeskripsi;
    private JButton btnSimpan, btnUbah, btnHapus, btnReset, btnTutup, btnCari;
    private JTable tableKursus;
    private DefaultTableModel tableModel;
    private Object[][] masterRows;

    public KursusFrame() {
        masterRows = new Object[][]{
            {"KRS-01", "Java Desktop & Swing", "Pemrograman", "Menengah", "8 Pertemuan", "750000"},
            {"KRS-02", "Desain Basis Data SQL", "Database", "Dasar", "6 Pertemuan", "600000"}
        };
        initComponents();
        setLocationRelativeTo(null);
        loadDataTabel("");
    }

    private void initComponents() {
        setTitle("SIKURSUS Desktop - Master Data Kursus");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(750, 720);
        setLayout(new BorderLayout(10, 10));

        Color maroon = new Color(128, 0, 64);

        JPanel panelHeaderBanner = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelHeaderBanner.setBackground(maroon);
        JLabel lblTitle = new JLabel("Master Data Kursus");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelHeaderBanner.add(lblTitle);
        add(panelHeaderBanner, BorderLayout.NORTH);

        JPanel panelMain = new JPanel(new BorderLayout(10, 10));
        panelMain.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Kode Kursus"), gbc);
        txtKode = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtKode, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Nama Kursus"), gbc);
        txtNamaKursus = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtNamaKursus, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Kategori"), gbc);
        cmbKategori = new JComboBox<>(new String[]{"-Pilih Kategori-", "Pemrograman", "Database", "UI/UX Design", "Jaringan"});
        gbc.gridx = 1; panelForm.add(cmbKategori, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Level"), gbc);
        cmbLevel = new JComboBox<>(new String[]{"-Pilih Level-", "Dasar", "Menengah", "Lanjut"});
        gbc.gridx = 1; panelForm.add(cmbLevel, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Durasi"), gbc);
        txtDurasi = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtDurasi, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Biaya (Rp)"), gbc);
        txtBiaya = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtBiaya, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Deskripsi"), gbc);
        txtDeskripsi = new JTextArea(3, 30);
        txtDeskripsi.setLineWrap(true);
        gbc.gridx = 1; panelForm.add(new JScrollPane(txtDeskripsi), gbc);

        row++;
        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnSimpan = new JButton("Simpan");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");
        btnTutup = new JButton("Tutup");
        panelButton.add(btnSimpan);
        panelButton.add(btnUbah);
        panelButton.add(btnHapus);
        panelButton.add(btnReset);
        panelButton.add(btnTutup);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panelForm.add(panelButton, gbc);
        panelMain.add(panelForm, BorderLayout.NORTH);

        JPanel panelTableContainer = new JPanel(new BorderLayout(5, 5));
        panelTableContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(maroon),
                "Data Kursus",
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12),
                maroon
        ));

        JPanel panelSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelSearch.add(new JLabel("Pencarian"));
        txtPencarian = new JTextField(25);
        btnCari = new JButton("Cari");
        panelSearch.add(txtPencarian);
        panelSearch.add(btnCari);
        panelTableContainer.add(panelSearch, BorderLayout.NORTH);

        String[] columns = {"Kode", "Nama Kursus", "Kategori", "Level", "Durasi", "Biaya (Rp)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableKursus = new JTable(tableModel);
        panelTableContainer.add(new JScrollPane(tableKursus), BorderLayout.CENTER);

        panelMain.add(panelTableContainer, BorderLayout.CENTER);
        add(panelMain, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> prosesSimpan());
        btnUbah.addActionListener(e -> prosesUbah());
        btnHapus.addActionListener(e -> prosesHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadDataTabel(txtPencarian.getText().trim()));
        btnTutup.addActionListener(e -> dispose());

        tableKursus.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tableKursus.getSelectedRow();
                if (r != -1) {
                    txtKode.setText(tableModel.getValueAt(r, 0).toString());
                    txtKode.setEnabled(false);
                    txtNamaKursus.setText(tableModel.getValueAt(r, 1).toString());
                    cmbKategori.setSelectedItem(tableModel.getValueAt(r, 2).toString());
                    cmbLevel.setSelectedItem(tableModel.getValueAt(r, 3).toString());
                    txtDurasi.setText(tableModel.getValueAt(r, 4).toString());
                    txtBiaya.setText(tableModel.getValueAt(r, 5).toString());
                }
            }
        });
    }

    private void loadDataTabel(String keyword) {
        tableModel.setRowCount(0);
        String q = keyword.toLowerCase();
        for (Object[] r : masterRows) {
            if (q.isEmpty() || r[0].toString().toLowerCase().contains(q) || r[1].toString().toLowerCase().contains(q)) {
                tableModel.addRow(r);
            }
        }
    }

    private void prosesSimpan() {
        if (txtKode.getText().trim().isEmpty() || txtNamaKursus.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan Nama Kursus wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kat = cmbKategori.getSelectedIndex() == 0 ? "Pemrograman" : cmbKategori.getSelectedItem().toString();
        String lvl = cmbLevel.getSelectedIndex() == 0 ? "Dasar" : cmbLevel.getSelectedItem().toString();
        Object[] baru = {
            txtKode.getText().trim(),
            txtNamaKursus.getText().trim(),
            kat,
            lvl,
            txtDurasi.getText().trim(),
            txtBiaya.getText().trim()
        };
        Object[][] next = new Object[masterRows.length + 1][];
        System.arraycopy(masterRows, 0, next, 0, masterRows.length);
        next[masterRows.length] = baru;
        masterRows = next;
        JOptionPane.showMessageDialog(this, "Data kursus berhasil disimpan!");
        loadDataTabel("");
        resetForm();
    }

    private void prosesUbah() {
        if (txtKode.isEnabled()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu untuk mengubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kode = txtKode.getText().trim();
        String kat = cmbKategori.getSelectedIndex() == 0 ? "Pemrograman" : cmbKategori.getSelectedItem().toString();
        String lvl = cmbLevel.getSelectedIndex() == 0 ? "Dasar" : cmbLevel.getSelectedItem().toString();
        for (Object[] r : masterRows) {
            if (r[0].toString().equals(kode)) {
                r[1] = txtNamaKursus.getText().trim();
                r[2] = kat;
                r[3] = lvl;
                r[4] = txtDurasi.getText().trim();
                r[5] = txtBiaya.getText().trim();
                break;
            }
        }
        JOptionPane.showMessageDialog(this, "Data kursus berhasil diubah!");
        loadDataTabel("");
        resetForm();
    }

    private void prosesHapus() {
        if (txtKode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus data dengan Kode " + txtKode.getText() + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String kode = txtKode.getText().trim();
            java.util.List<Object[]> sisa = new java.util.ArrayList<>();
            for (Object[] r : masterRows) {
                if (!r[0].toString().equals(kode)) {
                    sisa.add(r);
                }
}
masterRows = sisa.toArray(new Object[0][]);
JOptionPane.showMessageDialog(this, "Data kursus berhasil dihapus!");
loadDataTabel("");
resetForm();
}
}
private void resetForm() {
txtKode.setText("");
txtKode.setEnabled(true);
txtNamaKursus.setText("");
cmbKategori.setSelectedIndex(0);
cmbLevel.setSelectedIndex(0);
txtDurasi.setText("");
txtBiaya.setText("");
txtDeskripsi.setText("");
txtPencarian.setText("");
tableKursus.clearSelection();
}
}