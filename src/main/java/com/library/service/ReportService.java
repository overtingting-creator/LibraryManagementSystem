package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.dao.CategoryDAO;
import com.library.dao.UserDAO;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.BorrowRecord.Status;
import com.library.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private final BookDAO bookDAO;
    private final BorrowRecordDAO borrowRecordDAO;
    private final UserDAO userDAO;
    private final CategoryDAO categoryDAO;

    public ReportService() {
        this.bookDAO = new BookDAO();
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.userDAO = new UserDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Lấy thống kê tổng quan
     */
    public Map<String, Object> getOverviewStats() {
        Map<String, Object> stats = new HashMap<>();

        try {
            stats.put("totalBooks", bookDAO.countBooks());
            stats.put("totalUsers", userDAO.countUsers());
            stats.put("totalFines", borrowRecordDAO.getTotalFines());

            // Sách còn available
            List<Book> availableBooks = bookDAO.findAvailableBooks();
            stats.put("availableBooks", availableBooks.size());
            stats.put("borrowedBooks", Math.max(0, bookDAO.countBooks() - availableBooks.size()));

            // Thống kê theo trạng thái mượn
            stats.put("statusBorrowed", borrowRecordDAO.countByStatus(Status.BORROWED));
            stats.put("statusReturned", borrowRecordDAO.countByStatus(Status.RETURNED));
            stats.put("statusOverdue", borrowRecordDAO.countByStatus(Status.OVERDUE));
            stats.put("statusLost", borrowRecordDAO.countByStatus(Status.LOST));

        } catch (SQLException e) {
            logger.error("Error getting overview stats", e);
            stats.put("totalBooks", 0);
            stats.put("totalUsers", 0);
            stats.put("totalFines", BigDecimal.ZERO);
            stats.put("availableBooks", 0);
            stats.put("borrowedBooks", 0);
            stats.put("statusBorrowed", 0);
            stats.put("statusReturned", 0);
            stats.put("statusOverdue", 0);
            stats.put("statusLost", 0);
        }

        return stats;
    }

    /**
     * Lấy nhật ký các lệnh mượn sách gần đây nhất
     */
    public List<BorrowRecord> getRecentBorrowRecords(int limit) {
        try {
            return borrowRecordDAO.findRecent(limit);
        } catch (SQLException e) {
            logger.error("Error getting recent borrow records", e);
            return new ArrayList<>();
        }
    }

    /**
     * Lấy nhật ký tài khoản người dùng vừa mới đăng ký
     */
    public List<User> getRecentRegisteredUsers(int limit) {
        try {
            return userDAO.findRecent(limit);
        } catch (SQLException e) {
            logger.error("Error getting recent users", e);
            return new ArrayList<>();
        }
    }

    /**
     * Lấy cơ cấu sách theo thể loại phục vụ vẽ biểu đồ Donut/Pie
     */
    public Map<String, Integer> getCategoryDistribution() {
        try {
            return categoryDAO.getCategoryBookCounts();
        } catch (SQLException e) {
            logger.error("Error getting category distribution", e);
            return new HashMap<>();
        }
    }

    /**
     * Lấy danh sách sách được mượn nhiều nhất
     */
    public List<Map<String, Object>> getMostBorrowedBooks(int limit) {
        return List.of();
    }

    /**
     * Lấy doanh thu từ phí phạt theo tháng
     */
    public Map<String, BigDecimal> getMonthlyFines() {
        return Map.of();
    }
}