// Chatbot Widget
class ChatbotWidget {
    constructor(containerId) {
        this.container = document.getElementById(containerId);
        this.messages = [];
        this.sessionId = this.generateSessionId();
        this.isOpen = false;
        this.isLoading = false;

        this.initUI();
        this.attachEventListeners();
        this.addWelcomeMessage();
    }

    generateSessionId() {
        return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
    }

    initUI() {
        this.container.innerHTML = `
            <div class="chatbot-container">
                <div class="chatbot-pulse-ring"></div>
                <div class="chatbot-badge-tooltip" id="chatbotTooltip">
                    <i class="fas fa-sparkles text-warning me-1"></i> Hỏi đáp cùng AI Thư viện
                </div>
                <button class="chatbot-toggle" id="chatbotToggle" title="Trợ lý AI Thư viện" aria-label="Trợ lý AI Thư viện">
                    <i class="fas fa-robot"></i>
                </button>
                <div class="chatbot-window" id="chatbotWindow" style="display: none;">
                    <div class="chatbot-header">
                        <h3><i class="fas fa-robot me-1"></i> Trợ lý AI Thông Minh</h3>
                        <button class="chatbot-close" id="chatbotClose">&times;</button>
                    </div>
                    <div class="chatbot-messages" id="chatbotMessages"></div>
                    <div class="chatbot-input">
                        <textarea id="chatbotInput" placeholder="Hỏi AI về sách, gợi ý, quy định..." rows="2"></textarea>
                        <button id="chatbotSend" title="Gửi tin nhắn">
                            <i class="fas fa-paper-plane"></i>
                        </button>
                    </div>
                </div>
            </div>
        `;
    }

    attachEventListeners() {
        const toggle = this.container.querySelector('#chatbotToggle');
        const close = this.container.querySelector('#chatbotClose');
        const send = this.container.querySelector('#chatbotSend');
        const input = this.container.querySelector('#chatbotInput');

        toggle.addEventListener('click', () => this.toggleChat());
        close.addEventListener('click', () => this.toggleChat());
        send.addEventListener('click', () => this.sendMessage());

        input.addEventListener('keypress', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                this.sendMessage();
            }
        });
    }

    toggleChat() {
        const window = this.container.querySelector('#chatbotWindow');
        this.isOpen = !this.isOpen;
        window.style.display = this.isOpen ? 'flex' : 'none';

        if (this.isOpen) {
            this.container.querySelector('#chatbotInput').focus();
        }
    }

    addWelcomeMessage() {
        const welcomeMsg = 'Xin chào! Tôi là trợ lý AI của thư viện. Tôi có thể giúp bạn tìm sách, tư vấn thể loại phù hợp. Bạn cần gì ạ?';
        this.addMessage('bot', welcomeMsg);
    }

    async sendMessage() {
        const input = this.container.querySelector('#chatbotInput');
        const message = input.value.trim();

        if (!message || this.isLoading) return;

        this.addMessage('user', message);
        input.value = '';

        this.isLoading = true;
        this.addLoadingIndicator();

        try {
            const contextPath = window.location.pathname.split('/')[1] || '';
            const response = await fetch(`/${contextPath}/api/chatbot`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    question: message,
                    sessionId: this.sessionId
                })
            });

            const data = await response.json();

            this.removeLoadingIndicator();

            if (data.success) {
                this.addMessage('bot', data.answer);
            } else {
                this.addMessage('bot', 'Xin lỗi, đã có lỗi xảy ra. Vui lòng thử lại.');
            }
        } catch (error) {
            console.error('Error:', error);
            this.removeLoadingIndicator();
            this.addMessage('bot', 'Không thể kết nối đến server. Vui lòng thử lại.');
        } finally {
            this.isLoading = false;
        }
    }

    addMessage(type, content) {
        const messagesContainer = this.container.querySelector('#chatbotMessages');
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${type}`;
        messageDiv.innerHTML = `<p>${this.escapeHtml(content)}</p>`;
        messagesContainer.appendChild(messageDiv);
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }

    addLoadingIndicator() {
        const messagesContainer = this.container.querySelector('#chatbotMessages');
        const loadingDiv = document.createElement('div');
        loadingDiv.className = 'message bot loading';
        loadingDiv.id = 'loadingIndicator';
        loadingDiv.innerHTML = '<p><i class="fas fa-spinner fa-spin"></i> Đang suy nghĩ...</p>';
        messagesContainer.appendChild(loadingDiv);
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }

    removeLoadingIndicator() {
        const loadingDiv = this.container.querySelector('#loadingIndicator');
        if (loadingDiv) {
            loadingDiv.remove();
        }
    }

    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

// Initialize chatbot when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('chatbot-container')) {
        window.chatbot = new ChatbotWidget('chatbot-container');
    }
});