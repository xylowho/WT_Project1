document.addEventListener('DOMContentLoaded', function() {
            const listEl = document.getElementById('notificationsList');
            const markAllBtn = document.getElementById('markAll');
            const refreshBtn = document.getElementById('refresh');
            const wsStatus = document.getElementById('wsStatus');

            // Initialize WebSocket client
            const wsClient = new NotificationWebSocketClient();

            // Update status indicator
            wsClient.on('connected', () => {
                wsStatus.textContent = '● Connected';
                wsStatus.style.color = '#22C55E';
            });

            wsClient.on('disconnected', () => {
                wsStatus.textContent = '● Disconnected';
                wsStatus.style.color = '#EF4444';
            });

            wsClient.on('maxReconnectAttemptsReached', () => {
                wsStatus.textContent = '● Connection failed';
                wsStatus.style.color = '#EF4444';
            });

            // Listen for real-time notifications
            wsClient.on('notificationAdded', (notification) => {
                console.log('Real-time notification received:', notification);
                loadNotifications();
            });

            // Connect to WebSocket
            wsClient.connect();

            function loadNotifications() {
                const contextPath = window.location.pathname.split('/').slice(0, 2).join('/');
                fetch(contextPath + '/api/notifications')
                    .then(r => r.json())
                    .then(data => {
                        const list = data.notifications || [];
                        if (list.length === 0) {
                            listEl.innerHTML = '';
                            document.getElementById('emptyState').style.display = 'block';
                            return;
                        }
                        document.getElementById('emptyState').style.display = 'none';
                        listEl.innerHTML = '';
                        list.forEach(n => {
                            const notificationDiv = createNotificationElement(n);
                            listEl.appendChild(notificationDiv);
                        });
                    })
                    .catch(err => {
                        console.error('load notify err', err);
                        listEl.innerHTML = '<div class="alert alert-danger">Failed to load notifications</div>';
                    });
            }

            function createNotificationElement(n) {
                const div = document.createElement('div');
                div.className = `notification-item ${n.isRead ? '' : 'unread'}`;
                div.id = `notification-${n.id}`;

                const contextPath = window.location.pathname.split('/').slice(0, 2).join('/');

                div.innerHTML = `
            <div class="notification-header">
                <div>
                    <div class="notification-title">${escapeHtml(n.title)}</div>
                    <span class="notification-type">${escapeHtml(n.type)}</span>
                </div>
            </div>
            <div class="notification-message">${escapeHtml(n.message)}</div>
            <div class="notification-time">${new Date(n.createdDate).toLocaleString()}</div>
            <div class="notification-actions">
                ${n.isRead ? '' : `<button class="btn-notification btn-mark-read" onclick="markAsRead('${n.id}')">✓ Mark Read</button>`}
                ${n.linkTo ? `<a href="${escapeHtml(n.linkTo)}" class="btn-notification" style="background: #E0E7FF; color: #4F46E5; text-decoration: none;">View</a>` : ''}
                <button class="btn-notification btn-delete" onclick="deleteNotification('${n.id}')">🗑 Delete</button>
            </div>
        `;
        return div;
    }
    
    window.markAsRead = function(notificationId) {
        const contextPath = window.location.pathname.split('/').slice(0, 2).join('/');
        fetch(contextPath + '/api/notifications/' + notificationId + '/read', { method: 'PUT' })
            .then(() => {
                loadNotifications();
            })
            .catch(err => console.error('Error marking as read:', err));
    };
    
    window.deleteNotification = function(notificationId) {
        const contextPath = window.location.pathname.split('/').slice(0, 2).join('/');
        if (confirm('Delete this notification?')) {
            fetch(contextPath + '/api/notifications/' + notificationId, { method: 'DELETE' })
                .then(() => {
                    const el = document.getElementById(`notification-${notificationId}`);
                    if (el) el.remove();
                    loadNotifications();
                })
                .catch(err => console.error('Error deleting notification:', err));
        }
    };

    markAllBtn.addEventListener('click', function() {
        const contextPath = window.location.pathname.split('/').slice(0, 2).join('/');
        fetch(contextPath + '/api/notifications/markAllRead', { method: 'PUT' })
            .then(() => loadNotifications())
            .catch(err => console.error(err));
    });

    refreshBtn.addEventListener('click', loadNotifications);

    function escapeHtml(str) {
        if (!str) return '';
        return String(str).replace(/[&<>"']/g, c => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#039;'
        }[c]));
    }

    loadNotifications();
    
    // Cleanup on page unload
    window.addEventListener('beforeunload', () => {
        wsClient.disconnect();
    });
});