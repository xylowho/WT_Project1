package com.skillswap.util;

import com.skillswap.dao.UserDAO;
import com.skillswap.model.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserStore {
    private static final Map<String, User> users = new LinkedHashMap<>();

    public static User create(User user){
        try {
            // Try to persist to DB first
            String id = UserDAO.createUser(user.getFullName(), user.getEmail(), user.getPasswordHash(), user.getRole(), user.getCredits());
            user.setId(id);
            return user;
        } catch (Exception e) {
            // DB unavailable or DAO not implemented: fall back to in-memory
            users.put(user.getId(), user);
            return user;
        }
    }

    public static User findById(String id){
        try {
            List<User> all = UserDAO.getAllUsers();
            if (all != null) {
                for (User u : all) if (u.getId() != null && u.getId().equals(id)) return u;
            }
        } catch (Exception ignore) {}
        return users.get(id);
    }

    public static User findByEmail(String email){
        try {
            User u = UserDAO.getUserByEmail(email);
            if (u != null) return u;
        } catch (Exception ignore) {}

        return users.values().stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email))
                .findFirst().orElse(null);
    }

    public static List<User> findAll(){
        try {
            return UserDAO.getAllUsers();
        } catch (Exception ignore) {}
        return new ArrayList<>(users.values());
    }

    public static void update(User user){
        if(user == null || user.getId() == null) return;
        try {
            // No update DAO implemented yet; TODO: add updateUser in UserDAO
            users.put(user.getId(), user);
        } catch (Exception ignore) {
            users.put(user.getId(), user);
        }
    }

    // Alias for update to match expected API
    public static void save(User user){ update(user); }

    // Delete a user by id
    public static void delete(String userId){ if(userId != null) users.remove(userId); }

    public static void addCredits(String userId, int credits){
        User u = findById(userId);
        if(u != null){
            u.setCredits(u.getCredits() + credits);
            update(u);
        }
    }

    public static boolean deductCredits(String userId, int credits){
        User u = findById(userId);
        if(u == null) return false;
        if(u.getCredits() < credits) return false;
        u.setCredits(u.getCredits() - credits);
        update(u);
        return true;
    }

    public static int getUserSkillCount(String userId) {
        int count = 0;
        for (com.skillswap.model.Skill s : SkillStore.findAll()) {
            if (s.getCreatedByUserId() != null && s.getCreatedByUserId().equals(userId)) {
                count++;
            }
        }
        return count;
    }

    public static int getUserReviewCount(String userId) {
        int count = 0;
        for (com.skillswap.model.Skill s : SkillStore.findAll()) {
            if (s.getCreatedByUserId() != null && s.getCreatedByUserId().equals(userId)) {
                count += RatingStore.countForSkill(s.getId());
            }
        }
        return count;
    }

    public static double getUserAverageRating(String userId) {
        double totalRating = 0;
        int totalCount = 0;
        for (com.skillswap.model.Skill s : SkillStore.findAll()) {
            if (s.getCreatedByUserId() != null && s.getCreatedByUserId().equals(userId)) {
                java.util.OptionalDouble avg = RatingStore.averageForSkill(s.getId());
                int cnt = RatingStore.countForSkill(s.getId());
                if (avg.isPresent() && cnt > 0) {
                    totalRating += avg.getAsDouble() * cnt;
                    totalCount += cnt;
                }
            }
        }
        return totalCount > 0 ? totalRating / totalCount : 0.0;
    }

    // For initial testing: add helper to seed a user
    public static User seedUser(User user){
        return create(user);
    }
}
