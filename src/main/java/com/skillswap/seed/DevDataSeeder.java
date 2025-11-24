package com.skillswap.seed;

import com.skillswap.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Development data seeder. Runs only when environment variable DEV_SEED=true.
 * Uses the application's DatabaseConnection to apply idempotent seed SQL.
 */
@WebListener
public class DevDataSeeder implements ServletContextListener {
    private static final Logger logger = LoggerFactory.getLogger(DevDataSeeder.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String devSeed = System.getenv("DEV_SEED");
        if (devSeed == null || !devSeed.equalsIgnoreCase("true")) {
            logger.info("DEV_SEED not enabled; skipping dev data seeding");
            return;
        }

        logger.info("DEV_SEED enabled; running development data seeder...");
        try (Connection conn = DatabaseConnection.getConnection(); Statement st = conn.createStatement()) {
            conn.setAutoCommit(true);

            // Ensure core tables exist (idempotent) in case Flyway didn't run
            String[] ddl = new String[] {
                    "CREATE TABLE IF NOT EXISTS skills (id VARCHAR(36) PRIMARY KEY, title VARCHAR(255) NOT NULL, description TEXT, category VARCHAR(100), level VARCHAR(50), hourly_rate INT DEFAULT 0, tags VARCHAR(255), created_by_user_id VARCHAR(36) NOT NULL, is_active BOOLEAN DEFAULT TRUE, created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)",
                    "CREATE TABLE IF NOT EXISTS transactions (id VARCHAR(36) PRIMARY KEY, student_id VARCHAR(36) NOT NULL, tutor_id VARCHAR(36) NOT NULL, skill_id VARCHAR(36) NOT NULL, hours INT NOT NULL, credits INT NOT NULL, session_date DATE, session_time TIME, status VARCHAR(32) DEFAULT 'pending', notes TEXT, created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
                    "CREATE TABLE IF NOT EXISTS messages (id VARCHAR(36) PRIMARY KEY, sender_id VARCHAR(36) NOT NULL, receiver_id VARCHAR(36) NOT NULL, content TEXT, message_type VARCHAR(32) DEFAULT 'text', is_read BOOLEAN DEFAULT FALSE, created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
                    "CREATE TABLE IF NOT EXISTS notifications (id VARCHAR(36) PRIMARY KEY, user_id VARCHAR(36) NOT NULL, type VARCHAR(64) NOT NULL, title VARCHAR(255), message TEXT, is_read BOOLEAN DEFAULT FALSE, link_to VARCHAR(500), related_entity_id VARCHAR(36), created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
                    "CREATE TABLE IF NOT EXISTS reviews (id VARCHAR(36) PRIMARY KEY, reviewer_id VARCHAR(36) NOT NULL, reviewed_id VARCHAR(36) NOT NULL, transaction_id VARCHAR(36) NOT NULL, rating INT NOT NULL, comment TEXT, created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, UNIQUE KEY ux_reviewer_transaction (reviewer_id, transaction_id))",
                    "CREATE TABLE IF NOT EXISTS badges (id VARCHAR(36) PRIMARY KEY, user_id VARCHAR(36) NOT NULL, name VARCHAR(255) NOT NULL, description TEXT, icon VARCHAR(500), awarded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
                    "CREATE TABLE IF NOT EXISTS disputes (id VARCHAR(36) PRIMARY KEY, transaction_id VARCHAR(36) NOT NULL, opened_by_id VARCHAR(36) NOT NULL, reason VARCHAR(255), details TEXT, status VARCHAR(32) DEFAULT 'open', created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            };
            for (String d : ddl) {
                try {
                    st.executeUpdate(d);
                } catch (Exception e) {
                    logger.warn("DDL statement failed (ignored): {}", e.getMessage());
                }
            }

            // Adaptive inserts: build and execute inserts only for columns that exist in the current schema
            // Users - try direct insert (users table already exists in most setups)
            try {
                st.executeUpdate("INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES ('11111111-1111-1111-1111-111111111111','Alice Student','alice@student.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',100) ON DUPLICATE KEY UPDATE email=email");
                st.executeUpdate("INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES ('22222222-2222-2222-2222-222222222222','Bob Tutor','bob@tutor.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',50) ON DUPLICATE KEY UPDATE email=email");
                st.executeUpdate("INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES ('33333333-3333-3333-3333-333333333333','Carol Tutor','carol@tutor.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',75) ON DUPLICATE KEY UPDATE email=email");
            } catch (Exception e) {
                logger.warn("User seed failed (ignored): {}", e.getMessage());
            }

            // Adaptive insert helper: checks column presence and inserts only supported columns
            java.util.function.BiConsumer<String, java.util.Map<String, String>> adaptiveInsert = (table, values) -> {
                try {
                    // collect existing columns for table
                    java.util.Set<String> existing = new java.util.HashSet<>();
                    try (var rs = st.executeQuery("SELECT COLUMN_NAME, CHARACTER_MAXIMUM_LENGTH FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='" + table + "'")) {
                        while (rs.next()) {
                            existing.add(rs.getString("COLUMN_NAME"));
                        }
                    }
                    if (existing.isEmpty()) {
                        logger.info("Adaptive insert: table {} does not exist or has no columns", table);
                        return;
                    }

                    java.util.List<String> cols = new java.util.ArrayList<>();
                    java.util.List<String> vals = new java.util.ArrayList<>();
                    for (var e : values.entrySet()) {
                        if (existing.contains(e.getKey())) {
                            cols.add(e.getKey());
                            vals.add("'" + e.getValue().replace("'", "''") + "'");
                        }
                    }
                    if (cols.isEmpty()) return;

                    String sqlInsert = "INSERT INTO " + table + " (" + String.join(",", cols) + ") VALUES (" + String.join(",", vals) + ")" + " ON DUPLICATE KEY UPDATE " + cols.get(0) + "=" + cols.get(0);
                    st.executeUpdate(sqlInsert);
                } catch (Exception ex) {
                    logger.warn("Adaptive insert failed for table {}: {}", table, ex.getMessage());
                }
            };

            // Skills
            java.util.Map<String, String> skill1 = new java.util.LinkedHashMap<>();
            skill1.put("id", "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
            skill1.put("title", "Intro to Guitar");
            skill1.put("description", "Beginner guitar lessons");
            skill1.put("category", "Music");
            skill1.put("hourly_rate", "20");
            skill1.put("created_by_user_id", "22222222-2222-2222-2222-222222222222");
            skill1.put("is_active", "1");
            adaptiveInsert.accept("skills", skill1);

            java.util.Map<String, String> skill2 = new java.util.LinkedHashMap<>();
            skill2.put("id", "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
            skill2.put("title", "Advanced Java");
            skill2.put("description", "Deep-dive into Java concurrency");
            skill2.put("category", "Programming");
            skill2.put("hourly_rate", "40");
            skill2.put("created_by_user_id", "33333333-3333-3333-3333-333333333333");
            skill2.put("is_active", "1");
            adaptiveInsert.accept("skills", skill2);

            // Transactions
            java.util.Map<String, String> tx1 = new java.util.LinkedHashMap<>();
            tx1.put("id", "t1-00000000-0000-0000-0000-000000000001");
            tx1.put("student_id", "11111111-1111-1111-1111-111111111111");
            tx1.put("tutor_id", "22222222-2222-2222-2222-222222222222");
            tx1.put("skill_id", "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
            tx1.put("hours", "2");
            tx1.put("credits", "40");
            tx1.put("status", "pending");
            adaptiveInsert.accept("transactions", tx1);

            java.util.Map<String, String> tx2 = new java.util.LinkedHashMap<>();
            tx2.put("id", "t2-00000000-0000-0000-0000-000000000002");
            tx2.put("student_id", "11111111-1111-1111-1111-111111111111");
            tx2.put("tutor_id", "33333333-3333-3333-3333-333333333333");
            tx2.put("skill_id", "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
            tx2.put("hours", "1");
            tx2.put("credits", "40");
            tx2.put("status", "completed");
            adaptiveInsert.accept("transactions", tx2);

            // Messages
            java.util.Map<String, String> m1 = new java.util.LinkedHashMap<>();
            m1.put("id", "m1-00000000-0000-0000-0000-000000000001");
            m1.put("sender_id", "11111111-1111-1111-1111-111111111111");
            m1.put("receiver_id", "22222222-2222-2222-2222-222222222222");
            m1.put("content", "Hi Bob, I requested a 2-hour lesson.");
            m1.put("message_type", "system");
            adaptiveInsert.accept("messages", m1);

            java.util.Map<String, String> m2 = new java.util.LinkedHashMap<>();
            m2.put("id", "m2-00000000-0000-0000-0000-000000000002");
            m2.put("sender_id", "system");
            m2.put("receiver_id", "11111111-1111-1111-1111-111111111111");
            m2.put("content", "Your session with Carol was marked completed.");
            m2.put("message_type", "system");
            adaptiveInsert.accept("messages", m2);

            // Notifications
            java.util.Map<String, String> n1 = new java.util.LinkedHashMap<>();
            n1.put("id", "n1-00000000-0000-0000-0000-000000000001");
            n1.put("user_id", "22222222-2222-2222-2222-222222222222");
            n1.put("title", "New session request");
            n1.put("message", "Alice requested a 2-hour session");
            adaptiveInsert.accept("notifications", n1);

            java.util.Map<String, String> n2 = new java.util.LinkedHashMap<>();
            n2.put("id", "n2-00000000-0000-0000-0000-000000000002");
            n2.put("user_id", "11111111-1111-1111-1111-111111111111");
            n2.put("title", "Session completed");
            n2.put("message", "Your session with Carol is completed");
            adaptiveInsert.accept("notifications", n2);

            // Reviews
            java.util.Map<String, String> r1 = new java.util.LinkedHashMap<>();
            r1.put("id", "r1-00000000-0000-0000-0000-000000000001");
            r1.put("reviewer_id", "11111111-1111-1111-1111-111111111111");
            r1.put("reviewed_id", "33333333-3333-3333-3333-333333333333");
            r1.put("transaction_id", "t2-00000000-0000-0000-0000-000000000002");
            r1.put("rating", "5");
            adaptiveInsert.accept("reviews", r1);

            // Badges
            java.util.Map<String, String> b1 = new java.util.LinkedHashMap<>();
            b1.put("id", "b1-00000000-0000-0000-0000-000000000001");
            b1.put("user_id", "33333333-3333-3333-3333-333333333333");
            b1.put("name", "First Session");
            adaptiveInsert.accept("badges", b1);
            // Log counts to help verify seeding
            try {
                String[] tables = new String[]{"users","skills","transactions","messages","notifications","reviews","badges"};
                for (String t : tables) {
                    try (var rs = st.executeQuery("SELECT COUNT(*) as c FROM " + t)) {
                        if (rs.next()) {
                            int c = rs.getInt("c");
                            logger.info("Dev seed: table {} row count = {}", t, c);
                        }
                    } catch (Exception e) {
                        logger.info("Dev seed: table {} not available: {}", t, e.getMessage());
                    }
                }
            } catch (Exception e) {
                logger.warn("Could not query counts after seeding: {}", e.getMessage());
            }

            logger.info("Dev seeding completed (or skipped where records existed)");
        } catch (Exception e) {
            logger.error("Error running dev seed", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // no-op
    }
}
