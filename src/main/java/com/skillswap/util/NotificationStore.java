package com.skillswap.util;

import com.google.gson.Gson;
import com.skillswap.dao.NotificationDAO;
import com.skillswap.model.Notification;

import java.util.*;
import java.util.stream.Collectors;

public class NotificationStore {
    private static final Map<String, Notification> store = new LinkedHashMap<>();
    private static final Gson gson = new Gson();

    public static Notification create(String userId, String type, String title, String message, String linkTo, String relatedEntityId){
        try {
            Notification n = NotificationDAO.create(userId, type, title, message, linkTo, relatedEntityId);
            // Broadcast via WebSocket (best-effort)
            try {
                int userIdInt = Integer.parseInt(userId);
                WebSocketManager wsManager = WebSocketManager.getInstance();
                Map<String, Object> wsMessage = new HashMap<>();
                wsMessage.put("type", "NOTIFICATION");
                wsMessage.put("notification", n);
                wsManager.sendToUser(userIdInt, gson.toJson(wsMessage));
            } catch (NumberFormatException ignore) {}
            return n;
        } catch (Exception e) {
            String id = UUID.randomUUID().toString();
            Notification n = new Notification(id, userId, type, title, message, linkTo, relatedEntityId);
            store.put(id, n);
            try {
                int userIdInt = Integer.parseInt(userId);
                WebSocketManager wsManager = WebSocketManager.getInstance();
                Map<String, Object> wsMessage = new HashMap<>();
                wsMessage.put("type", "NOTIFICATION");
                wsMessage.put("notification", n);
                wsManager.sendToUser(userIdInt, gson.toJson(wsMessage));
            } catch (NumberFormatException ignore) {}
            return n;
        }
    }

    public static List<Notification> findByUserId(String userId){
        try { return NotificationDAO.findByUserId(userId); } catch (Exception ignore) {}
        return store.values().stream()
                .filter(n -> n.getUserId().equals(userId))
                .sorted(Comparator.comparing(Notification::getCreatedDate).reversed())
                .collect(Collectors.toList());
    }

    public static void markAsRead(String notificationId){ try { NotificationDAO.markAsRead(notificationId); } catch (Exception ignore) { Notification n = store.get(notificationId); if(n != null) n.setRead(true); } }

    public static void markAllRead(String userId){ try { NotificationDAO.markAllRead(userId); } catch (Exception ignore) { store.values().stream().filter(n->n.getUserId().equals(userId)).forEach(n->n.setRead(true)); } }

    public static void delete(String notificationId){ try { NotificationDAO.delete(notificationId); } catch (Exception ignore) { store.remove(notificationId); } }
}
