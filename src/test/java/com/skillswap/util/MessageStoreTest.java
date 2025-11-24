package com.skillswap.util;

import com.skillswap.model.Message;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;

public class MessageStoreTest {

    @Test
    public void createAndFindConversation() {
        String a = "userA-" + System.currentTimeMillis();
        String b = "userB-" + System.nanoTime();

        Message m1 = MessageStore.create(a, b, "Hello from A to B");
        Message m2 = MessageStore.create(b, a, "Reply from B");

        assertNotNull(m1);
        assertNotNull(m2);

        List<Message> conv = MessageStore.findConversation(a, b);
        // Expect at least the two messages we just added
        assertTrue(conv.size() >= 2);
    }
}
