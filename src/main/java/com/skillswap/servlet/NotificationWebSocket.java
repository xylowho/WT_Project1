package com.skillswap.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.skillswap.util.SessionUtil;
import com.skillswap.util.WebSocketManager;

import javax.servlet.http.HttpSession;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket endpoint for real-time notifications.
 * Endpoint: ws://localhost:8080/WTProject/api/ws/notifications
 */
@ServerEndpoint(value = "/api/ws/notifications", configurator = WebSocketConfigurator.class)
public class NotificationWebSocket {
    
    private static final Gson gson = new Gson();
    private int userId;
    private static final WebSocketManager wsManager = WebSocketManager.getInstance();
    
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        try {
            // Extract userId from HTTP session passed via configurator
            HttpSession httpSession = (HttpSession) config.getUserProperties().get("httpSession");
            if (httpSession != null) {
                Integer userIdObj = (Integer) httpSession.getAttribute("userId");
                if (userIdObj != null) {
                    this.userId = userIdObj;
                    wsManager.addSession(userId, session);
                    
                    // Send welcome message
                    Map<String, Object> welcome = new HashMap<>();
                    welcome.put("type", "CONNECTED");
                    welcome.put("message", "Connected to real-time notifications");
                    welcome.put("userId", userId);
                    session.getBasicRemote().sendText(gson.toJson(welcome));
                    
                    System.out.println("WebSocket connected for user: " + userId);
                } else {
                    session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "User not authenticated"));
                }
            } else {
                session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "No HTTP session"));
            }
        } catch (IOException e) {
            System.err.println("Error in WebSocket onOpen: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            JsonObject request = gson.fromJson(message, JsonObject.class);
            String type = request.has("type") ? request.get("type").getAsString() : "";
            
            if ("PING".equals(type)) {
                // Respond to ping (keep-alive)
                Map<String, Object> pong = new HashMap<>();
                pong.put("type", "PONG");
                session.getBasicRemote().sendText(gson.toJson(pong));
            } else if ("ACK".equals(type)) {
                // Client acknowledges notification receipt (optional)
                int notificationId = request.has("notificationId") ? request.get("notificationId").getAsInt() : 0;
                System.out.println("Notification " + notificationId + " acknowledged by user " + userId);
            }
        } catch (Exception e) {
            System.err.println("Error in WebSocket onMessage: " + e.getMessage());
        }
    }
    
    @OnClose
    public void onClose(Session session) {
        wsManager.removeSession(userId, session);
        System.out.println("WebSocket disconnected for user: " + userId);
    }
    
    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket error for user " + userId + ": " + throwable.getMessage());
        throwable.printStackTrace();
    }
}
