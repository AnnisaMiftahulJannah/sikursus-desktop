package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.User;
import util.UserSession;

public class LoginFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private JTextField txtUsername;
    private JPasswordField pwdPassword;
    private JToggleButton btnEyePassword;
    private char defaultEchoChar = '•';
    private JButton btnLogin;
    private JButton btnKeluar;
    private JLabel lblInfo;

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void initComponents() {
        setTitle("Login - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(430, 350);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        // Panel Utama dengan Padding
        JPanel panelMain = new JPanel();
        panelMain.setLayout(new BoxLayout(panelMain, BoxLayout.Y_AXIS));
        panelMain.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panelMain.setBackground(new Color(245, 245, 245));

        // 1. Judul Aplikasi
        JLabel lblTitle = new JLabel("SIKURSUS Desktop");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(128, 0, 64));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblTitle);
        panelMain.add(Box.createVerticalStrut(5));

        // Sub-judul
        JLabel lblSubTitle = new JLabel("Sistem Informasi Manajemen Kursus & Pelatihan");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubTitle.setForeground(Color.DARK_GRAY);
        lblSubTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblSubTitle);
        panelMain.add(Box.createVerticalStrut(15));

        // Info Text ("Masukkan akun SIKURSUS")
        lblInfo = new JLabel("Masukkan akun SIKURSUS");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblInfo.setForeground(Color.GRAY);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblInfo);
        panelMain.add(Box.createVerticalStrut(20));

        // Panel Form Input (Username & Password)
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username Label & Textfield
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelForm.add(lblUser, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelForm.add(txtUsername, gbc);

        // Password Label & PasswordField + Mata
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelForm.add(lblPass, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        pwdPassword = new JPasswordField(20);
        pwdPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        defaultEchoChar = pwdPassword.getEchoChar() == 0 ? '•' : pwdPassword.getEchoChar();

        btnEyePassword = new JToggleButton(createEyeIcon(false));
        btnEyePassword.setToolTipText("Tampilkan / Sembunyikan Password");
        btnEyePassword.setPreferredSize(new Dimension(34, pwdPassword.getPreferredSize().height));
        btnEyePassword.setBackground(Color.WHITE);
        btnEyePassword.setFocusPainted(false);
        btnEyePassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEyePassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 202, 216)),
                new EmptyBorder(2, 4, 2, 4)
        ));
        btnEyePassword.addActionListener(e -> {
            boolean terlihat = btnEyePassword.isSelected();
            pwdPassword.setEchoChar(terlihat ? (char) 0 : defaultEchoChar);
            btnEyePassword.setIcon(createEyeIcon(terlihat));
        });

        JPanel panelPasswordField = new JPanel(new BorderLayout(4, 0));
        panelPasswordField.setBackground(new Color(245, 245, 245));
        panelPasswordField.add(pwdPassword, BorderLayout.CENTER);
        panelPasswordField.add(btnEyePassword, BorderLayout.EAST);
        panelForm.add(panelPasswordField, gbc);

        panelForm.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(panelForm);
        panelMain.add(Box.createVerticalStrut(20));

        // Panel Tombol (Login Hijau, Keluar Merah)
        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panelButton.setBackground(new Color(245, 245, 245));

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(new Color(40, 167, 69));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(90, 30));

        btnKeluar = new JButton("Keluar");
        btnKeluar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnKeluar.setBackground(new Color(220, 53, 69));
        btnKeluar.setForeground(Color.WHITE);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setPreferredSize(new Dimension(90, 30));

        panelButton.add(btnLogin);
        panelButton.add(btnKeluar);
        panelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(panelButton);

        add(panelMain, BorderLayout.CENTER);

        // Event Listener Tombol
        btnLogin.addActionListener(this::btnLoginActionPerformed);
        btnKeluar.addActionListener(this::btnKeluarActionPerformed);
    }

    private Icon createEyeIcon(boolean eyeOpen) {
        int w = 18;
        int h = 14;
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(eyeOpen ? new Color(128, 0, 64) : new Color(60, 68, 78));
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

    private void resetPasswordVisibility() {
        pwdPassword.setEchoChar(defaultEchoChar);
        if (btnEyePassword != null) {
            btnEyePassword.setSelected(false);
            btnEyePassword.setIcon(createEyeIcon(false));
        }
    }

    private void btnLoginActionPerformed(ActionEvent evt) {
        String username = txtUsername.getText().trim();
        char[] password = pwdPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnLogin.setEnabled(false);

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal. Periksa username, password, atau status user.",
                        "Login Gagal",
                        JOptionPane.WARNING_MESSAGE);
                pwdPassword.setText("");
                resetPasswordVisibility();
                pwdPassword.requestFocus();
                return;
            }

            UserSession.setCurrentUser(user);
            dispose();
            SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengakses database: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            btnLogin.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void btnKeluarActionPerformed(ActionEvent evt) {
        int pilihan = JOptionPane.showConfirmDialog(this, "Tutup aplikasi SIKURSUS?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}