-- Flyway V2 migration: create core tables and seed dummy data for development/testing

-- Create skills table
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
  FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

-- Create transactions table
CREATE TABLE IF NOT EXISTS transactions (
  id VARCHAR(36) PRIMARY KEY,
  student_id VARCHAR(36) NOT NULL,
  tutor_id VARCHAR(36) NOT NULL,
  skill_id VARCHAR(36) NOT NULL,
  hours INT NOT NULL,
  credits INT NOT NULL,
  session_date DATE,
  session_time TIME,
  status VARCHAR(32) DEFAULT 'pending',
  notes TEXT,
  created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES users(id),
  FOREIGN KEY (tutor_id) REFERENCES users(id),
  FOREIGN KEY (skill_id) REFERENCES skills(id)
);

-- Create messages table
CREATE TABLE IF NOT EXISTS messages (
  id VARCHAR(36) PRIMARY KEY,
  sender_id VARCHAR(36) NOT NULL,
  receiver_id VARCHAR(36) NOT NULL,
  content TEXT,
  message_type VARCHAR(32) DEFAULT 'text',
  is_read BOOLEAN DEFAULT FALSE,
  created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (sender_id) REFERENCES users(id),
  FOREIGN KEY (receiver_id) REFERENCES users(id)
);

-- Create notifications table
CREATE TABLE IF NOT EXISTS notifications (
  id VARCHAR(36) PRIMARY KEY,
  user_id VARCHAR(36) NOT NULL,
  type VARCHAR(64) NOT NULL,
  title VARCHAR(255),
  message TEXT,
  is_read BOOLEAN DEFAULT FALSE,
  link_to VARCHAR(500),
  related_entity_id VARCHAR(36),
  created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Create reviews table
CREATE TABLE IF NOT EXISTS reviews (
  id VARCHAR(36) PRIMARY KEY,
  reviewer_id VARCHAR(36) NOT NULL,
  reviewed_id VARCHAR(36) NOT NULL,
  transaction_id VARCHAR(36) NOT NULL,
  rating INT NOT NULL,
  comment TEXT,
  created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY ux_reviewer_transaction (reviewer_id, transaction_id),
  FOREIGN KEY (reviewer_id) REFERENCES users(id),
  FOREIGN KEY (reviewed_id) REFERENCES users(id)
);

-- Create badges table
CREATE TABLE IF NOT EXISTS badges (
  id VARCHAR(36) PRIMARY KEY,
  user_id VARCHAR(36) NOT NULL,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  icon VARCHAR(500),
  awarded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Create disputes table
CREATE TABLE IF NOT EXISTS disputes (
  id VARCHAR(36) PRIMARY KEY,
  transaction_id VARCHAR(36) NOT NULL,
  opened_by_id VARCHAR(36) NOT NULL,
  reason VARCHAR(255),
  details TEXT,
  status VARCHAR(32) DEFAULT 'open',
  created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (transaction_id) REFERENCES transactions(id),
  FOREIGN KEY (opened_by_id) REFERENCES users(id)
);

-- Insert dummy users
INSERT INTO users (id, full_name, email, password_hash, role, credits)
VALUES
('11111111-1111-1111-1111-111111111111','Alice Student','alice@student.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',100),
('22222222-2222-2222-2222-222222222222','Bob Tutor','bob@tutor.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',50),
('33333333-3333-3333-3333-333333333333','Carol Tutor','carol@tutor.local','$2a$10$slYQmyNdGzin7olVN3/1COYchxHy5Z2yUDsvfneCYpFQbcW.2PHOW','user',75)
ON DUPLICATE KEY UPDATE email = email;

-- Insert dummy skills
INSERT INTO skills (id, title, description, category, level, hourly_rate, tags, created_by_user_id, is_active)
VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','Intro to Guitar','Beginner guitar lessons','Music','Beginner',20,'guitar,music,beginner','22222222-2222-2222-2222-222222222222',TRUE),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb','Advanced Java','Deep-dive into Java concurrency','Programming','Advanced',40,'java,programming,concurrency','33333333-3333-3333-3333-333333333333',TRUE)
ON DUPLICATE KEY UPDATE title = title;

-- Insert dummy transactions
INSERT INTO transactions (id, student_id, tutor_id, skill_id, hours, credits, session_date, session_time, status, notes)
VALUES
('t1-00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',2,40,CURDATE(), '10:00:00','pending','Looking forward to lesson'),
('t2-00000000-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111111111','33333333-3333-3333-3333-333333333333','bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',1,40,DATE_ADD(CURDATE(), INTERVAL 1 DAY), '15:00:00','completed','Great session')
ON DUPLICATE KEY UPDATE status = status;

-- Insert dummy messages (system messages for transactions)
INSERT INTO messages (id, sender_id, receiver_id, content, message_type, is_read)
VALUES
('m1-00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','22222222-2222-2222-2222-222222222222','Hi Bob, I requested a 2-hour lesson.','system',FALSE),
('m2-00000000-0000-0000-0000-000000000002','system','11111111-1111-1111-1111-111111111111','Your session with Carol was marked completed.','system',FALSE)
ON DUPLICATE KEY UPDATE content = content;

-- Insert dummy notifications
INSERT INTO notifications (id, user_id, type, title, message, is_read, related_entity_id)
VALUES
('n1-00000000-0000-0000-0000-000000000001','22222222-2222-2222-2222-222222222222','SESSION_REQUEST','New session request','Alice requested a 2-hour session',FALSE,'t1-00000000-0000-0000-0000-000000000001'),
('n2-00000000-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111111111','SESSION_UPDATE','Session completed','Your session with Carol is completed',FALSE,'t2-00000000-0000-0000-0000-000000000002')
ON DUPLICATE KEY UPDATE message = message;

-- Insert dummy review for completed transaction
INSERT INTO reviews (id, reviewer_id, reviewed_id, transaction_id, rating, comment)
VALUES
('r1-00000000-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111111111','33333333-3333-3333-3333-333333333333','t2-00000000-0000-0000-0000-000000000002',5,'Excellent tutor!')
ON DUPLICATE KEY UPDATE rating = rating;

-- Insert dummy badge
INSERT INTO badges (id, user_id, name, description)
VALUES
('b1-00000000-0000-0000-0000-000000000001','33333333-3333-3333-3333-333333333333','First Session','Completed first tutoring session')
ON DUPLICATE KEY UPDATE name = name;
