package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.User;
import util.PasswordUtil;

public class UserDAO {

    public User authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT id_user, username, password_hash, role, aktif, nama_lengkap, email, no_hp, foto_profil "
                   + "FROM users WHERE username=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public User findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, role, aktif, nama_lengkap, email, no_hp, foto_profil "
                   + "FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public boolean updateProfil(User user) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getNamaLengkap());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getNoHp());
            ps.setString(4, user.getFotoProfil());
            ps.setInt(5, user.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public void gantiPassword(int idUser, char[] passwordLama, char[] passwordBaru) throws SQLException {
        if (passwordBaru == null || passwordBaru.length == 0) {
            throw new IllegalArgumentException("Password baru tidak boleh kosong.");
        }
        if (passwordLama != null && String.valueOf(passwordBaru).equals(String.valueOf(passwordLama))) {
            throw new IllegalArgumentException("Password baru tidak boleh sama dengan password lama.");
        }

        String selectSql = "SELECT password_hash FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
            psSelect.setInt(1, idUser);
            try (ResultSet rs = psSelect.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("User tidak ditemukan.");
                }
                String storedHash = rs.getString("password_hash");
                if (!PasswordUtil.verify(passwordLama, storedHash)) {
                    throw new IllegalArgumentException("Password lama salah.");
                }
            }
        }

        String newHash = PasswordUtil.hashPassword(passwordBaru);
        String updateSql = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
            psUpdate.setString(1, newHash);
            psUpdate.setInt(2, idUser);
            psUpdate.executeUpdate();
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("role"),
                rs.getBoolean("aktif"),
                rs.getString("nama_lengkap"),
                rs.getString("email"),
                rs.getString("no_hp"),
                rs.getString("foto_profil")
        );
    }
}