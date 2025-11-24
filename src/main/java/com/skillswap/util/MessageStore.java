package com.skillswap.util;

import com.skillswap.dao.MessageDAO;
import com.skillswap.model.Message;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class MessageStore {
    // store by message id (fallback)
    private static final Map<String, Message> store = new ConcurrentHashMap<>();

    public static Message create(String fromUserId, String toUserId, String text){
        try { return MessageDAO.create(fromUserId, toUserId, text); } catch (Exception e) {
            String id = UUID.randomUUID().toString();
            Message m = new Message(id, fromUserId, toUserId, text);
            store.put(id, m);
            return m;
        }
    }

    public static List<Message> findConversation(String userA, String userB){
        try { return MessageDAO.findConversation(userA, userB); } catch (Exception ignore) {}
        return store.values().stream()
                .filter(m -> (m.getFromUserId().equals(userA) && m.getToUserId().equals(userB)) || (m.getFromUserId().equals(userB) && m.getToUserId().equals(userA)))
                .sorted(Comparator.comparing(Message::getCreatedDate))
                .collect(Collectors.toList());
    }

    public static List<Map<String,Object>> listConversationsForUser(String userId){
        try { return MessageDAO.listConversationsForUser(userId); } catch (Exception ignore) {}

        // fallback: return latest message per conversation partner
        Map<String, Message> latestByPartner = new HashMap<>();
        for (Message m : store.values()){
            String partner = m.getFromUserId().equals(userId) ? m.getToUserId() : m.getFromUserId();
            Message existing = latestByPartner.get(partner);
            if (existing == null || existing.getCreatedDate().before(m.getCreatedDate())){
                latestByPartner.put(partner, m);
            }
        }
        List<Map<String,Object>> res = new ArrayList<>();
        for (Map.Entry<String, Message> e : latestByPartner.entrySet()){
            Map<String,Object> item = new HashMap<>();
            item.put("partnerId", e.getKey());
            item.put("lastMessage", e.getValue());
            res.add(item);
        }
        res.sort((a,b)->{
            Date da = ((Message)a.get("lastMessage")).getCreatedDate();
            Date db = ((Message)b.get("lastMessage")).getCreatedDate();
            return db.compareTo(da);
        });
        return res;
    }
}
