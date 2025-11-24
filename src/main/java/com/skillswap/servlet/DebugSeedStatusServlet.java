package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.util.DatabaseConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/debug/seed-status"})
public class DebugSeedStatusServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();

        String[] tables = new String[]{"users","skills","transactions","messages","notifications","reviews","badges","disputes"};

        try (Connection conn = DatabaseConnection.getConnection(); Statement st = conn.createStatement()) {
            for (String t : tables) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS c FROM " + t)) {
                    if (rs.next()) counts.put(t, rs.getInt("c"));
                    else counts.put(t, 0);
                } catch (Exception e) {
                    // table not present or other error
                    counts.put(t, -1);
                }
            }

            result.put("success", true);
            result.put("counts", counts);
            resp.getWriter().print(gson.toJson(result));
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            resp.getWriter().print(gson.toJson(result));
        }
    }
}
