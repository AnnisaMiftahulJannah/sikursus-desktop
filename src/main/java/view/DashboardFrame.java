package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.function.Supplier;
import javax.swing.*;
import model.User;
import report.ReportService;
import util.UserSession;
import util.WindowManager;

public class DashboardFrame extends JFrame {
    private JLabel lblUser;
    private JLabel lblRole;
    private JLabel lblAvatar;
    private JLabel lblHeroGreeting;
    private JLabel lblHeroRoleBadge;
    private JLabel lblStatAkses;
    private JLabel lblStatStatus;

    private JMenu menuMaster;
    private JMenu menuTransaksi;
    private JMenu menuLaporan;
    private JMenu menuKeluar;

    private JMenuItem miPeserta;
    private JMenuItem miInstruktur;
    private JMenuItem miKursus;
    private JMenuItem miKelas;

    private JMenuItem miPendaftaran;
    private JMenuItem miPembayaran;
    private JMenuItem miKehadiran;

    private JMenuItem miLaporanPeserta;
    private JMenuItem miLaporanPendaftaran;
    private JMenuItem miLaporanPembayaran;

    private JMenuItem miLogout;
    private JMenuItem miTutup;

    public DashboardFrame() {
        initComponents();
        setLocationRelativeTo(null);
        applySession();
    }

