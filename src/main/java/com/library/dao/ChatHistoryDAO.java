package com.library.dao;

import com.library.model.ChatMessage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChatHistoryDAO extends BaseDAO {

    private static final String INSERT_MESSAGE =
            "INSERT INTO chat_history (user_id, session_id, question, answer, context_data) " +
                    "VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_BY_USER =
            "SELECT * FROM chat_history WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";

    private static final String SELECT_BY_SESSION =
            "SELECT * FROM chat_history WHERE session_id = ? ORDER BY created_at DESC LIMIT ?";

    private static final String SELECT_RECENT =
            "SELECT * FROM chat_history WHERE user_id = ? AND session_id = ? " +
                    "ORDER BY created_at DESC LIMIT ?";

    private static final String DELETE_OLD_MESSAGES =
            "DELETE FROM chat_history WHERE created_at < DATE_SUB(NOW(), INTERVAL 30 DAY)";

    public int save(ChatMessage message) throws SQLException {
        Integer id = executeInsert(INSERT_MESSAGE,
                message.getUserId(),
                message.getSessionId(),
                message.getQuestion(),
                message.getAnswer(),
                message.getContextData());

        if (id != null) {
            message.setId(id);
            return id;
        }
        return -1;
    }

    public List<ChatMessage> findByUserId(int userId, int limit) throws SQLException {
        return executeQuery(SELECT_BY_USER, this::mapChatMessage, userId, limit);
    }

    public List<ChatMessage> findBySession(String sessionId, int limit) throws SQLException {
        return executeQuery(SELECT_BY_SESSION, this::mapChatMessage, sessionId, limit);
    }

    public List<String> getRecentHistory(int userId, String sessionId, int limit)
            throws SQLException {
        List<ChatMessage> messages = executeQuery(SELECT_RECENT,
                this::mapChatMessage, userId, sessionId, limit);

        List<String> history = new ArrayList<>();
        // Đảo ngược để lấy theo thứ tự thời gian
        for (int i = messages.size() - 1; i >= 0; i--) {
            ChatMessage msg = messages.get(i);
            history.add(msg.getQuestion());
            history.add(msg.getAnswer());
        }
        return history;
    }

    public int deleteOldMessages() throws SQLException {
        return executeUpdate(DELETE_OLD_MESSAGES);
    }

    private ChatMessage mapChatMessage(ResultSet rs) throws SQLException {
        ChatMessage message = new ChatMessage();
        message.setId(rs.getInt("id"));
        message.setUserId(rs.getInt("user_id"));
        message.setSessionId(rs.getString("session_id"));
        message.setQuestion(rs.getString("question"));
        message.setAnswer(rs.getString("answer"));
        message.setContextData(rs.getString("context_data"));
        message.setCreatedAt(rs.getTimestamp("created_at"));
        return message;
    }
}