package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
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

    // Palet Warna Diselaraskan dengan Dashboard SIKURSUS
    private final Color COLOR_MAROON_DARK = new Color(102, 0, 51);    // Maroon Pekat (Navbar Dashboard)
    private final Color COLOR_MAROON_MAIN = new Color(138, 0, 69);    // Maroon Utama (Banner Dashboard)
    private final Color COLOR_PINK_SOFT = new Color(250, 238, 244);   // Pink Lembut (Card Header Dashboard)
    private final Color COLOR_BG_TOP = new Color(252, 244, 248);      // Gradasi Latar Atas
    private final Color COLOR_BG_BOTTOM = new Color(238, 224, 235);   // Gradasi Latar Bawah
    private final Color COLOR_DANGER = new Color(210, 48, 65);        // Merah Tombol Keluar
    private final Color COLOR_BORDER_IDLE = new Color(218, 195, 208); // Border Halus Bernuansa Maroon

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void initComponents() {
        setTitle("Login - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(470, 530);
        setResizable(false);
        setLayout(new BorderLayout());

        // Panel Latar Belakang Gradasi Hangat + Lingkaran Dekoratif (Ala Referensi & Dashboard)
        JPanel panelBackground = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradasi latar belakang utama
                GradientPaint bgGrad = new GradientPaint(0, 0, COLOR_BG_TOP, getWidth(), getHeight(), COLOR_BG_BOTTOM);
                g2.setPaint(bgGrad);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Dekorasi lingkaran gradasi di pojok (gaya gambar referensi)
                g2.setColor(new Color(138, 0, 69, 24));
                g2.fillOval(-70, -70, 240, 240);

                g2.setColor(new Color(180, 30, 100, 18));
                g2.fillOval(getWidth() - 140, -40, 200, 200);

                g2.setColor(new Color(102, 0, 51, 22));
                g2.fillOval(getWidth() - 150, getHeight() - 150, 230, 230);

                g2.dispose();
            }
        };
        panelBackground.setLayout(new GridBagLayout());
        panelBackground.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Kartu Putih Utama di Tengah (Senada dengan Card di Dashboard)
        JPanel cardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Bayangan kartu lembut
                g2.setColor(new Color(102, 0, 51, 22));
                g2.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 8, 28, 28);

                // Isi kartu putih bersih
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(2, 2, getWidth() - 6, getHeight() - 6, 26, 26);

                // Aksen pita warna lembut di bagian atas kartu
                Shape clip = new RoundRectangle2D.Double(2, 2, getWidth() - 6, getHeight() - 6, 26, 26);
                g2.setClip(clip);
                GradientPaint topStrip = new GradientPaint(0, 0, COLOR_MAROON_DARK, getWidth(), 0, COLOR_MAROON_MAIN);
                g2.setPaint(topStrip);
                g2.fillRect(2, 2, getWidth() - 6, 8);
                g2.setClip(null);

                // Garis tepi maroon tipis (seperti card di dashboard)
                g2.setColor(new Color(138, 0, 69, 55));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(2, 2, getWidth() - 6, getHeight() - 6, 26, 26);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(new EmptyBorder(26, 32, 28, 32));
        cardPanel.setPreferredSize(new Dimension(390, 455));

        // 0. Logo Emblem Gradasi Maroon (Gaya Modern 3D Minimalis)
        JPanel logoBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Lingkaran luar lembut
                g2.setColor(COLOR_PINK_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);

                // Lingkaran dalam gradasi maroon
                GradientPaint badgeGrad = new GradientPaint(6, 6, COLOR_MAROON_MAIN, getWidth() - 6, getHeight() - 6, COLOR_MAROON_DARK);
                g2.setPaint(badgeGrad);
                g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 20, 20);

                // Ikon Toga Wisuda Putih di Tengah
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int[] xPoints = {cx - 14, cx, cx + 14, cx};
                int[] yPoints = {cy - 3, cy - 10, cy - 3, cy + 4};
                g2.fillPolygon(xPoints, yPoints, 4);
                g2.drawArc(cx - 9, cy + 1, 18, 9, 180, 180);
                g2.drawLine(cx + 12, cy - 2, cx + 12, cy + 8);

                g2.dispose();
            }
        };
        logoBadge.setOpaque(false);
        logoBadge.setPreferredSize(new Dimension(68, 68));
        logoBadge.setMaximumSize(new Dimension(68, 68));
        logoBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(logoBadge);
        cardPanel.add(Box.createVerticalStrut(14));

        // 1. Judul Aplikasi
        JLabel lblTitle = new JLabel("SIKURSUS Desktop");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(COLOR_MAROON_DARK);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(lblTitle);
        cardPanel.add(Box.createVerticalStrut(4));

        // Sub-judul
        JLabel lblSubTitle = new JLabel("Sistem Informasi Manajemen Kursus & Pelatihan");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubTitle.setForeground(new Color(95, 85, 92));
        lblSubTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(lblSubTitle);
        cardPanel.add(Box.createVerticalStrut(12));

        // Badge Info Text ("Masukkan akun SIKURSUS")
        lblInfo = new JLabel("  Masukkan akun SIKURSUS  ");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblInfo.setForeground(COLOR_MAROON_MAIN);
        lblInfo.setOpaque(true);
        lblInfo.setBackground(COLOR_PINK_SOFT);
        lblInfo.setBorder(new EmptyBorder(4, 10, 4, 10));
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(lblInfo);
        cardPanel.add(Box.createVerticalStrut(18));

        // Panel Form Input (Username & Password)
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 0, 3, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Username Label
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(COLOR_MAROON_DARK);
        panelForm.add(lblUser, gbc);

        // Username Input Wrapper
        gbc.gridx = 0;
        gbc.gridy = 1;
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsername.setBorder(new EmptyBorder(8, 8, 8, 10));
        txtUsername.setOpaque(false);

        RoundedInputPanel userFieldWrapper = new RoundedInputPanel(txtUsername);
        JLabel iconUser = new JLabel(createUserIcon());
        iconUser.setBorder(new EmptyBorder(0, 12, 0, 2));
        userFieldWrapper.add(iconUser, BorderLayout.WEST);
        userFieldWrapper.add(txtUsername, BorderLayout.CENTER);
        panelForm.add(userFieldWrapper, gbc);

        // Jarak antar field
        gbc.gridy = 2;
        panelForm.add(Box.createVerticalStrut(8), gbc);

        // Password Label
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(COLOR_MAROON_DARK);
        panelForm.add(lblPass, gbc);

        // Password Input Wrapper + Mata
        gbc.gridx = 0;
        gbc.gridy = 4;
        pwdPassword = new JPasswordField(20);
        pwdPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));

