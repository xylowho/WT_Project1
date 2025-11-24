package com.skillswap.dao;

import com.skillswap.model.Skill;
import com.skillswap.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SkillDAO {

    public static List<Skill> findAll() throws Exception {
        String sql = "SELECT id, title, description, category, skill_level, created_by_user_id, credits_per_hour, created_date, updated_date FROM skills ORDER BY created_date DESC";
        List<Skill> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Skill s = new Skill();
                s.setId(rs.getString("id"));
                s.setTitle(rs.getString("title"));
                s.setDescription(rs.getString("description"));
                s.setCategory(rs.getString("category"));
                s.setSkillLevel(rs.getString("skill_level"));
                s.setCreatedByUserId(rs.getString("created_by_user_id"));
                s.setHourlyRate(rs.getInt("credits_per_hour"));
                list.add(s);
            }
        }
        return list;
    }

    public static Skill findById(String id) throws Exception {
        String sql = "SELECT id, title, description, category, skill_level, created_by_user_id, credits_per_hour, created_date, updated_date FROM skills WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Skill s = new Skill();
                    s.setId(rs.getString("id"));
                    s.setTitle(rs.getString("title"));
                    s.setDescription(rs.getString("description"));
                    s.setCategory(rs.getString("category"));
                    s.setSkillLevel(rs.getString("skill_level"));
                    s.setCreatedByUserId(rs.getString("created_by_user_id"));
                    s.setHourlyRate(rs.getInt("credits_per_hour"));
                    return s;
                }
            }
        }
        return null;
    }

    public static String create(Skill s) throws Exception {
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO skills (id, title, description, category, skill_level, created_by_user_id, credits_per_hour, created_date, updated_date) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, s.getTitle());
            ps.setString(3, s.getDescription());
            ps.setString(4, s.getCategory());
            ps.setString(5, s.getSkillLevel());
            ps.setString(6, s.getCreatedByUserId());
            ps.setInt(7, s.getHourlyRate());
            ps.executeUpdate();
            return id;
        }
    }

    public static boolean update(Skill s) throws Exception {
        String sql = "UPDATE skills SET title=?, description=?, category=?, skill_level=?, credits_per_hour=?, updated_date=NOW() WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getTitle());
            ps.setString(2, s.getDescription());
            ps.setString(3, s.getCategory());
            ps.setString(4, s.getSkillLevel());
            ps.setInt(5, s.getHourlyRate());
            ps.setString(6, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String id) throws Exception {
        String sql = "DELETE FROM skills WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
