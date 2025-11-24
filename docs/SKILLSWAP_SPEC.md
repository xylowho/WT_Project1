**SkillSwap System Specification**

Purpose: Document business logic, data flows, state management, and behavioral rules for each major feature in SkillSwap so developers can implement or audit the application.

**1. Authentication & Session Management**
- Registration:
  - New users sign up with `email` + `password` (or OAuth with Google).
  - System creates a `User` record with defaults: `role = 'user'`, `credits = 0` (or configurable initialCredits).
  - After successful registration the system creates an HTTP session and stores the user object in session (auto login).
- Login:
  - Validate credentials against the `users` table (compare hashed password).
  - On success: create HTTP session and store session object with fields: `userId`, `email`, `fullName`, `role`, `credits`.
  - Redirect to `/dashboard`.
  - On failure: return error and show message on login page.
- Logout:
  - Invalidate HTTP session and redirect to login.
- Session Persistence & Route Guarding:
  - Protected routes check `session.userId` (or equivalent). If missing, redirect to login.
  - Keep session minimal: `userId`, `email`, `fullName`, `role`, `credits`.

**2. Credits System (Core Economy)**
- Initial Credits:
  - `initialCredits` configurable (default 0 or 10).
- Earning Credits:
  - When a transaction is `completed` credits transfer from student to tutor.
  - Formula: `credits_transferred = transaction.hours * skill.hourly_rate`.
- Spending Credits:
  - When creating a session request, compute `cost = hours * skill.hourly_rate`.
  - Validate `student.credits >= cost`; if not, reject with error.
  - Either reserve or immediately deduct credits on request creation; implementation choice should be consistent across flows.
- Atomicity:
  - Actions that must be atomic (single DB transaction): create transaction record, deduct credits (or reserve), create notification(s), create system message(s). Use DB transactions to ensure rollback on failure.

**3. Skill Offering Workflow**
- Creating a skill:
  - UI: "Offer a New Skill" form fields: `title`, `description`, `category`, `skill_level`, `hourly_rate`, `tags`, `availability`.
  - Server validation: required fields present, `hourly_rate` is numeric >= 0.
  - Insert into `skills` with `created_by_user_id = currentUser.id`, `is_active = true`.
- Editing a skill:
  - Only owner may edit. Verify `skill.created_by_user_id == currentUser.id`.
  - Update columns; log changes if audit required.
- Deactivating a skill:
  - Owner toggles `is_active` false — skill excluded from marketplace queries but retained for profile/history.
- Viewing skills:
  - Marketplace query: `WHERE is_active = TRUE AND created_by != :currentUserId`.
  - "Your Offered Skills" query: `WHERE created_by = :currentUserId`.

**4. (Numbering continues at 5 in your spec) Session Booking & Transaction Workflow**
- Requesting a Session (student flow):
  - Student presses "Request Session" on a skill, fills `hours`, `session_date`, `session_time`, `notes`.
  - Server: compute `cost = hours * skill.hourly_rate` and verify `student.credits >= cost`.
  - If valid, perform DB transaction:
    1. Create `transactions` row with `status='pending'`, store `student_id`, `tutor_id`, `skill_id`, `hours`, `credits` (cost), `session_date`, `session_time`, `notes`.
    2. Deduct credits from student: `student.credits -= cost` (or mark reserved).
    3. Create `notifications` for tutor (`type='SESSION_REQUEST'`).
    4. Create a system `messages` record to the tutor summarizing the request.
  - If any step fails, rollback the DB transaction and return error.
  - Redirect student to Transactions page on success.
- Tutor accepts:
  - Update `transaction.status = 'accepted'`.
  - Create notification `SESSION_UPDATE` for student and a system message.
- Tutor rejects:
  - Update `transaction.status = 'rejected'`.
  - Refund student: `student.credits += transaction.credits`.
  - Create notification and system message to student.
- Student cancels:
  - If `status` in `{pending, accepted}`: set `status = 'cancelled'`, refund student, create notifications/messages.
- Completing a session:
  - Student marks `transaction.status = 'completed'`.
  - Transfer credits to tutor: `tutor.credits += transaction.credits`.
  - Update `tutor.total_hours_taught += transaction.hours`.
  - Create notification for tutor and unlock review flow for both parties.
- Disputes:
  - Create `disputes` row with `transaction_id`, `opened_by_id`, `reason`, `details`, `status='open'`.
  - Set `transaction.status = 'disputed'`.
  - Credits remain frozen until admin resolution.

**6. Messaging / Chat System**
- Conversation loading:
  - Query messages where `sender_id = currentUser.id OR receiver_id = currentUser.id`.
  - Group by conversation partner (partnerId = other user id) and sort conversations by the most recent message timestamp.
- Viewing a conversation:
  - Load messages where `(sender=current AND receiver=partner) OR (sender=partner AND receiver=current)` ordered ASC.
  - Mark unread messages as read (update `is_read=true` for messages where `receiver_id=currentUser.id AND is_read=false`).
- Sending a message:
  - Insert `messages` with `sender_id`, `receiver_id`, `content`, `message_type='text'`, `is_read=false`, timestamp.
  - Immediately return created message to the sender; create notification `NEW_MESSAGE` for receiver.
  - Optional: if websockets are available, push message in real-time.