pwdPassword.setBorder(new EmptyBorder(8, 8, 8, 6));
pwdPassword.setOpaque(false);
defaultEchoChar = pwdPassword.getEchoChar() == 0 ? '•' : pwdPassword.getEchoChar();
btnEyePassword = new JToggleButton(createEyeIcon(false));
btnEyePassword.setToolTipText("Tampilkan / Sembunyikan Password");
btnEyePassword.setPreferredSize(new Dimension(38, 36));
btnEyePassword.setContentAreaFilled(false);
btnEyePassword.setBorderPainted(false);
btnEyePassword.setFocusPainted(false);
btnEyePassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
btnEyePassword.addActionListener(e -> {
boolean terlihat = btnEyePassword.isSelected();
pwdPassword.setEchoChar(terlihat ? (char) 0 : defaultEchoChar);
btnEyePassword.setIcon(createEyeIcon(terlihat));
});
RoundedInputPanel panelPasswordField = new RoundedInputPanel(pwdPassword);
JLabel iconLock = new JLabel(createLockIcon());
iconLock.setBorder(new EmptyBorder(0, 12, 0, 2));
panelPasswordField.add(iconLock, BorderLayout.WEST);
panelPasswordField.add(pwdPassword, BorderLayout.CENTER);
panelPasswordField.add(btnEyePassword, BorderLayout.EAST);
panelForm.add(panelPasswordField, gbc);
panelForm.setAlignmentX(Component.CENTER_ALIGNMENT);
cardPanel.add(panelForm);
cardPanel.add(Box.createVerticalStrut(24));
// Panel Tombol (Login Gradasi Maroon Senada Dashboard, Keluar Merah Soft)
JPanel panelButton = new JPanel(new GridLayout(1, 2, 12, 0));
panelButton.setOpaque(false);
panelButton.setMaximumSize(new Dimension(340, 42));
btnLogin = createGradientButton("Login", COLOR_MAROON_MAIN, COLOR_MAROON_DARK);
btnKeluar = createGradientButton("Keluar", COLOR_DANGER, new Color(175, 35, 50));
panelButton.add(btnLogin);
panelButton.add(btnKeluar);
panelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
cardPanel.add(panelButton);
panelBackground.add(cardPanel);
add(panelBackground, BorderLayout.CENTER);
// Event Listener Tombol (Struktur Logika Tetap Sama)
btnLogin.addActionListener(this::btnLoginActionPerformed);
btnKeluar.addActionListener(this::btnKeluarActionPerformed);
}
// Panel Input Membulat dengan Efek Fokus Maroon
private class RoundedInputPanel extends JPanel {
private boolean focused = false;
public RoundedInputPanel(JComponent inputComponent) {
super(new BorderLayout());
setOpaque(false);
setPreferredSize(new Dimension(320, 42));
inputComponent.addFocusListener(new FocusAdapter() {
@Override
public void focusGained(FocusEvent e) {
focused = true;
repaint();
}
@Override
public void focusLost(FocusEvent e) {
focused = false;
repaint();
}
});
}
@Override
protected void paintComponent(Graphics g) {
Graphics2D g2 = (Graphics2D) g.create();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
// Latar putih / pink sangat lembut saat aktif
g2.setColor(focused ? new Color(255, 250, 252) : new Color(250, 247, 249));
g2.fill(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 20, 20));
// Border maroon menyala saat aktif
g2.setColor(focused ? COLOR_MAROON_MAIN : COLOR_BORDER_IDLE);
g2.setStroke(new BasicStroke(focused ? 1.6f : 1.2f));
g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 20, 20));
g2.dispose();
super.paintComponent(g);
}
}
// Tombol Membulat dengan Gradasi Warna & Hover
private JButton createGradientButton(String text, Color colorStart, Color colorEnd) {
JButton btn = new JButton(text) {
private boolean hovered = false;
{
addMouseListener(new MouseAdapter() {
@Override
public void mouseEntered(MouseEvent e) {
hovered = true;
repaint();
}
@Override
public void mouseExited(MouseEvent e) {
hovered = false;
repaint();
}
});
}
@Override
protected void paintComponent(Graphics g) {
Graphics2D g2 = (Graphics2D) g.create();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
Color c1 = hovered && isEnabled() ? colorEnd : colorStart;
Color c2 = hovered && isEnabled() ? colorStart : colorEnd;
GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
g2.setPaint(gp);
g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));
g2.dispose();
super.paintComponent(g);
}
};
btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
btn.setForeground(Color.WHITE);
btn.setContentAreaFilled(false);
btn.setBorderPainted(false);
btn.setFocusPainted(false);
btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
btn.setPreferredSize(new Dimension(120, 40));
return btn;
}
private Icon createUserIcon() {
int w = 16, h = 16;
return new Icon() {
@Override
public void paintIcon(Component c, Graphics g, int x, int y) {
Graphics2D g2 = (Graphics2D) g.create();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
g2.setColor(COLOR_MAROON_MAIN);
g2.setStroke(new BasicStroke(1.5f));
g2.drawOval(x + 4, y + 1, 7, 7);
g2.drawArc(x + 1, y + 9, 13, 9, 0, 180);
g2.dispose();
}
@Override
public int getIconWidth() { return w; }
@Override
public int getIconHeight() { return h; }
};
}
private Icon createLockIcon() {
int w = 16, h = 16;
return new Icon() {
@Override
public void paintIcon(Component c, Graphics g, int x, int y) {
Graphics2D g2 = (Graphics2D) g.create();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
g2.setColor(COLOR_MAROON_MAIN);
g2.setStroke(new BasicStroke(1.5f));
g2.drawRoundRect(x + 2, y + 7, 11, 8, 3, 3);
g2.drawArc(x + 4, y + 1, 7, 9, 0, 180);
g2.dispose();
}
@Override
public int getIconWidth() { return w; }
@Override
public int getIconHeight() { return h; }
};
}
private Icon createEyeIcon(boolean eyeOpen) {
int w = 18;
int h = 14;
return new Icon() {
@Override
public void paintIcon(Component c, Graphics g, int x, int y) {
Graphics2D g2 = (Graphics2D) g.create();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
g2.setColor(eyeOpen ? COLOR_MAROON_DARK : new Color(145, 95, 120));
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
public int getIconWidth() { return w; }
@Override
public int getIconHeight() { return h; }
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