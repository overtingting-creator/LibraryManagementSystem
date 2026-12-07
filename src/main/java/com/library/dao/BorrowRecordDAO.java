package com.library.dao;

import com.library.model.BorrowRecord;
import com.library.model.BorrowRecord.Status;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class BorrowRecordDAO extends BaseDAO {

    private static final String SELECT_WITH_DETAILS =
            "SELECT br.*, u.full_name as user_name, b.title as book_title " +
                    "FROM borrow_records br " +
                    "JOIN users u ON br.user_id = u.id " +
                    "JOIN books b ON br.book_id = b.id ";

    private static final String SELECT_BY_ID =
            SELECT_WITH_DETAILS + "WHERE br.id = ?";

    private static final String SELECT_BY_USER =
            SELECT_WITH_DETAILS + "WHERE br.user_id = ? ORDER BY br.borrow_date DESC";

    private static final String SELECT_ACTIVE_BY_USER =
            SELECT_WITH_DETAILS +
                    "WHERE br.user_id = ? AND br.status IN ('BORROWED', 'OVERDUE') " +
                    "ORDER BY br.due_date";

    private static final String SELECT_ALL_ACTIVE =
            SELECT_WITH_DETAILS +
                    "WHERE br.status IN ('BORROWED', 'OVERDUE') ORDER BY br.due_date";

    private static final String SELECT_ALL =
            SELECT_WITH_DETAILS + "ORDER BY br.borrow_date DESC";

    private static final String INSERT_RECORD =
            "INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, status, fine_amount) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_RECORD =
            "UPDATE borrow_records SET return_date = ?, status = ?, fine_amount = ?, notes = ? " +
                    "WHERE id = ?";

    private static final String COUNT_ACTIVE_BORROWS =
            "SELECT COUNT(*) FROM borrow_records " +
                    "WHERE user_id = ? AND status IN ('BORROWED', 'OVERDUE')";

    private static final String CHECK_ACTIVE_BORROW =
            "SELECT COUNT(*) FROM borrow_records " +
                    "WHERE user_id = ? AND book_id = ? AND status IN ('BORROWED', 'OVERDUE')";

    private static final String GET_TOTAL_FINES =
            "SELECT COALESCE(SUM(fine_amount), 0) FROM borrow_records WHERE status = 'RETURNED'";

    public Optional<BorrowRecord> findById(int id) throws SQLException {
        return Optional.ofNullable(executeQuerySingle(SELECT_BY_ID, this::mapBorrowRecord, id));
    }

    public List<BorrowRecord> findByUserId(int userId) throws SQLException {
        return executeQuery(SELECT_BY_USER, this::mapBorrowRecord, userId);
    }

    public List<BorrowRecord> findActiveByUserId(int userId) throws SQLException {
        return executeQuery(SELECT_ACTIVE_BY_USER, this::mapBorrowRecord, userId);
    }

    public List<BorrowRecord> findAllActive() throws SQLException {
        return executeQuery(SELECT_ALL_ACTIVE, this::mapBorrowRecord);
    }

    public List<BorrowRecord> findAll() throws SQLException {
        return executeQuery(SELECT_ALL, this::mapBorrowRecord);
    }

    public List<BorrowRecord> findRecent(int limit) throws SQLException {
        String sql = SELECT_WITH_DETAILS + "ORDER BY br.created_at DESC LIMIT ?";
        return executeQuery(sql, this::mapBorrowRecord, limit);
    }

    public int countByStatus(Status status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM borrow_records WHERE status = ?";
        List<Integer> results = executeQuery(sql, rs -> rs.getInt(1), status.name());
        return results.isEmpty() ? 0 : results.get(0);
    }

    public int create(BorrowRecord record) throws SQLException {
        Integer id = executeInsert(INSERT_RECORD,
                record.getUserId(),
                record.getBookId(),
                Date.valueOf(record.getBorrowDate()),
                Date.valueOf(record.getDueDate()),
                record.getStatus().name(),
                record.getFineAmount());

        if (id != null) {
            record.setId(id);
            return id;
        }
        return -1;
    }

    public boolean update(BorrowRecord record) throws SQLException {
        int rowsAffected = executeUpdate(UPDATE_RECORD,
                record.getReturnDate() != null ? Date.valueOf(record.getReturnDate()) : null,
                record.getStatus().name(),
                record.getFineAmount(),
                record.getNotes(),
                record.getId());
        return rowsAffected > 0;
    }

    public int countActiveBorrows(int userId) throws SQLException {
        List<Integer> results = executeQuery(COUNT_ACTIVE_BORROWS,
                rs -> rs.getInt(1), userId);
        return results.isEmpty() ? 0 : results.get(0);
    }

    public boolean hasActiveBorrow(int userId, int bookId) throws SQLException {
        List<Integer> results = executeQuery(CHECK_ACTIVE_BORROW,
                rs -> rs.getInt(1), userId, bookId);
        return !results.isEmpty() && results.get(0) > 0;
    }

    public BigDecimal getTotalFines() throws SQLException {
        List<BigDecimal> results = executeQuery(GET_TOTAL_FINES,
                rs -> rs.getBigDecimal(1));
        return results.isEmpty() ? BigDecimal.ZERO : results.get(0);
    }

    private BorrowRecord mapBorrowRecord(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(rs.getInt("id"));
        record.setUserId(rs.getInt("user_id"));
        record.setBookId(rs.getInt("book_id"));
        record.setBorrowDate(rs.getDate("borrow_date").toLocalDate());
        record.setDueDate(rs.getDate("due_date").toLocalDate());

        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            record.setReturnDate(returnDate.toLocalDate());
        }

        record.setStatus(Status.valueOf(rs.getString("status")));
        record.setFineAmount(rs.getBigDecimal("fine_amount"));
        record.setNotes(rs.getString("notes"));
        record.setCreatedAt(rs.getTimestamp("created_at"));

        // Additional fields from JOIN
        try {
            record.setUserName(rs.getString("user_name"));
        } catch (SQLException e) {
            // Column not in result set
        }

        try {
            record.setBookTitle(rs.getString("book_title"));
        } catch (SQLException e) {
            // Column not in result set
        }

        return record;
    }
}