- System messages:
  - Created by server for transaction updates; use `message_type='system'` and style differently in UI.
- Polling:
  - If no WebSocket: frontend polls `/api/messages?since=timestamp` every 5–10s to fetch new messages.

**7. Notification System**
- When to create notifications (examples): `SESSION_REQUEST`, `SESSION_UPDATE`, `NEW_MESSAGE`, `NEW_REVIEW`, `BADGE_AWARDED`, `CREDIT_UPDATE`.
- Notification structure: `id`, `user_id`, `type`, `title`, `message`, `is_read` (boolean), `link_to` (URL), `related_entity_id`, `created_date`.
- Viewing & marking:
  - Fetch notifications for `user_id = currentUser.id` and separate unread/read in UI.
  - `Mark as read` updates `is_read=true`.
  - `Mark all as read` updates all user's notifications.
  - `Delete` removes the notification record.
- Realtime bell: optional WebSocket to push new-notification events; otherwise poll `/api/notifications/unread_count` every 10–30s.

**8. Review & Rating System**
- Leaving a review:
  - After `transaction.status='completed'`, each party may create a `reviews` record with `reviewer_id`, `reviewed_id`, `transaction_id`, `rating`, `comment`.
  - Enforce uniqueness: `(reviewer_id, transaction_id)` unique.
  - Recompute `user.average_rating = SUM(rating) / COUNT(reviews)` and store in `users` to simplify queries.
  - Create `NEW_REVIEW` notification.
- Constraints: single review per party per transaction; only allowed when transaction completed.

**9. Badges & Achievements**
- Badge award logic:
  - On key events (transaction completion), evaluate badge eligibility.
  - Example badges: `First Session`, `10 Hour Milestone`, `5 Star Rating`, `Active Learner`, `Skill Master`.
  - When awarding: check for existing badge record for the user and award if missing.
  - Create `badges` table: `id`, `user_id`, `name`, `description`, `icon`, `awarded_at`.
  - Create `BADGE_AWARDED` notification.

**10. Leaderboard Rankings**
- Aggregation:
  - Top Tutors: `ORDER BY total_hours_taught DESC`.
  - Top Rated: `ORDER BY average_rating DESC` (rating > 0).
  - Most Badges: group `badges` by `user_id` and order by count desc.
- Display: top N (e.g., 20). Highlight current user's position.

**11. Admin Functionality**
- Access control:
  - Guard admin endpoints with `if currentUser.role != 'admin' => 403`.
- User management:
  - Admin views users, edits role/credits/details, and optionally deletes (with careful cascading).
- Dispute management:
  - Admin can view disputes, change status to `resolved` or `closed`, perform refund/credit actions.
  - Dispute resolution actions: refund student, credit tutor, split credit. Update transaction accordingly.

**12. Dashboard Personalization**
- Dashboard data:
  - `credits`, offered skills (active/inactive counts), upcoming sessions (`accepted` + session_date >= today), recent activity, trending skills.
- Quick actions: `Offer Skill`, `Request Help`, `View Transactions`.

**13. Search, Filtering, & Pagination**
- Filtering:
  - Skills filterable by `category`, `skill_level`, `search` (title, description, tags).
  - Server-side pagination query parameters: `page`, `limit`, plus filter params.
- Transactions/ Messages:
  - Tabs and filters: `All`, `Learning` (student), `Teaching` (tutor).

**Appendices: Example DB Tables (simplified)**
- users(id, email, password_hash, full_name, role, credits, average_rating, total_hours_taught, created_at)
- skills(id, title, description, category, level, hourly_rate, tags, created_by_user_id, is_active, created_at)
- transactions(id, student_id, tutor_id, skill_id, hours, credits, session_date, session_time, status, notes, created_at)
- messages(id, sender_id, receiver_id, content, message_type, is_read, created_at)
- notifications(id, user_id, type, title, message, is_read, link_to, related_entity_id, created_at)
- reviews(id, reviewer_id, reviewed_id, transaction_id, rating, comment, created_at)
- badges(id, user_id, name, description, icon, awarded_at)
- disputes(id, transaction_id, opened_by_id, reason, details, status, created_at)

**Appendix: Example Pseudocode for Atomic Session Request (server-side)**
```
BEGIN TRANSACTION
  cost = hours * skill.hourly_rate
  if student.credits < cost:
    ROLLBACK
    return error('Insufficient credits')

  txId = insert into transactions(..., status='pending', credits=cost)
  update users set credits = credits - cost where id = student.id
  insert into notifications(user_id=tutor.id, type='SESSION_REQUEST', message=...)
  insert into messages(sender=system, receiver=tutor.id, message=... , message_type='system')
COMMIT

return { success: true, transactionId: txId }
```

**Security & Operational Notes**
- Hash passwords (bcrypt/argon2) and use secure session cookies (HttpOnly, Secure, SameSite).
- Validate all user inputs server-side.
- Use DB transactions for any multi-step financial action.
- Consider using optimistic or pessimistic locks when concurrently modifying `users.credits`.
- Consider background jobs for badge recalculation or leaderboard caching.

---
If you'd like, I can:
- Integrate this into `README.md` or `src/main/resources`.
- Generate example SQL migration skeletons for the simplified tables above.
- Create API endpoint documentation (OpenAPI/Swagger) from this spec.

*** End of Specification ***