    private void initComponents() {
        setTitle("Dashboard - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(880, 560);
        setLayout(new BorderLayout());

        Color maroon = new Color(128, 0, 64);
        Color maroonDark = new Color(92, 0, 46);
        Color canvasBg = new Color(246, 243, 246);
        Color softRose = new Color(252, 244, 248);
        Color borderSoft = new Color(224, 204, 214);

        UIManager.put("MenuItem.selectionBackground", new Color(246, 224, 235));
        UIManager.put("MenuItem.selectionForeground", maroon);

        // 1. Top Navigation Bar (Menu di Tengah + Profil & Foto di Ujung Kanan)
        JPanel topHeaderBar = new JPanel(new BorderLayout(12, 0));
        topHeaderBar.setBackground(maroon);
        topHeaderBar.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        // Kiri: Brand SIKURSUS
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);

        JLabel lblBrand = new JLabel("SIKURSUS");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBrand.setForeground(Color.WHITE);
        JLabel lblBrandSub = new JLabel("Desktop Edition");
        lblBrandSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblBrandSub.setForeground(new Color(240, 208, 222));
        brandPanel.add(lblBrand);
        brandPanel.add(lblBrandSub);
        topHeaderBar.add(brandPanel, BorderLayout.WEST);

        // Tengah: Menu Bar sejajar di tengah
        JPanel centerMenuWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        centerMenuWrap.setOpaque(false);

        JMenuBar menuBar = new JMenuBar();
        menuBar.setOpaque(false);
        menuBar.setBorder(BorderFactory.createEmptyBorder());

        menuMaster = createTopMenu("Master");
        miPeserta = new JMenuItem("Peserta");
        miInstruktur = new JMenuItem("Instruktur");
        miKursus = new JMenuItem("Kursus");
        miKelas = new JMenuItem("Kelas");

        miPeserta.setIcon(loadIcon("/icons/peserta.png"));
        miInstruktur.setIcon(loadIcon("/icons/instruktur.png"));
        miKursus.setIcon(loadIcon("/icons/kursus.png"));
        miKelas.setIcon(loadIcon("/icons/kelas.png"));
        miPeserta.setIconTextGap(10);
        miInstruktur.setIconTextGap(10);
        miKursus.setIconTextGap(10);
        miKelas.setIconTextGap(10);

        menuMaster.add(miPeserta);
        menuMaster.add(miInstruktur);
        menuMaster.add(miKursus);
        menuMaster.add(miKelas);

        menuTransaksi = createTopMenu("Transaksi");
        miPendaftaran = new JMenuItem("Pendaftaran");
        miPembayaran = new JMenuItem("Pembayaran");
        miKehadiran = new JMenuItem("Kehadiran");
        menuTransaksi.add(miPendaftaran);
        menuTransaksi.add(miPembayaran);
        menuTransaksi.add(miKehadiran);

        menuLaporan = createTopMenu("Laporan");
        miLaporanPeserta = new JMenuItem("Laporan Peserta");
        miLaporanPendaftaran = new JMenuItem("Laporan Pendaftaran");
        miLaporanPembayaran = new JMenuItem("Laporan Pembayaran");
        menuLaporan.add(miLaporanPeserta);
        menuLaporan.add(miLaporanPendaftaran);
        menuLaporan.add(miLaporanPembayaran);

        menuKeluar = createTopMenu("Keluar");
        miLogout = new JMenuItem("Logout");
        miTutup = new JMenuItem("Tutup Aplikasi");
        menuKeluar.add(miLogout);
        menuKeluar.addSeparator();
        menuKeluar.add(miTutup);

        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        menuBar.add(menuKeluar);
        centerMenuWrap.add(menuBar);
        topHeaderBar.add(centerMenuWrap, BorderLayout.CENTER);

        // Kanan: Info User, Role, dan Foto Profil Bulat (/icons/profil.jpg)
        JPanel profilePill = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        profilePill.setBackground(maroonDark);
        profilePill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(176, 84, 126)),
                BorderFactory.createEmptyBorder(3, 10, 3, 6)
        ));
        profilePill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel userTextPanel = new JPanel();
        userTextPanel.setLayout(new BoxLayout(userTextPanel, BoxLayout.Y_AXIS));
        userTextPanel.setOpaque(false);

        lblUser = new JLabel("admin");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(Color.WHITE);
        lblUser.setAlignmentX(Component.RIGHT_ALIGNMENT);

        lblRole = new JLabel("Role: ADMIN");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblRole.setForeground(new Color(244, 210, 224));
        lblRole.setAlignmentX(Component.RIGHT_ALIGNMENT);

        userTextPanel.add(lblUser);
        userTextPanel.add(lblRole);

        lblAvatar = new JLabel(loadCircularAvatar(34, new Color(250, 232, 240), maroon));
        profilePill.add(userTextPanel);
        profilePill.add(lblAvatar);
        profilePill.setToolTipText("Klik untuk membuka Profil Saya");

        Color pillNormal = maroonDark;
        Color pillHover = new Color(156, 28, 86);
        Color pillPress = new Color(74, 0, 36);
        profilePill.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                profilePill.setBackground(pillHover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                profilePill.setBackground(pillNormal);
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                profilePill.setBackground(pillPress);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                profilePill.setBackground(pillHover);
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                bukaFrame("Profil Saya", ProfilSayaFrame.class, ProfilSayaFrame::new);
            }
        });
        topHeaderBar.add(profilePill, BorderLayout.EAST);

        add(topHeaderBar, BorderLayout.NORTH);

        // 2. Konten Utama Dashboard
        JPanel mainCanvas = new JPanel(new BorderLayout(0, 16));
        mainCanvas.setBackground(canvasBg);
        mainCanvas.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel heroBanner = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, maroon, getWidth(), getHeight(), new Color(172, 42, 98));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        heroBanner.setOpaque(false);
        heroBanner.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel heroLeft = new JPanel();
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));
        heroLeft.setOpaque(false);

        lblHeroGreeting = new JLabel("Selamat datang kembali, admin");
        lblHeroGreeting.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHeroGreeting.setForeground(Color.WHITE);

        JLabel lblHeroDesc = new JLabel("Kelola data master, transaksi kursus, dan laporan SIKURSUS Desktop dari satu layar.");
        lblHeroDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHeroDesc.setForeground(new Color(248, 225, 236));

        heroLeft.add(lblHeroGreeting);
        heroLeft.add(Box.createVerticalStrut(5));
        heroLeft.add(lblHeroDesc);

        lblHeroRoleBadge = new JLabel("MODE ADMIN");
        lblHeroRoleBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblHeroRoleBadge.setForeground(maroon);
        lblHeroRoleBadge.setBackground(Color.WHITE);
        lblHeroRoleBadge.setOpaque(true);
        lblHeroRoleBadge.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        JPanel heroRight = new JPanel(new GridBagLayout());
        heroRight.setOpaque(false);
        heroRight.add(lblHeroRoleBadge);

        heroBanner.add(heroLeft, BorderLayout.CENTER);
        heroBanner.add(heroRight, BorderLayout.EAST);
        mainCanvas.add(heroBanner, BorderLayout.NORTH);

