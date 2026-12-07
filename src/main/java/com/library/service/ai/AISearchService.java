package com.library.service.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.library.dao.BookDAO;
import com.library.model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;  // ← THÊM DÒNG NÀY
import java.util.List;
import java.util.stream.Collectors;

public class AISearchService {
    private static final Logger logger = LoggerFactory.getLogger(AISearchService.class);
    private final BookDAO bookDAO;
    private final LLMClient llmClient;
    private final Gson gson;

    public AISearchService() {
        this.bookDAO = new BookDAO();
        this.llmClient = new LLMClient();
        this.gson = new Gson();
    }

    public SearchResult search(String query) {
        try {
            // Step 1: Traditional search to get candidates
            List<Book> candidates = bookDAO.searchBooks(query, 20);

            if (candidates.isEmpty()) {
                return new SearchResult(false, "Không tìm thấy sách phù hợp", null);
            }

            // Step 2: Use AI to re-rank and explain
            String aiResponse = callAIForRanking(query, candidates);

            // Step 3: Parse AI response and get final results
            List<SearchResultItem> results = parseAIResponse(aiResponse, candidates);

            return new SearchResult(true, "Tìm thấy " + results.size() + " kết quả", results);

        } catch (Exception e) {
            logger.error("Error in AI search: ", e);
            return new SearchResult(false, "Lỗi khi tìm kiếm AI", null);
        }
    }

    private String callAIForRanking(String query, List<Book> candidates) {
        String systemPrompt = """
            Bạn là hệ thống tìm kiếm thông minh cho thư viện.
            Nhiệm vụ: Xếp hạng các cuốn sách theo mức độ phù hợp với truy vấn của người dùng.
            
            CHỈ TRẢ VỀ JSON, không thêm bất kỳ text nào khác.
            Format JSON:
            {
                "results": [
                    {
                        "book_id": 1,
                        "relevance_score": 95,
                        "reason": "Giải thích ngắn gọn tại sao sách này phù hợp"
                    }
                ]
            }
            
            Chỉ chọn tối đa 5 cuốn sách phù hợp nhất.
            """;

        String booksContext = candidates.stream()
                .map(book -> String.format("ID: %d - Title: %s - Author: %s - Category: %s - Description: %s",
                        book.getId(), book.getTitle(), book.getAuthor(),
                        book.getCategoryName(), book.getDescription()))
                .collect(Collectors.joining("\n"));

        String userPrompt = String.format("Truy vấn: %s\n\nDanh sách sách ứng viên:\n%s",
                query, booksContext);

        return llmClient.chat(systemPrompt, userPrompt, null);
    }

    private List<SearchResultItem> parseAIResponse(String aiResponse, List<Book> candidates) {
        try {
            JsonObject jsonObject = gson.fromJson(aiResponse, JsonObject.class);
            JsonArray resultsArray = jsonObject.getAsJsonArray("results");

            List<SearchResultItem> results = new ArrayList<>();
            for (int i = 0; i < resultsArray.size(); i++) {
                JsonObject item = resultsArray.get(i).getAsJsonObject();
                int bookId = item.get("book_id").getAsInt();
                double score = item.get("relevance_score").getAsDouble();
                String reason = item.get("reason").getAsString();

                Book book = candidates.stream()
                        .filter(b -> b.getId() == bookId)
                        .findFirst()
                        .orElse(null);

                if (book != null) {
                    results.add(new SearchResultItem(book, score, reason));
                }
            }

            return results;
        } catch (Exception e) {
            logger.error("Error parsing AI response: ", e);
            return new ArrayList<>();
        }
    }

    // Inner classes for search results
    public static class SearchResult {
        private final boolean success;
        private final String message;
        private final List<SearchResultItem> results;

        public SearchResult(boolean success, String message, List<SearchResultItem> results) {
            this.success = success;
            this.message = message;
            this.results = results;
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public List<SearchResultItem> getResults() { return results; }
    }

    public static class SearchResultItem {
        private final Book book;
        private final double relevanceScore;
        private final String reason;

        public SearchResultItem(Book book, double relevanceScore, String reason) {
            this.book = book;
            this.relevanceScore = relevanceScore;
            this.reason = reason;
        }

        // Getters
        public Book getBook() { return book; }
        public double getRelevanceScore() { return relevanceScore; }
        public String getReason() { return reason; }
    }
}