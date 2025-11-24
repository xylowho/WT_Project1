<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Messages - SkillSwap</title>
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="resources/css/custom.css" rel="stylesheet">
            <style>
                .messages-container {
                    display: flex;
                    gap: 1rem;
                    height: calc(100vh - 200px);
                    margin: 2rem 0;
                }
                
                .conversations {
                    width: 28%;
                    background: white;
                    border-radius: 0.75rem;
                    border: 1px solid #E2E8F0;
                    display: flex;
                    flex-direction: column;
                    animation: slideIn 0.5s ease-out;
                }
                
                .conversations-header {
                    padding: 1.5rem;
                    border-bottom: 1px solid #E2E8F0;
                    background: #F8FAFC;
                }
                
                .conversations-list {
                    flex: 1;
                    overflow-y: auto;
                    padding: 0;
                    margin: 0;
                }
                
                .conversation-item {
                    padding: 1rem 1.5rem;
                    border-bottom: 1px solid #E2E8F0;
                    cursor: pointer;
                    transition: all 0.2s ease;
                    display: flex;
                    align-items: center;
                    gap: 1rem;
                }
                
                .conversation-item:hover {
                    background: #F0F4F8;
                }
                
                .conversation-item.active {
                    background: #EEF2FF;
                    border-left: 3px solid #6366F1;
                    border-bottom: 1px solid #E2E8F0;
                }
                
                .conversation-avatar {
                    width: 40px;
                    height: 40px;
                    border-radius: 50%;
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    color: white;
                    font-weight: 700;
                    flex-shrink: 0;
                }
                
                .conversation-info {
                    flex: 1;
                    min-width: 0;
                }
                
                .conversation-name {
                    font-weight: 600;
                    color: #1E293B;
                    white-space: nowrap;
                    overflow: hidden;
                    text-overflow: ellipsis;
                }
                
                .conversation-preview {
                    font-size: 0.875rem;
                    color: #94A3B8;
                    white-space: nowrap;
                    overflow: hidden;
                    text-overflow: ellipsis;
                }
                
                .chat {
                    flex: 1;
                    display: flex;
                    flex-direction: column;
                    background: white;
                    border-radius: 0.75rem;
                    border: 1px solid #E2E8F0;
                    animation: slideIn 0.5s ease-out;
                }
                
                .chat-header {
                    padding: 1.5rem;
                    border-bottom: 1px solid #E2E8F0;
                    background: #F8FAFC;
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                }
                
                .chat-title {
                    font-weight: 700;
                    color: #1E293B;
                }
                
                .messages-list {
                    flex: 1;
                    overflow-y: auto;
                    padding: 1.5rem;
                    display: flex;
                    flex-direction: column;
                    gap: 1rem;
                }
                
                .message-group {
                    display: flex;
                    gap: 0.75rem;
                    align-items: flex-end;
                    margin-bottom: 0.5rem;
                }
                
                .message-group.sent {
                    justify-content: flex-end;
                }
                
                .message-group.received {
                    justify-content: flex-start;
                }
                
                .message-avatar {
                    width: 32px;
                    height: 32px;
                    border-radius: 50%;
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    color: white;
                    font-size: 0.875rem;
                    font-weight: 700;
                    flex-shrink: 0;
                }
                
                .message-content {
                    max-width: 60%;
                }
                
                .message-bubble {
                    padding: 0.75rem 1rem;
                    border-radius: 0.75rem;
                    word-wrap: break-word;
                    animation: slideIn 0.3s ease-out;
                }
                
                .message-sent {
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    color: white;
                    border-bottom-right-radius: 0.25rem;
                }
                
                .message-received {
                    background: #F1F5F9;
                    color: #1E293B;
                    border-bottom-left-radius: 0.25rem;
                }
                
                .message-time {
                    font-size: 0.75rem;
                    color: #94A3B8;
                    margin-top: 0.25rem;
                }
                
                .chat-input-area {
                    padding: 1.5rem;
                    border-top: 1px solid #E2E8F0;
                    background: #F8FAFC;
                }
                
                .input-group {
                    display: flex;
                    gap: 0.5rem;
                }
                
                .chat-input {
                    flex: 1;
                    padding: 0.75rem 1rem;
                    border: 1px solid #E2E8F0;
                    border-radius: 0.5rem;
                    font-size: 0.95rem;
                    font-family: inherit;
                    resize: none;
                    transition: all 0.3s ease;
                }
                
                .chat-input:focus {
                    outline: none;
                    border-color: #6366F1;
                    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
                }
                
                .chat-send {
                    padding: 0.75rem 1.5rem;
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    color: white;
                    border: none;
                    border-radius: 0.5rem;
                    font-weight: 600;
                    cursor: pointer;
                    transition: all 0.3s ease;
                }
                
                .chat-send:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 8px 16px rgba(99, 102, 241, 0.3);
                }
                
                .chat-send:disabled {
                    opacity: 0.5;
                    cursor: not-allowed;
                    transform: none;
                }
                
                .empty-chat {
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    flex: 1;
                    color: #94A3B8;
                }
                
                .empty-chat-icon {
                    font-size: 4rem;
                    margin-bottom: 1rem;
                }
                
                @media (max-width: 768px) {
                    .messages-container {
                        flex-direction: column;
                        height: auto;
                    }
                    .conversations {
                        width: 100%;
                        max-height: 200px;
                    }
                    .message-content {
                        max-width: 90%;
                    }
                }
            </style>
        </head>

        <body>
            <div class="container-fluid mt-4">
                <h1 class="mb-4">💬 Messages</h1>

                <div class="messages-container">
                    <!-- Conversations List -->
                    <section class="conversations" aria-label="Conversations">
                        <div class="conversations-header">
                            <h5 class="mb-0">Conversations</h5>
                        </div>
                        <ul class="conversations-list" id="conversationsList">
                            <li style="padding: 2rem 1.5rem; text-align: center; color: #94A3B8;">
                                Loading conversations...
                            </li>
                        </ul>
                    </section>

                    <!-- Chat Area -->
                    <section class="chat" aria-label="Chat area">
                        <div class="chat-header">
                            <div>
                                <div class="chat-title" id="chatTitle">Select a conversation</div>
                            </div>
                        </div>

                        <div id="chatContent" class="messages-list" role="log" aria-live="polite">
                            <div class="empty-chat">
                                <div style="text-align: center;">
                                    <div class="empty-chat-icon">💭</div>
                                    <p>Select a conversation to start chatting</p>
                                </div>
                            </div>
                        </div>

                        <div class="chat-input-area">
                            <div class="input-group" id="inputGroup" style="display: none;">
                                <textarea class="chat-input" id="messageInput" placeholder="Type your message..." rows="2" aria-label="Message input"></textarea>
                                <button class="chat-send" id="sendBtn" aria-label="Send message">Send</button>
                            </div>
                        </div>
                    </section>
                </div>
            </div>

            <%@ include file="WEB-INF/views/common/footer.jspf" %>

                <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
                <script>
                    const contextPath = window.__CONTEXT_PATH__ || '';
                    let currentConversation = null;
                    let conversations = [];
                    let ws = null;

                    async function loadConversations() {
                        try {
                            const response = await fetch(`${contextPath}/api/messages/conversations`);
                            if (!response.ok) throw new Error('Failed to load conversations');
                            conversations = await response.json();
                            renderConversations();
                        } catch (error) {
                            console.error('Error loading conversations:', error);
                            document.getElementById('conversationsList').innerHTML = '<li style="padding: 1rem; color: #EF4444;">Failed to load conversations</li>';
                        }
                    }

                    function renderConversations() {
                        if (!conversations || conversations.length === 0) {
                            document.getElementById('conversationsList').innerHTML = '<li style="padding: 1rem; color: #94A3B8;">No conversations yet</li>';
                            return;
                        }

                        var html = conversations.map(function(conv) {
                            var avatar = (conv.otherUserName || '?')[0].toUpperCase();
                            var activeClass = (currentConversation && currentConversation.id === conv.id) ? 'active' : '';
                            return '<li class="conversation-item ' + activeClass + '" onclick="selectConversation(\'' + conv.id + '\')" role="button" tabindex="0">' +
                                '<div class="conversation-avatar">' + avatar + '</div>' +
                                '<div class="conversation-info">' +
                                '<div class="conversation-name">' + escapeHtml(conv.otherUserName || '') + '</div>' +
                                '<div class="conversation-preview">' + escapeHtml(conv.lastMessage || 'No messages yet') + '</div>' +
                                '</div>' +
                                '</li>';
                        }).join('');

                        document.getElementById('conversationsList').innerHTML = html;
                    }

                    async function selectConversation(conversationId) {
                        try {
                            const response = await fetch(`${contextPath}/api/messages/${conversationId}`);
                            if (!response.ok) throw new Error('Failed to load conversation');

                            currentConversation = await response.json();
                            renderConversation();
                            renderConversations();

                            document.getElementById('inputGroup').style.display = 'flex';
                            document.getElementById('messageInput').focus();
                        } catch (error) {
                            console.error('Error selecting conversation:', error);
                        }
                    }

                    function renderConversation() {
                        const chatTitle = document.getElementById('chatTitle');
                        chatTitle.textContent = currentConversation.otherUserName;

                        if (!currentConversation.messages || currentConversation.messages.length === 0) {
                            document.getElementById('chatContent').innerHTML = '<div class="empty-chat"><p>No messages yet. Start the conversation!</p></div>';
                            return;
                        }

                        const html = currentConversation.messages.map(msg => {
                            const isSent = msg.senderIsCurrentUser;
                            const groupClass = isSent ? 'sent' : 'received';
                            const bubbleClass = isSent ? 'message-sent' : 'message-received';
                            const avatar = (isSent ? 'You' : currentConversation.otherUserName)[0].toUpperCase();
                            const time = new Date(msg.timestamp).toLocaleTimeString([], {
                                hour: '2-digit',
                                minute: '2-digit'
                            });

                            var leftAvatar = isSent ? '' : '<div class="message-avatar">' + avatar + '</div>';
                            var rightAvatar = isSent ? '<div class="message-avatar">' + avatar + '</div>' : '';
                            return '<div class="message-group ' + groupClass + '">' +
                                leftAvatar +
                                '<div class="message-content">' +
                                '<div class="message-bubble ' + bubbleClass + '">' + escapeHtml(msg.text) + '</div>' +
                                '<div class="message-time">' + time + '</div>' +
                                '</div>' +
                                rightAvatar +
                                '</div>';
                        }).join('');

                        document.getElementById('chatContent').innerHTML = html;
                        document.getElementById('chatContent').scrollTop = document.getElementById('chatContent').scrollHeight;
                    }

                    async function sendMessage() {
                        const input = document.getElementById('messageInput');
                        const message = input.value.trim();

                        if (!message || !currentConversation) return;

                        try {
                            const response = await fetch(`${contextPath}/api/messages/${currentConversation.id}`, {
                                method: 'POST',
                                headers: {
                                    'Content-Type': 'application/json'
                                },
                                body: JSON.stringify({
                                    text: message
                                })
                            });

                            if (!response.ok) throw new Error('Failed to send message');

                            input.value = '';
                            await selectConversation(currentConversation.id);
                        } catch (error) {
                            console.error('Error sending message:', error);
                            alert('Failed to send message');
                        }
                    }

                    function escapeHtml(unsafe) {
                        return unsafe
                            .replace(/&/g, "&amp;")
                            .replace(/</g, "&lt;")
                            .replace(/>/g, "&gt;")
                            .replace(/"/g, "&quot;")
                            .replace(/'/g, "&#039;");
                    }

                    document.getElementById('sendBtn').addEventListener('click', sendMessage);
                    document.getElementById('messageInput').addEventListener('keydown', (e) => {
                        if (e.key === 'Enter' && !e.shiftKey) {
                            e.preventDefault();
                            sendMessage();
                        }
                    });

                    document.addEventListener('DOMContentLoaded', loadConversations);
                </script>
        </body>

        </html>