JPanel middleGrid = new JPanel(new BorderLayout(0, 16));
middleGrid.setOpaque(false);
JPanel cardRow = new JPanel(new GridLayout(1, 3, 14, 0));
cardRow.setOpaque(false);
lblStatAkses = new JLabel("Penuh (Admin)");
lblStatStatus = new JLabel("Sesi Aktif");
JLabel lblStatLaporan = new JLabel("3 Jenis Laporan");
cardRow.add(createMetricCard("HAK AKSES MENU", lblStatAkses, "Master, Transaksi, Laporan & Profil", maroon));
cardRow.add(createMetricCard("STATUS PENGGUNA", lblStatStatus, "Terhubung lewat UserSession", maroon));
cardRow.add(createMetricCard("PUSAT LAPORAN", lblStatLaporan, "Peserta, Pendaftaran & Pembayaran", maroon));
middleGrid.add(cardRow, BorderLayout.NORTH);
JPanel bottomSplit = new JPanel(new GridLayout(1, 2, 14, 0));
bottomSplit.setOpaque(false);
JPanel panelModul = createInfoPanel("Struktur Menu Utama", maroon, borderSoft, Color.WHITE);
panelModul.add(createBulletRow("Master", "Peserta, Instruktur, Kursus, dan Kelas."));
panelModul.add(Box.createVerticalStrut(8));
panelModul.add(createBulletRow("Transaksi", "Pendaftaran, Pembayaran, dan Kehadiran."));
panelModul.add(Box.createVerticalStrut(8));
panelModul.add(createBulletRow("Laporan & Profil", "Cetak laporan dan pengaturan akun aktif."));
JPanel panelCatatan = createInfoPanel("Panduan Singkat Penggunaan", maroon, borderSoft, softRose);
panelCatatan.add(createBulletRow("Langkah 1", "Lengkapi data Instruktur, Kursus, dan Kelas di menu Master."));
panelCatatan.add(Box.createVerticalStrut(8));
panelCatatan.add(createBulletRow("Langkah 2", "Daftarkan Peserta lalu catat Pembayaran serta Kehadiran."));
panelCatatan.add(Box.createVerticalStrut(8));
panelCatatan.add(createBulletRow("Langkah 3", "Klik foto profil di pojok kanan atas untuk melihat Profil Saya."));
bottomSplit.add(panelModul);
bottomSplit.add(panelCatatan);
middleGrid.add(bottomSplit, BorderLayout.CENTER);
mainCanvas.add(middleGrid, BorderLayout.CENTER);
add(mainCanvas, BorderLayout.CENTER);
// Popup Menu Klik Kanan
JPopupMenu popupDashboard = new JPopupMenu();
JMenuItem miTentang = new JMenuItem("Tentang Aplikasi");
JMenuItem miRefresh = new JMenuItem("Refresh");
popupDashboard.add(miTentang);
popupDashboard.add(miRefresh);
mainCanvas.setComponentPopupMenu(popupDashboard);
// Warna latar item menu
Color menuBgColor = Color.WHITE;
for (JMenuItem item : new JMenuItem[]{
miPeserta, miInstruktur, miKursus, miKelas,
miPendaftaran, miPembayaran, miKehadiran,
miLaporanPeserta, miLaporanPendaftaran, miLaporanPembayaran,
miLogout, miTutup
}) {
item.setBackground(menuBgColor);
item.setOpaque(true);
}
// Event Listeners Navigasi
miPeserta.addActionListener(e -> bukaFrame("Peserta", PesertaFrame.class, PesertaFrame::new));
miInstruktur.addActionListener(e -> bukaFrame("Instruktur", InstrukturFrame.class, InstrukturFrame::new));
miKursus.addActionListener(e -> bukaFrame("Kursus", KursusFrame.class, KursusFrame::new));
miKelas.addActionListener(e -> bukaFrame("Kelas", KelasFrame.class, KelasFrame::new));
miPendaftaran.addActionListener(e -> bukaFrame("Pendaftaran", PendaftaranFrame.class, PendaftaranFrame::new));
miPembayaran.addActionListener(e -> bukaFrame("Pembayaran", PembayaranFrame.class, PembayaranFrame::new));
miKehadiran.addActionListener(e -> bukaFrame("Kehadiran", KehadiranFrame.class, KehadiranFrame::new));
miLaporanPeserta.addActionListener(e -> ReportService.tampilkanLaporanPeserta());
miLaporanPendaftaran.addActionListener(e -> bukaLaporanPendaftaran());
miLaporanPembayaran.addActionListener(e -> bukaLaporanPembayaran());
miLogout.addActionListener(this::miLogoutActionPerformed);
miTutup.addActionListener(this::miTutupActionPerformed);
miTentang.addActionListener(e -> JOptionPane.showMessageDialog(this, "SIKURSUS Desktop\nProject PBO Program Studi Informatika"));
miRefresh.addActionListener(e -> {
applySession();
JOptionPane.showMessageDialog(this, "Dashboard berhasil direfresh.");
});
}
private JMenu createTopMenu(String title) {
Color hoverBg = new Color(166, 36, 94);
Color pressBg = new Color(102, 0, 50);
JMenu menu = new JMenu(title);
menu.setForeground(Color.WHITE);
menu.setFont(new Font("Segoe UI", Font.BOLD, 13));
menu.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
menu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
menu.setOpaque(false);
menu.addMouseListener(new java.awt.event.MouseAdapter() {
@Override
public void mouseEntered(java.awt.event.MouseEvent e) {
if (menu.isEnabled()) {
menu.setOpaque(true);
menu.setBackground(hoverBg);
menu.repaint();
}
}
@Override
public void mouseExited(java.awt.event.MouseEvent e) {
if (!menu.isSelected()) {
menu.setOpaque(false);
menu.repaint();
}
}
@Override
public void mousePressed(java.awt.event.MouseEvent e) {
if (menu.isEnabled()) {
menu.setOpaque(true);
menu.setBackground(pressBg);
menu.repaint();
}
}
@Override
public void mouseReleased(java.awt.event.MouseEvent e) {
if (menu.isEnabled()) {
menu.setOpaque(true);
menu.setBackground(hoverBg);
menu.repaint();
}
}
});
return menu;
}
private JPanel createMetricCard(String caption, JLabel valueLabel, String note, Color accent) {
JPanel card = new JPanel();
card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
card.setBackground(Color.WHITE);
card.setBorder(BorderFactory.createCompoundBorder(
BorderFactory.createMatteBorder(3, 1, 1, 1, accent),
BorderFactory.createEmptyBorder(14, 16, 14, 16)
));
JLabel lblCap = new JLabel(caption);
lblCap.setFont(new Font("Segoe UI", Font.BOLD, 10));
lblCap.setForeground(new Color(120, 100, 110));
valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
valueLabel.setForeground(accent);
JLabel lblNote = new JLabel(note);
lblNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
lblNote.setForeground(Color.GRAY);
card.add(lblCap);
card.add(Box.createVerticalStrut(6));
card.add(valueLabel);
card.add(Box.createVerticalStrut(4));
card.add(lblNote);
return card;
}
private JPanel createInfoPanel(String title, Color accent, Color border, Color bg) {
JPanel panel = new JPanel();
panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
panel.setBackground(bg);
panel.setBorder(BorderFactory.createCompoundBorder(
BorderFactory.createLineBorder(border),
BorderFactory.createEmptyBorder(16, 18, 16, 18)
));
JLabel lblTitle = new JLabel(title);
lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
lblTitle.setForeground(accent);
panel.add(lblTitle);
panel.add(Box.createVerticalStrut(12));
return panel;
}
private JLabel createBulletRow(String boldText, String desc) {
JLabel lbl = new JLabel("" + boldText + ": " + desc + "");
lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
lbl.setForeground(new Color(55, 50, 56));
return lbl;
}
private ImageIcon loadCircularAvatar(int size, Color circleBg, Color textColor) {
String[] candidates = {
"/icons/profil.jpg",
"/icons/profil.JPG",
"/icons/profil.jpeg",
"/icons/profil.png",
"/icons/profil.PNG"
};
Image sourceImg = null;
for (String path : candidates) {
URL url = getClass().getResource(path);
if (url != null) {
ImageIcon loaded = new ImageIcon(url);
if (loaded.getIconWidth() > 0) {
sourceImg = loaded.getImage();
break;
}
}
}
BufferedImage output = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
Graphics2D g2 = output.createGraphics();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
g2.setClip(new Ellipse2D.Double(0, 0, size, size));
if (sourceImg != null) {
int iw = sourceImg.getWidth(null);
int ih = sourceImg.getHeight(null);
if (iw > 0 && ih > 0) {
double scale = Math.max((double) size / iw, (double) size / ih);
int dw = (int) Math.round(iw * scale);
int dh = (int) Math.round(ih * scale);
int dx = (size - dw) / 2;
int dy = (size - dh) / 2;
g2.drawImage(sourceImg, dx, dy, dw, dh, null);
} else {
g2.drawImage(sourceImg, 0, 0, size, size, null);
}
} else {
g2.setColor(circleBg);
g2.fillRect(0, 0, size, size);
g2.setColor(textColor);
double headSize = size * 0.34;
g2.fill(new Ellipse2D.Double((size - headSize) / 2.0, size * 0.20, headSize, headSize));
double bodyW = size * 0.68;
double bodyH = size * 0.50;
g2.fill(new Ellipse2D.Double((size - bodyW) / 2.0, size * 0.58, bodyW, bodyH));
}
g2.setClip(null);
g2.setColor(Color.WHITE);
g2.setStroke(new BasicStroke(1.6f));
g2.draw(new Ellipse2D.Double(0.8, 0.8, size - 1.6, size - 1.6));
g2.dispose();
return new ImageIcon(output);
}
private  void bukaFrame(String namaModul, Class frameClass, Supplier factory) {
try {
WindowManager.open(frameClass, factory);
} catch (Throwable ex) {
ex.printStackTrace();
JOptionPane.showMessageDialog(
this,
"Gagal membuka modul " + namaModul + ":\n" + ex.getClass().getSimpleName() + " - " + ex.getMessage(),
"Error Membuka Modul",
JOptionPane.ERROR_MESSAGE
);
}
}
private void bukaLaporanPendaftaran() {
String idStr = JOptionPane.showInputDialog(this, "Masukkan ID Pendaftaran (angka):", "1");
if (idStr == null) {
return;
}
idStr = idStr.trim();
if (idStr.isEmpty()) {
JOptionPane.showMessageDialog(this, "ID Pendaftaran wajib diisi berupa angka.", "Validasi ID", JOptionPane.WARNING_MESSAGE);
return;
}
try {
ReportService.cetakPendaftaran(Integer.valueOf(idStr));
} catch (NumberFormatException ex) {
JOptionPane.showMessageDialog(this, "ID Pendaftaran harus berupa angka bulat (contoh: 1, 2, 3, 4).", "Format ID Salah", JOptionPane.WARNING_MESSAGE);
}
}
private void bukaLaporanPembayaran() {
String awalStr = JOptionPane.showInputDialog(this, "Masukkan Tanggal Awal (yyyy-MM-dd):", "2026-11-01");
if (awalStr == null) {
return;
}
String akhirStr = JOptionPane.showInputDialog(this, "Masukkan Tanggal Akhir (yyyy-MM-dd):", "2026-11-30");
if (akhirStr == null) {
return;
}
awalStr = awalStr.trim();
akhirStr = akhirStr.trim();
if (awalStr.isEmpty() || akhirStr.isEmpty()) {
JOptionPane.showMessageDialog(this, "Tanggal awal dan tanggal akhir wajib diisi (format yyyy-MM-dd).", "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
return;
}
try {
java.sql.Date tanggalAwal = java.sql.Date.valueOf(awalStr);
java.sql.Date tanggalAkhir = java.sql.Date.valueOf(akhirStr);
if (tanggalAwal.after(tanggalAkhir)) {
JOptionPane.showMessageDialog(this, "Tanggal awal tidak boleh setelah tanggal akhir.", "Validasi Rentang Tanggal", JOptionPane.WARNING_MESSAGE);
return;
}
ReportService.cetakPembayaran(tanggalAwal, tanggalAkhir);
} catch (IllegalArgumentException ex) {
JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd (contoh: 2026-11-01).", "Format Tanggal Salah", JOptionPane.WARNING_MESSAGE);
}
}
private ImageIcon loadIcon(String path) {
URL url = getClass().getResource(path);
if (url == null) {
return null;
}
Image scaledImage = new ImageIcon(url).getImage().getScaledInstance(32, 18, Image.SCALE_SMOOTH);
return new ImageIcon(scaledImage);
}
private void applySession() {
User user = UserSession.getCurrentUser();
if (user == null) {
JOptionPane.showMessageDialog(this, "Session tidak ditemukan. Silakan login ulang.");
dispose();
SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
return;
}
String username = user.getUsername();
String role = String.valueOf(user.getRole());
lblUser.setText(username);
lblRole.setText("Role: " + role);
lblAvatar.setIcon(loadCircularAvatar(34, new Color(250, 232, 240), new Color(128, 0, 64)));
lblHeroGreeting.setText("Selamat datang kembali, " + username);
lblHeroRoleBadge.setText("MODE " + role.toUpperCase());
boolean admin = user.isAdmin();
lblStatAkses.setText(admin ? "Penuh (Admin)" : "Terbatas");
lblStatStatus.setText("Online (" + username + ")");
miInstruktur.setEnabled(admin);
miKursus.setEnabled(admin);
miKelas.setEnabled(admin);
miPeserta.setEnabled(true);
menuTransaksi.setEnabled(true);
menuLaporan.setEnabled(true);
}
private void miLogoutActionPerformed(ActionEvent evt) {
int pilihan = JOptionPane.showConfirmDialog(this, "Logout dari aplikasi?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
if (pilihan == JOptionPane.YES_OPTION) {
WindowManager.closeAll();
UserSession.clear();
dispose();
SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
}
}
private void miTutupActionPerformed(ActionEvent evt) {
int pilihan = JOptionPane.showConfirmDialog(this, "Tutup aplikasi SIKURSUS?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
if (pilihan == JOptionPane.YES_OPTION) {
System.exit(0);
}
}
}