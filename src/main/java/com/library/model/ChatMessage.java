package com.library.model;

import java.sql.Timestamp;

public class ChatMessage {
    private int id;
    private int userId;
    private String sessionId;
    private String question;
    private String answer;
    private String contextData;
    private Timestamp createdAt;

    // Constructors
    public ChatMessage() {}

    public ChatMessage(int userId, String sessionId, String question, String answer) {
        this.userId = userId;
        this.sessionId = sessionId;
        this.question = question;
        this.answer = answer;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getContextData() { return contextData; }
    public void setContextData(String contextData) { this.contextData = contextData; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "id=" + id +
                ", userId=" + userId +
                ", sessionId='" + sessionId + '\'' +
                ", question='" + question.substring(0, Math.min(50, question.length())) + "..." + '\'' +
                '}';
    }
}