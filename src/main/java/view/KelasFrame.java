package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class KelasFrame extends JFrame {
    private JTextField txtKodeKelas, txtJadwal, txtRuangan, txtKuota, txtPencarian;
    private JComboBox<String> cmbKursus, cmbInstruktur;
    private JTextArea txtKeterangan;
    private JButton btnSimpan, btnUbah, btnHapus, btnReset, btnTutup, btnCari;
    private JTable tableKelas;
    private DefaultTableModel tableModel;
    private Object[][] masterRows;

    public KelasFrame() {
        masterRows = new Object[][]{
            {"KLS-A", "Java Desktop & Swing", "Budi Santoso", "Senin & Rabu 19:00", "Lab 01", "25"},
            {"KLS-B", "Desain Basis Data SQL", "Siti Rahma", "Selasa & Kamis 19:00", "Lab 02", "20"}
        };
        initComponents();
        setLocationRelativeTo(null);
        loadDataTabel("");
    }

    private void initComponents() {
        setTitle("SIKURSUS Desktop - Master Data Kelas");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(750, 720);
        setLayout(new BorderLayout(10, 10));

        Color maroon = new Color(128, 0, 64);

        JPanel panelHeaderBanner = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelHeaderBanner.setBackground(maroon);
        JLabel lblTitle = new JLabel("Master Data Kelas");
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
        panelForm.add(new JLabel("Kode Kelas"), gbc);
        txtKodeKelas = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtKodeKelas, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Kursus"), gbc);
        cmbKursus = new JComboBox<>(new String[]{"-Pilih Kursus-", "Java Desktop & Swing", "Desain Basis Data SQL", "Web Programming", "UI/UX Design"});
        gbc.gridx = 1; panelForm.add(cmbKursus, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Instruktur"), gbc);
        cmbInstruktur = new JComboBox<>(new String[]{"-Pilih Instruktur-", "Budi Santoso", "Siti Rahma"});
        gbc.gridx = 1; panelForm.add(cmbInstruktur, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Jadwal"), gbc);
        txtJadwal = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtJadwal, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Ruangan"), gbc);
        txtRuangan = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtRuangan, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Kuota"), gbc);
        txtKuota = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtKuota, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Keterangan"), gbc);
        txtKeterangan = new JTextArea(3, 30);
        txtKeterangan.setLineWrap(true);
        gbc.gridx = 1; panelForm.add(new JScrollPane(txtKeterangan), gbc);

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
                "Data Kelas",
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

        String[] columns = {"Kode Kelas", "Kursus", "Instruktur", "Jadwal", "Ruangan", "Kuota"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableKelas = new JTable(tableModel);
        panelTableContainer.add(new JScrollPane(tableKelas), BorderLayout.CENTER);

        panelMain.add(panelTableContainer, BorderLayout.CENTER);
        add(panelMain, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> prosesSimpan());
        btnUbah.addActionListener(e -> prosesUbah());
        btnHapus.addActionListener(e -> prosesHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadDataTabel(txtPencarian.getText().trim()));
        btnTutup.addActionListener(e -> dispose());

        tableKelas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tableKelas.getSelectedRow();
                if (r != -1) {
                    txtKodeKelas.setText(tableModel.getValueAt(r, 0).toString());
                    txtKodeKelas.setEnabled(false);
                    cmbKursus.setSelectedItem(tableModel.getValueAt(r, 1).toString());
                    cmbInstruktur.setSelectedItem(tableModel.getValueAt(r, 2).toString());
                    txtJadwal.setText(tableModel.getValueAt(r, 3).toString());
                    txtRuangan.setText(tableModel.getValueAt(r, 4).toString());
                    txtKuota.setText(tableModel.getValueAt(r, 5).toString());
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
        if (txtKodeKelas.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode Kelas wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kursus = cmbKursus.getSelectedIndex() == 0 ? "Java Desktop & Swing" : cmbKursus.getSelectedItem().toString();
        String instruktur = cmbInstruktur.getSelectedIndex() == 0 ? "Budi Santoso" : cmbInstruktur.getSelectedItem().toString();
        Object[] baru = {
            txtKodeKelas.getText().trim(),
            kursus,
            instruktur,
            txtJadwal.getText().trim(),
            txtRuangan.getText().trim(),
            txtKuota.getText().trim()
        };
        Object[][] next = new Object[masterRows.length + 1][];
        System.arraycopy(masterRows, 0, next, 0, masterRows.length);
        next[masterRows.length] = baru;
        masterRows = next;
        JOptionPane.showMessageDialog(this, "Data kelas berhasil disimpan!");
        loadDataTabel("");
        resetForm();
    }

    private void prosesUbah() {
        if (txtKodeKelas.isEnabled()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu untuk mengubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kode = txtKodeKelas.getText().trim();
        String kursus = cmbKursus.getSelectedIndex() == 0 ? "Java Desktop & Swing" : cmbKursus.getSelectedItem().toString();
        String instruktur = cmbInstruktur.getSelectedIndex() == 0 ? "Budi Santoso" : cmbInstruktur.getSelectedItem().toString();
        for (Object[] r : masterRows) {
            if (r[0].toString().equals(kode)) {
                r[1] = kursus;
                r[2] = instruktur;
                r[3] = txtJadwal.getText().trim();
                r[4] = txtRuangan.getText().trim();
                r[5] = txtKuota.getText().trim();
                break;
            }
        }
        JOptionPane.showMessageDialog(this, "Data kelas berhasil diubah!");
        loadDataTabel("");
        resetForm();
    }

    private void prosesHapus() {
        if (txtKodeKelas.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus data dengan Kode Kelas " + txtKodeKelas.getText() + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String kode = txtKodeKelas.getText().trim();
            java.util.List<Object[]> sisa = new java.util.ArrayList<>();
for (Object[] r : masterRows) {
if (!r[0].toString().equals(kode)) {
sisa.add(r);
}
}
masterRows = sisa.toArray(new Object[0][]);
JOptionPane.showMessageDialog(this, "Data kelas berhasil dihapus!");
loadDataTabel("");
resetForm();
}
}
private void resetForm() {
txtKodeKelas.setText("");
txtKodeKelas.setEnabled(true);
cmbKursus.setSelectedIndex(0);
cmbInstruktur.setSelectedIndex(0);
txtJadwal.setText("");
txtRuangan.setText("");
txtKuota.setText("");
txtKeterangan.setText("");
txtPencarian.setText("");
tableKelas.clearSelection();
}
}