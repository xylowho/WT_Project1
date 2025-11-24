package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.User;
import com.skillswap.util.DataSeeder;
import com.skillswap.util.SessionUtil;
import com.skillswap.util.UserStore;
import com.skillswap.dao.UserDAO;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/api/auth/*"})
public class AuthServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private static boolean seeded = false;
    
    // Using in-memory UserStore for now

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Seed test data on first request
        if (!seeded) {
            DataSeeder.seedData();
            seeded = true;
        }
        
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            sendError(response, "Invalid endpoint");
            return;
        }

        switch (pathInfo) {
            case "/login":
                handleLogin(request, response);
                break;
            case "/register":
                handleRegistration(request, response);
                break;
            case "/logout":
                handleLogout(request, response);
                break;
            default:
                sendError(response, "Unknown endpoint");
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            String requestBody = request.getReader().lines().collect(Collectors.joining());
            System.out.println("Login request body: " + requestBody);
            
            if (requestBody == null || requestBody.trim().isEmpty()) {
                sendError(response, "Request body is empty");
                return;
            }
            
            Map<String, String> credentials = gson.fromJson(requestBody, Map.class);
            
            String email = credentials != null ? credentials.get("email") : null;
            String password = credentials != null ? credentials.get("password") : null;
            
            System.out.println("Parsed credentials - email: " + email + ", password: " + (password != null ? "***" : "null"));
            
            if (email == null || password == null) {
                sendError(response, "Email and password required");
                return;
            }
            
            // Find user by email (DB-backed if available)
            User user = null;
            try {
                user = UserDAO.getUserByEmail(email);
            } catch (Exception e) {
                // If DB not available or DAO not implemented yet, fall back to in-memory
                user = findUserByEmail(email);
            }
            
            // For testing: auto-create user if doesn't exist and password is "password123"
            if (user == null && "password123".equals(password)) {
                System.out.println("Auto-creating test user in DB or memory: " + email);
                String hashed = hashPassword(password);
                try {
                    UserDAO.createUser(email.split("@")[0], email, hashed, "user", 500);
                    user = UserDAO.getUserByEmail(email);
                } catch (Exception e) {
                    // DB not available, fall back to in-memory
                    user = new User(
                        UUID.randomUUID().toString(),
                        email.split("@")[0],
                        email,
                        hashed
                    );
                    user.setCredits(500);
                    UserStore.create(user);
                }
            }
            
            // Now try to authenticate
            if (user != null && checkPassword(password, user.getPasswordHash())) {
                // Create session
                SessionUtil.setCurrentUser(request, user);

                // If admin, redirect to admin panel
                if ("admin".equalsIgnoreCase(user.getRole())) {
                    String adminUrl = request.getContextPath() + "/admin.jsp";
                    // If request is AJAX, return JSON with redirect
                    String requestedWith = request.getHeader("X-Requested-With");
                    if (requestedWith != null && requestedWith.equals("XMLHttpRequest")) {
                        Map<String, Object> responseData = new HashMap<>();
                        responseData.put("success", true);
                        responseData.put("message", "Login successful");
                        responseData.put("user", user);
                        responseData.put("redirect", adminUrl);
                        sendJsonResponse(response, responseData);
                        return;
                    } else {
                        response.sendRedirect(adminUrl);
                        return;
                    }
                }

                // Send success response for non-admin users
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("success", true);
                responseData.put("message", "Login successful");
                responseData.put("user", user);
                sendJsonResponse(response, responseData);
            } else {
                System.err.println("Login failed: email=" + email + ", user found=" + (user != null));
                sendError(response, "Invalid email or password");
            }
        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            e.printStackTrace();
            sendError(response, "Login error: " + e.getMessage());
        }
    }

    private void handleRegistration(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String requestBody = request.getReader().lines().collect(Collectors.joining());
        Map<String, String> userData = gson.fromJson(requestBody, Map.class);
        
        String email = userData.get("email");
        
        // Check if user already exists (DB first, then memory)
        try {
            if (UserDAO.getUserByEmail(email) != null) {
                sendError(response, "Email already registered");
                return;
            }
        } catch (Exception ignore) {
            if (UserStore.findByEmail(email) != null) {
                sendError(response, "Email already registered");
                return;
            }
        }

        String hashed = hashPassword(userData.get("password"));
        User created = null;
        try {
            UserDAO.createUser(userData.get("fullName"), email, hashed, "user", 0);
            created = UserDAO.getUserByEmail(email);
        } catch (Exception e) {
            // fallback to in-memory
            User newUser = new User(
                UUID.randomUUID().toString(),
                userData.get("fullName"),
                email,
                hashed
            );
            if (userData.get("university") != null) {
                newUser.setUniversity(userData.get("university"));
            }
            UserStore.create(newUser);
            created = newUser;
        }

        // set session
        SessionUtil.setCurrentUser(request, created);

        // Send success response
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("success", true);
        responseData.put("message", "Registration successful");
        sendJsonResponse(response, responseData);
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        SessionUtil.invalidateSession(request);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("success", true);
        responseData.put("message", "Logout successful");
        sendJsonResponse(response, responseData);
    }

    // Helper methods
    private User findUserByEmail(String email) {
        // Wrapper to UserStore for backward compatibility
        return UserStore.findByEmail(email);
    }

    private String hashPassword(String plainTextPassword) {
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());
    }

    private boolean checkPassword(String plainTextPassword, String hashedPassword) {
        return BCrypt.checkpw(plainTextPassword, hashedPassword);
    }

    private void sendJsonResponse(HttpServletResponse response, Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(data));
        out.flush();
    }

    private void sendError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        Map<String, Object> errorData = new HashMap<>();
        errorData.put("success", false);
        errorData.put("message", message);
        sendJsonResponse(response, errorData);
    }
}