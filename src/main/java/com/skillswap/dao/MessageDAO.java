package com.skillswap.dao;

import com.skillswap.model.Message;
import com.skillswap.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageDAO {

    public static Message create(String fromUserId, String toUserId, String text) throws Exception {
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO messages (id, sender_user_id, receiver_user_id, message_text, is_read, created_date) VALUES (?, ?, ?, ?, FALSE, NOW())";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, fromUserId);
            ps.setString(3, toUserId);
            ps.setString(4, text);
            ps.executeUpdate();
            return new Message(id, fromUserId, toUserId, text);
        }
    }

    public static List<Message> findConversation(String userA, String userB) throws Exception {
        String sql = "SELECT id, sender_user_id, receiver_user_id, message_text, is_read, created_date FROM messages WHERE (sender_user_id = ? AND receiver_user_id = ?) OR (sender_user_id = ? AND receiver_user_id = ?) ORDER BY created_date";
        List<Message> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userA);
            ps.setString(2, userB);
            ps.setString(3, userB);
            ps.setString(4, userA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Message m = new Message(rs.getString("id"), rs.getString("sender_user_id"), rs.getString("receiver_user_id"), rs.getString("message_text"));
                    list.add(m);
                }
            }
        }
        return list;
    }

    public static List<java.util.Map<String,Object>> listConversationsForUser(String userId) throws Exception {
        // Return latest message per partner
        String sql = "SELECT m1.id, m1.sender_user_id, m1.receiver_user_id, m1.message_text, m1.created_date FROM messages m1 JOIN (SELECT CASE WHEN sender_user_id = ? THEN receiver_user_id ELSE sender_user_id END as partner, MAX(created_date) as maxd FROM messages WHERE sender_user_id = ? OR receiver_user_id = ? GROUP BY partner) m2 ON ((m1.sender_user_id = ? AND m1.receiver_user_id = m2.partner) OR (m1.receiver_user_id = ? AND m1.sender_user_id = m2.partner)) AND m1.created_date = m2.maxd ORDER BY m1.created_date DESC";
        List<java.util.Map<String,Object>> res = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, userId);
            ps.setString(3, userId);
            ps.setString(4, userId);
            ps.setString(5, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String,Object> item = new java.util.HashMap<>();
                    String sender = rs.getString("sender_user_id");
                    String receiver = rs.getString("receiver_user_id");
                    String partner = sender.equals(userId) ? receiver : sender;
                    Message m = new Message(rs.getString("id"), sender, receiver, rs.getString("message_text"));
                    item.put("partnerId", partner);
                    item.put("lastMessage", m);
                    res.add(item);
                }
            }
        }
        return res;
    }
}
