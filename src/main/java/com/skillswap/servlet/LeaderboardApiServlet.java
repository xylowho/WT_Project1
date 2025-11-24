package com.skillswap.servlet;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.skillswap.util.UserStore;
import com.skillswap.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@WebServlet("/api/leaderboard")
public class LeaderboardApiServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");

        JsonObject result = new JsonObject();

        // Get all users
        List<User> allUsers = new ArrayList<>(UserStore.findAll());

        // Credits leaderboard
        List<User> creditsList = new ArrayList<>(allUsers);
        creditsList.sort(Comparator.comparingInt(User::getCredits).reversed());
        JsonArray creditsArray = new JsonArray();
        for (int i = 0; i < Math.min(10, creditsList.size()); i++) {
            User u = creditsList.get(i);
            JsonObject entry = new JsonObject();
            entry.addProperty("fullName", u.getFullName());
            entry.addProperty("creditsEarned", u.getCredits());
            entry.addProperty("skillsOffered", UserStore.getUserSkillCount(u.getId()));
            entry.addProperty("reviews", UserStore.getUserReviewCount(u.getId()));
            creditsArray.add(entry);
        }
        result.add("credits", creditsArray);

        // Skills leaderboard
        List<User> skillsList = new ArrayList<>(allUsers);
        skillsList.sort((u1, u2) -> Integer.compare(
            UserStore.getUserSkillCount(u2.getId()),
            UserStore.getUserSkillCount(u1.getId())
        ));
        JsonArray skillsArray = new JsonArray();
        for (int i = 0; i < Math.min(10, skillsList.size()); i++) {
            User u = skillsList.get(i);
            JsonObject entry = new JsonObject();
            entry.addProperty("fullName", u.getFullName());
            entry.addProperty("skillsOffered", UserStore.getUserSkillCount(u.getId()));
            entry.addProperty("averageRating", UserStore.getUserAverageRating(u.getId()));
            entry.addProperty("reviews", UserStore.getUserReviewCount(u.getId()));
            skillsArray.add(entry);
        }
        result.add("skills", skillsArray);

        // Rating leaderboard
        List<User> ratingList = new ArrayList<>(allUsers);
        ratingList.sort((u1, u2) -> Double.compare(
            UserStore.getUserAverageRating(u2.getId()),
            UserStore.getUserAverageRating(u1.getId())
        ));
        JsonArray ratingArray = new JsonArray();
        for (int i = 0; i < Math.min(10, ratingList.size()); i++) {
            User u = ratingList.get(i);
            JsonObject entry = new JsonObject();
            entry.addProperty("fullName", u.getFullName());
            entry.addProperty("averageRating", UserStore.getUserAverageRating(u.getId()));
            entry.addProperty("skillsOffered", UserStore.getUserSkillCount(u.getId()));
            entry.addProperty("creditsEarned", u.getCredits());
            ratingArray.add(entry);
        }
        result.add("rating", ratingArray);

        resp.getWriter().println(result.toString());
    }
}
