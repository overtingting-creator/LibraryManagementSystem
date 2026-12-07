package com.library.service.ai;

import com.library.dao.ChatHistoryDAO;
import com.library.model.ChatMessage;
import com.library.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class AIChatService {
    private static final Logger logger = LoggerFactory.getLogger(AIChatService.class);
    private final LLMClient llmClient;
    private final RetrievalService retrievalService;
    private final ChatHistoryDAO chatHistoryDAO;

    public AIChatService() {
        this.llmClient = new LLMClient();
        this.retrievalService = new RetrievalService();
        this.chatHistoryDAO = new ChatHistoryDAO();
    }

    public String processChat(User user, String question, String sessionId) {
        try {
            // 1. Truy xuất dữ liệu liên quan từ DB
            String retrievedContext = retrievalService.retrieveRelevantData(question);

            // 2. Xây dựng system prompt với context
            String systemPrompt = buildSystemPrompt(retrievedContext);

            // 3. Lấy lịch sử chat gần đây
            List<String> recentHistory = null;
            if (user != null) {
                recentHistory = chatHistoryDAO.getRecentHistory(user.getId(), sessionId, 5);
            }

            // 4. Gọi LLM API
            String aiResponse = llmClient.chat(systemPrompt, question, recentHistory);

            // 5. Lưu vào chat history
            if (user != null) {
                ChatMessage message = new ChatMessage(user.getId(), sessionId, question, aiResponse);
                message.setContextData(retrievedContext);
                chatHistoryDAO.save(message);
            }

            return aiResponse;
        } catch (Exception e) {
            logger.error("Error processing AI chat: ", e);
            return "Xin lỗi, tôi đang gặp vấn đề kỹ thuật. Vui lòng thử lại sau.";
        }
    }

    private String buildSystemPrompt(String context) {
        return """
            Bạn là trợ lý tư vấn thư viện thông minh. Nhiệm vụ của bạn:
            1. Tư vấn sách phù hợp với nhu cầu người dùng
            2. Giải đáp thắc mắc về sách, tác giả, thể loại
            3. Hỗ trợ tìm kiếm thông tin sách
            4. Tư vấn quy trình mượn/trả sách
            
            QUY TẮC QUAN TRỌNG:
            - Chỉ trả lời dựa trên dữ liệu được cung cấp
            - Không bịa đặt thông tin sách
            - Nếu không tìm thấy sách phù hợp, hãy nói rõ và đề xuất thể loại liên quan
            - Trả lời ngắn gọn, thân thiện bằng tiếng Việt
            
            DỮ LIỆU SÁCH LIÊN QUAN:
            %s
            """.formatted(context);
    }
}