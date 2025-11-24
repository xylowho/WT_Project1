package com.skillswap.dao;

import com.skillswap.model.Rating;
import com.skillswap.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RatingDAO {

    public static Rating create(String skillId, String reviewerUserId, int rating, String comment) throws Exception {
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO ratings (id, rating_from_user_id, rating_to_user_id, skill_id, score, review, created_date) VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, reviewerUserId);
            ps.setString(3, reviewerUserId); // assuming rating_to_user is same as reviewer for simplicity; adjust if needed
            ps.setString(4, skillId);
            ps.setInt(5, rating);
            ps.setString(6, comment);
            ps.executeUpdate();
            Rating r = new Rating(id, skillId, reviewerUserId, rating, comment);
            return r;
        }
    }

    public static List<Rating> findBySkillId(String skillId) throws Exception {
        String sql = "SELECT id, rating_from_user_id, rating_to_user_id, skill_id, score, review, created_date FROM ratings WHERE skill_id = ? ORDER BY created_date DESC";
        List<Rating> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Rating r = new Rating(rs.getString("id"), rs.getString("skill_id"), rs.getString("rating_from_user_id"), rs.getInt("score"), rs.getString("review"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public static double averageForSkill(String skillId) throws Exception {
        String sql = "SELECT AVG(score) as avgScore FROM ratings WHERE skill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("avgScore");
            }
        }
        return 0.0;
    }

    public static int countForSkill(String skillId) throws Exception {
        String sql = "SELECT COUNT(*) as cnt FROM ratings WHERE skill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("cnt");
            }
        }
        return 0;
    }

    public static void delete(String ratingId) throws Exception {
        String sql = "DELETE FROM ratings WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ratingId);
            ps.executeUpdate();
        }
    }
}
