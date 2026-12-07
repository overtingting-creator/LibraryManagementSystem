<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!-- Chatbot Widget Container -->
<div id="chatbot-container"></div>

<!-- Chatbot CSS -->
<style>
    .chatbot-container {
        position: fixed;
        bottom: 20px;
        right: 20px;
        z-index: 9999;
    }

    .chatbot-toggle {
        width: 60px;
        height: 60px;
        border-radius: 50%;
        background: #007bff;
        color: white;
        border: none;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.3s ease;
    }

    .chatbot-toggle:hover {
        background: #0056b3;
        transform: scale(1.1);
    }

    .chatbot-window {
        position: absolute;
        bottom: 70px;
        right: 0;
        width: 350px;
        height: 500px;
        background: white;
        border-radius: 12px;
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
        display: flex;
        flex-direction: column;
        overflow: hidden;
    }

    .chatbot-header {
        background: #007bff;
        color: white;
        padding: 15px;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }

    .chatbot-header h3 {
        margin: 0;
        font-size: 16px;
    }

    .chatbot-close {
        background: none;
        border: none;
        color: white;
        font-size: 24px;
        cursor: pointer;
    }

    .chatbot-messages {
        flex: 1;
        overflow-y: auto;
        padding: 15px;
        background: #f8f9fa;
    }

    .message {
        margin-bottom: 15px;
        display: flex;
    }

    .message.bot {
        justify-content: flex-start;
    }

    .message.user {
        justify-content: flex-end;
    }

    .message p {
        max-width: 80%;
        padding: 10px 15px;
        border-radius: 18px;
        margin: 0;
        word-wrap: break-word;
    }

    .message.bot p {
        background: #e9ecef;
        color: #212529;
    }

    .message.user p {
        background: #007bff;
        color: white;
    }

    .chatbot-input {
        padding: 15px;
        background: white;
        border-top: 1px solid #dee2e6;
        display: flex;
        gap: 10px;
    }

    .chatbot-input textarea {
        flex: 1;
        border: 1px solid #dee2e6;
        border-radius: 8px;
        padding: 8px 12px;
        resize: none;
        font-size: 14px;
    }

    .chatbot-input button {
        background: #007bff;
        color: white;
        border: none;
        border-radius: 8px;
        padding: 8px 15px;
        cursor: pointer;
        transition: background 0.3s;
    }

    .chatbot-input button:hover {
        background: #0056b3;
    }

    .loading p {
        background: #e9ecef;
        color: #6c757d;
        font-style: italic;
    }
</style>