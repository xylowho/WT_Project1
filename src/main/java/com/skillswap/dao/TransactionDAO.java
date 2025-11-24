package com.skillswap.dao;

import com.skillswap.model.Transaction;
import com.skillswap.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransactionDAO {

    public static String create(String skillId, String studentId, String tutorId, int credits, double hours, String sessionDate, String sessionTime, String notes) throws Exception {
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO transactions (id, student_user_id, tutor_user_id, skill_id, hours, credits_exchanged, session_date, session_time, notes, status, created_date, updated_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', NOW(), NOW())";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, studentId);
            ps.setString(3, tutorId);
            ps.setString(4, skillId);
            ps.setDouble(5, hours);
            ps.setInt(6, credits);
            ps.setString(7, sessionDate);
            ps.setString(8, sessionTime);
            ps.setString(9, notes);
            ps.executeUpdate();
            return id;
        }
    }

    public static Transaction findById(String id) throws Exception {
        String sql = "SELECT id, student_user_id, tutor_user_id, skill_id, hours, credits_exchanged, session_date, session_time, notes, status, created_date, updated_date FROM transactions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Transaction t = new Transaction(
                            rs.getString("id"),
                            rs.getString("student_user_id"),
                            rs.getString("tutor_user_id"),
                            rs.getString("skill_id"),
                            rs.getDouble("hours"),
                            rs.getInt("credits_exchanged"),
                            rs.getString("session_date"),
                            rs.getString("session_time"),
                            rs.getString("notes")
                    );
                    return t;
                }
            }
        }
        return null;
    }

    public static List<Transaction> findForUser(String userId) throws Exception {
        String sql = "SELECT id, student_user_id, tutor_user_id, skill_id, hours, credits_exchanged, session_date, session_time, notes, status, created_date, updated_date FROM transactions WHERE student_user_id = ? OR tutor_user_id = ? ORDER BY created_date DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction t = new Transaction(
                            rs.getString("id"),
                            rs.getString("student_user_id"),
                            rs.getString("tutor_user_id"),
                            rs.getString("skill_id"),
                            rs.getDouble("hours"),
                            rs.getInt("credits_exchanged"),
                            rs.getString("session_date"),
                            rs.getString("session_time"),
                            rs.getString("notes")
                    );
                    list.add(t);
                }
            }
        }
        return list;
    }

    public static boolean updateStatus(String transactionId, String newStatus) throws Exception {
        String sql = "UPDATE transactions SET status = ?, updated_date = NOW() WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, transactionId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String transactionId) throws Exception {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transactionId);
            return ps.executeUpdate() > 0;
        }
    }

    public static List<Transaction> findAll() throws Exception {
        String sql = "SELECT id, student_user_id, tutor_user_id, skill_id, hours, credits_exchanged, session_date, session_time, notes, status, created_date, updated_date FROM transactions ORDER BY created_date DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("id"),
                        rs.getString("student_user_id"),
                        rs.getString("tutor_user_id"),
                        rs.getString("skill_id"),
                        rs.getDouble("hours"),
                        rs.getInt("credits_exchanged"),
                        rs.getString("session_date"),
                        rs.getString("session_time"),
                        rs.getString("notes")
                );
                list.add(t);
            }
        }
        return list;
    }
}
