package view;

import dao.UserDAO;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.UserSession;

public class ProfilSayaFrame extends JFrame {

    private static final Color MAROON = new Color(128, 0, 64);
    private static final Color MAROON_HOVER = new Color(155, 10, 80);
    private static final Color BG_OUTER = new Color(245, 248, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(205, 218, 232);
    private static final Color TEXT_MUTED = new Color(110, 118, 129);

    private final UserDAO userDAO = new UserDAO();
    private User activeUser;
    private String selectedPhotoPath = "";

    private JLabel lblUsername;
    private JLabel lblRole;
    private JLabel lblStatusAkun;
    private JLabel lblFotoPreview;
    private JButton btnPilihFoto;

    private JTextField txtNamaLengkap;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JButton btnResetProfil;
    private JButton btnSimpanProfil;

    private JPasswordField pwdLama;
    private JPasswordField pwdBaru;
    private JPasswordField pwdKonfirmasi;
    private JToggleButton eyeLama;
    private JToggleButton eyeBaru;
    private JToggleButton eyeKonfirmasi;
    private char defaultEchoLama = '•';
    private char defaultEchoBaru = '•';
    private char defaultEchoKonfirmasi = '•';

    private JButton btnGantiPassword;
    private JButton btnLogout;

    public ProfilSayaFrame() {
        if (!UserSession.isLoggedIn()) {
            JOptionPane.showMessageDialog(null, "Silakan login terlebih dahulu.");
            new LoginFrame().setVisible(true);
            dispose();
            return;
        }
        initComponents();
        loadUserData();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setMinimumSize(new Dimension(760, 520));
        setLayout(new BorderLayout());

        JPanel outerWrapper = new JPanel(new BorderLayout(0, 12));
        outerWrapper.setBackground(BG_OUTER);
        outerWrapper.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(14, 14, 14, 14),
                BorderFactory.createLineBorder(BORDER_SOFT)
        ));

        outerWrapper.add(buildHeaderBanner(), BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.add(buildEditProfilCard());
        cardsPanel.add(buildGantiPasswordCard());
        outerWrapper.add(cardsPanel, BorderLayout.CENTER);

        outerWrapper.add(buildFooterBar(), BorderLayout.SOUTH);

        setContentPane(outerWrapper);
    }

