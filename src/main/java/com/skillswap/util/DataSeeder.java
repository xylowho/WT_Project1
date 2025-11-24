package com.skillswap.util;

import com.skillswap.model.User;
import org.mindrot.jbcrypt.BCrypt;
import com.skillswap.dao.UserDAO;

import java.util.UUID;

/**
 * DataSeeder initializes in-memory stores with test data for development/testing.
 * This allows you to log in immediately without registering first.
 */
public class DataSeeder {
    private static boolean initialized = false;

    public static synchronized void seedData() {
        if (initialized) {
            return;
        }

        try {
            // Hash the password "password123" using BCrypt
            String hashedPassword = BCrypt.hashpw("password123", BCrypt.gensalt());
            
            User user1 = new User(
                UUID.randomUUID().toString(),
                "Alice Johnson",
                "alice@example.com",
                hashedPassword
            );
            user1.setCredits(500);
            user1.setBio("I teach Java and web development");
            user1.setAverageRating(4.5);
            user1.setUniversity("MIT");

            User user2 = new User(
                UUID.randomUUID().toString(),
                "Bob Smith",
                "bob@example.com",
                hashedPassword
            );
            user2.setCredits(300);
            user2.setBio("I offer guitar lessons and music theory");
            user2.setAverageRating(4.0);

            User user3 = new User(
                UUID.randomUUID().toString(),
                "Charlie Brown",
                "charlie@example.com",
                hashedPassword
            );
            user3.setCredits(250);
            user3.setBio("I can help with Python and data science");
            user3.setAverageRating(3.8);

            // Add users to DB if possible, otherwise to UserStore (in-memory)
            try {
                UserDAO.createUser(user1.getFullName(), user1.getEmail(), user1.getPasswordHash(), "user", user1.getCredits());
            } catch (Exception e) {
                UserStore.create(user1);
            }

            try {
                UserDAO.createUser(user2.getFullName(), user2.getEmail(), user2.getPasswordHash(), "user", user2.getCredits());
            } catch (Exception e) {
                UserStore.create(user2);
            }

            try {
                UserDAO.createUser(user3.getFullName(), user3.getEmail(), user3.getPasswordHash(), "user", user3.getCredits());
            } catch (Exception e) {
                UserStore.create(user3);
            }

            initialized = true;
            System.out.println("✓ Data seeding completed. Test users loaded.");
            System.out.println("  Email: alice@example.com, Password: password123, Credits: 500");
            System.out.println("  Email: bob@example.com, Password: password123, Credits: 300");
            System.out.println("  Email: charlie@example.com, Password: password123, Credits: 250");
        } catch (Exception e) {
            System.err.println("✗ Error seeding data: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


