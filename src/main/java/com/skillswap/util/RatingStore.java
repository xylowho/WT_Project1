package com.skillswap.util;

import com.skillswap.dao.RatingDAO;
import com.skillswap.model.Rating;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class RatingStore {
    // ratingId -> Rating
    private static final Map<String, Rating> store = new ConcurrentHashMap<>();

    public static Rating create(String skillId, String reviewerUserId, int rating, String comment){
        try {
            return RatingDAO.create(skillId, reviewerUserId, rating, comment);
        } catch (Exception e) {
            String id = UUID.randomUUID().toString();
            Rating r = new Rating(id, skillId, reviewerUserId, rating, comment);
            store.put(id, r);
            return r;
        }
    }

    public static List<Rating> findBySkillId(String skillId){
        try { return RatingDAO.findBySkillId(skillId); } catch (Exception ignore) {}
        return store.values().stream()
                .filter(r -> r.getSkillId().equals(skillId))
                .sorted(Comparator.comparing(Rating::getCreatedDate).reversed())
                .collect(Collectors.toList());
    }

    public static OptionalDouble averageForSkill(String skillId){
        try { return OptionalDouble.of(RatingDAO.averageForSkill(skillId)); } catch (Exception ignore) {}
        return store.values().stream().filter(r->r.getSkillId().equals(skillId)).mapToInt(Rating::getRating).average();
    }

    public static int countForSkill(String skillId){
        try { return RatingDAO.countForSkill(skillId); } catch (Exception ignore) {}
        return (int) store.values().stream().filter(r->r.getSkillId().equals(skillId)).count();
    }

    public static void delete(String ratingId){ try { RatingDAO.delete(ratingId); } catch (Exception ignore) { store.remove(ratingId); } }

    public static Optional<Rating> findBySkillAndReviewer(String skillId, String reviewerUserId){
        try {
            List<Rating> list = RatingDAO.findBySkillId(skillId);
            return list.stream().filter(r->r.getReviewerUserId().equals(reviewerUserId)).findFirst();
        } catch (Exception ignore) {}
        return store.values().stream().filter(r->r.getSkillId().equals(skillId) && r.getReviewerUserId().equals(reviewerUserId)).findFirst();
    }

    public static void update(Rating r){ store.put(r.getId(), r); }
}
