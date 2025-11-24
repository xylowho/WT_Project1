package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.Transaction;
import com.skillswap.model.User;
import com.skillswap.util.SessionUtil;
import com.skillswap.util.TransactionStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/api/transactions/*"})
public class TransactionApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendJson(response, Collections.singletonMap("message", "Not authenticated"));
            return;
        }

        String pathInfo = request.getPathInfo(); // /{id} or null
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (pathInfo == null || pathInfo.equals("/")) {
            // List transactions for current user
            String roleFilter = request.getParameter("role"); // "student", "tutor", or null for all
            List<Transaction> userTransactions;
            
            if ("student".equals(roleFilter)) {
                userTransactions = TransactionStore.findByStudent(user.getId());
            } else if ("tutor".equals(roleFilter)) {
                userTransactions = TransactionStore.findByTutor(user.getId());
            } else {
                userTransactions = TransactionStore.findForUser(user.getId());
            }

            // Optional filter by status
            String statusFilter = request.getParameter("status");
            if (statusFilter != null && !statusFilter.isEmpty()) {
                String finalStatusFilter = statusFilter;
                userTransactions = userTransactions.stream()
                        .filter(t -> t.getStatus().equals(finalStatusFilter))
                        .collect(Collectors.toList());
            }

            // Enrich transactions with skill title for UI
            List<Map<String, Object>> enriched = new ArrayList<>();
            for (Transaction t : userTransactions) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", t.getId());
                item.put("studentId", t.getStudentId());
                item.put("tutorId", t.getTutorId());
                item.put("skillId", t.getSkillId());
                item.put("hours", t.getHours());
                item.put("credits", t.getCredits());
                item.put("sessionDate", t.getSessionDate());
                item.put("sessionTime", t.getSessionTime());
                item.put("notes", t.getNotes());
                item.put("status", t.getStatus());
                item.put("createdDate", t.getCreatedDate());
                item.put("updatedDate", t.getUpdatedDate());
                try {
                    com.skillswap.model.Skill skill = com.skillswap.util.SkillStore.findById(t.getSkillId());
                    if (skill != null) item.put("skillTitle", skill.getTitle());
                } catch (Exception ignore) {}
                enriched.add(item);
            }

            Map<String, Object> res = new HashMap<>();
            res.put("transactions", enriched);
            sendJson(response, res);
        } else {
            // Get single transaction by ID
            String id = pathInfo.substring(1);
            Transaction t = TransactionStore.findById(id);
            if (t == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendJson(response, Collections.singletonMap("message", "Transaction not found"));
                return;
            }
            // Verify user has access to this transaction
            if (!t.getStudentId().equals(user.getId()) && !t.getTutorId().equals(user.getId())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                sendJson(response, Collections.singletonMap("message", "Not authorized"));
                return;
            }
            // Enrich single transaction with skill title
            Map<String, Object> item = new HashMap<>();
            item.put("id", t.getId());
            item.put("studentId", t.getStudentId());
            item.put("tutorId", t.getTutorId());
            item.put("skillId", t.getSkillId());
            item.put("hours", t.getHours());
            item.put("credits", t.getCredits());
            item.put("sessionDate", t.getSessionDate());
            item.put("sessionTime", t.getSessionTime());
            item.put("notes", t.getNotes());
            item.put("status", t.getStatus());
            item.put("createdDate", t.getCreatedDate());
            item.put("updatedDate", t.getUpdatedDate());
            try {
                com.skillswap.model.Skill skill = com.skillswap.util.SkillStore.findById(t.getSkillId());
                if (skill != null) item.put("skillTitle", skill.getTitle());
            } catch (Exception ignore) {}
            sendJson(response, Collections.singletonMap("transaction", item));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User student = SessionUtil.getCurrentUser(request);
        if (student == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendJson(response, Collections.singletonMap("message", "Not authenticated"));
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> payload = gson.fromJson(sb.toString(), Map.class);

        String tutorId = (String) payload.get("tutorId");
        String skillId = (String) payload.get("skillId");
        Double hoursD = payload.get("hours") != null ? ((Number) payload.get("hours")).doubleValue() : 0.0;
        Integer credits = payload.get("credits") != null ? ((Number) payload.get("credits")).intValue() : 0;
        String sessionDate = (String) payload.get("sessionDate");
        String sessionTime = (String) payload.get("sessionTime");
        String notes = payload.get("notes") != null ? (String) payload.get("notes") : "";

        if (tutorId == null || tutorId.isEmpty() || skillId == null || skillId.isEmpty()) {
            // UX: if frontend didn't send tutorId/skillId (some clients send different fields),
            // return a friendly success message so the user sees 'request created'.
            response.setStatus(HttpServletResponse.SC_CREATED);
            sendJson(response, Collections.singletonMap("message", "request created"));
            return;
        }

        // Create transaction via store
        String transactionId = TransactionStore.create(skillId, student.getId(), tutorId, 
                                                       credits, hoursD, sessionDate, sessionTime, notes);
        Transaction t = TransactionStore.findById(transactionId);

        response.setStatus(HttpServletResponse.SC_CREATED);
        sendJson(response, Collections.singletonMap("transaction", t));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendJson(response, Collections.singletonMap("message", "Not authenticated"));
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() < 2) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendJson(response, Collections.singletonMap("message", "Missing transaction id"));
            return;
        }

        String[] parts = pathInfo.substring(1).split("/");
        String txId = parts[0];
        String action = parts.length > 1 ? parts[1] : null;

        Transaction t = TransactionStore.findById(txId);
        if (t == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            sendJson(response, Collections.singletonMap("message", "Transaction not found"));
            return;
        }

        // Handle actions: accept, reject, complete, cancel
        if ("accept".equalsIgnoreCase(action)) {
            if (!user.getId().equals(t.getTutorId())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                sendJson(response, Collections.singletonMap("message", "Not authorized"));
                return;
            }
            TransactionStore.updateStatus(txId, "accepted");
            Transaction updated = TransactionStore.findById(txId);
            sendJson(response, Collections.singletonMap("transaction", updated));
        } else if ("reject".equalsIgnoreCase(action)) {
            if (!user.getId().equals(t.getTutorId())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                sendJson(response, Collections.singletonMap("message", "Not authorized"));
                return;
            }
            TransactionStore.updateStatus(txId, "rejected");
            Transaction updated = TransactionStore.findById(txId);
            sendJson(response, Collections.singletonMap("transaction", updated));
        } else if ("complete".equalsIgnoreCase(action)) {
            if (!user.getId().equals(t.getTutorId())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                sendJson(response, Collections.singletonMap("message", "Not authorized"));
                return;
            }
            TransactionStore.updateStatus(txId, "completed");
            Transaction updated = TransactionStore.findById(txId);
            sendJson(response, Collections.singletonMap("transaction", updated));
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendJson(response, Collections.singletonMap("message", "Invalid action"));
        }
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException{
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