    private JPanel buildHeaderBanner() {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(MAROON);
        banner.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblTitle = new JLabel("Profil Saya");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Kelola informasi akun, foto profil, dan keamanan password");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(245, 220, 232));

        titleBox.add(lblTitle);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(lblSub);

        JLabel lblBadge = new JLabel("SIKURSUS");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(MAROON);
        lblBadge.setBackground(new Color(255, 240, 246));
        lblBadge.setOpaque(true);
        lblBadge.setBorder(new EmptyBorder(5, 10, 5, 10));

        banner.add(titleBox, BorderLayout.WEST);
        banner.add(lblBadge, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildEditProfilCard() {
        JPanel card = createCard("Bagian A - Edit Profil");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel fotoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fotoPanel.setBackground(CARD_BG);

        lblFotoPreview = new JLabel("No Photo", SwingConstants.CENTER);
        lblFotoPreview.setPreferredSize(new Dimension(86, 86));
        lblFotoPreview.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFotoPreview.setForeground(TEXT_MUTED);
        lblFotoPreview.setBackground(new Color(248, 250, 252));
        lblFotoPreview.setOpaque(true);
        lblFotoPreview.setBorder(BorderFactory.createLineBorder(MAROON, 1));

        btnPilihFoto = createSecondaryButton("Pilih Foto Profil");
        btnPilihFoto.addActionListener(e -> choosePhoto());

        fotoPanel.add(lblFotoPreview);
        fotoPanel.add(btnPilihFoto);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        card.add(fotoPanel, gbc);

        gbc.gridwidth = 1;

        lblUsername = createValueLabel("-");
        lblRole = createRoleBadge();
        lblStatusAkun = createStatusBadge();

        int row = 1;
        row = addInfoRow(card, gbc, row, "Username", lblUsername);
        row = addInfoRow(card, gbc, row, "Role", lblRole);
        row = addInfoRow(card, gbc, row, "Status Akun", lblStatusAkun);

        txtNamaLengkap = createStyledTextField();
        txtEmail = createStyledTextField();
        txtNoHp = createStyledTextField();

        row = addInputRow(card, gbc, row, "Nama Lengkap", txtNamaLengkap);
        row = addInputRow(card, gbc, row, "Email", txtEmail);
        row = addInputRow(card, gbc, row, "Nomor HP", txtNoHp);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionPanel.setBackground(CARD_BG);

        btnResetProfil = createSecondaryButton("Reset");
        btnResetProfil.addActionListener(e -> resetProfilForm());

        btnSimpanProfil = createPrimaryButton("Simpan Perubahan");
        btnSimpanProfil.addActionListener(e -> handleSimpanProfil());

        actionPanel.add(btnResetProfil);
        actionPanel.add(btnSimpanProfil);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 2, 4, 6);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        card.add(actionPanel, gbc);

        gbc.gridy = row + 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        card.add(Box.createVerticalGlue(), gbc);

        return card;
    }

    private JPanel buildGantiPasswordCard() {
        JPanel card = createCard("Bagian B - Ganti Password");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        pwdLama = createStyledPasswordField();
        pwdBaru = createStyledPasswordField();
        pwdKonfirmasi = createStyledPasswordField();

        defaultEchoLama = pwdLama.getEchoChar() == 0 ? '•' : pwdLama.getEchoChar();
        defaultEchoBaru = pwdBaru.getEchoChar() == 0 ? '•' : pwdBaru.getEchoChar();
        defaultEchoKonfirmasi = pwdKonfirmasi.getEchoChar() == 0 ? '•' : pwdKonfirmasi.getEchoChar();

        eyeLama = createEyeToggle(pwdLama, defaultEchoLama);
        eyeBaru = createEyeToggle(pwdBaru, defaultEchoBaru);
        eyeKonfirmasi = createEyeToggle(pwdKonfirmasi, defaultEchoKonfirmasi);

        int row = 0;
        row = addPasswordRow(card, gbc, row, "Password Lama", pwdLama, eyeLama);
        row = addPasswordRow(card, gbc, row, "Password Baru", pwdBaru, eyeBaru);
        row = addPasswordRow(card, gbc, row, "Konfirmasi Baru", pwdKonfirmasi, eyeKonfirmasi);

        JLabel lblHint = new JLabel("<html><i>* Password baru wajib diisi, tidak boleh sama dengan password lama, dan cocok dengan konfirmasi.</i></html>");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(TEXT_MUTED);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        card.add(lblHint, gbc);

        btnGantiPassword = createPrimaryButton("Ganti Password");
        btnGantiPassword.addActionListener(e -> handleGantiPassword());

        gbc.gridy = row++;
        gbc.insets = new Insets(10, 6, 4, 6);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        card.add(btnGantiPassword, gbc);

        gbc.gridy = row;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        card.add(Box.createVerticalGlue(), gbc);

        return card;
    }

    private JPanel buildFooterBar() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        btnLogout = createSecondaryButton("Logout");
        btnLogout.setForeground(MAROON);
        btnLogout.addActionListener(e -> handleLogout());

        JButton btnTutup = createSecondaryButton("Tutup");
        btnTutup.addActionListener(e -> dispose());

        footer.add(btnLogout);
        footer.add(btnTutup);
        return footer;
    }

