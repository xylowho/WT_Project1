document.addEventListener('DOMContentLoaded', function() {
    const convList = document.getElementById('conversationsList');
    const messagesList = document.getElementById('messagesList');
    const chatHeader = document.getElementById('chatHeader');
    const msgInput = document.getElementById('messageInput');
    const sendBtn = document.getElementById('sendBtn');
    const wsStatus = document.getElementById('wsMsgStatus');

    let currentPartner = null;
    const wsClient = new NotificationWebSocketClient();

    wsClient.on('connected', () => { wsStatus.textContent = '● Connected';
        wsStatus.style.color = '#22C55E'; });
    wsClient.on('disconnected', () => { wsStatus.textContent = '● Disconnected';
        wsStatus.style.color = '#EF4444'; });
    wsClient.on('message', (m) => { console.log('ws message', m); });
    wsClient.on('message', (raw) => {
        // handle incoming MESSAGE type
        if (raw && raw.type === 'MESSAGE' && raw.message) {
            const message = raw.message;
            // if current conversation matches, append
            if (currentPartner && (message.fromUserId === currentPartner || message.toUserId === currentPartner)) {
                appendMessage(message, message.fromUserId === currentUserId());
            }
        }
    });
    wsClient.connect();

    function currentUserId() {
        // try to read from a global user object if available, else fetch
        return window.__currentUserId || null;
    }

    function loadConversations() {
        fetch('/api/messages')
            .then(r => r.json())
            .then(data => {
                const convs = data.conversations || [];
                convList.innerHTML = '';
                if (convs.length === 0) convList.innerHTML = '<div class="text-muted">No conversations yet</div>';
                convs.forEach(c => {
                    const partner = c.partnerId;
                    const last = c.lastMessage;
                    const btn = document.createElement('button');
                    btn.className = 'btn btn-light w-100 text-start mb-2';
                    btn.innerHTML = `<strong>User ${partner}</strong><div style="font-size:0.85rem;color:#64748B;">${escapeHtml(last.text || '')}</div>`;
                    btn.addEventListener('click', () => { openConversation(partner); });
                    convList.appendChild(btn);
                });
            }).catch(err => { convList.innerHTML = '<div class="text-danger">Failed to load</div>';
                console.error(err); });
    }

    function openConversation(partnerId) {
        currentPartner = partnerId;
        chatHeader.textContent = 'Chat with User ' + partnerId;
        messagesList.innerHTML = 'Loading...';
        fetch('/api/messages/' + partnerId)
            .then(r => r.json())
            .then(data => {
                const msgs = data.messages || [];
                messagesList.innerHTML = '';
                msgs.forEach(m => appendMessage(m, m.fromUserId === currentUserId()));
                // scroll
                messagesList.scrollTop = messagesList.scrollHeight;
            }).catch(err => { messagesList.innerHTML = '<div class="text-danger">Failed to load messages</div>';
                console.error(err); });
    }

    function appendMessage(m, isFromMe) {
        const div = document.createElement('div');
        div.className = 'message-item';
        div.innerHTML = `<div class="${isFromMe? 'text-end':'text-start'}"><div class="message-from">User ${escapeHtml(m.fromUserId)}</div><div class="message-text">${escapeHtml(m.text)}</div><div style="font-size:0.8rem;color:#94A3B8;">${new Date(m.createdDate).toLocaleString()}</div></div>`;
        messagesList.appendChild(div);
    }

    sendBtn.addEventListener('click', () => {
        if (!currentPartner) { alert('Select a conversation first'); return; }
        const text = msgInput.value.trim();
        if (!text) return;
        fetch('/api/messages', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ toUserId: currentPartner, text: text })
        }).then(r => r.json()).then(data => {
            const m = data.message;
            appendMessage(m, true);
            msgInput.value = '';
            messagesList.scrollTop = messagesList.scrollHeight;
        }).catch(err => { console.error('send err', err);
            alert('Failed to send'); });
    });

    function escapeHtml(s) { if (!s) return ''; return String(s).replace(/[&<>\"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '\"': '&quot;' }[c])); }

    loadConversations();
});