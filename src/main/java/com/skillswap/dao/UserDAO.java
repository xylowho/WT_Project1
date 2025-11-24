package com.skillswap.dao;

import com.skillswap.model.User;
import com.skillswap.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserDAO {

    private UserDAO() {}

    private static User mapResultSetToUser(ResultSet rs) throws Exception {
        User u = new User();
        u.setId(rs.getString("id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setCredits(rs.getInt("credits"));
        u.setBio(rs.getString("bio"));
        u.setAvatarUrl(rs.getString("profile_picture_url"));
        return u;
    }

    public static User getUserByEmail(String email) throws Exception {
        String sql = "SELECT id, full_name, email, password_hash, role, credits, bio, profile_picture_url, created_date, updated_date FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public static String createUser(String fullName, String email, String passwordHash, String role, int credits) throws Exception {
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO users (id, full_name, email, password_hash, role, credits, created_date, updated_date) VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, fullName);
            ps.setString(3, email);
            ps.setString(4, passwordHash);
            ps.setString(5, role == null ? "user" : role);
            ps.setInt(6, credits);
            ps.executeUpdate();
            return id;
        }
    }

    public static boolean emailExists(String email) throws Exception {
        return getUserByEmail(email) != null;
    }

    public static List<User> getAllUsers() throws Exception {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, full_name, email, password_hash, role, credits, bio, profile_picture_url, created_date, updated_date FROM users ORDER BY created_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(mapResultSetToUser(rs));
        }
        return users;
    }
}
