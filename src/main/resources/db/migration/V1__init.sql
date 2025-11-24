-- Flyway V1: Initialize schema for SkillSwap and insert sample data (idempotent)
-- Uses CREATE TABLE IF NOT EXISTS and INSERT ... ON DUPLICATE KEY UPDATE

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) DEFAULT 'user',
    credits INT DEFAULT 0,
    university VARCHAR(255),
    bio TEXT,
    avatar_url VARCHAR(500),
    average_rating DOUBLE DEFAULT 0,
    total_hours_taught INT DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Skills table
CREATE TABLE IF NOT EXISTS skills (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    level VARCHAR(50),
    hourly_rate INT DEFAULT 0,
    tags VARCHAR(255),
    created_by_user_id VARCHAR(36) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_category (category),
    INDEX idx_user_id (created_by_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL,
    tutor_id VARCHAR(36) NOT NULL,
    skill_id VARCHAR(36) NOT NULL,
    hours DOUBLE,
    credits INT,
    session_date DATE,
    session_time TIME,
    status VARCHAR(32) DEFAULT 'pending',
    notes TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (tutor_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    INDEX idx_student (student_id),
    INDEX idx_tutor (tutor_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Messages table
CREATE TABLE IF NOT EXISTS messages (
    id VARCHAR(36) PRIMARY KEY,
    sender_id VARCHAR(36) NOT NULL,
    receiver_id VARCHAR(36) NOT NULL,
    content TEXT,
    message_type VARCHAR(32) DEFAULT 'text',
    is_read BOOLEAN DEFAULT FALSE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sender (sender_id),
    INDEX idx_receiver (receiver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    type VARCHAR(64),
    title VARCHAR(255),
    message TEXT,
    is_read BOOLEAN DEFAULT FALSE,
    link_to VARCHAR(500),
    related_entity_id VARCHAR(36),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user (user_id),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Reviews table
CREATE TABLE IF NOT EXISTS reviews (
    id VARCHAR(36) PRIMARY KEY,
    reviewer_id VARCHAR(36) NOT NULL,
    reviewed_id VARCHAR(36) NOT NULL,
    transaction_id VARCHAR(36),
    rating INT,
    comment TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY ux_reviewer_transaction (reviewer_id, transaction_id),
    FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Badges table
CREATE TABLE IF NOT EXISTS badges (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    icon VARCHAR(500),
    awarded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Disputes table
CREATE TABLE IF NOT EXISTS disputes (
    id VARCHAR(36) PRIMARY KEY,
    transaction_id VARCHAR(36) NOT NULL,
    opened_by_id VARCHAR(36) NOT NULL,
    reason VARCHAR(255),
    details TEXT,
    status VARCHAR(32) DEFAULT 'open',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE,
    FOREIGN KEY (opened_by_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sample admin and test users (idempotent)
INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES
('00000000-0000-0000-0000-000000000001', 'Admin User', 'admin@skillswap.com', '$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW', 'admin', 1000)
ON DUPLICATE KEY UPDATE email=email;

INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES
('11111111-1111-1111-1111-111111111111','Alice Student','alice@student.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',500)
ON DUPLICATE KEY UPDATE email=email;

INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES
('22222222-2222-2222-2222-222222222222','Bob Tutor','bob@tutor.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',300)
ON DUPLICATE KEY UPDATE email=email;

INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES
('33333333-3333-3333-3333-333333333333','Carol Tutor','carol@tutor.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',250)
ON DUPLICATE KEY UPDATE email=email;

-- Sample skills
INSERT INTO skills (id, title, description, category, level, hourly_rate, tags, created_by_user_id, is_active) VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','Intro to Guitar','Beginner guitar lessons','Music','beginner',20,'guitar,music,beginner','22222222-2222-2222-2222-222222222222',TRUE)
ON DUPLICATE KEY UPDATE title=title;

INSERT INTO skills (id, title, description, category, level, hourly_rate, tags, created_by_user_id, is_active) VALUES
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb','Advanced Java','Deep-dive into Java concurrency','Programming','advanced',40,'java,programming,concurrency','33333333-3333-3333-3333-333333333333',TRUE)
ON DUPLICATE KEY UPDATE title=title;

-- Sample transactions
INSERT INTO transactions (id, student_id, tutor_id, skill_id, hours, credits, session_date, session_time, status, notes) VALUES
('t1-00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',2,40,CURDATE(),'10:00:00','pending','Looking forward to lesson')
ON DUPLICATE KEY UPDATE status=status;

INSERT INTO transactions (id, student_id, tutor_id, skill_id, hours, credits, session_date, session_time, status, notes) VALUES
('t2-00000000-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111111111','33333333-3333-3333-3333-333333333333','bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',1,40,DATE_ADD(CURDATE(), INTERVAL 1 DAY),'15:00:00','completed','Great session')
ON DUPLICATE KEY UPDATE status=status;

-- Sample messages
INSERT INTO messages (id, sender_id, receiver_id, content, message_type, is_read) VALUES
('m1-00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','Hi Bob, I requested a 2-hour lesson.','system',FALSE)
ON DUPLICATE KEY UPDATE content=content;

INSERT INTO messages (id, sender_id, receiver_id, content, message_type, is_read) VALUES
('m2-00000000-0000-0000-0000-000000000002','system','11111111-1111-1111-1111-111111111111','Your session with Carol was marked completed.','system',FALSE)
ON DUPLICATE KEY UPDATE content=content;

-- Sample notifications
INSERT INTO notifications (id, user_id, type, title, message, is_read, related_entity_id) VALUES
('n1-00000000-0000-0000-0000-000000000001','22222222-2222-2222-2222-222222222222','SESSION_REQUEST','New session request','Alice requested a 2-hour session',FALSE,'t1-00000000-0000-0000-0000-000000000001')
ON DUPLICATE KEY UPDATE message=message;

INSERT INTO notifications (id, user_id, type, title, message, is_read, related_entity_id) VALUES
('n2-00000000-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111111111','SESSION_UPDATE','Session completed','Your session with Carol is completed',FALSE,'t2-00000000-0000-0000-0000-000000000002')
ON DUPLICATE KEY UPDATE message=message;

-- Sample review
INSERT INTO reviews (id, reviewer_id, reviewed_id, transaction_id, rating, comment) VALUES
('r1-00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','33333333-3333-3333-3333-333333333333','t2-00000000-0000-0000-0000-000000000002',5,'Excellent tutor!')
ON DUPLICATE KEY UPDATE rating=rating;

-- Sample badge
INSERT INTO badges (id, user_id, name, description) VALUES
('b1-00000000-0000-0000-0000-000000000001','33333333-3333-3333-3333-333333333333','First Session','Completed first tutoring session')
ON DUPLICATE KEY UPDATE name=name;
-- Flyway V1 migration: create schema for SkillSwap

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('user', 'admin') DEFAULT 'user',
    credits INT DEFAULT 0,
    profile_picture_url VARCHAR(500),
    bio TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- (Other tables omitted from migration for brevity; add as needed)

-- Seed admin user (password hash corresponds to 'password123')
INSERT INTO users (id, full_name, email, password_hash, role, credits) VALUES
('00000000-0000-0000-0000-000000000001','Admin User','admin@skillswap.com','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','admin',1000)
ON DUPLICATE KEY UPDATE email=email;
