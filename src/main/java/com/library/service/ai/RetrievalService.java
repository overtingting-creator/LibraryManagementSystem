package com.library.service.ai;

import com.library.dao.BookDAO;
import com.library.model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

public class RetrievalService {
    private static final Logger logger = LoggerFactory.getLogger(RetrievalService.class);
    private final BookDAO bookDAO;

    public RetrievalService() {
        this.bookDAO = new BookDAO();
    }

    /**
     * Truy xuất dữ liệu liên quan từ database dựa trên câu hỏi
     */
    public String retrieveRelevantData(String question) {
        try {
            // Trích xuất từ khóa từ câu hỏi
            String keywords = extractKeywords(question);

            // Tìm sách liên quan
            List<Book> relevantBooks = bookDAO.searchBooks(keywords, 5);

            if (relevantBooks.isEmpty()) {
                // Nếu không tìm thấy, lấy sách mới nhất
                relevantBooks = bookDAO.findAllPaginated(1, 3);
                return "Không tìm thấy sách cụ thể phù hợp. Dưới đây là một số sách mới nhất:\n" +
                        formatBooksData(relevantBooks);
            }

            return formatBooksData(relevantBooks);

        } catch (Exception e) {
            logger.error("Error retrieving relevant data", e);
            return "Không có dữ liệu.";
        }
    }

    /**
     * Trích xuất từ khóa từ câu hỏi
     */
    private String extractKeywords(String question) {
        // Loại bỏ các từ dừng (stop words)
        String[] stopWords = {"tôi", "muốn", "cần", "tìm", "sách", "cho", "về", "có", "không",
                "là", "gì", "nào", "như", "thế", "với", "của", "để", "một", "vài"};

        String[] words = question.toLowerCase().split("\\s+");
        StringBuilder keywords = new StringBuilder();

        for (String word : words) {
            boolean isStopWord = false;
            for (String stopWord : stopWords) {
                if (word.equals(stopWord)) {
                    isStopWord = true;
                    break;
                }
            }

            if (!isStopWord && word.length() > 2) {
                if (keywords.length() > 0) {
                    keywords.append(" ");
                }
                keywords.append(word);
            }
        }

        return keywords.toString().trim();
    }

    /**
     * Format dữ liệu sách thành text cho AI
     */
    private String formatBooksData(List<Book> books) {
        return books.stream()
                .map(book -> String.format(
                        "- ID: %d\n  Tên sách: %s\n  Tác giả: %s\n  Thể loại: %s\n  Số lượng còn: %d\n  Mô tả: %s",
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getCategoryName() != null ? book.getCategoryName() : "Chưa phân loại",
                        book.getAvailableQuantity(),
                        book.getDescription() != null ? book.getDescription().substring(0,
                                Math.min(100, book.getDescription().length())) + "..." : "Không có mô tả"
                ))
                .collect(Collectors.joining("\n\n"));
    }
}