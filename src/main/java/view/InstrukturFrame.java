package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class InstrukturFrame extends JFrame {
    private JTextField txtId, txtNama, txtKeahlian, txtNoHp, txtEmail, txtPencarian;
    private JRadioButton rbLaki, rbPerempuan;
    private ButtonGroup bgJK;
    private JComboBox<String> cmbStatus;
    private JTextArea txtCatatan;
    private JButton btnSimpan, btnUbah, btnHapus, btnReset, btnTutup, btnCari;
    private JTable tableInstruktur;
    private DefaultTableModel tableModel;
    private Object[][] masterRows;

    public InstrukturFrame() {
        masterRows = new Object[][]{
            {"INS-01", "Budi Santoso", "L", "Java Desktop & Swing", "081234567890", "budi@sikursus.id", "Aktif"},
            {"INS-02", "Siti Rahma", "P", "Desain Basis Data SQL", "081298765432", "siti@sikursus.id", "Aktif"}
        };
        initComponents();
        setLocationRelativeTo(null);
        loadDataTabel("");
    }

    private void initComponents() {
        setTitle("SIKURSUS Desktop - Master Data Instruktur");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(750, 720);
        setLayout(new BorderLayout(10, 10));

        Color maroon = new Color(128, 0, 64);

        JPanel panelHeaderBanner = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelHeaderBanner.setBackground(maroon);
        JLabel lblTitle = new JLabel("Master Data Instruktur");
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
        panelForm.add(new JLabel("ID Instruktur"), gbc);
        txtId = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtId, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Nama Instruktur"), gbc);
        txtNama = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtNama, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Jenis Kelamin"), gbc);
        JPanel panelJK = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rbLaki = new JRadioButton("Laki-Laki");
        rbPerempuan = new JRadioButton("Perempuan");
        bgJK = new ButtonGroup();
        bgJK.add(rbLaki);
        bgJK.add(rbPerempuan);
        panelJK.add(rbLaki);
        panelJK.add(Box.createHorizontalStrut(15));
        panelJK.add(rbPerempuan);
        gbc.gridx = 1; panelForm.add(panelJK, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Bidang Keahlian"), gbc);
        txtKeahlian = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtKeahlian, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Nomor Hp"), gbc);
        txtNoHp = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtNoHp, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Email"), gbc);
        txtEmail = new JTextField(30);
        gbc.gridx = 1; panelForm.add(txtEmail, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Status"), gbc);
        cmbStatus = new JComboBox<>(new String[]{"-Pilih Status-", "Aktif", "Cuti", "Nonaktif"});
        gbc.gridx = 1; panelForm.add(cmbStatus, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Catatan"), gbc);
        txtCatatan = new JTextArea(3, 30);
        txtCatatan.setLineWrap(true);
        gbc.gridx = 1; panelForm.add(new JScrollPane(txtCatatan), gbc);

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
                "Data Instruktur",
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

        String[] columns = {"ID", "Nama", "JK", "Keahlian", "No HP", "Email", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableInstruktur = new JTable(tableModel);
        panelTableContainer.add(new JScrollPane(tableInstruktur), BorderLayout.CENTER);

        panelMain.add(panelTableContainer, BorderLayout.CENTER);
        add(panelMain, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> prosesSimpan());
        btnUbah.addActionListener(e -> prosesUbah());
        btnHapus.addActionListener(e -> prosesHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadDataTabel(txtPencarian.getText().trim()));
        btnTutup.addActionListener(e -> dispose());

        tableInstruktur.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tableInstruktur.getSelectedRow();
                if (r != -1) {
                    txtId.setText(tableModel.getValueAt(r, 0).toString());
                    txtId.setEnabled(false);
                    txtNama.setText(tableModel.getValueAt(r, 1).toString());
                    String jk = tableModel.getValueAt(r, 2).toString();
                    if ("L".equalsIgnoreCase(jk)) {
                        rbLaki.setSelected(true);
                    } else {
                        rbPerempuan.setSelected(true);
                    }
                    txtKeahlian.setText(tableModel.getValueAt(r, 3).toString());
                    txtNoHp.setText(tableModel.getValueAt(r, 4).toString());
                    txtEmail.setText(tableModel.getValueAt(r, 5).toString());
                    cmbStatus.setSelectedItem(tableModel.getValueAt(r, 6).toString());
                }
            }
        });
    }

    private void loadDataTabel(String keyword) {
        tableModel.setRowCount(0);
        String q = keyword.toLowerCase();
        for (Object[] r : masterRows) {
            String id = r[0].toString().toLowerCase();
            String nama = r[1].toString().toLowerCase();
            if (q.isEmpty() || id.contains(q) || nama.contains(q)) {
                tableModel.addRow(r);
            }
        }
    }

    private void prosesSimpan() {
        if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID dan Nama Instruktur wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = cmbStatus.getSelectedIndex() == 0 ? "Aktif" : cmbStatus.getSelectedItem().toString();
        Object[] baru = {
            txtId.getText().trim(),
            txtNama.getText().trim(),
            rbLaki.isSelected() ? "L" : "P",
            txtKeahlian.getText().trim(),
            txtNoHp.getText().trim(),
            txtEmail.getText().trim(),
            status
        };
        Object[][] next = new Object[masterRows.length + 1][];
        System.arraycopy(masterRows, 0, next, 0, masterRows.length);
        next[masterRows.length] = baru;
        masterRows = next;
        JOptionPane.showMessageDialog(this, "Data instruktur berhasil disimpan!");
        loadDataTabel("");
        resetForm();
    }

    private void prosesUbah() {
        if (txtId.isEnabled()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu untuk mengubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = txtId.getText().trim();
        String status = cmbStatus.getSelectedIndex() == 0 ? "Aktif" : cmbStatus.getSelectedItem().toString();
        for (Object[] r : masterRows) {
            if (r[0].toString().equals(id)) {
                r[1] = txtNama.getText().trim();
                r[2] = rbLaki.isSelected() ? "L" : "P";
r[3] = txtKeahlian.getText().trim();
r[4] = txtNoHp.getText().trim();
r[5] = txtEmail.getText().trim();
r[6] = status;
break;
}
}
JOptionPane.showMessageDialog(this, "Data instruktur berhasil diubah!");
loadDataTabel("");
resetForm();
}
private void prosesHapus() {
if (txtId.getText().trim().isEmpty()) {
JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
return;
}
int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus data dengan ID " + txtId.getText() + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
if (confirm == JOptionPane.YES_OPTION) {
String id = txtId.getText().trim();
java.util.List<Object[]> sisa = new java.util.ArrayList<>();
for (Object[] r : masterRows) {
if (!r[0].toString().equals(id)) {
sisa.add(r);
}
}
masterRows = sisa.toArray(new Object[0][]);
JOptionPane.showMessageDialog(this, "Data instruktur berhasil dihapus!");
loadDataTabel("");
resetForm();
}
}
private void resetForm() {
txtId.setText("");
txtId.setEnabled(true);
txtNama.setText("");
bgJK.clearSelection();
txtKeahlian.setText("");
txtNoHp.setText("");
txtEmail.setText("");
cmbStatus.setSelectedIndex(0);
txtCatatan.setText("");
txtPencarian.setText("");
tableInstruktur.clearSelection();
}
}
