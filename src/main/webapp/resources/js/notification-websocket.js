/**
 * WebSocket notification client for real-time updates.
 * Connects to ws://host/WTProject/api/ws/notifications
 */
class NotificationWebSocketClient {
    constructor() {
        this.ws = null;
        this.reconnectAttempts = 0;
        this.maxReconnectAttempts = 5;
        this.reconnectDelay = 3000; // 3 seconds
        this.messageHandlers = [];
        this.contextPath = this.getContextPath();
    }

    /**
     * Extract context path from current URL.
     */
    getContextPath() {
        const path = window.location.pathname;
        const appIndex = path.indexOf('/', 1);
        return appIndex > 0 ? path.substring(0, appIndex) : '/WTProject';
    }

    /**
     * Connect to WebSocket endpoint.
     */
    connect() {
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const wsUrl = `${protocol}//${window.location.host}${this.contextPath}/api/ws/notifications`;

        try {
            this.ws = new WebSocket(wsUrl);

            this.ws.onopen = () => {
                console.log('WebSocket connected');
                this.reconnectAttempts = 0;
                this.startHeartbeat();
                this.emit('connected');
            };

            this.ws.onmessage = (event) => {
                try {
                    const message = JSON.parse(event.data);
                    console.log('WebSocket message received:', message);

                    if (message.type === 'CONNECTED') {
                        console.log('Connected to notifications as user:', message.userId);
                    } else if (message.type === 'NOTIFICATION') {
                        this.handleNotification(message.notification);
                    } else if (message.type === 'PONG') {
                        // Keep-alive pong received
                    }

                    this.emit('message', message);
                } catch (e) {
                    console.error('Error parsing WebSocket message:', e);
                }
            };

            this.ws.onclose = () => {
                console.log('WebSocket disconnected');
                this.stopHeartbeat();
                this.emit('disconnected');
                this.attemptReconnect();
            };

            this.ws.onerror = (event) => {
                console.error('WebSocket error:', event);
                this.emit('error', event);
            };
        } catch (e) {
            console.error('Error creating WebSocket:', e);
            this.attemptReconnect();
        }
    }

    /**
     * Attempt to reconnect after connection loss.
     */
    attemptReconnect() {
        if (this.reconnectAttempts < this.maxReconnectAttempts) {
            this.reconnectAttempts++;
            console.log(`Attempting to reconnect (${this.reconnectAttempts}/${this.maxReconnectAttempts})...`);
            setTimeout(() => this.connect(), this.reconnectDelay);
        } else {
            console.error('Max reconnection attempts reached');
            this.emit('maxReconnectAttemptsReached');
        }
    }

    /**
     * Send a message to the server.
     */
    send(message) {
        if (this.ws && this.ws.readyState === WebSocket.OPEN) {
            this.ws.send(JSON.stringify(message));
        } else {
            console.warn('WebSocket not open. Cannot send message.');
        }
    }

    /**
     * Send a ping to keep connection alive.
     */
    sendPing() {
        this.send({ type: 'PING' });
    }

    /**
     * Acknowledge a notification.
     */
    acknowledgeNotification(notificationId) {
        this.send({ type: 'ACK', notificationId: notificationId });
    }

    /**
     * Handle incoming notification.
     */
    handleNotification(notification) {
        console.log('New notification:', notification);

        // Display notification badge/toast
        this.showNotificationToast(notification);

        // Update notification list in UI
        this.updateNotificationList(notification);

        // Emit event for other listeners
        this.emit('notification', notification);
    }

    /**
     * Show a toast notification.
     */
    showNotificationToast(notification) {
        // Create a simple toast element
        const toast = document.createElement('div');
        toast.className = 'notification-toast';
        toast.innerHTML = `
            <div class="toast-content">
                <strong>${notification.title}</strong>
                <p>${notification.message}</p>
            </div>
            <button class="toast-close">&times;</button>
        `;

        // Add to page
        if (!document.getElementById('notification-container')) {
            const container = document.createElement('div');
            container.id = 'notification-container';
            container.style.position = 'fixed';
            container.style.top = '20px';
            container.style.right = '20px';
            container.style.zIndex = '9999';
            container.style.maxWidth = '400px';
            document.body.appendChild(container);
        }

        document.getElementById('notification-container').appendChild(toast);

        // Close button handler
        toast.querySelector('.toast-close').addEventListener('click', () => {
            toast.remove();
        });

        // Auto-remove after 5 seconds
        setTimeout(() => {
            toast.remove();
        }, 5000);
    }

    /**
     * Update notification list in the UI.
     */
    updateNotificationList(notification) {
        // Emit event for subscribers to update their UI
        this.emit('notificationAdded', notification);
    }

    /**
     * Subscribe to events.
     */
    on(event, callback) {
        if (!this.messageHandlers[event]) {
            this.messageHandlers[event] = [];
        }
        this.messageHandlers[event].push(callback);
    }

    /**
     * Unsubscribe from events.
     */
    off(event, callback) {
        if (this.messageHandlers[event]) {
            this.messageHandlers[event] = this.messageHandlers[event].filter(cb => cb !== callback);
        }
    }

    /**
     * Emit an event.
     */
    emit(event, data) {
        if (this.messageHandlers[event]) {
            this.messageHandlers[event].forEach(callback => callback(data));
        }
    }

    /**
     * Start heartbeat (ping every 30 seconds).
     */
    startHeartbeat() {
        this.heartbeatInterval = setInterval(() => {
            if (this.ws && this.ws.readyState === WebSocket.OPEN) {
                this.sendPing();
            }
        }, 30000);
    }

    /**
     * Stop heartbeat.
     */
    stopHeartbeat() {
        if (this.heartbeatInterval) {
            clearInterval(this.heartbeatInterval);
        }
    }

    /**
     * Disconnect from WebSocket.
     */
    disconnect() {
        this.stopHeartbeat();
        if (this.ws) {
            this.ws.close();
            this.ws = null;
        }
    }

    /**
     * Check if connected.
     */
    isConnected() {
        return this.ws && this.ws.readyState === WebSocket.OPEN;
    }
}

// Export as global
window.NotificationWebSocketClient = NotificationWebSocketClient;