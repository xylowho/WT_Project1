package com.skillswap.dao;

import com.skillswap.model.Notification;
import com.skillswap.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NotificationDAO {

    public static Notification create(String userId, String type, String title, String message, String linkTo, String relatedEntityId) throws Exception {
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO notifications (id, user_id, notification_type, title, message, is_read, created_date) VALUES (?, ?, ?, ?, ?, FALSE, NOW())";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, userId);
            ps.setString(3, type);
            ps.setString(4, title);
            ps.setString(5, message);
            ps.executeUpdate();
            return new Notification(id, userId, type, title, message, linkTo, relatedEntityId);
        }
    }

    public static List<Notification> findByUserId(String userId) throws Exception {
        String sql = "SELECT id, user_id, notification_type, title, message, is_read, created_date FROM notifications WHERE user_id = ? ORDER BY created_date DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification(rs.getString("id"), rs.getString("user_id"), rs.getString("notification_type"), rs.getString("title"), rs.getString("message"), null, null);
                    list.add(n);
                }
            }
        }
        return list;
    }

    public static void markAsRead(String notificationId) throws Exception {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notificationId);
            ps.executeUpdate();
        }
    }

    public static void markAllRead(String userId) throws Exception {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.executeUpdate();
        }
    }

    public static void delete(String notificationId) throws Exception {
        String sql = "DELETE FROM notifications WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notificationId);
            ps.executeUpdate();
        }
    }
}
