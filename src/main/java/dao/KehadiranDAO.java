package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

public class KehadiranDAO {

    public static class PendaftarOption {
        private final int idPendaftaran;
        private final String label;

        public PendaftarOption(int idPendaftaran, String label) {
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

    public List<PendaftarOption> getDaftarPendaftaran() throws SQLException {
        List<PendaftarOption> list = new ArrayList<>();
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
                String label = "#" + idDaftar + " - " + rs.getString("nama_peserta")
                             + " (" + rs.getString("nama_kelas") + ")";
                list.add(new PendaftarOption(idDaftar, label));
            }
        }
        return list;
    }

    public List<Kehadiran> getAll(String keyword) throws SQLException {
        List<Kehadiran> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT k.id_kehadiran, k.id_pendaftaran, "
                + "CONCAT('#', df.id_pendaftaran, ' - ', ps.nama, ' (', kl.nama_kelas, ')') AS info_pendaftar, "
                + "k.pertemuan, k.tanggal, k.status, k.keterangan "
                + "FROM kehadiran k "
                + "INNER JOIN pendaftaran df ON k.id_pendaftaran = df.id_pendaftaran "
                + "INNER JOIN peserta ps ON df.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kl ON df.id_kelas = kl.id_kelas "
        );

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        if (hasKeyword) {
            sql.append("WHERE CAST(k.id_kehadiran AS CHAR) LIKE ? "
                     + "OR CAST(k.id_pendaftaran AS CHAR) LIKE ? "
                     + "OR ps.nama LIKE ? "
                     + "OR kl.nama_kelas LIKE ? "
                     + "OR CAST(k.pertemuan AS CHAR) LIKE ? "
                     + "OR k.status LIKE ? "
                     + "OR k.keterangan LIKE ? ");
        }
        sql.append("ORDER BY k.id_kehadiran DESC");

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                for (int i = 1; i <= 7; i++) {
                    ps.setString(i, pattern);
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Kehadiran k = new Kehadiran();
                    k.setIdKehadiran(rs.getInt("id_kehadiran"));
                    k.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                    k.setInfoPendaftar(rs.getString("info_pendaftar"));
                    k.setPertemuan(rs.getInt("pertemuan"));
                    k.setTanggal(rs.getDate("tanggal"));
                    k.setStatus(rs.getString("status"));
                    k.setKeterangan(rs.getString("keterangan"));
                    list.add(k);
                }
            }
        }
        return list;
    }

    public boolean insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, (Date) k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran = ?, pertemuan = ?, tanggal = ?, "
                   + "status = ?, keterangan = ? WHERE id_kehadiran = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, (Date) k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.setInt(6, k.getIdKehadiran());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() > 0;
        }
    }
}