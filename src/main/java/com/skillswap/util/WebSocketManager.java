package com.skillswap.util;

import javax.websocket.Session;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages WebSocket connections per user.
 * Tracks active sessions and broadcasts notifications to connected users.
 */
public class WebSocketManager {
    private static final WebSocketManager instance = new WebSocketManager();
    
    // Map of userId -> Set of WebSocket sessions
    private final Map<Integer, Set<Session>> userSessions = new ConcurrentHashMap<>();
    
    private WebSocketManager() {}
    
    public static WebSocketManager getInstance() {
        return instance;
    }
    
    /**
     * Register a WebSocket session for a user.
     */
    public void addSession(int userId, Session session) {
        userSessions.computeIfAbsent(userId, k -> Collections.newSetFromMap(new ConcurrentHashMap<>()))
                   .add(session);
    }
    
    /**
     * Remove a WebSocket session for a user.
     */
    public void removeSession(int userId, Session session) {
        Set<Session> sessions = userSessions.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                userSessions.remove(userId);
            }
        }
    }
    
    /**
     * Broadcast a notification to a specific user's connected sessions.
     */
    public void sendToUser(int userId, String message) {
        Set<Session> sessions = userSessions.get(userId);
        if (sessions != null) {
            for (Session session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        // Log and remove failed session
                        sessions.remove(session);
                    }
                }
            }
        }
    }
    
    /**
     * Broadcast a notification to multiple users.
     */
    public void sendToUsers(List<Integer> userIds, String message) {
        for (int userId : userIds) {
            sendToUser(userId, message);
        }
    }
    
    /**
     * Check if a user has active WebSocket connections.
     */
    public boolean isUserConnected(int userId) {
        Set<Session> sessions = userSessions.get(userId);
        return sessions != null && !sessions.isEmpty();
    }
    
    /**
     * Get the number of active users connected.
     */
    public int getActiveUserCount() {
        return userSessions.size();
    }
}
