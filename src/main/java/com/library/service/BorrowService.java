package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.dao.UserDAO;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.User;
import com.library.util.EmailUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class BorrowService {
    private static final Logger logger = LoggerFactory.getLogger(BorrowService.class);
    private final BorrowRecordDAO borrowRecordDAO;
    private final BookDAO bookDAO;
    private final UserDAO userDAO;

    private static final int MAX_BOOKS_PER_USER = 5;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("5000");

    public BorrowService() {
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.bookDAO = new BookDAO();
        this.userDAO = new UserDAO();
    }

    public BorrowResult borrowBook(int userId, int bookId,
                                   LocalDate borrowDate, LocalDate dueDate) {
        try {
            // Kiểm tra số lượng sách đang mượn
            int activeBorrows = borrowRecordDAO.countActiveBorrows(userId);
            if (activeBorrows >= MAX_BOOKS_PER_USER) {
                return BorrowResult.failure("Bạn đã mượn tối đa " + MAX_BOOKS_PER_USER + " cuốn sách");
            }

            // Kiểm tra sách tồn tại và còn available
            Optional<Book> bookOpt = bookDAO.findById(bookId);
            if (bookOpt.isEmpty()) {
                return BorrowResult.failure("Sách không tồn tại");
            }

            Book book = bookOpt.get();
            if (book.getAvailableQuantity() <= 0) {
                return BorrowResult.failure("Sách đã hết, vui lòng chọn sách khác");
            }

            // Kiểm tra đã mượn sách này chưa
            if (borrowRecordDAO.hasActiveBorrow(userId, bookId)) {
                return BorrowResult.failure("Bạn đã mượn cuốn sách này rồi");
            }

            // Tạo borrow record
            BorrowRecord record = new BorrowRecord(userId, bookId, borrowDate, dueDate);
            record.setStatus(BorrowRecord.Status.BORROWED);
            record.setFineAmount(BigDecimal.ZERO);

            int recordId = borrowRecordDAO.create(record);

            if (recordId > 0) {
                // Cập nhật số lượng sách
                bookDAO.decrementAvailableQuantity(bookId);

                // Gửi email xác nhận
                Optional<User> userOpt = userDAO.findById(userId);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    EmailUtil.sendBorrowConfirmation(
                            user.getEmail(),
                            user.getFullName(),
                            book.getTitle(),
                            book.getAuthor(),
                            borrowDate,
                            dueDate
                    );
                }

                return BorrowResult.success(recordId);
            }

            return BorrowResult.failure("Không thể tạo phiếu mượn");

        } catch (SQLException e) {
            logger.error("Error borrowing book", e);
            return BorrowResult.failure("Lỗi hệ thống khi mượn sách");
        }
    }

    public ReturnResult returnBook(int recordId, int userId) {
        try {
            Optional<BorrowRecord> recordOpt = borrowRecordDAO.findById(recordId);

            if (recordOpt.isEmpty()) {
                return ReturnResult.failure("Phiếu mượn không tồn tại");
            }

            BorrowRecord record = recordOpt.get();

            if (record.getUserId() != userId) {
                return ReturnResult.failure("Phiếu mượn không thuộc về bạn");
            }

            if (record.getStatus() == BorrowRecord.Status.RETURNED) {
                return ReturnResult.failure("Sách đã được trả rồi");
            }

            LocalDate returnDate = LocalDate.now();

            // Tính phí trễ hạn
            BigDecimal fineAmount = BigDecimal.ZERO;
            if (returnDate.isAfter(record.getDueDate())) {
                long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(
                        record.getDueDate(), returnDate);
                fineAmount = FINE_PER_DAY.multiply(BigDecimal.valueOf(daysOverdue));
            }

            // Cập nhật record
            record.setReturnDate(returnDate);
            record.setStatus(BorrowRecord.Status.RETURNED);
            record.setFineAmount(fineAmount);

            if (borrowRecordDAO.update(record)) {
                // Cập nhật số lượng sách
                bookDAO.incrementAvailableQuantity(record.getBookId());

                // Gửi email xác nhận
                Optional<User> userOpt = userDAO.findById(userId);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    EmailUtil.sendReturnConfirmation(
                            user.getEmail(),
                            user.getFullName(),
                            record.getBookTitle(),
                            fineAmount
                    );
                }

                return ReturnResult.success(fineAmount);
            }

            return ReturnResult.failure("Không thể cập nhật phiếu mượn");

        } catch (SQLException e) {
            logger.error("Error returning book", e);
            return ReturnResult.failure("Lỗi hệ thống khi trả sách");
        }
    }

    public List<BorrowRecord> getUserBorrowHistory(int userId) {
        try {
            return borrowRecordDAO.findByUserId(userId);
        } catch (SQLException e) {
            logger.error("Error getting borrow history", e);
            return List.of();
        }
    }

    public List<BorrowRecord> getUserActiveBorrows(int userId) {
        try {
            return borrowRecordDAO.findActiveByUserId(userId);
        } catch (SQLException e) {
            logger.error("Error getting active borrows", e);
            return List.of();
        }
    }

    public void checkOverdueRecords() {
        try {
            List<BorrowRecord> activeRecords = borrowRecordDAO.findAllActive();
            LocalDate today = LocalDate.now();

            for (BorrowRecord record : activeRecords) {
                if (today.isAfter(record.getDueDate())) {
                    record.setStatus(BorrowRecord.Status.OVERDUE);
                    borrowRecordDAO.update(record);

                    // Gửi email thông báo
                    Optional<User> userOpt = userDAO.findById(record.getUserId());
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();
                        long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(
                                record.getDueDate(), today);
                        EmailUtil.sendOverdueNotification(
                                user.getEmail(),
                                user.getFullName(),
                                record.getBookTitle(),
                                record.getDueDate(),
                                daysOverdue
                        );
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error checking overdue records", e);
        }
    }

    // Các inner class giữ nguyên
    public static class BorrowResult {
        private final boolean success;
        private final String message;
        private final int recordId;

        private BorrowResult(boolean success, String message, int recordId) {
            this.success = success;
            this.message = message;
            this.recordId = recordId;
        }

        public static BorrowResult success(int recordId) {
            return new BorrowResult(true, "Success", recordId);
        }

        public static BorrowResult failure(String message) {
            return new BorrowResult(false, message, -1);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getRecordId() { return recordId; }
    }

    public static class ReturnResult {
        private final boolean success;
        private final String message;
        private final BigDecimal fineAmount;

        private ReturnResult(boolean success, String message, BigDecimal fineAmount) {
            this.success = success;
            this.message = message;
            this.fineAmount = fineAmount;
        }

        public static ReturnResult success(BigDecimal fineAmount) {
            return new ReturnResult(true, "Success", fineAmount);
        }

        public static ReturnResult failure(String message) {
            return new ReturnResult(false, message, BigDecimal.ZERO);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public BigDecimal getFineAmount() { return fineAmount; }
    }
}