    private JPanel createCard(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                BorderFactory.createCompoundBorder(
                        new EmptyBorder(10, 12, 10, 12),
                        BorderFactory.createTitledBorder(
                                BorderFactory.createLineBorder(new Color(225, 232, 240)),
                                title,
                                TitledBorder.LEFT,
                                TitledBorder.TOP,
                                new Font("Segoe UI", Font.BOLD, 13),
                                MAROON
                        )
                )
        ));
        return panel;
    }

    private int addInfoRow(JPanel parent, GridBagConstraints gbc, int row, String label, JComponent valueComp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_MUTED);
        lbl.setPreferredSize(new Dimension(115, 24));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        parent.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = valueComp instanceof JLabel && !(valueComp instanceof JTextField)
                ? GridBagConstraints.NONE
                : GridBagConstraints.HORIZONTAL;
        parent.add(valueComp, gbc);

        return row + 1;
    }

    private int addInputRow(JPanel parent, GridBagConstraints gbc, int row, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(45, 52, 60));
        lbl.setPreferredSize(new Dimension(115, 28));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        parent.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        parent.add(field, gbc);

        return row + 1;
    }

    private int addPasswordRow(JPanel parent, GridBagConstraints gbc, int row,
                               String label, JPasswordField pwdField, JToggleButton btnEye) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(45, 52, 60));
        lbl.setPreferredSize(new Dimension(115, 28));

        JPanel fieldWithEye = new JPanel(new BorderLayout(4, 0));
        fieldWithEye.setBackground(CARD_BG);
        fieldWithEye.add(pwdField, BorderLayout.CENTER);
        fieldWithEye.add(btnEye, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        parent.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        parent.add(fieldWithEye, gbc);

        return row + 1;
    }

    private JToggleButton createEyeToggle(JPasswordField targetField, char hiddenEchoChar) {
        JToggleButton btnEye = new JToggleButton(createEyeIcon(false));
        btnEye.setToolTipText("Tampilkan / Sembunyikan Password");
        btnEye.setPreferredSize(new Dimension(34, 30));
        btnEye.setBackground(Color.WHITE);
        btnEye.setFocusPainted(false);
        btnEye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEye.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 202, 216)),
                new EmptyBorder(2, 4, 2, 4)
        ));

        btnEye.addActionListener(e -> {
            boolean terlihat = btnEye.isSelected();
            targetField.setEchoChar(terlihat ? (char) 0 : hiddenEchoChar);
            btnEye.setIcon(createEyeIcon(terlihat));
        });

        return btnEye;
    }

    private Icon createEyeIcon(boolean eyeOpen) {
        int w = 18;
        int h = 14;
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(eyeOpen ? MAROON : new Color(60, 68, 78));
                g2.setStroke(new BasicStroke(1.5f));

                int cx = x + w / 2;
                int cy = y + h / 2;

                g2.drawArc(x + 1, y + 1, w - 2, h - 2, 0, 180);
                g2.drawArc(x + 1, y + 1, w - 2, h - 2, 180, 180);
                g2.fillOval(cx - 2, cy - 2, 5, 5);

                if (!eyeOpen) {
                    g2.drawLine(x + 2, y + h - 2, x + w - 2, y + 2);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return w;
            }

            @Override
            public int getIconHeight() {
                return h;
            }
        };
    }

    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(30, 35, 42));
        return lbl;
    }

    private JLabel createRoleBadge() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(MAROON);
        lbl.setBackground(new Color(252, 232, 241));
        lbl.setOpaque(true);
        lbl.setBorder(new EmptyBorder(3, 8, 3, 8));
        return lbl;
    }

    private JLabel createStatusBadge() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setOpaque(true);
        lbl.setBorder(new EmptyBorder(3, 8, 3, 8));
        return lbl;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setPreferredSize(new Dimension(180, 30));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 202, 216)),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pf.setPreferredSize(new Dimension(180, 30));
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 202, 216)),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return pf;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(MAROON);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(MAROON_HOVER);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(MAROON);
            }
        });
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(45, 52, 60));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(185, 198, 212)),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadUserData() {
        User sessionUser = UserSession.getCurrentUser();
        try {
            User fresh = userDAO.findById(sessionUser.getIdUser());
            activeUser = (fresh != null) ? fresh : sessionUser;
        } catch (SQLException ex) {
            activeUser = sessionUser;
            JOptionPane.showMessageDialog(this, "Gagal memuat data terbaru: " + ex.getMessage());
        }

        lblUsername.setText(nullToEmpty(activeUser.getUsername()));
        lblRole.setText(nullToEmpty(activeUser.getRole()));

        boolean aktif = activeUser.isAktif();
        lblStatusAkun.setText(aktif ? "Aktif" : "Nonaktif");
        if (aktif) {
            lblStatusAkun.setForeground(new Color(22, 101, 52));
            lblStatusAkun.setBackground(new Color(220, 252, 231));
        } else {
            lblStatusAkun.setForeground(new Color(153, 27, 27));
            lblStatusAkun.setBackground(new Color(254, 226, 226));
        }

        resetProfilForm();
    }

    private void resetProfilForm() {
        if (activeUser == null) {
            return;
        }
        txtNamaLengkap.setText(nullToEmpty(activeUser.getNamaLengkap()));
        txtEmail.setText(nullToEmpty(activeUser.getEmail()));
        txtNoHp.setText(nullToEmpty(activeUser.getNoHp()));

        selectedPhotoPath = nullToEmpty(activeUser.getFotoProfil());
        renderPhotoPreview(selectedPhotoPath);
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            selectedPhotoPath = file.getAbsolutePath();
            renderPhotoPreview(selectedPhotoPath);
        }
    }

    private void renderPhotoPreview(String path) {
        if (path == null || path.isBlank()) {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("No Photo");
            return;
        }
        File file = new File(path);
        if (!file.exists()) {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("Foto");
            return;
        }
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(86, 86, Image.SCALE_SMOOTH);
        lblFotoPreview.setText("");
        lblFotoPreview.setIcon(new ImageIcon(scaled));
    }

    private void handleSimpanProfil() {
        String nama = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong.");
            return;
        }

        activeUser.setNamaLengkap(nama);
        activeUser.setEmail(email);
        activeUser.setNoHp(noHp);
        activeUser.setFotoProfil(selectedPhotoPath);

        try {
            boolean ok = userDAO.updateProfil(activeUser);
            if (ok) {
                UserSession.setCurrentUser(activeUser);
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.");
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, "Tidak ada perubahan yang tersimpan.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan profil: " + ex.getMessage());
        }
    }

    private void handleGantiPassword() {
        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konfirmasi = pwdKonfirmasi.getPassword();

        try {
            if (baru.length == 0) {
                throw new IllegalArgumentException("Password baru tidak boleh kosong.");
            }
            if (!Arrays.equals(baru, konfirmasi)) {
                throw new IllegalArgumentException("Konfirmasi password baru tidak sama.");
            }

            userDAO.gantiPassword(activeUser.getIdUser(), lama, baru);
            JOptionPane.showMessageDialog(this, "Password berhasil diganti. Silakan logout lalu login ulang.");
            clearPasswordFields();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengganti password: " + ex.getMessage());
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }

    private void clearPasswordFields() {
        pwdLama.setText("");
        pwdBaru.setText("");
        pwdKonfirmasi.setText("");

        pwdLama.setEchoChar(defaultEchoLama);
        pwdBaru.setEchoChar(defaultEchoBaru);
        pwdKonfirmasi.setEchoChar(defaultEchoKonfirmasi);

        if (eyeLama != null) {
            eyeLama.setSelected(false);
            eyeLama.setIcon(createEyeIcon(false));
        }
        if (eyeBaru != null) {
            eyeBaru.setSelected(false);
            eyeBaru.setIcon(createEyeIcon(false));
        }
        if (eyeKonfirmasi != null) {
            eyeKonfirmasi.setSelected(false);
            eyeKonfirmasi.setIcon(createEyeIcon(false));
        }
    }

    private void handleLogout() {
        UserSession.clear();
        new LoginFrame().setVisible(true);
        dispose();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}