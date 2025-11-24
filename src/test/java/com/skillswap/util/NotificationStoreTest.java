package com.skillswap.util;

import com.skillswap.model.Notification;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class NotificationStoreTest {

    @Test
    public void createListMarkReadAndDelete() {
        String userId = "test-user-" + System.currentTimeMillis();

        Notification n = NotificationStore.create(userId, "NEW_MESSAGE", "New message", "You have a message", "/messages", "rel-1");
        assertNotNull(n);

        List<Notification> list = NotificationStore.findByUserId(userId);
        assertTrue("Expect at least one notification for user", list.size() >= 1);

        // Find created notification by id
        Notification found = list.stream().filter(x -> x.getId().equals(n.getId())).findFirst().orElse(null);
        assertNotNull(found);
        assertFalse(found.isRead());

        // Mark as read
        NotificationStore.markAsRead(n.getId());
        List<Notification> afterMark = NotificationStore.findByUserId(userId);
        Notification found2 = afterMark.stream().filter(x -> x.getId().equals(n.getId())).findFirst().orElse(null);
        assertNotNull(found2);
        assertTrue(found2.isRead());

        // Delete and verify removed
        NotificationStore.delete(n.getId());
        List<Notification> afterDelete = NotificationStore.findByUserId(userId);
        boolean exists = afterDelete.stream().anyMatch(x -> x.getId().equals(n.getId()));
        assertFalse("Notification should be deleted", exists);
    }
}
