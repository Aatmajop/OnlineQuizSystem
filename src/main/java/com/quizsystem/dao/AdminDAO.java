package com.quizsystem.dao;

import com.quizsystem.config.DatabaseConfig;
import com.quizsystem.model.Admin;
import com.quizsystem.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AdminDAO {
    public Optional<Admin> authenticate(String username, String password) {
        String sql = "SELECT id, username FROM admins WHERE username = ? AND password_hash = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Admin(rs.getInt("id"), rs.getString("username")));
                }
            }
        } catch (SQLException ex) {
            System.out.println("Unable to authenticate admin: " + ex.getMessage());
        }
        return Optional.empty();
    }
}
